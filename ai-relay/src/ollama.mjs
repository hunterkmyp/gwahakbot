// Ollama /api/chat 를 스트리밍으로 부른다(Node 22 내장 fetch 사용, 추가 설치 없음).

export class ModelError extends Error {
  constructor(code, message) {
    super(message);
    this.code = code; // 'timeout' | 'model_error' | 'cancelled'
  }
}

/**
 * 답을 조각(delta)으로 받아 onDelta 로 넘긴다.
 * @param {object} p
 * @param {object} p.cfg       config.ollama
 * @param {Array}  p.messages  [{role, content}]
 * @param {number} p.numPredict 최대 토큰 수
 * @param {AbortSignal} [p.signal] 앱이 연결을 끊으면 취소
 * @param {(text:string)=>boolean|void} p.onDelta false 를 돌려주면 생성을 멈춘다
 * @returns {Promise<{doneReason:string, evalCount:number, evalMs:number, promptCount:number, loadMs:number}>}
 */
export async function streamChat({ cfg, messages, numPredict, signal, onDelta, fetchImpl = fetch }) {
  const ctrl = new AbortController();
  let why = null;
  const stop = (reason) => {
    if (!why) why = reason;
    ctrl.abort();
  };
  const onOuterAbort = () => stop('cancelled');
  if (signal?.aborted) throw new ModelError('cancelled', 'cancelled');
  signal?.addEventListener('abort', onOuterAbort, { once: true });

  const firstTimer = setTimeout(() => stop('timeout'), cfg.firstTokenTimeoutSec * 1000);
  const totalTimer = setTimeout(() => stop('timeout'), cfg.totalTimeoutSec * 1000);

  const body = {
    model: cfg.model,
    messages,
    stream: true,
    think: cfg.think,
    keep_alive: cfg.keepAlive,
    options: {
      num_predict: numPredict,
      num_ctx: cfg.numCtx,
      temperature: cfg.temperature,
      top_p: cfg.topP,
      repeat_penalty: cfg.repeatPenalty,
    },
  };

  const stats = { doneReason: 'stop', evalCount: 0, evalMs: 0, promptCount: 0, loadMs: 0 };
  try {
    let res;
    try {
      res = await fetchImpl(`${cfg.url.replace(/\/$/, '')}/api/chat`, {
        method: 'POST',
        headers: { 'content-type': 'application/json' },
        body: JSON.stringify(body),
        signal: ctrl.signal,
      });
    } catch (e) {
      if (why) throw new ModelError(why, why);
      throw new ModelError('model_error', `Ollama에 연결하지 못함: ${e.message}`);
    }
    if (!res.ok) {
      const t = await res.text().catch(() => '');
      throw new ModelError('model_error', `Ollama 응답 ${res.status}: ${t.slice(0, 200)}`);
    }

    const decoder = new TextDecoder();
    let buf = '';
    let gotFirst = false;
    try {
      for await (const chunk of res.body) {
        buf += decoder.decode(chunk, { stream: true });
        let nl;
        while ((nl = buf.indexOf('\n')) >= 0) {
          const line = buf.slice(0, nl).trim();
          buf = buf.slice(nl + 1);
          if (!line) continue;
          let obj;
          try {
            obj = JSON.parse(line);
          } catch {
            continue;
          }
          if (obj.error) throw new ModelError('model_error', String(obj.error));
          const piece = obj.message?.content ?? '';
          if (piece) {
            if (!gotFirst) {
              gotFirst = true;
              clearTimeout(firstTimer);
            }
            if (onDelta(piece) === false) {
              stop('stopped');
              return { ...stats, doneReason: 'filtered' };
            }
          }
          if (obj.done) {
            stats.doneReason = obj.done_reason ?? 'stop';
            stats.evalCount = obj.eval_count ?? 0;
            stats.evalMs = Math.round((obj.eval_duration ?? 0) / 1e6);
            stats.promptCount = obj.prompt_eval_count ?? 0;
            stats.loadMs = Math.round((obj.load_duration ?? 0) / 1e6);
          }
        }
      }
    } catch (e) {
      if (e instanceof ModelError) throw e;
      if (why === 'stopped') return { ...stats, doneReason: 'filtered' };
      if (why) throw new ModelError(why, why);
      throw new ModelError('model_error', e.message);
    }
    if (why === 'timeout') throw new ModelError('timeout', 'timeout');
    return stats;
  } finally {
    clearTimeout(firstTimer);
    clearTimeout(totalTimer);
    signal?.removeEventListener('abort', onOuterAbort);
  }
}

/** 모델이 받아 둔 상태인지 확인(/api/tags). */
export async function listModels(cfg, fetchImpl = fetch) {
  const res = await fetchImpl(`${cfg.url.replace(/\/$/, '')}/api/tags`, { signal: AbortSignal.timeout(5000) });
  if (!res.ok) throw new Error(`Ollama 응답 ${res.status}`);
  const j = await res.json();
  return (j.models ?? []).map((m) => m.name);
}
