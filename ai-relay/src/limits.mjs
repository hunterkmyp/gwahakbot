// 사용 횟수 제한과 대기열.
// - 설치 ID(앱을 깔 때 만든 무작위 번호)마다 하루 질문 수와 질문 사이 간격을 제한한다.
// - 서버 전체로 한 시간 질문 수를 제한한다.
// - 모델은 한 번에 maxActive 개만 돌리고, 나머지는 queueMax 개까지 줄을 세운다.

/** 서울 시간 기준 날짜 문자열(하루 횟수는 서울 자정에 초기화). */
export function seoulDay(now = Date.now()) {
  return new Date(now + 9 * 3600 * 1000).toISOString().slice(0, 10);
}

export class RateLimiter {
  constructor(limits, clock = () => Date.now()) {
    this.l = limits;
    this.clock = clock;
    this.perInstall = new Map(); // installId -> { day, count, last }
    this.hourStamps = []; // 최근 한 시간 동안 받은 질문 시각
  }

  /**
   * 질문을 받아도 되는지 확인하고, 되면 횟수를 센다.
   * @returns {{ok:true, remaining:number} | {ok:false, reason:'install_day'|'install_interval'|'global_hour', retryAfterSec:number}}
   */
  take(installId) {
    const now = this.clock();
    const day = seoulDay(now);
    let s = this.perInstall.get(installId);
    if (!s || s.day !== day) {
      s = { day, count: 0, last: 0 };
      this.perInstall.set(installId, s);
    }
    const gap = (now - s.last) / 1000;
    if (s.last && gap < this.l.perInstallMinIntervalSec) {
      return { ok: false, reason: 'install_interval', retryAfterSec: Math.ceil(this.l.perInstallMinIntervalSec - gap) };
    }
    if (s.count >= this.l.perInstallPerDay) {
      return { ok: false, reason: 'install_day', retryAfterSec: secondsToSeoulMidnight(now) };
    }
    this.hourStamps = this.hourStamps.filter((t) => now - t < 3600 * 1000);
    if (this.hourStamps.length >= this.l.globalPerHour) {
      return { ok: false, reason: 'global_hour', retryAfterSec: Math.ceil((this.hourStamps[0] + 3600 * 1000 - now) / 1000) };
    }
    s.count += 1;
    s.last = now;
    this.hourStamps.push(now);
    this.gc(day);
    return { ok: true, remaining: this.l.perInstallPerDay - s.count };
  }

  /** 모델 오류처럼 서버 탓으로 답을 못 준 경우 횟수를 돌려준다. */
  refund(installId) {
    const s = this.perInstall.get(installId);
    if (s && s.count > 0) s.count -= 1;
    if (s) s.last = 0;
    this.hourStamps.pop();
  }

  gc(day) {
    if (this.perInstall.size < 5000) return;
    for (const [k, v] of this.perInstall) if (v.day !== day) this.perInstall.delete(k);
  }
}

function secondsToSeoulMidnight(now) {
  const seoulMs = now + 9 * 3600 * 1000;
  const next = Math.floor(seoulMs / 86400000 + 1) * 86400000;
  return Math.ceil((next - seoulMs) / 1000);
}

export class BusyError extends Error {
  constructor(reason) {
    super(reason);
    this.reason = reason; // 'queue_full' | 'queue_timeout' | 'cancelled'
  }
}

/** 동시에 돌리는 모델 작업 수를 제한하는 대기열. */
export class Gate {
  constructor({ maxActive, queueMax, queueWaitSec }) {
    this.maxActive = maxActive;
    this.queueMax = queueMax;
    this.waitMs = queueWaitSec * 1000;
    this.active = 0;
    this.queue = [];
  }

  get waiting() {
    return this.queue.length;
  }

  /**
   * 차례가 오면 풀어 주는 함수(release)를 돌려준다.
   * signal 이 취소되면(앱이 연결을 끊으면) 줄에서 빠진다.
   */
  acquire(signal) {
    if (this.active < this.maxActive) {
      this.active += 1;
      return Promise.resolve(this.makeRelease());
    }
    if (this.queue.length >= this.queueMax) return Promise.reject(new BusyError('queue_full'));
    return new Promise((resolve, reject) => {
      const item = { resolve, reject, timer: null, onAbort: null, signal };
      const leave = (reason) => {
        const i = this.queue.indexOf(item);
        if (i >= 0) this.queue.splice(i, 1);
        clearTimeout(item.timer);
        signal?.removeEventListener('abort', item.onAbort);
        reject(new BusyError(reason));
      };
      item.timer = setTimeout(() => leave('queue_timeout'), this.waitMs);
      item.onAbort = () => leave('cancelled');
      signal?.addEventListener('abort', item.onAbort, { once: true });
      this.queue.push(item);
    });
  }

  makeRelease() {
    let done = false;
    return () => {
      if (done) return;
      done = true;
      const next = this.queue.shift();
      if (next) {
        clearTimeout(next.timer);
        next.signal?.removeEventListener('abort', next.onAbort);
        next.resolve(this.makeRelease()); // 자리를 그대로 넘긴다(active 수는 그대로)
      } else {
        this.active -= 1;
      }
    };
  }
}
