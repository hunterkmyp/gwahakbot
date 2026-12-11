# 과학봇 — Claude Code 작업 규칙

## 프로젝트
- **무엇:** 유치부~초6 아이를 위한 실험 중심 과학 학습 안드로이드 앱입니다. 듀오링고 방식, 클레이 스타일이고 마스코트는 10명입니다.
- **먼저 읽을 것:** `docs/00_기획서.md`, `docs/01_문제점과_수정.md`, `docs/03_1단계_개발계획.md`.
- **데이터 구조:** `docs/02_데이터_구조.md`.

## 사용자에 대해
- 사용자는 코딩을 모르고 밖에 있는 일이 많습니다.
- **소통:** 한국어로, 쉬운 말로 답합니다.
- **사용자에게 시키지 않을 것:** 파일 수정, 명령어 입력, 코드 붙여넣기.
- **진행 방식:** 묻지 말고 바로 진행합니다. 되돌릴 수 없는 결정만 먼저 묻습니다.
- **목표:** Claude Pro와 Gemini Pro 구독만으로 완성합니다. 유료 API나 유료 서비스를 추가하지 않습니다.
- **역할:** 제미나이는 그림만 만들고, 코드와 검토는 Claude가 합니다.

## 개발 규칙
- Kotlin + Jetpack Compose, minSdk 26.
- **인터넷:** 인터넷 권한을 씁니다(2026-12-11 사용자 허용). 쓰는 곳은 두 가지뿐입니다.
  - 업데이트 확인: GitHub Releases에서 새 버전을 확인하고 받습니다.
  - 궁금해요: 아이의 질문을 서버 PC 중계 서버(`ai-relay/`)로 보내 답을 받습니다. 보내는 것은 질문 글, 학년 코드, 고른 마스코트, 화면 언어, 설치마다 만든 무작위 번호뿐입니다.
  - 이 밖의 정보(진도, 쿠키, 이름, 나이 등)는 서버로 보내지 않습니다.
- **문항·대사·설정 데이터:**
  - 앱 코드에서 직접 고치지 않습니다.
  - 고칠 때는 `tools/` 원본을 고친 뒤 다시 만듭니다.
  - 다시 만든 다음 반드시 `python3 -I tools/validate.py data`를 돌립니다.
- **문항 ID:** 절대 바꾸지 않습니다(`data/id_registry.json`). 아이의 진도가 ID에 걸려 있습니다.
- **기능 범위:**
  - 하트(목숨), 실제 사람 순위표, 계정, 광고, 현금 결제를 넣지 않습니다(1단계).
  - 순위는 '이번 주 탐험대'(가상 마스코트 10명)만 씁니다. 점수는 휴대폰 안에서만 계산하고 서버로 보내지 않습니다(`data/app_config.json`의 `weekly_ranking`).
  - 아이에게서 나이·생일·위치·연락처를 받지 않습니다.
- **시험:** 채점, 보기 섞기, 복습 날짜, 쿠키 계산에는 단위 시험을 붙입니다.
- **작업 단위:** 작게 하고, 끝날 때마다 빌드 확인 후 커밋합니다. 커밋 메시지는 한국어로 짧게 씁니다.

## 보안
- **비밀 값:** 토큰, 키, 비밀번호는 저장소에 넣지 않습니다. `.env`에만 두고 `.gitignore`에 포함합니다.
- **채팅에 붙여 넣은 값:** 예전에 채팅에 붙인 텔레그램 봇 토큰은 폐기 대상입니다. 다시 쓰지 않습니다.
- **텔레그램 봇:** 나중에 만들게 되면 사용자 ID 123630925의 메시지만 받습니다.

## 명령
```
# 문항 앱 데이터 다시 만들기(문항은행 → data/questions)
python3 -I tools/make_app_data.py <question_bank_kids_v3.json> data
# 대사 다시 만들기
python3 -I tools/build_dialogue.py tools/dialogue_src data/dialogue.json
# 전체 검사
python3 -I tools/validate.py data
# 탐험대 순위 시험 값 다시 만들기(설정을 바꿨을 때)
python3 -I tools/weekly_rank.py --vectors tools/ranking_vectors.json
# 마스코트 그림 변환
python3 -I tools/convert_images.py <원본폴더> app/src/main/assets/mascots
```

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
