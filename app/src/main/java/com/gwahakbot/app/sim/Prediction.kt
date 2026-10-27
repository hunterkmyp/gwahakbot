package com.gwahakbot.app.sim

/** "먼저 예상해 보고 → 실험으로 확인" 흐름에 쓰는 예상 질문과 선생님 노트 (순수 데이터). */
data class Prediction(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val noteTitle: String,
    val note: String,
)

fun predictionFor(spec: SimSpec): Prediction = when (spec) {
    is SimSpec.Circuit -> when (spec.mode) {
        CircuitMode.SWITCH -> Prediction(
            "스위치를 닫으면 전구는 어떻게 될까요?",
            listOf("불이 켜져요", "그대로 꺼져 있어요"), 0,
            "회로",
            "전지에서 나온 전기가 끊기지 않고 한 바퀴 이어진 길을 '회로'라고 해요. 스위치를 닫으면 길이 이어져서 전구에 불이 들어와요.",
        )
        CircuitMode.SERIES -> Prediction(
            "한 줄로 이은 전구 중 하나를 빼면 남은 전구는 어떻게 될까요?",
            listOf("계속 켜져 있어요", "꺼져요"), 1,
            "직렬연결",
            "전구를 한 줄로 이어 붙이는 것을 '직렬연결'이라고 해요. 길이 하나뿐이라서 한 곳이 끊기면 모두 꺼져요.",
        )
        CircuitMode.PARALLEL -> Prediction(
            "나란히 이은 전구 중 하나를 빼면 남은 전구는 어떻게 될까요?",
            listOf("계속 켜져 있어요", "꺼져요"), 0,
            "병렬연결",
            "전구를 나란히 이어 붙이는 것을 '병렬연결'이라고 해요. 전기가 지나는 길이 따로따로 있어서 하나를 빼도 나머지는 켜져 있어요.",
        )
    }
    is SimSpec.Conductor -> Prediction(
        "금속으로 된 물건을 회로 가운데 끼우면 전구는 어떻게 될까요?",
        listOf("불이 켜져요", "꺼져 있어요"), 0,
        "전기가 통하는 물체",
        "철, 구리, 알루미늄 같은 금속은 전기가 잘 통해요. 플라스틱, 나무, 유리, 종이는 전기가 통하지 않아요.",
    )
    is SimSpec.Candle -> when (spec.mode) {
        CandleMode.SINGLE -> Prediction(
            "타고 있는 초에 유리 덮개를 덮으면 어떻게 될까요?",
            listOf("계속 타요", "조금 있다가 꺼져요"), 1,
            "물질이 타려면 산소가 필요해요",
            "덮개 안의 공기(산소)를 다 쓰고 나면 불이 꺼져요. 덮개를 열어 새 공기가 들어오면 다시 탈 수 있어요.",
        )
        CandleMode.SMALL_AND_BIG -> Prediction(
            "같은 촛불에 큰 병과 작은 병을 덮으면 어느 쪽이 먼저 꺼질까요?",
            listOf("작은 병", "큰 병", "같이 꺼져요"), 0,
            "산소와 불",
            "작은 병 안에는 공기(산소)가 적어서 금방 다 써 버려 먼저 꺼져요. 큰 병은 공기가 많아서 더 오래 타요.",
        )
    }
    is SimSpec.Heat -> when (spec.mode) {
        HeatMode.RODS -> Prediction(
            "구리, 유리, 나무 막대의 끝을 따뜻한 물에 담그면 어느 막대의 버터가 가장 먼저 녹을까요?",
            listOf("구리 막대", "유리 막대", "나무 막대"), 0,
            "열의 전도",
            "열이 물질을 따라 이동하는 것을 '전도'라고 해요. 금속은 열이 잘 전해지고, 유리나 나무는 열이 잘 전해지지 않아요.",
        )
        HeatMode.SPOONS -> Prediction(
            "뜨거운 물에 담근 쇠 숟가락과 플라스틱 숟가락 중 손잡이가 더 빨리 따뜻해지는 것은?",
            listOf("쇠 숟가락", "플라스틱 숟가락", "똑같아요"), 0,
            "열의 전도",
            "쇠 같은 금속은 열이 빨리 전해져서 손잡이까지 금방 따뜻해져요. 플라스틱은 열이 느리게 전해져요.",
        )
    }
    SimSpec.Convection -> Prediction(
        "물 바닥의 한쪽을 데우면 물속 잉크는 어떻게 움직일까요?",
        listOf("데운 쪽에서 위로 올라가 빙글빙글 돌아요", "가만히 있어요", "아래로 가라앉아요"), 0,
        "대류",
        "물이 데워지면 가벼워져서 위로 올라가고, 위의 차가운 물은 아래로 내려와요. 이렇게 물이 돌면서 열이 퍼지는 것을 '대류'라고 해요.",
    )
    is SimSpec.Magnet -> Prediction(
        "자석을 가까이 가져가면 어떤 물건이 붙을까요?",
        listOf("철로 된 물건 (철못, 클립)", "나무나 플라스틱 물건", "모든 물건이 붙어요"), 0,
        "자석에 붙는 물체",
        "자석은 철로 된 물건을 끌어당겨요. 구리, 알루미늄, 나무, 플라스틱, 유리 같은 것은 붙지 않아요.",
    )
    is SimSpec.Floating -> Prediction(
        "물에 넣으면 어떤 물건이 가라앉을까요?",
        listOf("철못이나 돌멩이 같은 무거운 물건", "스티로폼이나 코르크", "모든 물건이 가라앉아요"), 0,
        "뜨는 물체와 가라앉는 물체",
        "물에 뜨는지 가라앉는지는 물건의 재료에 따라 달라요. 철, 돌, 유리는 가라앉고 스티로폼, 코르크, 나무는 물 위에 떠요.",
    )
    is SimSpec.Sound -> when (spec.mode) {
        SoundMode.DRUM -> Prediction(
            "북을 세게 치면 북 위의 쌀알은 어떻게 될까요?",
            listOf("더 높이 튀어요", "똑같이 튀어요", "가만히 있어요"), 0,
            "소리는 떨림이에요",
            "소리는 물체가 떨려서 나요. 세게 치면 북이 더 크게 떨려서 쌀알이 높이 튀고 소리도 커져요.",
        )
        SoundMode.STRING -> Prediction(
            "가는 줄과 굵은 줄 중 더 높은 소리가 나는 것은?",
            listOf("가는 줄", "굵은 줄", "똑같아요"), 0,
            "소리의 높낮이",
            "빨리 떨릴수록 높은 소리가 나요. 가늘고 팽팽한 줄일수록 빨리 떨려서 높은 소리가 나요.",
        )
    }
    is SimSpec.SpringStretch -> Prediction(
        "용수철에 추를 하나씩 더 달면 늘어나는 길이는 어떻게 될까요?",
        listOf("추가 늘 때마다 똑같이 더 늘어나요", "처음만 늘어나고 그대로예요", "점점 줄어들어요"), 0,
        "용수철이 늘어나는 길이",
        "용수철은 추가 하나 늘 때마다 늘어나는 길이가 똑같이 커져요. 추 1개에 2 cm씩 늘어나면 추 3개는 6 cm예요. (용수철이 한계 안에서 늘어날 때)",
    )
    SimSpec.Evaporation -> Prediction(
        "똑같이 젖은 천을 햇볕·바람 있는 곳과 그늘·바람 없는 곳에 널면 어느 쪽이 먼저 마를까요?",
        listOf("햇볕이 있고 바람이 부는 곳", "그늘이고 바람이 없는 곳", "똑같이 말라요"), 0,
        "증발",
        "젖은 천의 물이 눈에 보이지 않는 수증기가 되어 공기 중으로 날아가는 것을 증발이라고 해요. 햇볕이 따뜻하고 바람이 불면 증발이 더 빨리 일어나요.",
    )
    SimSpec.Vinyl -> Prediction(
        "온도계를 넣은 두 병 중 하나만 비닐로 덮어 햇볕에 두면 온도가 더 높아지는 쪽은?",
        listOf("비닐로 덮은 병", "덮지 않은 병", "두 병 모두 내려가요", "두 병이 똑같아요"), 0,
        "비닐과 온도",
        "비닐이 열이 빠져나가는 것을 막아요. 온실가스가 지구를 덥히는 것과 비슷해요.",
    )
    SimSpec.EvaporationWind -> Prediction(
        "젖은 수건을 빨래 건조대와 방 안에 널어 마르는 정도를 비교하면?",
        listOf("방 안 구석이 빨리 말라요", "두 곳이 똑같이 말라요", "바람 통하는 곳이 빨리 말라요", "둘 다 마르지 않아요"), 2,
        "증발과 바람",
        "바람은 증발을 도와요. 바람이 잘 통하는 빨래 건조대의 수건이 방 안의 수건보다 빨리 말라요.",
    )
    SimSpec.Moon -> Prediction(
        "달이 매일 다른 모양으로 보이는 까닭은 무엇일까요?",
        listOf("달이 지구 둘레를 돌아서 햇빛 받는 부분이 다르게 보여요", "달이 커졌다 작아졌다 해요", "지구 그림자가 달을 가려요"), 0,
        "달의 모양",
        "달은 스스로 빛나지 않고 햇빛을 받아 밝게 보여요. 달이 지구 둘레를 도는 동안 지구에서 보이는 밝은 부분이 달라져서 모양이 바뀌어 보여요.",
    )
    is SimSpec.Mirror -> when (spec.mode) {
        MirrorMode.WRITING -> Prediction(
            "거울 앞에서 오른손을 들면 거울 속 모습은 어느 손을 든 것처럼 보일까요?",
            listOf("왼손", "오른손", "양손"), 0,
            "거울 속 모습",
            "거울에 비친 모습은 좌우가 바뀌어 보여요. 그래서 오른손을 들면 거울 속에서는 왼손을 든 것처럼 보이고, 글씨도 좌우가 뒤집혀 보여요.",
        )
        MirrorMode.LIGHT -> Prediction(
            "손전등 빛을 거울에 비스듬히 비추면 빛은 어떻게 될까요?",
            listOf("같은 각도로 반대쪽으로 튕겨 나가요", "거울을 뚫고 지나가요", "그 자리에서 사라져요"), 0,
            "빛의 반사",
            "빛은 거울 같은 매끈한 면에 부딪히면 튕겨 나가요. 이것을 반사라고 해요. 들어오는 각도와 나가는 각도는 같아요.",
        )
    }
    is SimSpec.Lens -> when (spec.mode) {
        LensMode.FOCUS -> Prediction(
            "볼록 렌즈로 모은 햇빛이 종이에 가장 작고 밝은 점을 만드는 곳은?",
            listOf("렌즈에서 초점 거리만큼 떨어진 곳", "렌즈에 딱 붙은 곳", "렌즈에서 아주 먼 곳"), 0,
            "볼록 렌즈와 초점",
            "볼록 렌즈는 빛을 한 점에 모아 줘요. 빛이 모이는 점을 초점이라고 하고, 거기서 점이 가장 작고 밝아요. 햇빛을 모으는 것은 위험하니 어른과 함께 해요.",
        )
        LensMode.MAGNIFY -> Prediction(
            "볼록 렌즈를 글자에서 점점 멀리 하면 글자는 어떻게 보일까요?",
            listOf("가까우면 크게, 멀어지면 거꾸로 뒤집혀 보여요", "계속 똑같아요", "계속 작아지기만 해요"), 0,
            "렌즈와 상",
            "볼록 렌즈가 빛을 꺾어서 글자가 크게 보여요. 글자가 실제로 커지는 것은 아니에요. 렌즈를 초점보다 멀리 하면 거꾸로 뒤집힌 모습이 보여요.",
        )
    }
    is SimSpec.Ice -> when (spec.pair) {
        IcePair.SUN_SHADE -> Prediction("같은 얼음을 햇볕과 그늘에 두면 어느 쪽이 먼저 녹을까요?", listOf("햇볕에 둔 얼음", "그늘에 둔 얼음", "똑같이 녹아요"), 0, "융해", "얼음이 열을 받아 물이 되는 것을 융해라고 해요. 햇볕은 열을 많이 주어서 얼음이 더 빨리 녹아요.")
        IcePair.METAL_PAPER -> Prediction("얼음을 알루미늄 컵과 종이컵에 담아 두면 어느 쪽이 더 빨리 녹을까요?", listOf("알루미늄 컵", "종이컵", "똑같아요"), 0, "열이 전해지는 빠르기", "금속은 열을 잘 전해서 바깥 열이 얼음까지 빨리 가요. 종이는 열을 잘 전하지 못해서 얼음이 천천히 녹아요.")
        IcePair.SALT -> Prediction("얼음에 소금을 뿌리면 어떻게 될까요?", listOf("더 빨리 녹아요", "더 느리게 녹아요", "변하지 않아요"), 0, "소금과 얼음", "소금을 뿌리면 얼음이 더 낮은 온도에서도 녹아서 더 빨리 녹아요.")
        IcePair.HAND_PLATE -> Prediction("얼음을 손 위와 접시 위에 두면 어느 쪽이 더 빨리 녹을까요?", listOf("손 위", "접시 위", "똑같아요"), 0, "융해", "얼음은 열을 받으면 녹아서 물이 돼요. 손은 따뜻해서 열을 더 많이 주기 때문에 얼음이 빨리 녹아요.")
    }
    SimSpec.Condensation -> Prediction(
        "얼음물이 든 컵과 미지근한 물이 든 컵 중 겉면에 물방울이 더 많이 맺히는 컵은?",
        listOf("얼음물 컵", "미지근한 물 컵", "똑같아요"), 0,
        "응결",
        "공기 속 수증기가 찬 컵에 닿으면 차가워져서 작은 물방울로 변해요. 이것을 응결이라고 해요. 컵 속의 물이 새어 나온 것이 아니에요.",
    )
    is SimSpec.Rotation -> when (spec.mode) {
        RotationMode.ROTATE -> Prediction(
            "낮과 밤이 번갈아 생기는 까닭은?",
            listOf("지구가 스스로 돌아서(자전)", "해가 지구 둘레를 돌아서", "구름이 해를 가려서"), 0,
            "자전",
            "지구는 하루에 한 바퀴, 서쪽에서 동쪽으로 스스로 돌아요(자전). 해를 향한 쪽은 낮, 반대쪽은 밤이에요. 그래서 해가 동쪽에서 떠서 서쪽으로 지는 것처럼 보여요.",
        )
        RotationMode.REVOLVE -> Prediction(
            "지구가 해 둘레를 한 바퀴 도는 데 걸리는 시간은?",
            listOf("약 1년", "약 하루", "약 한 달"), 0,
            "공전",
            "지구가 해 둘레를 한 바퀴 도는 것을 공전이라고 해요. 한 바퀴 도는 데 약 365일, 1년이 걸려요.",
        )
    }
    SimSpec.WaterCycle -> Prediction(
        "물의 순환에서 바다의 물이 햇볕을 받아 수증기가 되어 올라가는 단계는?",
        listOf("증발", "응결", "강수"), 0,
        "물의 순환",
        "물은 증발(수증기로 올라감) → 응결(구름이 됨) → 강수(비로 내림) → 강과 바다로 흘러 다시 증발하며 계속 돌고 돌아요.",
    )
    SimSpec.Season -> Prediction(
        "여름과 겨울 중 한낮에 해가 더 높이 뜨고 낮이 더 긴 계절은?",
        listOf("여름", "겨울", "똑같아요"), 0,
        "계절과 해",
        "여름에는 한낮에 해가 높이 뜨고 낮이 길어서 더워요. 겨울에는 해가 낮게 뜨고 낮이 짧아서 추워요. 이것은 지구의 자전축이 기울어진 채 해 둘레를 돌기 때문이에요.",
    )
    is SimSpec.Shadow -> when (spec.mode) {
        ShadowMode.WALL -> Prediction(
            "손전등을 물체에서 멀리 하면 벽에 생기는 그림자는 어떻게 될까요?",
            listOf("작아져요", "커져요", "똑같아요"), 0,
            "그림자",
            "빛이 물체에 막히면 뒤쪽에 그림자가 생겨요. 빛이 물체에서 멀수록 그림자는 작아지고, 가까울수록 커져요.",
        )
        ShadowMode.ANGLE -> Prediction(
            "빛이 낮게 비출 때와 높게 비출 때 그림자가 더 긴 때는?",
            listOf("낮게 비출 때", "높게 비출 때", "똑같아요"), 0,
            "그림자의 길이",
            "빛이 낮게 비출수록 그림자가 길어요. 해가 낮은 아침·저녁에는 그림자가 길고, 해가 높은 한낮에는 가장 짧아요.",
        )
    }
    is SimSpec.Speed -> Prediction(
        "같은 시간 동안 더 멀리 가는 자동차는 속력이 어떨까요?",
        listOf("더 빨라요", "더 느려요", "똑같아요"), 0,
        "속력",
        "속력은 1초 같은 일정한 시간 동안 얼마나 멀리 가는지를 나타내요. 속력 = 거리 ÷ 시간, 거리 = 속력 × 시간, 시간 = 거리 ÷ 속력이에요.",
    )
    SimSpec.SpeedRace -> Prediction(
        "같은 거리를 A는 5초, B는 10초에 갔어요. 더 빠른 쪽은?",
        listOf("A", "B", "똑같아요"), 0,
        "속력 비교",
        "같은 거리를 가는 데 시간이 짧게 걸릴수록 속력이 빨라요. 같은 시간 동안 더 멀리 갈수록도 속력이 빨라요.",
    )
    is SimSpec.Dissolve -> Prediction(
        "설탕을 물에 넣고 저으면 어떻게 될까요?",
        listOf("녹아서 보이지 않게 돼요", "녹지 않고 그대로 가라앉아 있어요", "물 위에 떠올라요"), 0,
        "용해",
        "설탕이나 소금처럼 물에 골고루 퍼져 보이지 않게 되는 것을 '용해(녹는다)'고 해요. 모래, 밀가루, 식용유는 녹지 않아요. 따뜻한 물에서, 가루일수록 더 빨리 녹아요.",
    )
    is SimSpec.SolutionMass -> Prediction(
        "물 ${spec.waterG} g에 설탕 ${spec.sugarG} g을 모두 녹이면 설탕물의 질량은?",
        listOf("${spec.waterG + spec.sugarG} g", "${spec.waterG} g", "${spec.sugarG} g"), 0,
        "용해와 질량",
        "설탕이 물에 녹아 보이지 않아도 없어진 게 아니에요. 설탕물의 질량은 물의 질량과 설탕의 질량을 더한 값이에요.",
    )
    is SimSpec.Indicator -> when (spec.kind) {
        IndicatorKind.CABBAGE -> Prediction(
            "붉은 양배추 지시약에 식초를 떨어뜨리면 색이 어떻게 될까요?",
            listOf("붉은색 계열로 변해요", "푸른색·초록색으로 변해요", "변하지 않아요"), 0,
            "산성과 염기성",
            "붉은 양배추 지시약은 산성 용액에서는 붉은색 계열, 염기성 용액에서는 푸른색·초록색 계열로 변해요. 식초와 레몬즙은 산성, 비눗물과 베이킹소다 물은 염기성이에요.",
        )
        IndicatorKind.LITMUS -> Prediction(
            "산성 용액에 푸른 리트머스 종이를 담그면 어떻게 될까요?",
            listOf("붉은색으로 변해요", "그대로 푸른색이에요", "하얗게 돼요"), 0,
            "리트머스 종이",
            "산성 용액은 푸른 리트머스 종이를 붉게 하고, 염기성 용액은 붉은 리트머스 종이를 푸르게 해요.",
        )
        IndicatorKind.PHENOL -> Prediction(
            "염기성 용액에 페놀프탈레인 용액을 떨어뜨리면 어떻게 될까요?",
            listOf("붉은 분홍색으로 변해요", "푸른색으로 변해요", "변하지 않아요"), 0,
            "페놀프탈레인 용액",
            "페놀프탈레인 용액은 염기성 용액에서만 붉은 분홍색으로 변하고, 산성이나 중성 용액에서는 색이 변하지 않아요.",
        )
    }
    is SimSpec.Ramp -> when (spec.mode) {
        RampMode.ROLL -> Prediction(
            "높이가 같은 가파른 비탈과 완만한 비탈에서 구슬을 굴리면 어느 쪽이 먼저 내려올까요?",
            listOf("가파른 비탈", "완만한 비탈", "똑같아요"), 0,
            "경사면",
            "비탈이 가파를수록 구슬이 더 빨리 내려와요. 완만한 비탈은 길게 돌아 내려가서 시간이 더 걸려요.",
        )
        RampMode.LIFT -> Prediction(
            "무거운 물체를 끌어올릴 때 힘이 더 적게 드는 비탈은?",
            listOf("완만한 비탈", "가파른 비탈", "똑같아요"), 0,
            "경사면의 이용",
            "경사면을 쓰면 물체를 번쩍 드는 것보다 힘이 적게 들어요. 비탈이 완만할수록 힘은 더 적게 들지만 더 먼 길을 가야 해요.",
        )
    }
    is SimSpec.Germination -> Prediction(
        "싹이 튼 비율(%)은 어떻게 구할까요?",
        listOf("싹이 튼 씨앗 수 ÷ 심은 씨앗 수 × 100", "심은 씨앗 수 ÷ 싹이 튼 씨앗 수 × 100", "싹이 튼 씨앗 수 + 심은 씨앗 수"), 0,
        "발아율",
        "심은 씨앗 중 싹이 튼 씨앗이 얼마나 되는지를 백분율(%)로 나타낸 것이 발아율이에요. 발아율 = 싹이 튼 씨앗 ÷ 심은 씨앗 × 100.",
    )
    is SimSpec.Separation -> Prediction(
        "섞여 있는 물질을 갈라낼 때 무엇의 차이를 이용할까요?",
        listOf("자석에 붙는지, 크기, 녹는지, 뜨는지 같은 성질의 차이", "색깔이 예쁜 정도", "이름이 긴 정도"), 0,
        "혼합물 분리",
        "섞여 있어도 각 물질은 자기 성질을 그대로 가져요. 자석에 붙는지, 알갱이 크기, 물에 녹는지, 뜨는지 가라앉는지가 달라서 그 차이로 분리해요.",
    )
    is SimSpec.Thermometer -> Prediction(
        "햇볕에 둔 물의 온도는 어떻게 될까요?",
        listOf("올라가요", "내려가요", "변하지 않아요"), 0,
        "온도계 읽기",
        "온도계의 빨간 액체 끝이 닿은 눈금이 온도예요. 오른 온도는 나중 온도에서 처음 온도를 빼서 구해요.",
    )
    is SimSpec.MagnetPole -> if (spec.compass) Prediction(
        "나침반의 빨간 바늘(N극)은 어느 쪽을 가리킬까요?",
        listOf("북쪽", "남쪽", "아무 쪽이나 가리켜요"), 0,
        "나침반",
        "나침반 바늘은 작은 자석이에요. 지구가 커다란 자석처럼 작용해서 N극 바늘이 북쪽을 가리켜요.",
    ) else Prediction(
        "자석의 같은 극끼리 가까이 하면 어떻게 될까요?",
        listOf("서로 밀어내요", "서로 끌어당겨요", "아무 일도 없어요"), 0,
        "자석의 극",
        "자석에는 N극과 S극이 있어요. 같은 극끼리는 서로 밀어내고, 다른 극끼리는 서로 끌어당겨요.",
    )
    SimSpec.GermCond -> Prediction(
        "씨앗이 싹 트려면 무엇이 있어야 할까요?",
        listOf("물, 알맞은 온도, 공기", "햇빛만 있으면 돼요", "아무것도 필요 없어요"), 0,
        "씨앗이 싹 트는 조건",
        "씨앗이 싹 트려면 물, 알맞은 온도, 공기가 필요해요. 이 중 하나라도 없으면 싹이 트지 않아요.",
    )
    is SimSpec.Rocks -> Prediction(
        "마그마가 식어 굳은 암석과 알갱이가 쌓여 굳은 암석은 각각 무엇일까요?",
        listOf("화성암 / 퇴적암", "퇴적암 / 화성암", "둘 다 화성암"), 0,
        "화성암과 퇴적암",
        "마그마(용암)가 식어 굳은 암석이 화성암(화강암·현무암)이에요. 자갈·모래·진흙이 쌓여 굳은 암석이 퇴적암(역암·사암·이암)이에요.",
    )
    SimSpec.Filings -> Prediction(
        "막대자석 위에 철가루를 뿌리면 철가루는 어디에 많이 모일까요?",
        listOf("자석의 양 끝(극)", "자석의 가운데", "골고루 퍼져요"), 0,
        "자석의 극",
        "자석의 힘은 양 끝(극)에서 가장 세요. 그래서 철가루가 양 끝에 많이 모이고 두 극 사이에 곡선 무늬가 생겨요.",
    )
    SimSpec.Celery -> Prediction(
        "빨간 잉크를 푼 물에 셀러리를 꽂아 두면 줄기와 잎은 어떻게 될까요?",
        listOf("붉게 물들어요", "아무 변화 없어요", "하얗게 변해요"), 0,
        "물의 이동",
        "식물은 뿌리나 줄기 아래로 빨아들인 물을 줄기 속 관을 통해 잎까지 보내요. 그래서 잉크 물이 줄기를 타고 올라가 붉게 물들어요.",
    )
    is SimSpec.Fall -> if (spec.bounce) Prediction(
        "공기를 많이 넣은 공과 덜 넣은 공을 떨어뜨리면 더 높이 튀는 쪽은?",
        listOf("공기를 덜 넣은 공", "공기를 많이 넣은 공", "똑같아요"), 1,
        "낙하와 튀어 오름",
        "공기를 많이 넣은 공이 더 높이 튀어요. 공이 바닥에 부딪힌 힘을 공기가 더 많이 되돌려 주기 때문이에요.",
    ) else Prediction(
        "같은 높이에서 같은 종이를 펼친 것과 구긴 것을 떨어뜨리면 먼저 떨어지는 것은?",
        listOf("펼친 종이", "구겨진 종이", "둘이 동시에"), 1,
        "공기의 저항",
        "구겨진 종이는 공기의 저항을 덜 받아서 먼저 떨어져요. 펼친 종이는 공기를 많이 밀어내서 천천히 떨어져요.",
    )
    is SimSpec.Tilt -> if (spec.tilted) Prediction(
        "지구의 자전축이 기울어진 채 공전하면 어떻게 될까요?",
        listOf("계절이 나타나요", "달이 사라져요", "밤낮이 사라져요"), 0,
        "계절이 생기는 까닭",
        "지구의 자전축이 기울어진 채 해 둘레를 돌면, 북반구와 남반구가 번갈아 해를 더 똑바로 받아서 계절이 생겨요.",
    ) else Prediction(
        "자전축을 기울이지 않고 전등 둘레를 돌리면 어떻게 될까요?",
        listOf("계절 변화가 생기지 않아요", "계절 변화가 더 뚜렷해져요", "낮과 밤이 사라져요"), 0,
        "기울기와 계절",
        "자전축이 기울어 있지 않으면 해를 받는 양이 거의 같아서 계절 변화가 생기지 않아요.",
    )
    is SimSpec.WaterAbsorb -> Prediction(
        "${withGwa(spec.left)} ${spec.right} 중 물이 스며드는 것은 무엇일까요?",
        listOf(spec.left, spec.right, "둘 다 스며들어요"), absorbAnswer(spec.left, spec.right),
        "물이 스며드는 재료",
        "종이와 천은 물을 빨아들여 스며들고, 비닐과 알루미늄 호일은 물방울이 맺혀 스며들지 않아요.",
    )
    SimSpec.MeltMass -> Prediction(
        "얼음이 녹기 전과 후에 무게를 재면 어떻게 될까요?",
        listOf("거의 같아요", "훨씬 가벼워요", "훨씬 무거워요"), 0,
        "질량 보존",
        "얼음이 녹아도 물질의 양은 그대로라서 무게(질량)는 거의 같아요. 상태만 바뀌는 것이에요.",
    )
    SimSpec.Freeze -> Prediction(
        "물이 얼면 부피는 어떻게 될까요?",
        listOf("조금 늘어나요", "줄어들어요", "그대로예요"), 0,
        "물이 얼 때",
        "물이 얼면 부피가 조금 늘어나요. 같은 질량인데 부피가 커지면 더 가벼워서, 얼음은 물에 떠요.",
    )
    SimSpec.Pulse -> Prediction(
        "운동을 하고 나면 맥박은 어떻게 될까요?",
        listOf("더 빨라져요", "더 느려져요", "똑같아요"), 0,
        "맥박",
        "운동하면 몸이 산소를 더 많이 써서 심장이 피를 더 빨리 보내요. 그래서 맥박이 빨라져요.",
    )
    SimSpec.State -> Prediction(
        "얼음이 녹아 물이 되는 현상을 무엇이라고 할까요?",
        listOf("융해", "응고", "증발"), 0,
        "물의 상태 변화",
        "얼음(고체)이 녹아 물(액체)이 되는 것은 융해, 물이 얼음이 되는 것은 응고, 물이 수증기(기체)가 되는 것은 증발·끓음, 수증기가 물이 되는 것은 응결이에요.",
    )
    is SimSpec.Air -> when (spec.mode) {
        "syringe" -> Prediction(
            "공기를 채우고 끝을 막은 주사기를 누르면 어떻게 될까요?",
            listOf("눌리지만 조금만 들어가요", "끝까지 쏙 들어가요", "전혀 안 눌려요"), 0,
            "공기의 성질",
            "공기는 눌리면 부피가 줄지만 조금만 줄어들고, 누르면 밀어내는 힘이 느껴져요. 물은 거의 눌리지 않아요.",
        )
        "bottle" -> Prediction(
            "빈 병 입구에 풍선을 씌우고 따뜻한 물에 담그면 풍선은 어떻게 될까요?",
            listOf("부풀어요", "쪼그라들어요", "그대로예요"), 0,
            "공기의 부피와 온도",
            "공기는 데워지면 부피가 커져요. 그래서 병 속 공기가 팽창해서 풍선이 부풀어요.",
        )
        "yeast" -> Prediction(
            "미지근한 설탕물에 이스트를 넣고 풍선을 씌우면 풍선은 어떻게 될까요?",
            listOf("부풀어요", "쪼그라들어요", "그대로예요"), 0,
            "이스트와 기체",
            "이스트가 설탕을 먹고 이산화 탄소 기체를 천천히 내보내요. 그래서 풍선이 조금씩 부풀어요.",
        )
        else -> Prediction(
            "병 속 식초와 베이킹소다를 섞고 풍선을 씌우면 풍선은 어떻게 될까요?",
            listOf("부풀어요", "쪼그라들어요", "그대로예요"), 0,
            "기체가 생기는 반응",
            "식초와 베이킹소다가 만나면 이산화 탄소 기체가 생겨서 풍선이 부풀어요.",
        )
    }
    SimSpec.Prism -> Prediction(
        "프리즘을 지난 햇빛은 어떻게 될까요?",
        listOf("여러 색으로 나뉘어요", "더 어두워져요", "아무 일도 없어요"), 0,
        "빛의 분산",
        "햇빛은 여러 색의 빛이 섞여 있어요. 프리즘이나 물방울을 지나면 일곱 색으로 나뉘는데, 이것을 빛의 분산이라고 해요. 무지개도 같은 까닭으로 생겨요.",
    )
    SimSpec.Echo -> Prediction(
        "메아리는 소리가 어떻게 되어서 생길까요?",
        listOf("단단한 곳에 부딪혀 되돌아와요(반사)", "사라져요", "얼어붙어요"), 0,
        "메아리",
        "소리가 산 같은 단단하고 먼 곳에 부딪혀 되돌아오는 것이 메아리예요. 푹신한 것은 소리를 흡수해서 메아리가 거의 없어요.",
    )
    SimSpec.Breath -> Prediction(
        "운동을 하고 나면 숨 쉬는 횟수는 어떻게 될까요?",
        listOf("늘어나요", "줄어요", "똑같아요"), 0,
        "호흡",
        "운동하면 몸이 산소를 더 많이 써서 숨을 더 빨리, 더 자주 쉬어요. 숨을 들이쉬면 가슴 둘레가 커져요.",
    )
    SimSpec.Electromagnet -> Prediction(
        "전자석의 코일을 더 많이 감으면 붙는 클립 수는 어떻게 될까요?",
        listOf("더 많아져요", "더 적어져요", "똑같아요"), 0,
        "전자석",
        "전자석은 전류가 흐를 때만 자석이 돼요. 코일을 많이 감거나 전류가 셀수록 힘이 세져서 클립이 더 많이 붙고, 전원을 끄면 떨어져요.",
    )
    SimSpec.FoodChain -> Prediction(
        "먹이 사슬에서 풀 같은 식물은 어떤 역할일까요?",
        listOf("생산자", "소비자", "분해자만"), 0,
        "먹이 사슬",
        "식물은 햇빛으로 스스로 양분을 만드는 생산자예요. 다른 생물을 먹는 동물은 소비자이고, 한 생물이 사라지면 다른 생물도 영향을 받아요.",
    )
    SimSpec.Combustion -> Prediction(
        "불이 타려면 탈 물질, 높은 온도와 또 무엇이 필요할까요?",
        listOf("산소", "물", "바람만"), 0,
        "연소의 조건",
        "불이 타려면 탈 물질·산소·발화점 이상의 온도가 모두 있어야 해요. 이 중 하나만 없애도 불이 꺼져요(소화).",
    )
    SimSpec.Photosynthesis -> Prediction(
        "식물이 광합성을 하려면 무엇이 필요할까요?",
        listOf("빛, 물, 이산화 탄소", "소금, 설탕", "어둠과 모래"), 0,
        "광합성",
        "식물은 잎에서 빛과 물, 이산화 탄소로 양분(녹말)을 만들고 산소를 내보내요. 이것이 광합성이에요.",
    )
    SimSpec.Dew -> Prediction(
        "이슬은 어떤 밤에 잘 생길까요?",
        listOf("맑고 바람이 약한 밤", "흐리고 바람이 센 밤", "아무 때나 똑같아요"), 0,
        "이슬과 서리",
        "밤에 풀잎이 차갑게 식으면 공기 속 수증기가 물방울이 되어 이슬이 돼요. 기온이 0 ℃ 아래면 얼음 알갱이인 서리가 돼요.",
    )
    is SimSpec.Strata -> if (spec.fossil) Prediction(
        "죽은 생물이 퇴적물에 빨리 묻히면 어떻게 될까요?",
        listOf("오랜 뒤 돌 속에 화석으로 남을 수 있어요", "바로 사라져요", "다시 살아나요"), 0,
        "화석",
        "생물의 몸이나 흔적이 퇴적물에 묻혀 돌 속에 남은 것이 화석이에요. 화석으로 옛날 생물과 환경을 알 수 있어요.",
    ) else Prediction(
        "지층에서 먼저 쌓인 층은 어디에 있을까요?",
        listOf("아래쪽", "위쪽", "가운데"), 0,
        "지층",
        "퇴적물은 아래에서 위로 차례로 쌓여요. 그래서 아래층이 먼저(오래전), 위층이 나중에 쌓인 층이에요. 눌려 굳으면 퇴적암이 돼요.",
    )
    SimSpec.Cloud -> Prediction(
        "병 속 수증기를 차갑게 하면 구름이 생길까요?",
        listOf("먼지가 있어야 구름이 생겨요", "먼지가 없어도 항상 생겨요", "구름은 안 생겨요"), 0,
        "구름이 생기는 까닭",
        "구름은 하늘의 수증기가 식어서 작은 물방울이 된 것이에요. 수증기가 달라붙을 작은 먼지 알갱이가 있어야 물방울이 잘 생겨요.",
    )
    SimSpec.Volcano -> Prediction(
        "땅속 마그마가 땅 위로 터져 나오는 것을 무엇이라고 할까요?",
        listOf("화산 폭발", "지진", "홍수"), 0,
        "화산",
        "땅속의 뜨거운 마그마가 땅 위로 나오면 용암이라고 해요. 용암이 식어 굳으면 화성암이 돼요.",
    )
    SimSpec.VolcanoModel -> Prediction(
        "화산 모형에 베이킹소다를 넣고 식초를 부으면 어떻게 될까요?",
        listOf("거품이 부글부글 솟아올라요", "아무 일도 없어요", "얼음이 돼요"), 0,
        "화산 모형 실험",
        "베이킹소다와 식초가 만나면 가스(이산화 탄소)가 생겨 거품이 솟아올라요. 실제 화산도 땅속 가스와 마그마가 터져 나와요.",
    )
    SimSpec.Quake -> Prediction(
        "블록 탑이 놓인 판을 세게 흔들면 어떻게 될까요?",
        listOf("탑이 무너져요", "탑이 그대로 서 있어요", "탑이 더 높아져요"), 0,
        "지진",
        "땅이 흔들리면 그 위의 건물과 물건도 흔들려요. 세게 흔들릴수록 높은 곳이 크게 흔들려 무너질 수 있어요.",
    )
    SimSpec.Saturation -> Prediction(
        "물에 소금을 계속 넣으면 어떻게 될까요?",
        listOf("어느 정도까지만 녹고 나머지는 가라앉아요", "끝없이 계속 녹아요", "처음부터 하나도 안 녹아요"), 0,
        "포화 상태",
        "일정한 양의 물에 녹는 양에는 한계가 있어요. 더 이상 녹지 않는 상태를 포화 상태라고 해요. 설탕은 따뜻한 물에 더 많이 녹아요.",
    )
    SimSpec.Seesaw -> Prediction(
        "무거운 아이와 가벼운 아이가 시소로 수평을 맞추려면 어떻게 앉을까요?",
        listOf("무거운 아이가 받침점에 더 가까이 앉아요", "가벼운 아이가 받침점에 더 가까이 앉아요", "둘 다 끝에 앉아요"), 0,
        "시소와 지레",
        "시소는 지레예요. 무게 × 받침점에서의 거리가 양쪽이 같으면 수평이 돼요. 무거운 쪽이 받침점에 가까이 앉으면 균형이 맞아요.",
    )
    SimSpec.Friction -> Prediction(
        "거친 바닥과 매끈한 바닥 중 상자를 끌 때 힘이 더 드는 곳은?",
        listOf("거친 바닥", "매끈한 바닥", "똑같아요"), 0,
        "마찰",
        "물체가 움직이지 못하게 막는 힘이 마찰이에요. 바닥이 거칠수록, 물체가 무거울수록 마찰이 커서 끌기 힘들고 공도 덜 굴러가요.",
    )
    is SimSpec.Energy -> energyPrediction(spec.preselect)
    is SimSpec.Erosion -> if (spec.askWhere) Prediction(
        "흙 언덕에 물을 부으면 가장 많이 깎이는 곳은?",
        listOf("그늘진 곳", "물이 안 닿는 곳", "평평한 곳", "비탈이 가파른 곳"), 3,
        "흙이 깎이는 까닭",
        "가파른 곳에서는 물이 빨리 흐르고 힘이 커서 흙이 많이 깎여요.",
    ) else Prediction(
        "경사가 큰 흙 언덕에 물을 흘리면 흙이 더 많이 쓸려 가는 쪽은?",
        listOf("알 수 없어요", "경사가 큰 쪽", "똑같아요", "경사가 작은 쪽"), 1,
        "경사와 흙 깎임",
        "경사가 클수록 물이 빨리 흘러 흙을 많이 깎아요.",
    )
    SimSpec.StrataPress -> Prediction(
        "젖은 모래 같은 퇴적물을 위에서 오랫동안 꾹 누르면 어떻게 될까요?",
        listOf("단단하게 굳어요", "물처럼 흘러요", "사라져요"), 0,
        "퇴적암이 되는 까닭",
        "퇴적물이 차곡차곡 쌓이면 위에 쌓인 것의 무게로 아래가 눌려요. 알갱이 사이가 좁아지고 서로 붙어서 단단한 퇴적암(사암·이암·역암)이 돼요.",
    )
    is SimSpec.SunPaper -> when (spec.mode) {
        SunMode.TEMPERATURE -> Prediction(
            "햇볕을 쬐면 검은 종이와 흰 종이 중 어느 쪽이 더 따뜻해질까요?",
            listOf("검은 종이", "흰 종이", "똑같아요"), 0,
            "색깔과 열",
            "검은색은 햇빛을 많이 흡수해서 더 빨리 따뜻해져요. 흰색은 햇빛을 많이 튕겨 내요.",
        )
        SunMode.ICE -> Prediction(
            "햇볕을 쬐면 검은 종이 위 얼음과 흰 종이 위 얼음 중 어느 쪽이 더 빨리 녹을까요?",
            listOf("검은 종이 위 얼음", "흰 종이 위 얼음", "똑같아요"), 0,
            "색깔과 열",
            "검은 종이는 햇빛의 열을 더 많이 흡수해서 얼음이 더 빨리 녹아요.",
        )
    }
}

/** 실험실 목록 등에서 쓰는 저장용 이름. */
fun specKey(spec: SimSpec): String = when (spec) {
    is SimSpec.Circuit -> "circuit_" + spec.mode.name
    is SimSpec.Conductor -> "conductor"
    is SimSpec.Candle -> "candle_" + spec.mode.name
    is SimSpec.SunPaper -> "sun_" + spec.mode.name
    is SimSpec.Heat -> "heat_" + spec.mode.name
    SimSpec.Convection -> "convection"
    is SimSpec.Magnet -> "magnet"
    is SimSpec.Floating -> "floating"
    is SimSpec.Sound -> "sound_" + spec.mode.name
    is SimSpec.SpringStretch -> "spring"
    is SimSpec.Shadow -> "shadow_" + spec.mode.name
    SimSpec.Evaporation -> "evaporation"
    SimSpec.EvaporationWind -> "evaporation_wind"
    SimSpec.Vinyl -> "vinyl"
    SimSpec.Moon -> "moon"
    is SimSpec.Mirror -> "mirror_" + spec.mode.name
    is SimSpec.Lens -> "lens_" + spec.mode.name
    is SimSpec.Ice -> "ice_" + spec.pair.name
    SimSpec.Season -> "season"
    SimSpec.Condensation -> "condensation"
    SimSpec.WaterCycle -> "watercycle"
    is SimSpec.Rotation -> "rotation_" + spec.mode.name
    is SimSpec.Speed -> "speed"
    SimSpec.SpeedRace -> "speedrace"
    is SimSpec.Dissolve -> "dissolve"
    is SimSpec.SolutionMass -> "solutionmass"
    is SimSpec.Indicator -> "indicator_" + spec.kind.name
    is SimSpec.Ramp -> "ramp_" + spec.mode.name
    is SimSpec.Germination -> "germination"
    is SimSpec.Energy -> "energy"
    is SimSpec.Separation -> "separation"
    SimSpec.Saturation -> "saturation"
    SimSpec.Cloud -> "cloud"
    is SimSpec.Rocks -> "rocks"
    SimSpec.Dew -> "dew"
    SimSpec.Electromagnet -> "electromagnet"
    SimSpec.Prism -> "prism"
    SimSpec.Pulse -> "pulse"
    SimSpec.Filings -> "filings"
    SimSpec.Celery -> "celery"
    SimSpec.Freeze -> "freeze"
    SimSpec.MeltMass -> "meltmass"
    is SimSpec.WaterAbsorb -> "water_${spec.left}_${spec.right}"
    is SimSpec.Fall -> "fall_${spec.bounce}"
    is SimSpec.Tilt -> "tilt_${spec.tilted}"
    SimSpec.State -> "state"
    is SimSpec.Air -> "air_${spec.mode}"
    SimSpec.Echo -> "echo"
    SimSpec.Breath -> "breath"
    SimSpec.FoodChain -> "foodchain"
    SimSpec.Combustion -> "combustion"
    SimSpec.Photosynthesis -> "photosynthesis"
    is SimSpec.Strata -> if (spec.fossil) "fossil" else "strata"
    SimSpec.StrataPress -> "strata"
    is SimSpec.Erosion -> if (spec.askWhere) "erosion_where" else "erosion_slope"
    SimSpec.Volcano -> "volcano"
    SimSpec.VolcanoModel -> "volcanomodel"
    SimSpec.Quake -> "quake"
    is SimSpec.Thermometer -> "thermometer"
    is SimSpec.MagnetPole -> if (spec.compass) "compass" else "magnetpole"
    SimSpec.GermCond -> "germcond"
    SimSpec.Seesaw -> "seesaw"
    SimSpec.Friction -> "friction"
}

/** 에너지 전환 예상 질문: 문제에 나온 기구로 묻는다(없으면 선풍기). */
fun energyPrediction(key: String?): Prediction {
    val d = ENERGY_DEVICES.firstOrNull { it.key == key } ?: ENERGY_DEVICES.first { it.key == "선풍기" }
    val wrong = ENERGY_DEVICES.map { it.output }.distinct()
        .filter { !d.output.contains(it) && !it.contains(d.output) && it != d.input }
        .take(2)
    return Prediction(
        "${d.label}에서는 ${d.input}가 무엇으로 바뀔까요?",
        listOf(d.output) + wrong, 0,
        "에너지 전환",
        "에너지는 없어지지 않고 다른 모양으로 바뀌어요. ${d.label}에서는 ${d.input}가 ${d.output}로 바뀌어요. 전구는 전기를 빛으로, 선풍기는 전기를 운동으로, 발전기는 운동을 전기로 바꿔요.",
    )
}

/** 실험 화면을 연 뒤 이만큼(밀리초) 넘게 있다가 닫으면 실험실에 '해 봤어요' 표시를 한다. */
const val LAB_DONE_MIN_MS = 3000L

fun labShouldMarkDone(startedAt: Long, now: Long): Boolean = startedAt > 0L && now - startedAt >= LAB_DONE_MIN_MS

private const val WARN_FIRE = "불을 쓰는 실험이에요. 실제로 할 때는 반드시 어른이 불을 다루고, 어린이는 한 걸음 떨어져서 지켜봐요."
private const val WARN_HOT = "뜨거운 물을 쓰는 실험이에요. 물을 붓고 데우는 일은 반드시 어른이 하고, 어린이는 옆에서 지켜봐요."
private const val WARN_SUN = "돋보기로 햇빛을 모으면 불이 붙을 수 있어요. 반드시 어른과 함께 하고, 돋보기로 해를 직접 보지 않아요."
private const val WARN_CHEM = "세정제 같은 용액은 눈이나 입에 들어가면 위험해요. 용액은 반드시 어른이 준비하고 함께 해요."
private const val WARN_EVAP = "소금물을 증발시킬 때 불로 데우는 일은 반드시 어른이 하고, 어린이는 옆에서 지켜봐요."

/** 초등학생이 혼자 하면 위험한 실험이면 '어른과 함께' 안내 글, 아니면 null. */
fun adultWarning(spec: SimSpec): String? = when (spec) {
    is SimSpec.Candle, SimSpec.Combustion, SimSpec.Cloud, SimSpec.State -> WARN_FIRE
    is SimSpec.Heat, SimSpec.Convection -> WARN_HOT
    is SimSpec.Air -> if (spec.mode == "bottle") WARN_HOT else null
    is SimSpec.Lens -> if (spec.mode == LensMode.FOCUS) WARN_SUN else null
    is SimSpec.Indicator -> WARN_CHEM
    is SimSpec.Separation -> if (spec.mixKey == "소금과 모래" || spec.mixKey == "철가루, 모래, 소금") WARN_EVAP else null
    else -> null
}
