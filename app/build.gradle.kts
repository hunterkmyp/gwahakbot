import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Date
import java.util.Properties
import javax.imageio.ImageIO

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

// 빌드 결과(build 폴더)를 프로젝트 밖으로 옮긴다. D:\Data 폴더를 백업·검사 프로그램이 붙잡아
// 'Unable to delete directory'가 반복되는 것을 피하기 위해서다. 소스 코드와 데이터는 그대로 프로젝트 안에 있다.
layout.buildDirectory.set(file("D:/gwahak_build/app"))

// 출시용 서명: 키와 비밀번호는 저장소 밖(D:/Data/Bot/Gwahak2/keys/keystore.properties)에 둔다.
// 파일이 없으면 release 빌드는 서명 없이 만들어진다(디버그 빌드에는 영향 없음).
val keyPropsFile = File("D:/Data/Bot/Gwahak2/keys/keystore.properties")
val keyProps = Properties()
if (keyPropsFile.exists()) keyPropsFile.inputStream().use { keyProps.load(it) }

// 질문하기(궁금해요) 서버 주소와 접속 키: 저장소 밖(D:/Data/Bot/Gwahak2/keys/ask.properties)에 둔다.
// 파일 내용 예)  url=https://서버이름.tailnet이름.ts.net
//               key=서버 PC 중계 서버가 처음 켜질 때 보여 준 키
// 파일이 없으면 빈 값이 들어가고, 앱에 '궁금해요' 버튼이 나오지 않는다(나머지 기능은 그대로).
val askPropsFile = File("D:/Data/Bot/Gwahak2/keys/ask.properties")
val askProps = Properties()
if (askPropsFile.exists()) askPropsFile.inputStream().use { askProps.load(it) }
fun askValue(name: String): String =
    (askProps.getProperty(name) ?: "").trim().replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.gwahakbot.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.labbean.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 4
        versionName = "0.1.3"
        buildConfigField("String", "ASK_URL", "\"${askValue("url")}\"")
        buildConfigField("String", "ASK_KEY", "\"${askValue("key")}\"")
    }

    signingConfigs {
        if (keyProps.getProperty("storeFile") != null) {
            create("release") {
                storeFile = file(keyProps.getProperty("storeFile"))
                storePassword = keyProps.getProperty("storePassword")
                keyAlias = keyProps.getProperty("keyAlias")
                keyPassword = keyProps.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        // 개발용 빌드는 패키지 이름을 달리해 Play에서 받은 테스트 버전과 한 폰에 같이 설치된다.
        getByName("debug") {
            applicationIdSuffix = ".dev"
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// Room 스키마 파일을 app/schemas 에 남긴다. 표를 바꿀 때 마이그레이션을 검사하려면 필요하다.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// 데이터 원본(루트 data 폴더)을 앱 assets로 복사한다. 앱 코드에서 데이터를 고치지 않는다.
val copyGameData = tasks.register<Copy>("copyGameData") {
    from(rootProject.file("data")) {
        include("app_config.json", "characters.json", "dialogue.json", "curriculum_map.json", "questions/*.json",
            "en/ui_strings.json", "en/dict/*.json", "en/app_config.json", "en/characters.json", "en/curriculum_map.json")
    }
    into(layout.projectDirectory.dir("src/main/assets/data"))
}

// 문항 그림(question_images.zip)을 빌드 때 assets/question_images 로 풀어 넣는다. 그림 파일은 zip 하나로 관리한다.
val unpackQuestionImages = tasks.register<Copy>("unpackQuestionImages") {
    val zip = rootProject.file("tools/question_images.zip")
    onlyIf { zip.exists() }
    from(zipTree(zip))
    into(layout.projectDirectory.dir("src/main/assets"))
}

tasks.named("preBuild") {
    dependsOn(copyGameData)
    dependsOn(unpackQuestionImages)
}

// 우주 도감 사진: space_manifest.json 목록대로 NASA 이미지 라이브러리(공개 자료)에서 사진을 내려받아
// src/main/assets/space/<key>.jpg 로 저장한다. 이미 있는 사진은 건너뛰고, 인터넷이 안 되거나 실패해도 빌드는 멈추지 않는다
// (사진이 없는 카드는 앱에서 이모지 그림으로 보인다). 출처는 assets/space/credits.json 에 남긴다.
val fetchSpaceImages = tasks.register("fetchSpaceImages") {
    doLast {
        val manifest = rootProject.file("space_manifest.json")
        if (!manifest.exists()) return@doLast
        val outDir = file("src/main/assets/space")
        outDir.mkdirs()
        val creditsFile = File(outDir, "credits.json")
        val slurper = groovy.json.JsonSlurper()
        @Suppress("UNCHECKED_CAST")
        val items = slurper.parseText(manifest.readText()) as List<Map<String, Any?>>
        val credits = LinkedHashMap<String, Any?>()
        if (creditsFile.exists()) {
            try {
                @Suppress("UNCHECKED_CAST")
                credits.putAll(slurper.parseText(creditsFile.readText()) as Map<String, Any?>)
            } catch (e: Exception) { }
        }
        fun get(url: String): ByteArray {
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 10000
            c.readTimeout = 25000
            c.setRequestProperty("User-Agent", "gwahakbot-build")
            c.instanceFollowRedirects = true
            return c.inputStream.use { it.readBytes() }
        }
        var netFails = 0
        fun saveJpg(bytes: ByteArray, dest: File): Boolean {
            val img = ImageIO.read(ByteArrayInputStream(bytes)) ?: return false
            val w = minOf(img.width, 900)
            val h = img.height * w / img.width
            val rgb = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
            val g = rgb.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.drawImage(img, 0, 0, w, h, null)
            g.dispose()
            return ImageIO.write(rgb, "jpg", dest)
        }
        val candidates = StringBuilder()
        for (entry in items) {
            if (netFails >= 2) break
            val key = entry["key"] as String
            val dest = File(outDir, "$key.jpg")
            // "urls"가 있으면 그 주소에서 직접 받는다(검색보다 우선). 지금 사진이 그 주소에서 온 것이 아니면 다시 받는다.
            @Suppress("UNCHECKED_CAST")
            val urls = (entry["urls"] as? List<String>)
            if (urls != null) {
                val cur = (credits[key] as? Map<*, *>)?.get("url")
                if (dest.exists() && urls.any { it == cur }) continue
                for (u in urls) {
                    try {
                        if (saveJpg(get(u), dest)) {
                            credits[key] = mapOf(
                                "credit" to ((entry["credit"] as? String) ?: "NASA"),
                                "title" to entry["title"], "nasa_id" to entry["nasa_id"], "url" to u
                            )
                            break
                        }
                    } catch (e: Exception) {
                        println("fetchSpaceImages: $key 주소 실패 - $u - ${e.message}")
                        candidates.append("ERR-URL $key $u ${e}\n")
                    }
                }
                continue
            }
            val wantList = entry["list"] == true
            val explicitId = entry["nasa_id"] as? String
            if (dest.exists() && !wantList && entry["force"] != true) continue
            try {
                val q = entry["q"] as String
                val must = ((entry["must"] as? String) ?: "").lowercase()
                val searchUrl = if (explicitId != null) "https://images-api.nasa.gov/search?media_type=image&nasa_id=" + URLEncoder.encode(explicitId, "UTF-8")
                    else "https://images-api.nasa.gov/search?media_type=image&page_size=30&q=" + URLEncoder.encode(q, "UTF-8")
                @Suppress("UNCHECKED_CAST")
                val res = slurper.parseText(String(get(searchUrl), Charsets.UTF_8)) as Map<String, Any?>
                @Suppress("UNCHECKED_CAST")
                val list = ((res["collection"] as Map<String, Any?>)["items"] as List<Map<String, Any?>>)
                fun dataOf(i: Map<String, Any?>): Map<String, Any?> {
                    @Suppress("UNCHECKED_CAST")
                    return (i["data"] as List<Map<String, Any?>>)[0]
                }
                val nasa = list.filter { (explicitId != null || dataOf(it)["center"] != null) && (it["links"] as? List<*>)?.isNotEmpty() == true }
                if (wantList) {
                    candidates.append("== $key ($q)\n")
                    nasa.take(15).forEach { c -> candidates.append("${dataOf(c)["nasa_id"]} | ${dataOf(c)["center"]} | ${dataOf(c)["title"]}\n") }
                    if (explicitId == null) continue
                }
                val chosen = (if (explicitId != null) nasa.firstOrNull() else null) ?: nasa.firstOrNull { must.isNotEmpty() && ((dataOf(it)["title"] as? String) ?: "").lowercase().contains(must) }
                    ?: nasa.firstOrNull { must.isNotEmpty() && ((dataOf(it)["description"] as? String) ?: "").lowercase().contains(must) }
                    ?: continue
                @Suppress("UNCHECKED_CAST")
                val href = ((chosen["links"] as List<Map<String, Any?>>)[0]["href"] as String).replace(" ", "%20")
                val bytes = try { get(href.replace("~thumb", "~medium")) } catch (e: Exception) { get(href) }
                var img = ImageIO.read(ByteArrayInputStream(bytes)) ?: continue
                if (img.width > 900) {
                    val h = img.height * 900 / img.width
                    val scaled = BufferedImage(900, h, BufferedImage.TYPE_INT_RGB)
                    val g = scaled.createGraphics()
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
                    g.drawImage(img, 0, 0, 900, h, null)
                    g.dispose()
                    img = scaled
                } else {
                    val rgb = BufferedImage(img.width, img.height, BufferedImage.TYPE_INT_RGB)
                    val g = rgb.createGraphics(); g.drawImage(img, 0, 0, null); g.dispose()
                    img = rgb
                }
                ImageIO.write(img, "jpg", dest)
                val d = dataOf(chosen)
                credits[key] = mapOf(
                    "credit" to ((d["secondary_creator"] as? String) ?: "NASA/${d["center"]}"),
                    "title" to d["title"], "nasa_id" to d["nasa_id"], "center" to d["center"]
                )
                netFails = 0
            } catch (e: IOException) {
                netFails++
                println("fetchSpaceImages: $key 실패 - ${e.message}"); candidates.append("ERR-IO $key ${e}\n")
            } catch (e: Exception) {
                println("fetchSpaceImages: $key 건너뜀 - ${e.message}"); candidates.append("ERR $key ${e}\n")
            }
        }
        if (candidates.isNotEmpty()) rootProject.file("space_candidates.txt").writeText(candidates.toString())
        creditsFile.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(credits)))
        val prevDir = rootProject.file("space_preview")
        prevDir.mkdirs()
        val copyLog = StringBuilder()
        outDir.listFiles()?.forEach { f ->
            try { f.copyTo(File(prevDir, f.name), true) } catch (e: Exception) { copyLog.append("COPYERR ${f.name} $e\n") }
        }
        rootProject.file("space_copylog.txt").writeText("done ${Date()}\n" + copyLog.toString())
    }
}

tasks.named("preBuild") {
    dependsOn(fetchSpaceImages)
}

// Windows에서 시험 결과 폴더(test-results/.../binary)를 다른 프로그램이 붙잡아 'Unable to delete directory'가 반복된다.
// 실행할 때마다 새 이름의 폴더에 결과를 쓰면 예전 폴더를 지울 일이 없다. (오래된 폴더는 build 폴더를 지울 때 같이 사라진다.)
tasks.withType<Test>().configureEach {
    binaryResultsDirectory.set(layout.buildDirectory.dir("test-binary/${System.currentTimeMillis()}"))
    // 프로젝트 폴더에 run_all_tests.flag 파일이 있으면, 어떤 시험 하나를 실행해도 시험 전체를 돌린다(클릭 한 번으로 전체 확인용).
    if (rootProject.file("run_all_tests.flag").exists()) {
        doFirst {
            val testFilter = filter
            val names = testFilter.javaClass.methods.map { it.name }.filter { it.contains("Pattern") }.sorted()
            val result = try {
                testFilter.javaClass.methods
                    .firstOrNull { it.name == "setCommandLineIncludePatterns" }
                    ?.invoke(testFilter, emptyList<String>())
                "ok"
            } catch (e: Throwable) {
                "error: $e"
            }
            rootProject.file("filter_debug.txt").writeText("class=${testFilter.javaClass.name}\nmethods=$names\nresult=$result\n")
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.navigation:navigation-compose:2.8.2")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Room 2.7부터 새 KSP(KSP2)를 지원한다. 이 프로젝트의 KSP 2.3.x에는 2.6.x 코드 생성기가 맞지 않는다.
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
