pluginManagement {
    repositories {google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        // 안드로이드 그래들 플러그인 버전
        id("com.android.application") version "8.4.2" apply false

        // Kotlin 플러그인 버전
        id("org.jetbrains.kotlin.android") version "1.9.24" apply false

        // KSP 플러그인 버전
        id("com.google.devtools.ksp") version "1.9.24-1.0.20" apply false

        // ✅✅✅ 이 부분이 수정되었습니다! (버전 통일 및 띄어쓰기 수정) ✅✅✅
        // Safe Args 플러그인 버전 (app/build.gradle.kts의 navVersion과 통일)
        id("androidx.navigation.safeargs.kotlin") version "2.7.7" apply false
    }
}

// 아래 내용은 기존과 동일하게 유지합니다.
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "PiggyFriends"
include(":app")
