// 鸿蒙端独立构建。与主项目 (根 settings.gradle.kts) 完全隔离:
// 自己的 Gradle (7.6.3)、Kotlin 工具链 (Kuikly KN 2.0.21-KBA)、JDK 17。
// 唯一共享方式: shared 模块 srcDir 引用 ../../core/src/commonMain 源码。
// 对应官方 "方式1: Ohos单独配置编译链" (settings.ohos.gradle.kts 的独立形态)。
pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
        // Kuikly 2.5.0+ 必配 (Tencent maven 源)
        maven { url = uri("https://mirrors.tencent.com/nexus/repository/maven-tencent/") }
        maven { url = uri("https://mirrors.tencent.com/nexus/repository/gradle-plugins/") }
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google()
        gradlePluginPortal()
        mavenCentral()
        maven { url = uri("https://mirrors.tencent.com/nexus/repository/maven-tencent/") }
    }
}

rootProject.name = "letsgo-harmonyos"

include(":shared")
