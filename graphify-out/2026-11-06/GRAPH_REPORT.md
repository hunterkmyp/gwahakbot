# Graph Report - gwahakbot  (2026-10-28)

## Corpus Check
- Large corpus: 890 files · ~680,538 words. Semantic extraction will be expensive (many Claude tokens). Consider running on a subfolder.

## Summary
- 1624 nodes · 5315 edges · 96 communities (75 shown, 21 thin omitted)
- Extraction: 92% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 398 edges (avg confidence: 0.85)
- Token cost: 341,380 input · 0 output

## Community Hubs (Navigation)
- Compose 공통 UI 요소
- 실험 시뮬 사양·주제 연결
- 점수·오답 복습 기록
- 우주 화면·마스코트 그림
- 공기·낙하·마찰 실험
- 앱 시작·홈 화면
- 알림 시간 설정
- 기획·작업 규칙 문서
- 예측 실험 대화상자
- 소리·전기 회로 실험
- 파이썬 도구 공통
- Room DAO 모음
- 생물 문항 원본
- 저학년 문항 원본
- 용해·지시약 실험
- 시뮬 등록 시험
- 단계 지도 화면
- 내 방 저장소
- 마스코트 그림 작업
- 시뮬 등록부
- 마스코트 대사 원본
- 이번 주 탐험대 순위
- 실험 카드·준비물
- 순위 시험값 도구
- 초등 3-4 추가 문항
- 내 방 규칙 시험
- 문항 데이터 만들기·검사
- 백업 파일
- 프로필 저장소
- 물리 문항 원본
- 방 꾸미기 가구
- 화학 문항 원본
- 고학년 문항 원본
- 방·상점 화면
- 문항 검증 보고서
- 상점 할인
- 게임 데이터 모델
- 사실 문항 생성기
- 진도 DB 엔티티
- 진도 저장소
- 방 방문 마스코트
- 증발·달·거울 실험
- 햇빛·종이 실험
- 계산 문항 생성기
- 지구과학 문항 원본
- 빗면·발아 실험
- 준비물 목록
- 최근 대사 DB
- 대사 중복 피하기
- 보기 섞기
- 복습 화면
- 열 전도 실험
- 아는 문항 건너뛰기
- 연습 문항 고르기
- 얼음 녹이기 실험
- 우주 퀴즈
- Room 데이터베이스
- 읽어주기 TTS
- 게임 데이터 시험
- 인수인계·빌드 결정
- 신고 DAO
- 단계 진도 DAO
- 학습 흐름 설계
- 촛불 실험
- 렌즈 실험
- 단계 진행 시험
- 친구 시드
- 용해 위치 표시
- 지구 자전 실험
- 혼합물 분리 실험
- 구매 결과
- 호흡·맥박 실험
- 그림자 실험
- 속력 실험
- 물 흡수 실험
- 우주 연결 시험
- 연소 실험
- 이슬 실험
- 메아리 실험
- 암석 실험
- 계절 실험
- 화산 실험
- 구름 실험
- 발아 조건 실험
- 지진 실험
- 상태 변화 실험
- 비닐하우스 실험
- 물의 순환 실험
- 퇴적물 색

## God Nodes (most connected - your core abstractions)
1. `SimSpec` - 72 edges
2. `ExperimentDialog()` - 71 edges
3. `card format (hands-on experiment card)` - 46 edges
4. `ProgressRepository` - 37 edges
5. `Subject 지구과학 (earth science)` - 34 edges
6. `k_late.txt source question bank` - 33 edges
7. `LearnTab()` - 31 edges
8. `k_low.txt source question bank` - 31 edges
9. `Subject 생물 (biology)` - 29 edges
10. `GwahakDatabase` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Question edit workflow (txt -> pipeline -> make_app_data -> validate)` --semantically_similar_to--> `Edit data only via tools/ sources then validate`  [INFERRED] [semantically similar]
  docs/02_데이터_구조.md → CLAUDE.md
- `Mercury MESSENGER enhanced color image (PIA11245, JPL)` --conceptually_related_to--> `assets/question_images/<question ID>.webp`  [AMBIGUOUS]
  space_candidates.txt → docs/04_이미지_작업규칙.md
- `Gradle DefaultTestFilter reflection debug output` --conceptually_related_to--> `run_all_tests.flag`  [AMBIGUOUS]
  filter_debug.txt → docs/06_인수인계.md
- `Gwahakbot planning document v2 (00_기획서)` --references--> `Gwahakbot (science learning Android app)`  [EXTRACTED]
  docs/00_기획서.md → CLAUDE.md
- `Issues and fixes review (01_문제점과_수정)` --references--> `data/id_registry.json`  [EXTRACTED]
  docs/01_문제점과_수정.md → CLAUDE.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Question data regeneration pipeline** — docs_02_hand_question_sources, readme_tools_pipeline, readme_question_bank_kids_v3, docs_06_add_hand_v4, tools_make_app_data, claude_id_registry, tools_validate, docs_02_questions_json [EXTRACTED 1.00]
- **Wrong-answer box review implementation** — docs_00_wrong_answer_box, app_src_main_java_com_gwahakbot_app_data_reviewschedule, app_src_main_java_com_gwahakbot_app_data_progressrepository, docs_06_daos_kt, app_src_main_java_com_gwahakbot_app_ui_reviewscreens, docs_02_room_schema [EXTRACTED 1.00]
- **Weekly Explorers virtual ranking system** — docs_00_weekly_explorers, tools_weekly_rank, docs_02_ranking_vectors, docs_02_friend_seed, app_src_main_java_com_gwahakbot_app_data_friendseed, claude_app_config [EXTRACTED 1.00]
- **Science-domain mascot cast sharing one dialogue schema** — tools_dialogue_src_boyle_boyle, tools_dialogue_src_celly_celly, tools_dialogue_src_clou_clou, tools_dialogue_src_echo_echo, tools_dialogue_src_elec_elec, tools_dialogue_src_force_force, tools_dialogue_src_luna_luna, tools_dialogue_src_photy_photy, tools_dialogue_src_pi_pi, tools_dialogue_src_vault_vault [INFERRED 0.95]
- **Quiz feedback and review loop** — tools_dialogue_src_dialogue_section_correct, tools_dialogue_src_dialogue_section_wrong, tools_dialogue_src_wrong_answer_box, tools_dialogue_src_dialogue_section_review_start, tools_dialogue_src_dialogue_section_reminder [INFERRED 0.85]
- **Lab social interaction events** — tools_dialogue_src_dialogue_section_touch, tools_dialogue_src_dialogue_section_visit, tools_dialogue_src_dialogue_section_gift, tools_dialogue_src_user_lab_room [INFERRED 0.75]
- **동물 (animals) unit progression across age tiers** — tools_pipeline_sources_k_kinder_unit_animals, tools_pipeline_sources_k_low_unit_animals, tools_pipeline_sources_k_early_unit_animals, tools_pipeline_sources_k_late_unit_animals [INFERRED 0.85]
- **몸 (body) unit progression across age tiers** — tools_pipeline_sources_k_kinder_unit_body, tools_pipeline_sources_k_low_unit_body, tools_pipeline_sources_k_early_unit_body, tools_pipeline_sources_k_late_unit_body [INFERRED 0.85]
- **Magnet topic chapters across tiers** — tools_pipeline_extra_k_a_k_c02, tools_pipeline_extra_e34_b_e34_c11, tools_pipeline_extra_e34_b_e34_c08 [INFERRED 0.75]

## Communities (96 total, 21 thin omitted)

### Community 0 - "Compose 공통 UI 요소"
Cohesion: 0.13
Nodes (5): EnergyBox(), EnergyDevice, EnergySim(), findEnergyKey(), FloorType

### Community 1 - "실험 시뮬 사양·주제 연결"
Cohesion: 0.05
Nodes (57): roomTopicOf(), findDissolveKey(), parseSolutionMass(), titleOf(), findLiquidKey(), Air, Breath, Celery (+49 more)

### Community 2 - "점수·오답 복습 기록"
Cohesion: 0.09
Nodes (18): ReviewResult, toEntry(), toRow(), afterReview(), afterWrong(), BoxEntry, isDue(), pickDue() (+10 more)

### Community 3 - "우주 화면·마스코트 그림"
Cohesion: 0.07
Nodes (16): LabProgress, ConstellationCard, SpaceCard, parseSpaceQuiz(), SpaceQuizDialog(), topicEmoji(), ConstellationDrawing(), rememberCredit() (+8 more)

### Community 4 - "공기·낙하·마찰 실험"
Cohesion: 0.05
Nodes (32): AirSim(), airText(), balloonSize(), pistonTravel(), clipCount(), electromagnetText(), bounceHeight(), fallDuration() (+24 more)

### Community 5 - "앱 시작·홈 화면"
Cohesion: 0.08
Nodes (13): GameDataRepository, StageResult, CollectionTab(), HomeShell(), MainActivity, ProfileTab(), OnboardingScreen(), PlaceholderScreen() (+5 more)

### Community 6 - "알림 시간 설정"
Cohesion: 0.09
Nodes (7): delayUntilNext(), isQuietHour(), parseReminder(), notificationsAllowed(), ReminderWorker, scheduleReminder(), ReminderTimeTest

### Community 7 - "기획·작업 규칙 문서"
Cohesion: 0.09
Nodes (24): pickLineIndex(), updateRecent(), data/app_config.json, Gwahakbot (science learning Android app), CLAUDE.md work rules (gwahakbot), Cookie rewards (single currency), 10 mascots (Photy, Elec, Celly, Vault, Boyle, Luna, Clou, Pi, Force, Echo), Phase plan (0 prep, 1 core loop, 1.5 friend test, 2 decorate, 3 expand) (+16 more)

### Community 8 - "예측 실험 대화상자"
Cohesion: 0.07
Nodes (23): CelerySim(), celeryText(), ConductorSim(), convectionPoint(), ConvectionSim(), ErosionSim(), ExperimentDialog(), FilingsSim() (+15 more)

### Community 9 - "소리·전기 회로 실험"
Cohesion: 0.11
Nodes (22): battery(), bulb(), bulbBrightness(), CircuitSim(), drawParallelCircuit(), drawSeriesCircuit(), drawSwitchCircuit(), statusText() (+14 more)

### Community 10 - "파이썬 도구 공통"
Cohesion: 0.12
Nodes (10): main(), ok_formal(), ok_polite(), k_units(), main(), main(), by_rules(), classify() (+2 more)

### Community 11 - "Room DAO 모음"
Cohesion: 0.13
Nodes (4): CookieDao, DailyLogDao, QuestionProgressDao, WrongBoxDao

### Community 12 - "생물 문항 원본"
Cohesion: 0.11
Nodes (29): E34_c10 초등전 감염병과 건강한 생활, E34_c14 초등전 다양한 생물과 우리 생활, k_early.txt source question bank, Curriculum achievement standard 4과03, Curriculum achievement standard 4과06, Curriculum achievement standard 4과07, Curriculum achievement standard 4과08, Curriculum achievement standard 4과12 (+21 more)

### Community 13 - "저학년 문항 원본"
Cohesion: 0.11
Nodes (29): p_a.txt extra question bank, P12_c04 초등저 궁금한 세계 탐색, P12_c05 초등저 하루의 변화, P12_c07 초등저 과거·현재·미래 살펴보기, P12_c11 초등저 배움 연결하기, k_low.txt source question bank, Curriculum achievement standard 2슬01-01, Curriculum achievement standard 2슬01-02 (+21 more)

### Community 14 - "용해·지시약 실험"
Cohesion: 0.09
Nodes (21): dissolveSeconds(), DissolveSim(), SolutionMassSim(), FloatSim(), Acidity, ACID, BASE, NEUTRAL (+13 more)

### Community 15 - "시뮬 등록 시험"
Cohesion: 0.12
Nodes (8): CondensationSim(), dropAmount(), erosionLoss(), parseSpeedCase(), parseCmPerWeight(), SpringSim(), springStretch(), SimRegistryTest

### Community 16 - "단계 지도 화면"
Cohesion: 0.16
Nodes (14): Chapter, stageKey(), StageStatus, DONE, LOCKED, OPEN, stageStatuses(), ClearInfo (+6 more)

### Community 17 - "내 방 저장소"
Cohesion: 0.27
Nodes (4): buySkin(), Skin, RoomScreen(), RoomStore

### Community 18 - "마스코트 그림 작업"
Cohesion: 0.10
Nodes (12): characters.json, Mascot placeholder (colored circle + initial), App icon (flame Photy face, adaptive icon), Image work rules for Gemini (04_이미지_작업규칙), Item images (stage 2, anchor coordinates, 8x6 lab grid), assets/mascots/<id>_<expression>.webp (50 images, 5 expressions), assets/question_images/<question ID>.webp, Mercury MESSENGER enhanced color image (PIA11245, JPL) (+4 more)

### Community 19 - "시뮬 등록부"
Cohesion: 0.11
Nodes (21): Lens, LensMode, FOCUS, MAGNIFY, Mirror, MirrorMode, LIGHT, WRITING (+13 more)

### Community 20 - "마스코트 대사 원본"
Cohesion: 0.22
Nodes (23): Boyle dialogue persona, Celly dialogue persona, Clou dialogue persona, Cookie reward on stage clear, Dialogue section: correct, Dialogue section: gift, Dialogue section: greeting, Dialogue section: reminder (+15 more)

### Community 21 - "이번 주 탐험대 순위"
Cohesion: 0.20
Nodes (11): fnv1a(), friendNames(), rank(), RankMember, RankResult, RankRow, virtualScore(), WeeklyRankingConfig (+3 more)

### Community 22 - "실험 카드·준비물"
Cohesion: 0.18
Nodes (12): hasExperimentCard(), isLookOnly(), needsAdult(), spaceCardKeyFor(), PrepItemsPanel(), cardReadAloudText(), ChoiceRow(), ExperimentCardPage() (+4 more)

### Community 23 - "순위 시험값 도구"
Cohesion: 0.16
Nodes (10): tools/ranking_vectors.json (shared with Kotlin tests), fnv1a(), friend_names(), load_cfg(), main(), rank(), self_test(), vectors() (+2 more)

### Community 24 - "초등 3-4 추가 문항"
Cohesion: 0.17
Nodes (21): E34_c01 초등전 힘과 우리 생활, E34_c03 초등전 식물의 생활, E34_c05 초등전 생물의 한살이, E34_c06 초등전 물체와 물질, e34_a.txt extra question bank, E34_c07 초등전 지구와 바다, E34_c08 초등전 생활 속 과학, E34_c09 초등전 소리의 성질 (+13 more)

### Community 26 - "문항 데이터 만들기·검사"
Cohesion: 0.16
Nodes (11): data/id_registry.json, pipeline/sources/k_*.txt hand-written question sources, Question edit workflow (txt -> pipeline -> make_app_data -> validate), question_bank_kids_v3.json, tools/pipeline question generation scripts, adult_needed(), area_code(), area_title() (+3 more)

### Community 27 - "백업 파일"
Cohesion: 0.27
Nodes (8): BackupFile, decodeBackup(), encodeBackup(), encodeReports(), ProfileBackup, ReportsFile, summarize(), BackupTest

### Community 29 - "물리 문항 원본"
Cohesion: 0.19
Nodes (18): Extra chapter row schema (CODE|분야|주제|질문|정답;오답...|해설[|준비물|방법|안전]), E56_c08 초등후 생활 속 과학, E56_c10 초등후 자원과 에너지, E56_c12 초등후 물체의 운동, e56_a.txt extra question bank, E56_c09 초등후 열과 우리 생활, E56_c17 초등후 전기의 이용, E56_c08 home experiment cards (+10 more)

### Community 30 - "방 꾸미기 가구"
Cohesion: 0.18
Nodes (15): Decor, DecorKind, MASCOT, ROOM, mascot(), placeName(), Rarity, COMMON (+7 more)

### Community 31 - "화학 문항 원본"
Cohesion: 0.18
Nodes (17): E56_c03 초등후 용해와 용액, E56_c06 초등후 혼합물의 분리, E56_c11 초등후 산과 염기, E56_c16 초등후 물질의 연소, E56_c03 home experiment cards, E56_c06 home experiment cards, E56_c11 home experiment cards, E56_c16 home experiment cards (+9 more)

### Community 32 - "고학년 문항 원본"
Cohesion: 0.17
Nodes (17): E56_c18 초등후 과학과 나의 진로, E56_c18 home experiment cards, 측정 (measurement) unit, Subject 탐구·측정 (inquiry measurement), 관찰 (observation) unit, k_late.txt source question bank, Curriculum achievement standard 6과01, Curriculum achievement standard 6과07 (+9 more)

### Community 33 - "방·상점 화면"
Cohesion: 0.15
Nodes (7): nameOf(), placedMapOf(), selectedMapOf(), ShopTab, LIMITED, MASCOT, ROOM

### Community 34 - "문항 검증 보고서"
Cohesion: 0.13
Nodes (15): 2022 revised national curriculum areas, Remaining open items #20-#27, Play Store Families policy, curriculum_map.json, same_as field (P12 -> E34 duplicate question link), achievement_area / achievement_check codes, Answer-length bias fix (lenfix_all.txt), Automated question checks (answer range, duplicates, choice count, method steps) (+7 more)

### Community 35 - "상점 할인"
Cohesion: 0.19
Nodes (9): Always, Day, flagMessage(), isFlagDay(), isOnSale(), Month, Sale, saleText() (+1 more)

### Community 36 - "게임 데이터 모델"
Cohesion: 0.34
Nodes (12): AppConfig, Character, CharacterFile, DialogueFile, GradeFile, GradeInfo, Method, Question (+4 more)

### Community 37 - "사실 문항 생성기"
Cohesion: 0.15
Nodes (5): add(), _derive_excl(), josa(), kindcheck(), overlap()

### Community 38 - "진도 DB 엔티티"
Cohesion: 0.44
Nodes (5): CookieLedger, DailyLog, QuestionProgress, Report, WrongBox

### Community 40 - "방 방문 마스코트"
Cohesion: 0.31
Nodes (13): greetingOf(), ownerOf(), pickVisitor(), RoomMascot, RoomTopic, ELECTRIC_SOUND, HEAT_MATTER, LIFE_EARTH (+5 more)

### Community 41 - "증발·달·거울 실험"
Cohesion: 0.18
Nodes (10): EvaporationSim(), evapRate(), wetness(), MirrorLight(), MirrorSim(), MirrorWriting(), reflectedAngle(), moonLitFraction() (+2 more)

### Community 42 - "햇빛·종이 실험"
Cohesion: 0.23
Nodes (9): SunMode, ICE, TEMPERATURE, SunPaper, iceLeft(), iceText(), PaperColumn(), paperTemperature() (+1 more)

### Community 44 - "계산 문항 생성기"
Cohesion: 0.23
Nodes (8): build(), ev(), expand_params(), fmt(), fr(), main(), two_dec(), verify()

### Community 45 - "지구과학 문항 원본"
Cohesion: 0.24
Nodes (14): E34_c18 초등전 기후변화와 우리 생활, E56_c01 초등후 지층과 화석, E56_c07 초등후 날씨와 우리 생활, E56_c14 초등후 지구의 운동, E56_c15 초등후 계절의 변화, e56_b.txt extra question bank, E56_c01 home experiment cards, E56_c07 home experiment cards (+6 more)

### Community 46 - "빗면·발아 실험"
Cohesion: 0.17
Nodes (10): germinationPercentText(), GerminationSim(), parseGermination(), RampMode, LIFT, ROLL, rampPullForce(), rampRollSeconds() (+2 more)

### Community 47 - "준비물 목록"
Cohesion: 0.27
Nodes (4): PrepFile, PrepItem, PrepItems, PrepItemsTest

### Community 49 - "대사 중복 피하기"
Cohesion: 0.33
Nodes (3): DialogueHistory, CollectionScreen(), DialogueHistoryTest

### Community 50 - "보기 섞기"
Cohesion: 0.32
Nodes (4): shuffleChoices(), ShuffledQuestion, readAloudText(), QuizLogicTest

### Community 51 - "복습 화면"
Cohesion: 0.24
Nodes (11): Done, Intro, LearnTab(), None, parseRecent(), Quiz, recentToText(), ReviewState (+3 more)

### Community 52 - "열 전도 실험"
Cohesion: 0.20
Nodes (9): butterMelted(), HeatItem, heatItems(), heatLevel(), HeatMode, RODS, SPOONS, HeatSim() (+1 more)

### Community 53 - "아는 문항 건너뛰기"
Cohesion: 0.36
Nodes (3): equivalentKnown(), skippableIds(), KnownQuestionsTest

### Community 55 - "얼음 녹이기 실험"
Cohesion: 0.22
Nodes (10): iceLeft(), icePairLabels(), iceRate(), IceSim(), Ice, IcePair, HAND_PLATE, METAL_PAPER (+2 more)

### Community 56 - "우주 퀴즈"
Cohesion: 0.29
Nodes (5): buildSpaceRound(), SpaceQuestion, SpaceQuizFile, SpaceRoundQuestion, SpaceQuizTest

### Community 62 - "인수인계·빌드 결정"
Cohesion: 0.22
Nodes (6): Decision log 2026-10-23, data/db/Daos.kt (WrongBoxDao, DailyLogDao), Handover document (06_인수인계, 2026-10-25), Remote file commit workflow (device_commit_files with mtime guard), run_all_tests.flag, Gradle DefaultTestFilter reflection debug output

### Community 65 - "학습 흐름 설계"
Cohesion: 0.25
Nodes (7): Grade > Chapter > Stage > Question hierarchy, Learning flow (review -> map -> stage -> per-question feedback -> retry wrong -> clear), Main path (hand-written) vs practice (fact/calc) questions, Read-aloud via Android TTS (per-mascot pitch/speed), Terminology unification table, ui/QuizScreen.kt (incl. ResultPanel), ui/Speaker.kt (TTS)

### Community 66 - "촛불 실험"
Cohesion: 0.25
Nodes (7): CandleSim(), drawCandleScene(), statusLine(), Candle, CandleMode, SINGLE, SMALL_AND_BIG

### Community 67 - "렌즈 실험"
Cohesion: 0.39
Nodes (6): LensFocus(), lensInverted(), lensMagnification(), LensMagnify(), LensSim(), spotSize()

### Community 70 - "용해 위치 표시"
Cohesion: 0.29
Nodes (6): DissolveItem, DissolvePlace, BOTTOM, CLOUD, LAYER, SURFACE

### Community 71 - "지구 자전 실험"
Cohesion: 0.38
Nodes (5): clockHour(), hourText(), isDaytime(), orbitDays(), RotationSim()

### Community 72 - "혼합물 분리 실험"
Cohesion: 0.29
Nodes (5): MixPart, Mixture, mixtureFor(), SeparationSim(), SepStep

### Community 73 - "구매 결과"
Cohesion: 0.33
Nodes (5): AlreadyOwned, Bought, buyItem(), BuyResult, NotEnoughCookies

### Community 74 - "호흡·맥박 실험"
Cohesion: 0.33
Nodes (5): BreathSim(), breathsPerMinute(), breathText(), pulsePerMinute(), pulseText()

### Community 75 - "그림자 실험"
Cohesion: 0.47
Nodes (5): AngleShadow(), groundShadowLength(), ShadowSim(), WallShadow(), wallShadowScale()

### Community 76 - "속력 실험"
Cohesion: 0.40
Nodes (4): drawToyCar(), SpeedRaceSim(), SpeedSim(), speedText()

### Community 77 - "물 흡수 실험"
Cohesion: 0.40
Nodes (5): absorbAnswer(), absorbs(), absorbText(), WaterAbsorbSim(), withGwa()

### Community 79 - "연소 실험"
Cohesion: 0.40
Nodes (4): burnMissing(), burnText(), CombustionSim(), extinguishHint()

### Community 80 - "이슬 실험"
Cohesion: 0.60
Nodes (4): dewKind(), DewSim(), dewText(), leafNightTemp()

### Community 81 - "메아리 실험"
Cohesion: 0.50
Nodes (4): echoHeard(), EchoPlace, EchoSim(), echoText()

### Community 82 - "암석 실험"
Cohesion: 0.50
Nodes (4): Rock, rockExplain(), rockFor(), RockSim()

### Community 83 - "계절 실험"
Cohesion: 0.50
Nodes (3): dayHours(), noonAltitude(), SeasonSim()

### Community 84 - "화산 실험"
Cohesion: 0.40
Nodes (4): magmaLevel(), VolcanoModelSim(), VolcanoSim(), volcanoText()

### Community 85 - "구름 실험"
Cohesion: 0.50
Nodes (3): cloudForms(), cloudResult(), CloudSim()

### Community 86 - "발아 조건 실험"
Cohesion: 0.50
Nodes (3): GerminationCondSim(), germinationResult(), missingConditions()

### Community 87 - "지진 실험"
Cohesion: 0.67
Nodes (3): QuakeSim(), quakeText(), towerCollapses()

### Community 88 - "상태 변화 실험"
Cohesion: 0.50
Nodes (3): stateChangeName(), stateFeature(), StateSim()

### Community 89 - "비닐하우스 실험"
Cohesion: 0.50
Nodes (3): VinylSim(), vinylTemp(), vinylText()

### Community 90 - "물의 순환 실험"
Cohesion: 0.50
Nodes (3): WaterCycleSim(), waterCycleStage(), waterCycleStageName()

## Ambiguous Edges - Review These
- `assets/question_images/<question ID>.webp` → `Mercury MESSENGER enhanced color image (PIA11245, JPL)`  [AMBIGUOUS]
  space_candidates.txt · relation: conceptually_related_to
- `run_all_tests.flag` → `Gradle DefaultTestFilter reflection debug output`  [AMBIGUOUS]
  filter_debug.txt · relation: conceptually_related_to

## Knowledge Gaps
- **88 isolated node(s):** `LOCKED`, `OPEN`, `DONE`, `ROOM`, `MASCOT` (+83 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 271 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ExperimentDialog()` connect `예측 실험 대화상자` to `Compose 공통 UI 요소`, `실험 시뮬 사양·주제 연결`, `우주 화면·마스코트 그림`, `공기·낙하·마찰 실험`, `소리·전기 회로 실험`, `용해·지시약 실험`, `시뮬 등록 시험`, `내 방 저장소`, `실험 카드·준비물`, `증발·달·거울 실험`, `햇빛·종이 실험`, `빗면·발아 실험`, `열 전도 실험`, `얼음 녹이기 실험`, `촛불 실험`, `렌즈 실험`, `지구 자전 실험`, `혼합물 분리 실험`, `호흡·맥박 실험`, `그림자 실험`, `속력 실험`, `물 흡수 실험`, `연소 실험`, `이슬 실험`, `메아리 실험`, `암석 실험`, `계절 실험`, `화산 실험`, `구름 실험`, `발아 조건 실험`, `지진 실험`, `상태 변화 실험`, `비닐하우스 실험`, `물의 순환 실험`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **What connects `LOCKED`, `OPEN`, `DONE` to the rest of the system?**
  _88 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Compose 공통 UI 요소` be split into smaller, more focused modules?**
  _Cohesion score 0.1293422025129342 - nodes in this community are weakly interconnected._
- **Why does `GwahakDatabase` connect `Room 데이터베이스` to `단계 진도 DAO`, `방·상점 화면`, `Compose 공통 UI 요소`, `상점 할인`, `앱 시작·홈 화면`, `진도 DB 엔티티`, `진도 저장소`, `알림 시간 설정`, `Room DAO 모음`, `최근 대사 DB`, `신고 DAO`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `실험 시뮬 사양·주제 연결` be split into smaller, more focused modules?**
  _Cohesion score 0.04558737580362361 - nodes in this community are weakly interconnected._

### Low-confidence Hints
_AMBIGUOUS edges — the extractor was unsure. Verify before acting on these._

- **What is the exact relationship between `assets/question_images/<question ID>.webp` and `Mercury MESSENGER enhanced color image (PIA11245, JPL)`?**
  _Edge tagged AMBIGUOUS (relation: conceptually_related_to) - confidence is low._
- **What is the exact relationship between `run_all_tests.flag` and `Gradle DefaultTestFilter reflection debug output`?**
  _Edge tagged AMBIGUOUS (relation: conceptually_related_to) - confidence is low._