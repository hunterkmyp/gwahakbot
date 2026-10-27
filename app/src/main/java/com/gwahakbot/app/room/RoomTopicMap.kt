package com.gwahakbot.app.room

import com.gwahakbot.app.sim.SimSpec

// 실험 하나가 어느 마스코트 담당 주제에 속하는지 정한다(실험을 끝내면 그 마스코트가 방문).
// 실험 종류(SimSpec)마다 한 번씩 정했다. 목록에 없는 실험은 생명·흙(셀리)으로 보낸다.
fun roomTopicOf(spec: SimSpec): RoomTopic = when (spec) {
    // 빛·우주: 그림자, 거울, 렌즈, 프리즘, 해와 달, 계절, 지구의 움직임
    is SimSpec.Shadow, is SimSpec.Mirror, is SimSpec.Lens,
    is SimSpec.Rotation, is SimSpec.Tilt,
    SimSpec.Moon, SimSpec.Season, SimSpec.Prism -> RoomTopic.LIGHT_SPACE

    // 힘·전기·소리: 전기 회로, 자석, 소리, 힘과 운동
    is SimSpec.Circuit, is SimSpec.Conductor, is SimSpec.Magnet, is SimSpec.MagnetPole,
    is SimSpec.Sound, is SimSpec.SpringStretch, is SimSpec.Speed, is SimSpec.Ramp, is SimSpec.Floating,
    is SimSpec.Fall, is SimSpec.Energy, is SimSpec.Seesaw, is SimSpec.Friction,
    SimSpec.Electromagnet, SimSpec.Filings, SimSpec.Echo, SimSpec.SpeedRace -> RoomTopic.ELECTRIC_SOUND

    // 열·물질·날씨: 열, 온도, 상태 변화, 용해, 공기, 물의 순환
    is SimSpec.Heat, is SimSpec.Candle, is SimSpec.Dissolve, is SimSpec.SolutionMass,
    is SimSpec.Indicator, is SimSpec.Ice, is SimSpec.Air, is SimSpec.Thermometer,
    is SimSpec.Separation, is SimSpec.WaterAbsorb, is SimSpec.SunPaper,
    SimSpec.Convection, SimSpec.Evaporation, SimSpec.EvaporationWind, SimSpec.Vinyl,
    SimSpec.Condensation, SimSpec.Dew, SimSpec.Cloud, SimSpec.WaterCycle,
    SimSpec.Freeze, SimSpec.MeltMass, SimSpec.State, SimSpec.Saturation,
    SimSpec.Combustion -> RoomTopic.HEAT_MATTER

    // 생명·흙·우리 몸: 식물, 동물, 먹이 사슬, 호흡, 화산, 지진, 지층, 흙
    is SimSpec.Germination, is SimSpec.Strata, is SimSpec.Erosion, is SimSpec.Rocks,
    SimSpec.GermCond, SimSpec.Celery, SimSpec.FoodChain, SimSpec.Photosynthesis,
    SimSpec.Breath, SimSpec.Pulse, SimSpec.Volcano, SimSpec.VolcanoModel,
    SimSpec.Quake, SimSpec.StrataPress -> RoomTopic.LIFE_EARTH

    else -> RoomTopic.LIFE_EARTH
}
