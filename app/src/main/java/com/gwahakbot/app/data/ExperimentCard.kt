package com.gwahakbot.app.data

// 실험 카드 판단. 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.
// 실험 카드는 format이 "card"이고 method(준비물·방법·안전)가 있는 문항이다.
fun hasExperimentCard(q: Question): Boolean =
    q.format == "card" && q.method != null && q.method.steps.isNotEmpty()

/** 직접 해 보는 실험이 아니라 눈으로만 보는 카드인지(hands_on=false). */
fun isLookOnly(q: Question): Boolean = hasExperimentCard(q) && !q.handsOn

/** 카드 위에 '어른과 함께'를 띄울지. */
fun needsAdult(q: Question): Boolean = hasExperimentCard(q) && q.adultNeeded
