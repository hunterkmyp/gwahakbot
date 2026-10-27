package com.gwahakbot.app.sim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SimRegistryTest {
    @Test
    fun circuitQuestionsGetCircuit() {
        val s = SimRegistry.specFor("kid_e_phy_0017", "스위치를 열면 전구에 불이 꺼지는 까닭은?")
        assertEquals(SimSpec.Circuit(CircuitMode.SWITCH), s)
        assertEquals(SimSpec.Circuit(CircuitMode.PARALLEL), SimRegistry.specFor("kid_l_phy_0069", ""))
    }

    @Test
    fun conductorQuestionPreselectsItem() {
        val s = SimRegistry.specFor("fact_e_phy_0046", "전지와 전구가 연결된 회로의 중간에 철못을 끼우면 어떻게 될까요?")
        assertEquals(SimSpec.Conductor("철못"), s)
        val g = SimRegistry.specFor("fact_e_phy_0100", "전지와 전구가 연결된 회로의 중간에 한지를 끼우면 어떻게 될까요?")
        assertEquals(SimSpec.Conductor("한지"), g)
    }

    @Test
    fun unrelatedQuestionHasNoSim() {
        assertNull(SimRegistry.specFor("kid_p_bio_0123", "내 몸무게를 재는 도구는?"))
        assertNull(SimRegistry.specFor("kid_e_bio_0013", "곤충의 몸은 몇 부분으로 나뉘나요?"))
    }

    @Test
    fun everyItemKeyIsFoundInItsOwnLabel() {
        for (item in CONDUCTOR_ITEMS) {
            assertNotNull(SimRegistry.findItemKey("회로의 중간에 ${item.label}을 끼우면"))
        }
        assertTrue(CONDUCTOR_ITEMS.any { it.conducts } && CONDUCTOR_ITEMS.any { !it.conducts })
    }

    @Test
    fun heatAndConvectionMapping() {
        assertEquals(SimSpec.Heat(HeatMode.RODS), SimRegistry.specFor("kid_l_phy_0009", "x"))
        assertEquals(SimSpec.Heat(HeatMode.SPOONS), SimRegistry.specFor("kid_e56_n0167", "x"))
        assertEquals(SimSpec.Convection, SimRegistry.specFor("kid_l_phy_0085", "x"))
    }

    @Test
    fun heatConductionOrder() {
        // 구리는 끝까지 열이 전해져 버터가 녹고, 유리·나무는 6초 안에 녹지 않는다.
        assertTrue(butterMelted(heatLevel(1.0f, 6f)))
        assertTrue(!butterMelted(heatLevel(0.25f, 6f)))
        assertTrue(!butterMelted(heatLevel(0.12f, 6f)))
        assertTrue(heatLevel(1.0f, 3f) > heatLevel(0.25f, 3f))
    }

    @Test
    fun magnetAndFloatingMapping() {
        assertEquals(SimSpec.Magnet("철못"), SimRegistry.specFor("fact_e_phy_0045", "철못을 자석에 가까이 가져가면 어떻게 될까요?"))
        assertEquals(SimSpec.Magnet("지우개"), SimRegistry.specFor("fact_e_phy_0068", "고무 지우개를 자석에 가까이 가져가면 어떻게 될까요?"))
        assertEquals(SimSpec.Magnet(null), SimRegistry.specFor("fact_e_phy_0107", "다음 중 자석에 붙는 물체는?"))
        assertEquals(SimSpec.Floating("스티로폼"), SimRegistry.specFor("fact_e_phy_0019", "스티로폼 공을 물에 넣으면 어떻게 될까요?"))
        assertEquals(SimSpec.Floating("페트병"), SimRegistry.specFor("fact_e_phy_0031", "빈 페트병(뚜껑 닫음)을 물에 넣으면 어떻게 될까요?"))
        assertEquals(SimSpec.Floating(null), SimRegistry.specFor("fact_e_phy_0106", "다음 중 물에 가라앉는 물체는?"))
    }

    @Test
    fun magnetAndFloatTablesAreConsistent() {
        val keys = CONDUCTOR_ITEMS.map { it.key }.toSet()
        assertTrue(MAGNETIC_KEYS.all { it in keys })
        assertTrue(FLOAT_RESULT.keys.all { it in keys })
        assertEquals(FLOAT_RESULT.size, FLOAT_ITEMS.size)
        assertTrue(FLOAT_RESULT.values.any { it } && FLOAT_RESULT.values.any { !it })
        // 철로 된 물건은 가라앉는다.
        assertTrue(MAGNETIC_KEYS.all { FLOAT_RESULT[it] == false })
    }

    @Test
    fun soundMappingAndPhysics() {
        assertEquals(SimSpec.Sound(SoundMode.DRUM), SimRegistry.specFor("kid_e_phy_0025", "x"))
        assertEquals(SimSpec.Sound(SoundMode.STRING), SimRegistry.specFor("kid_e_phy_0087", "x"))
        // 가늘수록, 팽팽할수록 높은 소리
        assertTrue(stringFreq(true, false) > stringFreq(false, false))
        assertTrue(stringFreq(false, true) > stringFreq(false, false))
        assertTrue(stringFreq(true, true) > stringFreq(true, false))
        // 세게 칠수록 쌀알이 높이 튄다
        assertTrue(grainHeight(1f) > grainHeight(0.35f))
        assertEquals(0f, grainOffset(1f, 0f, 0f), 0f)
        assertTrue(grainOffset(1f, 0.3f, 0f) > grainOffset(0.35f, 0.3f, 0f))
        assertEquals(0f, grainOffset(1f, 5f, 0f), 0f)
    }

    @Test
    fun springAndShadow() {
        val q = "용수철에 추 1개를 달면 4 cm씩 늘어난다. 같은 추를 3개 달면 몇 cm 늘어날까? (용수철이 한계 내에서 늘어난다고 본다)"
        assertEquals(SimSpec.SpringStretch(4), SimRegistry.specFor("gen_phy_spring_stretch_0002", q))
        assertEquals(12, springStretch(4, 3))
        assertEquals(SimSpec.SpringStretch(null), SimRegistry.specFor("kid_e_phy_0012", "추를 더 많이 매달면"))
        assertEquals(null, parseCmPerWeight("추를 더 많이 매달면"))
        assertEquals(SimSpec.Shadow(ShadowMode.WALL), SimRegistry.specFor("kid_e_phy_0001", "x"))
        assertEquals(SimSpec.Shadow(ShadowMode.ANGLE), SimRegistry.specFor("kid_e_phy_0034", "x"))
        // 빛에서 멀수록 그림자는 작고, 빛이 낮을수록 그림자는 길다
        assertTrue(wallShadowScale(1.5f, 5f) > wallShadowScale(4.5f, 5f))
        assertTrue(groundShadowLength(1f, 22f) > groundShadowLength(1f, 48f))
        assertTrue(groundShadowLength(1f, 48f) > groundShadowLength(1f, 80f))
    }

    @Test
    fun evaporationMoonMirror() {
        assertEquals(SimSpec.Evaporation, SimRegistry.specFor("kid_e_che_0004", "x"))
        assertEquals(SimSpec.EvaporationWind, SimRegistry.specFor("kid_e_ear_0058", "x"))
        assertEquals(SimSpec.Vinyl, SimRegistry.specFor("kid_e_ear_0073", "x"))
        assertEquals(SimSpec.Moon, SimRegistry.specFor("kid_e56_n0120", "x"))
        assertEquals(SimSpec.Mirror(MirrorMode.WRITING), SimRegistry.specFor("kid_e_phy_0048", "x"))
        assertEquals(SimSpec.Mirror(MirrorMode.LIGHT), SimRegistry.specFor("kid_e_phy_0003", "x"))
        // 햇볕과 바람이 있을수록 빨리 마른다
        assertTrue(evapRate(true, true) > evapRate(true, false))
        assertTrue(evapRate(false, true) > evapRate(false, false))
        assertTrue(wetness(3f, evapRate(true, true)) < wetness(3f, evapRate(false, false)))
        assertEquals(0f, wetness(100f, 0.1f), 0f)
        // 달: 삭 0%, 보름 100%, 반달 50%
        assertEquals(0f, moonLitFraction(0), 0.001f)
        assertEquals(0.5f, moonLitFraction(90), 0.001f)
        assertEquals(1f, moonLitFraction(180), 0.001f)
        // 반사각 = 입사각
        assertEquals(45, reflectedAngle(45))
    }

    @Test
    fun lensMapping() {
        assertEquals(SimSpec.Lens(LensMode.FOCUS), SimRegistry.specFor("kid_e_phy_0068", "x"))
        assertEquals(SimSpec.Lens(LensMode.MAGNIFY), SimRegistry.specFor("kid_l_phy_0043", "x"))
        assertEquals(0f, spotSize(LENS_FOCUS), 0f)
        assertTrue(spotSize(1f) > 0f && spotSize(6f) > 0f)
        assertTrue(lensMagnification(1.5f) > 1f && !lensInverted(1.5f))
        assertTrue(lensInverted(4.5f))
    }

    @Test
    fun iceAndSeason() {
        assertEquals(SimSpec.Ice(IcePair.SALT), SimRegistry.specFor("kid_k_che_0043", "x"))
        assertEquals(SimSpec.Season, SimRegistry.specFor("kid_e56_n0130", "x"))
        IcePair.values().forEach { assertTrue(iceRate(it, true) > iceRate(it, false)) }
        assertEquals(0f, iceLeft(100f, 0.1f), 0f)
        assertEquals(1f, iceLeft(0f, 0.1f), 0f)
        assertTrue(noonAltitude(1) > noonAltitude(0) && noonAltitude(0) > noonAltitude(3))
        assertTrue(dayHours(1) > dayHours(3))
    }

    @Test
    fun condensation() {
        assertEquals(SimSpec.Condensation, SimRegistry.specFor("kid_e56_n0192", "x"))
        assertEquals(SimSpec.Condensation, SimRegistry.specFor("kid_l_ear_0007", "x"))
        assertTrue(dropAmount(5f, true) > dropAmount(5f, false))
        assertEquals(1f, dropAmount(100f, true), 0f)
        assertEquals(0f, dropAmount(0f, true), 0f)
    }

    @Test
    fun waterCycle() {
        assertEquals(SimSpec.WaterCycle, SimRegistry.specFor("kid_e_ear_0055", "x"))
        assertEquals(0, waterCycleStage(0f))
        assertEquals(1, waterCycleStage(5f))
        assertEquals(2, waterCycleStage(9f))
        assertEquals(3, waterCycleStage(100f))
    }

    @Test
    fun rotation() {
        assertEquals(SimSpec.Rotation(RotationMode.ROTATE), SimRegistry.specFor("kid_e56_n0117", "x"))
        assertEquals(SimSpec.Rotation(RotationMode.REVOLVE), SimRegistry.specFor("kid_e56_n0116", "x"))
        assertTrue(isDaytime(180f))
        assertTrue(!isDaytime(0f))
        assertEquals(12f, clockHour(180f), 0.01f)
        assertEquals(0f, clockHour(0f), 0.01f)
        assertEquals(365, orbitDays(360f))
        assertEquals(0, orbitDays(0f))
    }

    @Test
    fun speedParsing() {
        assertEquals(480 to 10, parseSpeedCase("장난감 자동차가 일정한 빠르기로 480 m를 10초 동안 달렸다. 이 자동차의 속력은?"))
        assertEquals(100 to 50, parseSpeedCase("일정한 속력 2 m/s로 달리는 로봇이 100 m를 가는 데 걸리는 시간은?"))
        assertEquals(120 to 12, parseSpeedCase("일정한 속력 10 m/s로 12초 동안 달린 장난감 기차가 간 거리는?"))
        assertEquals(600 to 60, parseSpeedCase("1분 동안 600 m를 가는 자전거의 평균 속력은?"))
        assertEquals(15 to 5, parseSpeedCase("초속 3 m로 5초 동안 가면 간 거리는?"))
        assertNull(parseSpeedCase("시속 60 km로 2시간 달리면 간 거리는?"))
        assertEquals("48", speedText(480, 10))
        assertEquals("2.5", speedText(5, 2))
    }

    @Test
    fun speedMapping() {
        assertEquals(
            SimSpec.Speed(180, 15),
            SimRegistry.specFor("gen_phy_speed_0002", "장난감 자동차가 일정한 빠르기로 180 m를 15초 동안 달렸다. 이 자동차의 속력은?")
        )
        assertEquals(SimSpec.SpeedRace, SimRegistry.specFor("kid_l_phy_0042", "같은 거리를 가는 데 A는 5초, B는 10초 걸렸다면 더 빠른 쪽은?"))
        assertNull(SimRegistry.specFor("kid_e56_n0056", "시속 60 km로 2시간 달리면 간 거리는?"))
    }

    @Test
    fun dissolveAndMassMapping() {
        assertEquals(SimSpec.Dissolve("모래"), SimRegistry.specFor("fact_e_che_0005", "모래를 물에 넣고 저으면 어떻게 될까요?"))
        assertEquals(SimSpec.Dissolve(null), SimRegistry.specFor("fact_e_che_0011", "다음 중 물에 녹는 것은?"))
        assertEquals(SimSpec.SolutionMass(150, 40), SimRegistry.specFor("gen_che_sugar_solution_mass_0003", "물 150 g에 설탕 40 g을 모두 녹이면 설탕물의 질량은?"))
        assertEquals(SimSpec.SolutionMass(100, 40), SimRegistry.specFor("kid_l_che_0065", "설탕 40 g을 물 100 g에 녹이면 설탕물의 질량은 140 g이 될까요?"))
        assertTrue(dissolveSeconds(true, true) < dissolveSeconds(false, true))
        assertTrue(dissolveSeconds(true, true) < dissolveSeconds(true, false))
        assertTrue(DISSOLVE_ITEMS.any { it.dissolves } && DISSOLVE_ITEMS.any { !it.dissolves })
    }

    @Test
    fun indicatorMapping() {
        assertEquals(SimSpec.Indicator(IndicatorKind.CABBAGE, "식초"), SimRegistry.specFor("kid_l_che_0002", "양배추 지시약에 식초를 넣으면 색이 어떻게 변할까요?"))
        assertEquals(SimSpec.Indicator(IndicatorKind.LITMUS, null), SimRegistry.specFor("kid_l_che_0027", "리트머스 종이로 산성 용액을 시험하면 푸른색 리트머스 종이는 어떻게 될까요?"))
        assertEquals(SimSpec.Indicator(IndicatorKind.PHENOL, null), SimRegistry.specFor("kid_l_che_0085", "염기성 용액에 페놀프탈레인 용액을 넣으면 색은?"))
        val vinegar = TEST_LIQUIDS.first { it.key == "식초" }
        val soap = TEST_LIQUIDS.first { it.key == "비눗물" }
        assertTrue(indicatorResult(IndicatorKind.CABBAGE, vinegar).contains("붉은색"))
        assertTrue(indicatorResult(IndicatorKind.PHENOL, vinegar).contains("변하지 않아요"))
        assertTrue(indicatorResult(IndicatorKind.PHENOL, soap).contains("분홍"))
        assertTrue(indicatorResult(IndicatorKind.LITMUS, soap).contains("붉은 리트머스 종이가 푸르게"))
    }

    @Test
    fun erosionQuestionsUseErosionSim() {
        assertEquals(SimSpec.Erosion(true), SimRegistry.specFor("kid_e_ear_0001", "x"))
        assertEquals(SimSpec.Erosion(false), SimRegistry.specFor("kid_e_ear_0020", "x"))
        assertTrue(erosionLoss(true) > erosionLoss(false))
    }

    @Test
    fun rampGerminationEnergy() {
        assertEquals(SimSpec.Ramp(RampMode.ROLL), SimRegistry.specFor("kid_e_phy_0076", "x"))
        assertEquals(SimSpec.Ramp(RampMode.LIFT), SimRegistry.specFor("kid_l_phy_0052", "x"))
        assertTrue(rampRollSeconds(true) < rampRollSeconds(false))
        assertTrue(rampPullForce(false) < rampPullForce(true))
        assertEquals(18 to 40, parseGermination("씨앗 40개를 심었더니 18개가 싹이 텄다. 싹이 튼 비율(%)은?")?.let { it.second to it.first })
        assertEquals(SimSpec.Germination(40, 18), SimRegistry.specFor("gen_bio_germination_rate_0001", "씨앗 40개를 심었더니 18개가 싹이 텄다. 싹이 튼 비율(%)은?"))
        assertEquals("45", germinationPercentText(40, 18))
        assertEquals("37.5", germinationPercentText(40, 15))
        assertEquals(SimSpec.Energy("선풍기"), SimRegistry.specFor("fact_e_phy_0113", "선풍기는 에너지를 어떻게 바꿀까요?"))
        assertEquals(SimSpec.Energy(null), SimRegistry.specFor("fact_e_phy_0114", "다음 중 전기 에너지를 운동 에너지로 바꾸는 것은?"))
        assertEquals(SimSpec.Energy("발전기"), SimRegistry.specFor("kid_e56_n0188", "손으로 막대자석을 코일 속에서 움직이면 전기가 생기는 장치를 무엇이라 할까요?"))
        assertTrue(ENERGY_DEVICES.all { it.key.isNotBlank() && it.input != it.output })
    }

    @Test
    fun separationSaturationSeesawFriction() {
        assertEquals(SimSpec.Separation("철가루와 모래"), SimRegistry.specFor("kid_e_che_0008", "x"))
        assertEquals(SimSpec.Separation("소금물"), SimRegistry.specFor("kid_e_che_0023", "x"))
        assertEquals(SimSpec.Saturation, SimRegistry.specFor("kid_l_che_0001", "x"))
        assertEquals(SimSpec.Seesaw, SimRegistry.specFor("kid_e34_n0004", "x"))
        assertEquals(SimSpec.Friction, SimRegistry.specFor("kid_l_phy_0017", "x"))
        assertTrue(MIXTURES.all { m -> m.steps.flatMap { it.takes + it.vanishes }.all { it in m.parts.indices } })
        assertTrue(MIXTURES.all { m -> m.steps.isNotEmpty() && m.steps.any { it.takes.isNotEmpty() } })
        assertTrue(saturationLimit(true, true) > saturationLimit(true, false))
        assertEquals(3 to 0, dissolvedSpoons(3, 6))
        assertEquals(6 to 2, dissolvedSpoons(8, 6))
        assertEquals(0, seesawTorque(2, 2, 1, 4))
        assertTrue(seesawTorque(3, 2, 1, 1) < 0)
        assertTrue(pullForce(6, false) > pullForce(1, false))
        assertTrue(pullForce(2, true) > pullForce(2, false))
        assertTrue(rollDistance(1) > rollDistance(6))
        assertEquals(18 to 34, parseTempChange("처음 물의 온도는 18 ℃였고, 햇볕에 두었더니 34 ℃가 되었다. 오른 온도는?"))
        assertEquals(SimSpec.Thermometer(8, 30), SimRegistry.specFor("gen_inq_temp_change_0003", "처음 물의 온도는 8 ℃였고, 햇볕에 두었더니 30 ℃가 되었다. 오른 온도는?"))
        assertEquals("오른 온도 = 나중 온도 − 처음 온도 = 34 − 18 = 16 ℃", tempRiseText(18, 34))
        assertEquals(SimSpec.MagnetPole(false), SimRegistry.specFor("kid_e34_n0126", "x"))
        assertEquals(SimSpec.MagnetPole(true), SimRegistry.specFor("kid_l_phy_0028", "x"))
        assertEquals(SimSpec.GermCond, SimRegistry.specFor("kid_e_bio_0002", "x"))
        assertTrue(missingConditions(true, true, true).isEmpty())
        assertEquals(SimSpec.Cloud, SimRegistry.specFor("kid_p_ear_0052", "x"))
        assertEquals(SimSpec.Volcano, SimRegistry.specFor("kid_l_ear_0023", "x"))
        assertEquals(SimSpec.VolcanoModel, SimRegistry.specFor("kid_l_ear_0064", "x"))
        assertEquals(SimSpec.Quake, SimRegistry.specFor("kid_e_ear_0068", "x"))
        assertTrue(cloudForms(true, true) && !cloudForms(false, true) && !cloudForms(true, false))
        assertEquals(1f, magmaLevel(SHAKES_TO_ERUPT))
        assertTrue(towerCollapses(2) && !towerCollapses(1))
        assertEquals(SimSpec.Rocks("현무암"), SimRegistry.specFor("fact_l_ear_0006", "x"))
        assertEquals(SimSpec.Rocks("역암"), SimRegistry.specFor("kid_l_ear_0104", "x"))
        assertEquals("화성암", rockFor("화강암").kind)
        assertEquals("퇴적암", rockFor("사암").kind)
        assertTrue(rockFor("역암").grain > rockFor("사암").grain && rockFor("사암").grain > rockFor("이암").grain)
        assertEquals("화강암", rockFor("없는돌").key)
        assertEquals(SimSpec.Dew, SimRegistry.specFor("kid_l_ear_0048", "x"))
        assertEquals(SimSpec.Strata(false), SimRegistry.specFor("kid_e_ear_0022", "x"))
        assertEquals(SimSpec.Strata(true), SimRegistry.specFor("kid_l_ear_0062", "x"))
        assertEquals(SimSpec.Electromagnet, SimRegistry.specFor("kid_l_phy_0006", "x"))
        assertEquals(SimSpec.FoodChain, SimRegistry.specFor("kid_l_bio_0004", "x"))
        assertEquals(SimSpec.Combustion, SimRegistry.specFor("kid_l_che_0016", "x"))
        assertEquals(SimSpec.Photosynthesis, SimRegistry.specFor("kid_l_bio_0007", "x"))
        assertEquals(SimSpec.Prism, SimRegistry.specFor("kid_e_phy_0026", "x"))
        assertEquals(SimSpec.Echo, SimRegistry.specFor("kid_l_phy_0062", "x"))
        assertEquals(SimSpec.Breath, SimRegistry.specFor("kid_l_bio_0076", "x"))
        assertTrue(echoHeard(ECHO_PLACES[0]) && !echoHeard(ECHO_PLACES[1]) && !echoHeard(ECHO_PLACES[2]))
        assertTrue(breathsPerMinute(true) > breathsPerMinute(false))
        assertEquals(7, RAINBOW_COLORS.size)
        assertEquals(SimSpec.Pulse, SimRegistry.specFor("kid_e_bio_0019", "x"))
        assertEquals(SimSpec.State, SimRegistry.specFor("kid_e_che_0005", "x"))
        assertEquals(SimSpec.Air("bottle"), SimRegistry.specFor("kid_e_phy_0082", "x"))
        assertTrue(pulsePerMinute(true) > pulsePerMinute(false))
        assertEquals(SimSpec.Filings, SimRegistry.specFor("kid_l_phy_0027", "x"))
        assertEquals(SimSpec.Celery, SimRegistry.specFor("kid_e34_n0028", "x"))
        assertEquals(SimSpec.Freeze, SimRegistry.specFor("kid_e_che_0048", "x"))
        assertEquals(SimSpec.MeltMass, SimRegistry.specFor("kid_e_che_0044", "x"))
        assertEquals(SimSpec.WaterAbsorb("비닐", "천"), SimRegistry.specFor("kid_e_che_0055", "x"))
        assertEquals(SimSpec.Friction, SimRegistry.specFor("kid_e56_n0186", "x"))
        assertEquals(1, absorbAnswer("알루미늄 호일", "종이"))
        assertEquals(SimSpec.Fall(false), SimRegistry.specFor("kid_e_phy_0059", "x"))
        assertEquals(SimSpec.Fall(true), SimRegistry.specFor("kid_e_phy_0077", "x"))
        assertEquals(SimSpec.Tilt(true), SimRegistry.specFor("kid_l_ear_0055", "x"))
        assertEquals(SimSpec.Tilt(false), SimRegistry.specFor("kid_l_ear_0091", "x"))
        assertEquals(SimSpec.Separation("모래와 물"), SimRegistry.specFor("kid_e56_n0091", "x"))
        assertEquals(SimSpec.Separation("소금과 모래"), SimRegistry.specFor("kid_e56_n0098", "x"))
        assertEquals(0, seasonAt(0f))
        assertEquals(3, seasonAt(-1f))
        assertTrue(bounceHeight(true) > bounceHeight(false))
        assertTrue(fallDuration(false, true) < fallDuration(false, false))
        assertEquals(2, absorbAnswer("비닐", "알루미늄 호일"))
        assertEquals(SimSpec.Air("yeast"), SimRegistry.specFor("kid_e_bio_0101", "x"))
        assertEquals(SimSpec.Cloud, SimRegistry.specFor("kid_l_ear_0029", "x"))
        assertEquals("융해 (얼음이 녹아 물이 돼요)", stateChangeName(0, 1))
        assertTrue(pistonTravel(true) > pistonTravel(false))
        assertTrue(balloonSize(true) > balloonSize(false))
        assertEquals(0, clipCount(50, 3, false))
        assertTrue(clipCount(50, 2, true) > clipCount(10, 2, true))
        assertTrue(burnMissing(true, false, true) == listOf("산소"))
        assertTrue(burnMissing(true, true, true).isEmpty())
        assertTrue(photoMissing(false, true, true) == listOf("빛"))
        assertTrue(foodRemovedText(2).contains("뱀"))
        assertEquals("dew", dewKind(true, false))
        assertEquals("frost", dewKind(true, true))
        assertEquals("none", dewKind(false, false))
        assertTrue(hardenText(listOf(0, 1), 1).contains("화석"))
        assertTrue(layerOrderText(3).contains("아래층이 먼저"))
        assertEquals(listOf("물", "공기"), missingConditions(false, true, false))
    }

    @Test
    fun reviewFixes16() {
        // 젖은 모래 압축 문항은 '눌러 굳히기' 예상 질문으로
        assertEquals(SimSpec.StrataPress, SimRegistry.specFor("kid_l_ear_0060", "x"))
        assertEquals(SimSpec.Strata(false), SimRegistry.specFor("kid_l_ear_0061", "x"))
        // 소금물 거르기 문항은 소금물 분리로 (거름종이를 그대로 통과)
        assertEquals(SimSpec.Separation("소금물"), SimRegistry.specFor("kid_l_che_0080", "x"))
        assertTrue(mixtureFor("소금물").steps.first().text.contains("통과"))
        // 위험한 실험만 어른과 함께 안내
        assertNotNull(adultWarning(SimSpec.Candle(CandleMode.SINGLE)))
        assertNotNull(adultWarning(SimSpec.Lens(LensMode.FOCUS)))
        assertNull(adultWarning(SimSpec.Lens(LensMode.MAGNIFY)))
        assertNull(adultWarning(SimSpec.Moon))
        // 실험 화면을 3초 넘게 해 봐야 실험실 ✓
        assertTrue(!labShouldMarkDone(0L, 10_000L))
        assertTrue(!labShouldMarkDone(1_000L, 2_000L))
        assertTrue(labShouldMarkDone(1_000L, 5_000L))
        // 에너지 예상 질문은 문제의 기구로 묻고, 정답 보기는 하나뿐
        val e = energyPrediction("태양 전지")
        assertTrue(e.question.contains("태양 전지"))
        assertEquals("전기 에너지", e.options[e.correctIndex])
        assertEquals(e.options.size, e.options.distinct().size)
        ENERGY_DEVICES.forEach { d ->
            val p = energyPrediction(d.key)
            assertEquals(d.output, p.options[p.correctIndex])
            assertTrue(p.options.size >= 2)
        }
        // 모든 예상 질문의 정답 번호가 보기 범위 안
        listOf<SimSpec>(SimSpec.StrataPress, SimSpec.Volcano, SimSpec.Candle(CandleMode.SMALL_AND_BIG)).forEach {
            val p = predictionFor(it)
            assertTrue(p.correctIndex in p.options.indices)
        }
    }
}
