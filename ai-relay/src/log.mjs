// 기록 남기기.
// - logs/ask-YYYY-MM-DD.jsonl : 질문마다 한 줄. 기본값은 질문 글을 남기지 않는다(시간, 학년, 마스코트, 길이, 결과만).
// - reports/reports.jsonl    : 앱에서 '신고'를 누른 답만 질문과 답을 함께 남긴다(검토용).
import { appendFileSync, mkdirSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { join } from 'node:path';
import { seoulDay } from './limits.mjs';

export function hashId(id) {
  return createHash('sha256').update(String(id)).digest('hex').slice(0, 12);
}

export class Logger {
  constructor({ logDir, reportDir, logQuestionText }) {
    this.logDir = logDir;
    this.reportDir = reportDir;
    this.logQuestionText = logQuestionText;
    mkdirSync(logDir, { recursive: true });
    mkdirSync(reportDir, { recursive: true });
  }

  ask(entry) {
    const line = {
      t: new Date().toISOString(),
      user: hashId(entry.installId),
      grade: entry.grade,
      mascot: entry.mascot,
      qLen: entry.question?.length ?? 0,
      aLen: entry.answer?.length ?? 0,
      result: entry.result,
      ms: entry.ms,
      tokens: entry.evalCount,
      tokPerSec: entry.evalMs ? +(entry.evalCount / (entry.evalMs / 1000)).toFixed(1) : undefined,
    };
    if (this.logQuestionText) line.q = entry.question;
    this.write(join(this.logDir, `ask-${seoulDay()}.jsonl`), line);
  }

  report(entry) {
    this.write(join(this.reportDir, 'reports.jsonl'), {
      t: new Date().toISOString(),
      user: hashId(entry.installId),
      answerId: entry.answerId,
      reason: entry.reason,
      grade: entry.grade,
      mascot: entry.mascot,
      question: entry.question,
      answer: entry.answer,
    });
  }

  write(file, obj) {
    try {
      appendFileSync(file, JSON.stringify(obj) + '\n', 'utf8');
    } catch (e) {
      console.error('[기록 실패]', e.message);
    }
  }
}
