package com.gwahakbot.app.data

import java.util.Random

// 가상 친구 이름 앞말을 섞는 무작위 값을 만든다. 설치할 때 한 번만 만들고 그 뒤로 바꾸지 않는다.
// 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험에서 바로 확인할 수 있다.
fun newFriendSeed(random: Random = Random()): String = String.format("%08x", random.nextInt())
