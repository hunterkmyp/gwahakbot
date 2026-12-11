// 설정 읽기와 비밀 키 준비.
// - config.json 은 server 폴더에 있다.
// - 비밀 키(secret.key)가 없으면 처음 실행할 때 새로 만들고 화면에 한 번 보여 준다.
//   이 키를 메인 PC의 local.properties(labbean.ask.key)에 넣어야 앱이 접속할 수 있다.
import { readFileSync, writeFileSync, existsSync, mkdirSync } from 'node:fs';
import { randomBytes } from 'node:crypto';
import { dirname, resolve, isAbsolute } from 'node:path';
import { fileURLToPath } from 'node:url';

export const ROOT = resolve(dirname(fileURLToPath(import.meta.url)), '..');

/** 기본값. config.json 에 없는 값은 여기 값을 쓴다. */
export const DEFAULTS = {
  enabled: true,
  host: '127.0.0.1',
  port: 8787,
  ollama: {
    url: 'http://127.0.0.1:11434',
    model: 'gemma4:e4b',
    think: false,
    keepAlive: '24h',
    numCtx: 2048,
    temperature: 0.4,
    topP: 0.9,
    repeatPenalty: 1.1,
    firstTokenTimeoutSec: 60,
    totalTimeoutSec: 150,
  },
  limits: {
    maxActive: 1,
    queueMax: 4,
    queueWaitSec: 60,
    perInstallPerDay: 30,
    perInstallMinIntervalSec: 8,
    globalPerHour: 300,
    maxBodyBytes: 4096,
  },
  charactersFile: 'data/characters.json',
  secretKeyFile: 'secret.key',
  logDir: 'logs',
  reportDir: 'reports',
  logQuestionText: false,
};

function merge(base, over) {
  const out = { ...base };
  for (const [k, v] of Object.entries(over ?? {})) {
    if (k.startsWith('_')) continue; // "_설명" 같은 메모는 건너뛴다
    if (v && typeof v === 'object' && !Array.isArray(v) && base[k] && typeof base[k] === 'object') {
      out[k] = merge(base[k], v);
    } else {
      out[k] = v;
    }
  }
  return out;
}

export function abs(p, root = ROOT) {
  return isAbsolute(p) ? p : resolve(root, p);
}

/** config.json 을 읽어 기본값과 합친다. 파일이 없으면 기본값만 쓴다. */
export function loadConfig(file = resolve(ROOT, 'config.json')) {
  let user = {};
  if (existsSync(file)) {
    const text = readFileSync(file, 'utf8').replace(/^﻿/, '');
    user = JSON.parse(text);
  }
  const cfg = merge(DEFAULTS, user);
  // 환경 변수로 덮어쓰기(시험용): LABBEAN_PORT, LABBEAN_OLLAMA_URL
  if (process.env.LABBEAN_PORT) cfg.port = Number(process.env.LABBEAN_PORT);
  if (process.env.LABBEAN_OLLAMA_URL) cfg.ollama.url = process.env.LABBEAN_OLLAMA_URL;
  return cfg;
}

/**
 * 비밀 키를 읽는다. 환경 변수 LABBEAN_KEY 가 있으면 그것을 쓴다.
 * 파일이 없으면 새 키를 만들어 저장하고 created=true 를 돌려준다.
 */
export function loadOrCreateKey(cfg, root = ROOT) {
  if (process.env.LABBEAN_KEY) return { key: process.env.LABBEAN_KEY.trim(), created: false };
  const file = abs(cfg.secretKeyFile, root);
  if (existsSync(file)) {
    const key = readFileSync(file, 'utf8').trim();
    if (key.length >= 24) return { key, created: false };
  }
  const key = randomBytes(24).toString('base64url');
  mkdirSync(dirname(file), { recursive: true });
  writeFileSync(file, key + '\n', 'utf8');
  return { key, created: true };
}
