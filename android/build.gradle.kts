// build.gradle.kts (Project Level)

// ✅✅✅ 'plugins' 블록을 사용하여 최신 방식으로 플러그인을 관리합니다. ✅✅✅
plugins {
    // 안드로이드 앱 빌드 도구의 버전
    id("com.android.application") version "8.4.2" apply false
    // 코틀린 안드로이드 플러그인의 버전
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    // KSP (코드 생성 도구) 플러그인의 버전 (코틀린 버전과 일치시켜야 합니다)
    id("com.google.devtools.ksp") version "1.9.24-1.0.20" apply false
    // ✅✅✅ Navigation Safe Args 플러그인의 버전을 여기에 선언합니다. ✅✅✅
    id("androidx.navigation.safeargs.kotlin") version "2.7.7" apply false
}
