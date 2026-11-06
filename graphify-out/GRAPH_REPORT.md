# Graph Report - gwahakbot  (2026-11-06)

## Corpus Check
- 230 files · ~1,019,827 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 21 file(s) not represented in the graph (top: .xml 6, .zip 4, .ttf 3)

## Summary
- 1929 nodes · 6315 edges · 101 communities (80 shown, 21 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 488 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d1138adb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- modifier
- 실험 시뮬 사양·주제 연결
- afterWrong
- SpaceQuiz.kt
- BreathSim.kt
- GameDataRepository
- 알림 시간 설정
- 기획·작업 규칙 문서
- RealPhotos.kt
- Offset
- 파이썬 도구 공통
- Room DAO 모음
- 생물 문항 원본
- 저학년 문항 원본
- 용해·지시약 실험
- LensSim.kt
- 단계 지도 화면
- 내 방 저장소
- 마스코트 그림 작업
- 시뮬 등록부
- 마스코트 대사 원본
- 이번 주 탐험대 순위
- QuizScreen.kt
- 순위 시험값 도구
- 초등 3-4 추가 문항
- 내 방 규칙 시험
- 문항 데이터 만들기·검사
- 백업 파일
- 프로필 저장소
- 물리 문항 원본
- Sale
- 화학 문항 원본
- 고학년 문항 원본
- 방·상점 화면
- 문항 검증 보고서
- RoomEvents.kt
- Alignment
- 사실 문항 생성기
- 진도 DB 엔티티
- 진도 저장소
- 방 방문 마스코트
- MirrorSim.kt
- 햇빛·종이 실험
- 계산 문항 생성기
- 지구과학 문항 원본
- Dp
- 준비물 목록
- ProfileScreen.kt
- 대사 중복 피하기
- 복습 화면
- spacer
- IconChip.kt
- 연습 문항 고르기
- 얼음 녹이기 실험
- CollectionScreen.kt
- Room 데이터베이스
- SpaceScreen.kt
- 게임 데이터 시험
- .specFor
- 인수인계·빌드 결정
- Sfx
- PhotoAttribution.kt
- 학습 흐름 설계
- SoundSim.kt
- Attempt
- 단계 진행 시험
- 친구 시드
- 용해 위치 표시
- 지구 자전 실험
- getvalue
- Wallpaper.kt
- LabScreen.kt
- SoundManager
- ExperimentDialog
- 물 흡수 실험
- 우주 연결 시험
- 연소 실험
- FontWeight
- StageScoringTest
- attendanceItems
- fillmaxwidth
- mutableintstateof
- text
- 발아 조건 실험
- Bgm
- Hearts
- MainActivity
- AttendanceStore
- AirSim.kt
- CircuitMode
- HeatMode
- RampMode
- RotationMode
- SoundMode

## God Nodes (most connected - your core abstractions)
1. `ExperimentDialog()` - 73 edges
2. `SimSpec` - 72 edges
3. `EmojiText()` - 60 edges
4. `card format (hands-on experiment card)` - 46 edges
5. `LearnTab()` - 35 edges
6. `RoomScreen()` - 34 edges
7. `ProgressRepository` - 34 edges
8. `Subject 지구과학 (earth science)` - 34 edges
9. `k_late.txt source question bank` - 33 edges
10. `QuizScreen()` - 32 edges

## Surprising Connections (you probably didn't know these)
- `Question edit workflow (txt -> pipeline -> make_app_data -> validate)` --semantically_similar_to--> `Edit data only via tools/ sources then validate`  [INFERRED] [semantically similar]
  docs/02_데이터_구조.md → CLAUDE.md
- `Mercury MESSENGER enhanced color image (PIA11245, JPL)` --conceptually_related_to--> `assets/question_images/<question ID>.webp`  [AMBIGUOUS]
  space_candidates.txt → docs/04_이미지_작업규칙.md
- `Gradle DefaultTestFilter reflection debug output` --conceptually_related_to--> `run_all_tests.flag`  [AMBIGUOUS]
  filter_debug.txt → docs/06_인수인계.md
- `Extra chapter row schema (CODE|분야|주제|질문|정답;오답...|해설[|준비물|방법|안전])` --semantically_similar_to--> `Question row schema (과|단원|형식|손|질문|정답|오1-3|해설|준비물|방법|안전)`  [INFERRED] [semantically similar]
  tools/pipeline/extra/e34_a.txt → tools/pipeline/sources/k_kinder.txt
- `Question edit workflow (txt -> pipeline -> make_app_data -> validate)` --references--> `tools/pipeline question generation scripts`  [EXTRACTED]
  docs/02_데이터_구조.md → README.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Question data regeneration pipeline** — docs_02_hand_question_sources, readme_tools_pipeline, readme_question_bank_kids_v3, docs_06_add_hand_v4, tools_make_app_data, claude_id_registry, tools_validate, docs_02_questions_json [EXTRACTED 1.00]
- **Weekly Explorers virtual ranking system** — docs_00_weekly_explorers, tools_weekly_rank, docs_02_ranking_vectors, docs_02_friend_seed, app_src_main_java_com_gwahakbot_app_data_friendseed, claude_app_config [EXTRACTED 1.00]
- **Wrong-answer box review implementation** — docs_00_wrong_answer_box, app_src_main_java_com_gwahakbot_app_data_reviewschedule, app_src_main_java_com_gwahakbot_app_data_progressrepository, docs_06_daos_kt, app_src_main_java_com_gwahakbot_app_ui_reviewscreens, docs_02_room_schema [EXTRACTED 1.00]
- **Magnet topic chapters across tiers** — tools_pipeline_extra_k_a_k_c02, tools_pipeline_extra_e34_b_e34_c11, tools_pipeline_extra_e34_b_e34_c08 [INFERRED 0.75]
- **Lab social interaction events** — tools_dialogue_src_dialogue_section_touch, tools_dialogue_src_dialogue_section_visit, tools_dialogue_src_dialogue_section_gift, tools_dialogue_src_user_lab_room [INFERRED 0.75]
- **동물 (animals) unit progression across age tiers** — tools_pipeline_sources_k_kinder_unit_animals, tools_pipeline_sources_k_low_unit_animals, tools_pipeline_sources_k_early_unit_animals, tools_pipeline_sources_k_late_unit_animals [INFERRED 0.85]
- **몸 (body) unit progression across age tiers** — tools_pipeline_sources_k_kinder_unit_body, tools_pipeline_sources_k_low_unit_body, tools_pipeline_sources_k_early_unit_body, tools_pipeline_sources_k_late_unit_body [INFERRED 0.85]
- **Quiz feedback and review loop** — tools_dialogue_src_dialogue_section_correct, tools_dialogue_src_dialogue_section_wrong, tools_dialogue_src_wrong_answer_box, tools_dialogue_src_dialogue_section_review_start, tools_dialogue_src_dialogue_section_reminder [INFERRED 0.85]
- **Science-domain mascot cast sharing one dialogue schema** — tools_dialogue_src_boyle_boyle, tools_dialogue_src_celly_celly, tools_dialogue_src_clou_clou, tools_dialogue_src_echo_echo, tools_dialogue_src_elec_elec, tools_dialogue_src_force_force, tools_dialogue_src_luna_luna, tools_dialogue_src_photy_photy, tools_dialogue_src_pi_pi, tools_dialogue_src_vault_vault [INFERRED 0.95]

## Communities (101 total, 21 thin omitted)

### Community 0 - "modifier"
Cohesion: 0.09
Nodes (30): CelerySim(), celeryText(), echoHeard(), EchoPlace, EchoSim(), echoText(), clipCount(), electromagnetText() (+22 more)

### Community 1 - "실험 시뮬 사양·주제 연결"
Cohesion: 0.06
Nodes (34): roomTopicOf(), Breath, Celery, Cloud, Combustion, Condensation, Convection, Dew (+26 more)

### Community 2 - "afterWrong"
Cohesion: 0.38
Nodes (6): afterReview(), afterWrong(), BoxEntry, isDue(), pickDue(), ReviewScheduleTest

### Community 3 - "SpaceQuiz.kt"
Cohesion: 0.06
Nodes (20): CandleSim(), drawCandleScene(), statusLine(), EnergyBox(), EnergyDevice, EnergySim(), findEnergyKey(), LabProgress (+12 more)

### Community 4 - "BreathSim.kt"
Cohesion: 0.14
Nodes (16): BreathSim(), breathsPerMinute(), breathText(), pulsePerMinute(), pulseText(), bounceHeight(), fallDuration(), FallSim() (+8 more)

### Community 5 - "GameDataRepository"
Cohesion: 0.18
Nodes (6): GwahakTheme(), GameDataRepository, CollectionTab(), HomeShell(), ProfileTab(), SplashHost()

### Community 6 - "알림 시간 설정"
Cohesion: 0.09
Nodes (7): delayUntilNext(), isQuietHour(), parseReminder(), notificationsAllowed(), ReminderWorker, scheduleReminder(), ReminderTimeTest

### Community 7 - "기획·작업 규칙 문서"
Cohesion: 0.10
Nodes (21): pickLineIndex(), updateRecent(), data/app_config.json, Gwahakbot (science learning Android app), CLAUDE.md work rules (gwahakbot), 10 mascots (Photy, Elec, Celly, Vault, Boyle, Luna, Clou, Pi, Force, Echo), Phase plan (0 prep, 1 core loop, 1.5 friend test, 2 decorate, 3 expand), Gwahakbot planning document v2 (00_기획서) (+13 more)

### Community 8 - "RealPhotos.kt"
Cohesion: 0.12
Nodes (13): Dex, DexEntry, DexFile, DexImage(), PhotoDialog(), PhotoFile, PhotoImage(), QuestionPhoto (+5 more)

### Community 9 - "Offset"
Cohesion: 0.14
Nodes (17): battery(), bulb(), bulbBrightness(), CircuitSim(), drawParallelCircuit(), drawSeriesCircuit(), drawSwitchCircuit(), statusText() (+9 more)

### Community 10 - "파이썬 도구 공통"
Cohesion: 0.12
Nodes (10): main(), ok_formal(), ok_polite(), k_units(), main(), main(), by_rules(), classify() (+2 more)

### Community 11 - "Room DAO 모음"
Cohesion: 0.08
Nodes (8): CookieDao, DailyLogDao, DialogueRecentDao, QuestionProgressDao, ReportDao, StageProgressDao, WrongBoxDao, StageProgress

### Community 12 - "생물 문항 원본"
Cohesion: 0.11
Nodes (29): E34_c10 초등전 감염병과 건강한 생활, E34_c14 초등전 다양한 생물과 우리 생활, k_early.txt source question bank, Curriculum achievement standard 4과03, Curriculum achievement standard 4과06, Curriculum achievement standard 4과07, Curriculum achievement standard 4과08, Curriculum achievement standard 4과12 (+21 more)

### Community 13 - "저학년 문항 원본"
Cohesion: 0.11
Nodes (29): p_a.txt extra question bank, P12_c04 초등저 궁금한 세계 탐색, P12_c05 초등저 하루의 변화, P12_c07 초등저 과거·현재·미래 살펴보기, P12_c11 초등저 배움 연결하기, k_low.txt source question bank, Curriculum achievement standard 2슬01-01, Curriculum achievement standard 2슬01-02 (+21 more)

### Community 14 - "용해·지시약 실험"
Cohesion: 0.17
Nodes (15): Acidity, ACID, BASE, NEUTRAL, acidityName(), findLiquidKey(), IndicatorKind, CABBAGE (+7 more)

### Community 15 - "LensSim.kt"
Cohesion: 0.11
Nodes (16): erosionLoss(), LensFocus(), lensInverted(), lensMagnification(), LensMagnify(), LensSim(), spotSize(), adultWarning() (+8 more)

### Community 16 - "단계 지도 화면"
Cohesion: 0.12
Nodes (13): Chapter, stageKey(), StageStatus, DONE, LOCKED, OPEN, stageStatuses(), HomeScreen() (+5 more)

### Community 17 - "내 방 저장소"
Cohesion: 0.20
Nodes (9): Furniture, DESK, LAB_TABLE, SHELF, STUDY, placedMapOf(), RoomScreen(), selectedMapOf() (+1 more)

### Community 18 - "마스코트 그림 작업"
Cohesion: 0.10
Nodes (12): characters.json, Mascot placeholder (colored circle + initial), App icon (flame Photy face, adaptive icon), Image work rules for Gemini (04_이미지_작업규칙), Item images (stage 2, anchor coordinates, 8x6 lab grid), assets/mascots/<id>_<expression>.webp (50 images, 5 expressions), assets/question_images/<question ID>.webp, Mercury MESSENGER enhanced color image (PIA11245, JPL) (+4 more)

### Community 19 - "시뮬 등록부"
Cohesion: 0.11
Nodes (21): Candle, CandleMode, SINGLE, SMALL_AND_BIG, Lens, LensMode, FOCUS, MAGNIFY (+13 more)

### Community 20 - "마스코트 대사 원본"
Cohesion: 0.22
Nodes (23): Boyle dialogue persona, Celly dialogue persona, Clou dialogue persona, Cookie reward on stage clear, Dialogue section: correct, Dialogue section: gift, Dialogue section: greeting, Dialogue section: reminder (+15 more)

### Community 21 - "이번 주 탐험대 순위"
Cohesion: 0.17
Nodes (13): fnv1a(), friendNames(), rank(), RankMember, RankResult, RankRow, virtualScore(), WeeklyRankingConfig (+5 more)

### Community 22 - "QuizScreen.kt"
Cohesion: 0.06
Nodes (34): hasExperimentCard(), isLookOnly(), needsAdult(), AppConfig, Character, CharacterFile, DialogueFile, GradeFile (+26 more)

### Community 23 - "순위 시험값 도구"
Cohesion: 0.17
Nodes (9): fnv1a(), friend_names(), load_cfg(), main(), rank(), self_test(), vectors(), virtual_score() (+1 more)

### Community 24 - "초등 3-4 추가 문항"
Cohesion: 0.17
Nodes (21): E34_c01 초등전 힘과 우리 생활, E34_c03 초등전 식물의 생활, E34_c05 초등전 생물의 한살이, E34_c06 초등전 물체와 물질, e34_a.txt extra question bank, E34_c07 초등전 지구와 바다, E34_c08 초등전 생활 속 과학, E34_c09 초등전 소리의 성질 (+13 more)

### Community 26 - "문항 데이터 만들기·검사"
Cohesion: 0.20
Nodes (10): pipeline/sources/k_*.txt hand-written question sources, Question edit workflow (txt -> pipeline -> make_app_data -> validate), question_bank_kids_v3.json, tools/pipeline question generation scripts, adult_needed(), area_code(), area_title(), interleave() (+2 more)

### Community 27 - "백업 파일"
Cohesion: 0.27
Nodes (8): BackupFile, decodeBackup(), encodeBackup(), encodeReports(), ProfileBackup, ReportsFile, summarize(), BackupTest

### Community 29 - "물리 문항 원본"
Cohesion: 0.19
Nodes (18): Extra chapter row schema (CODE|분야|주제|질문|정답;오답...|해설[|준비물|방법|안전]), E56_c08 초등후 생활 속 과학, E56_c10 초등후 자원과 에너지, E56_c12 초등후 물체의 운동, e56_a.txt extra question bank, E56_c09 초등후 열과 우리 생활, E56_c17 초등후 전기의 이용, E56_c08 home experiment cards (+10 more)

### Community 30 - "Sale"
Cohesion: 0.14
Nodes (21): decorInfo(), rarityLine(), skinInfo(), itemStory(), skinStory(), Decor, DecorKind, MASCOT (+13 more)

### Community 31 - "화학 문항 원본"
Cohesion: 0.18
Nodes (17): E56_c03 초등후 용해와 용액, E56_c06 초등후 혼합물의 분리, E56_c11 초등후 산과 염기, E56_c16 초등후 물질의 연소, E56_c03 home experiment cards, E56_c06 home experiment cards, E56_c11 home experiment cards, E56_c16 home experiment cards (+9 more)

### Community 32 - "고학년 문항 원본"
Cohesion: 0.17
Nodes (17): E56_c18 초등후 과학과 나의 진로, E56_c18 home experiment cards, 측정 (measurement) unit, Subject 탐구·측정 (inquiry measurement), 관찰 (observation) unit, k_late.txt source question bank, Curriculum achievement standard 6과01, Curriculum achievement standard 6과07 (+9 more)

### Community 33 - "방·상점 화면"
Cohesion: 0.16
Nodes (5): nameOf(), ShopTab, LIMITED, MASCOT, ROOM

### Community 34 - "문항 검증 보고서"
Cohesion: 0.11
Nodes (17): data/id_registry.json, 2022 revised national curriculum areas, Issues and fixes review (01_문제점과_수정), Remaining open items #20-#27, Play Store Families policy, curriculum_map.json, same_as field (P12 -> E34 duplicate question link), achievement_area / achievement_check codes (+9 more)

### Community 35 - "RoomEvents.kt"
Cohesion: 0.15
Nodes (9): Pool, RareRotation, daysUntilRotation(), flagMessage(), holidayOverlayId(), holidaysOf(), isFlagDay(), rotationWeek() (+1 more)

### Community 36 - "Alignment"
Cohesion: 0.11
Nodes (10): DecorImage(), rememberDecorBitmap(), trimTransparent(), FurnitureSlot(), furnKey(), RoomScene(), SeasonLook, seasonOf() (+2 more)

### Community 37 - "사실 문항 생성기"
Cohesion: 0.15
Nodes (5): add(), _derive_excl(), josa(), kindcheck(), overlap()

### Community 38 - "진도 DB 엔티티"
Cohesion: 0.28
Nodes (5): DailyLog, DialogueRecent, QuestionProgress, Report, WrongBox

### Community 39 - "진도 저장소"
Cohesion: 0.16
Nodes (5): CookieLedger, ProgressRepository, toEntry(), toRow(), ReviewRules

### Community 40 - "방 방문 마스코트"
Cohesion: 0.16
Nodes (19): AlreadyOwned, Bought, buyItem(), BuyResult, buySkin(), greetingOf(), NotEnoughCookies, ownerOf() (+11 more)

### Community 41 - "MirrorSim.kt"
Cohesion: 0.57
Nodes (4): MirrorLight(), MirrorSim(), MirrorWriting(), reflectedAngle()

### Community 42 - "햇빛·종이 실험"
Cohesion: 0.44
Nodes (5): iceLeft(), iceText(), PaperColumn(), paperTemperature(), SunPaperSim()

### Community 44 - "계산 문항 생성기"
Cohesion: 0.23
Nodes (8): build(), ev(), expand_params(), fmt(), fr(), main(), two_dec(), verify()

### Community 45 - "지구과학 문항 원본"
Cohesion: 0.24
Nodes (14): E34_c18 초등전 기후변화와 우리 생활, E56_c01 초등후 지층과 화석, E56_c07 초등후 날씨와 우리 생활, E56_c14 초등후 지구의 운동, E56_c15 초등후 계절의 변화, e56_b.txt extra question bank, E56_c01 home experiment cards, E56_c07 home experiment cards (+6 more)

### Community 46 - "Dp"
Cohesion: 0.14
Nodes (6): germinationPercentText(), GerminationSim(), parseGermination(), rampPullForce(), rampRollSeconds(), RampSim()

### Community 47 - "준비물 목록"
Cohesion: 0.24
Nodes (5): PrepFile, PrepItem, PrepItems, PrepItemsPanel(), PrepItemsTest

### Community 48 - "ProfileScreen.kt"
Cohesion: 0.11
Nodes (9): OwnerLine, OwnerLines, ShopOwnerHeader(), FloatSim(), AttendanceCalendar(), clickableSafe(), rememberAttendanceMonth(), ProfileScreen() (+1 more)

### Community 49 - "대사 중복 피하기"
Cohesion: 0.33
Nodes (3): DialogueHistory, CollectionScreen(), DialogueHistoryTest

### Community 51 - "복습 화면"
Cohesion: 0.23
Nodes (13): ReviewResult, ClearInfo, Done, Intro, LearnTab(), None, parseRecent(), Quiz (+5 more)

### Community 52 - "spacer"
Cohesion: 0.17
Nodes (10): convectionPoint(), ConvectionSim(), butterMelted(), HeatItem, heatItems(), heatLevel(), HeatSim(), VinylSim() (+2 more)

### Community 53 - "IconChip.kt"
Cohesion: 0.14
Nodes (7): ItemDetailPopup(), ShopScreen(), ChoiceCard(), IconChip(), IconText(), StatPill(), StatRow()

### Community 55 - "얼음 녹이기 실험"
Cohesion: 0.33
Nodes (6): Ice, IcePair, HAND_PLATE, METAL_PAPER, SALT, SUN_SHADE

### Community 56 - "CollectionScreen.kt"
Cohesion: 0.15
Nodes (6): StageResult, CollectionCategory, OnboardingScreen(), CookieBox(), cookieLine(), StageClearScreen()

### Community 59 - "SpaceScreen.kt"
Cohesion: 0.21
Nodes (12): ConstellationCard, SpaceCard, cardSub(), ConstellationDrawing(), rememberCredit(), rememberSpaceImage(), SpaceBrowse(), SpaceCardDialog() (+4 more)

### Community 61 - ".specFor"
Cohesion: 0.10
Nodes (19): Air, Conductor, Dissolve, Energy, Erosion, Fall, Floating, Germination (+11 more)

### Community 62 - "인수인계·빌드 결정"
Cohesion: 0.22
Nodes (6): Decision log 2026-10-23, data/db/Daos.kt (WrongBoxDao, DailyLogDao), Handover document (06_인수인계, 2026-10-25), Remote file commit workflow (device_commit_files with mtime guard), run_all_tests.flag, Gradle DefaultTestFilter reflection debug output

### Community 63 - "Sfx"
Cohesion: 0.10
Nodes (20): Sfx, BUY, CHEER, CLEAR, COIN, COMBO, CORRECT, EQUIP (+12 more)

### Community 64 - "PhotoAttribution.kt"
Cohesion: 0.19
Nodes (5): creditAuthor(), PhotoAttributionDialog(), PhotoCredit, PhotoCredits, PhotoSourceDialog()

### Community 65 - "학습 흐름 설계"
Cohesion: 0.29
Nodes (7): Grade > Chapter > Stage > Question hierarchy, Learning flow (review -> map -> stage -> per-question feedback -> retry wrong -> clear), Main path (hand-written) vs practice (fact/calc) questions, Read-aloud via Android TTS (per-mascot pitch/speed), Terminology unification table, ui/QuizScreen.kt (incl. ResultPanel), ui/Speaker.kt (TTS)

### Community 66 - "SoundSim.kt"
Cohesion: 0.21
Nodes (9): dissolvedSpoons(), saturationLimit(), SaturationSim(), DrumSim(), pitchLabel(), playTone(), SoundSim(), stringFreq() (+1 more)

### Community 67 - "Attempt"
Cohesion: 0.17
Nodes (8): Attempt, StageFlow, CookieItem, scoreStage(), StageAward, award(), StageScoringFirstTryTest, Cookie rewards (single currency)

### Community 70 - "용해 위치 표시"
Cohesion: 0.40
Nodes (5): DissolvePlace, BOTTOM, CLOUD, LAYER, SURFACE

### Community 71 - "지구 자전 실험"
Cohesion: 0.50
Nodes (5): clockHour(), hourText(), isDaytime(), orbitDays(), RotationSim()

### Community 72 - "getvalue"
Cohesion: 0.12
Nodes (16): CondensationSim(), dropAmount(), ErosionSim(), EvaporationSim(), evapRate(), wetness(), seesawDescription(), SeesawSim() (+8 more)

### Community 73 - "Wallpaper.kt"
Cohesion: 0.23
Nodes (12): check(), clouds(), dots(), forest(), galaxy(), night(), rainbow(), stripes() (+4 more)

### Community 74 - "LabScreen.kt"
Cohesion: 0.20
Nodes (10): VisitCard(), color(), expIconRes(), iconRes(), LabScreen(), LabSubject, BIOLOGY, CHEMISTRY (+2 more)

### Community 76 - "ExperimentDialog"
Cohesion: 0.18
Nodes (8): ExperimentDialog(), titleOf(), MagnetSim(), drawToyCar(), parseSpeedCase(), SpeedRaceSim(), SpeedSim(), speedText()

### Community 77 - "물 흡수 실험"
Cohesion: 0.57
Nodes (5): absorbAnswer(), absorbs(), absorbText(), WaterAbsorbSim(), withGwa()

### Community 79 - "연소 실험"
Cohesion: 0.60
Nodes (4): burnMissing(), burnText(), CombustionSim(), extinguishHint()

### Community 80 - "FontWeight"
Cohesion: 0.16
Nodes (12): dewKind(), DewSim(), dewText(), leafNightTemp(), FoodChainSim(), foodRemovedText(), foodRole(), Rock (+4 more)

### Community 83 - "fillmaxwidth"
Cohesion: 0.18
Nodes (8): iceLeft(), icePairLabels(), iceRate(), IceSim(), dayHours(), noonAltitude(), SeasonSim(), QuestionImage()

### Community 84 - "mutableintstateof"
Cohesion: 0.16
Nodes (10): moonLitFraction(), moonPhaseName(), MoonSim(), QuakeSim(), quakeText(), towerCollapses(), magmaLevel(), VolcanoModelSim() (+2 more)

### Community 85 - "text"
Cohesion: 0.12
Nodes (14): cloudForms(), cloudResult(), CloudSim(), ConductorSim(), DissolveItem, dissolveSeconds(), DissolveSim(), findDissolveKey() (+6 more)

### Community 86 - "발아 조건 실험"
Cohesion: 0.53
Nodes (3): GerminationCondSim(), germinationResult(), missingConditions()

### Community 87 - "Bgm"
Cohesion: 0.22
Nodes (9): Bgm, BRIGHT, COLLECTION, LAB, MAIN, ONBOARDING, RESULT, ROOM_DAY (+1 more)

### Community 92 - "AirSim.kt"
Cohesion: 0.60
Nodes (4): AirSim(), airText(), balloonSize(), pistonTravel()

### Community 96 - "CircuitMode"
Cohesion: 0.40
Nodes (5): Circuit, CircuitMode, PARALLEL, SERIES, SWITCH

### Community 97 - "HeatMode"
Cohesion: 0.50
Nodes (4): HeatMode, RODS, SPOONS, Heat

### Community 98 - "RampMode"
Cohesion: 0.50
Nodes (4): RampMode, LIFT, ROLL, Ramp

### Community 99 - "RotationMode"
Cohesion: 0.50
Nodes (4): Rotation, RotationMode, REVOLVE, ROTATE

### Community 100 - "SoundMode"
Cohesion: 0.50
Nodes (4): Sound, SoundMode, DRUM, STRING

## Ambiguous Edges - Review These
- `assets/question_images/<question ID>.webp` → `Mercury MESSENGER enhanced color image (PIA11245, JPL)`  [AMBIGUOUS]
  space_candidates.txt · relation: conceptually_related_to
- `run_all_tests.flag` → `Gradle DefaultTestFilter reflection debug output`  [AMBIGUOUS]
  filter_debug.txt · relation: conceptually_related_to

## Knowledge Gaps
- **120 isolated node(s):** `TAP`, `CORRECT`, `WRONG`, `CLEAR`, `STAR` (+115 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 358 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `RoomScreen()` connect `내 방 저장소` to `방·상점 화면`, `RoomEvents.kt`, `Alignment`, `GameDataRepository`, `진도 저장소`, `방 방문 마스코트`, `Wallpaper.kt`, `LabScreen.kt`, `FontWeight`, `IconChip.kt`, `내 방 규칙 시험`, `Sale`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **What connects `TAP`, `CORRECT`, `WRONG` to the rest of the system?**
  _120 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `modifier` be split into smaller, more focused modules?**
  _Cohesion score 0.09121909633418585 - nodes in this community are weakly interconnected._
- **Why does `QuizScreen()` connect `QuizScreen.kt` to `Attempt`, `RealPhotos.kt`, `SoundManager`, `ExperimentDialog`, `우주 연결 시험`, `준비물 목록`, `대사 중복 피하기`, `MainActivity.kt`, `복습 화면`, `fillmaxwidth`, `IconChip.kt`, `SpaceScreen.kt`, `.specFor`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `실험 시뮬 사양·주제 연결` be split into smaller, more focused modules?**
  _Cohesion score 0.058823529411764705 - nodes in this community are weakly interconnected._

### Low-confidence Hints
_AMBIGUOUS edges — the extractor was unsure. Verify before acting on these._

- **What is the exact relationship between `assets/question_images/<question ID>.webp` and `Mercury MESSENGER enhanced color image (PIA11245, JPL)`?**
  _Edge tagged AMBIGUOUS (relation: conceptually_related_to) - confidence is low._
- **What is the exact relationship between `run_all_tests.flag` and `Gradle DefaultTestFilter reflection debug output`?**
  _Edge tagged AMBIGUOUS (relation: conceptually_related_to) - confidence is low._