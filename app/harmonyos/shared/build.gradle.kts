plugins {
    alias(libs.plugins.kotlinMultiplatform)
    // @Page 等注解由 core-ksp 处理, 生成页面入口 (含 kotlin.root.initKuikly)
    alias(libs.plugins.ksp)
}

// 主项目 core 源码目录 (源码级共享, 只读引用, 不碰主项目构建/版本)
// rootProject 在 app/harmonyos → 上溯两级到仓库根 → core/src/commonMain
val coreSrcDir = rootProject.projectDir.parentFile.parentFile.resolve("core/src/commonMain/kotlin")

kotlin {
    // KBA-010 定制工具链内置 ohosArm64 target (官方 Kotlin 不支持鸿蒙)
    // 产物: shared/build/bin/ohosArm64/debugShared/libshared.so + libshared_api.h
    ohosArm64 {
        binaries.sharedLib("shared") {
            freeCompilerArgs += "-Xadd-light-debug=enable"
            linkerOpts += "--build-id=sha1"
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(coreSrcDir)
            dependencies {
                // 消费坐标: com.tencent.kuikly-open, 版本 = Kuikly版本-2.0.21-ohos
                implementation(libs.kuikly.core)
                implementation(libs.kuikly.core.annotations)
                implementation(libs.kuikly.compose)
            }
        }
    }
}

// Kuikly 要求 JDK 17: 用 JAVA_HOME=JDK17 跑 Gradle 即可 (native-only 工程无 JVM target)。

// @Page 注解由 core-ksp 处理 (参考官方模板 MyApplication/shared/build.ohos.gradle.kts):
//   - ksp arg(pageName=...) 传给 KSP, 用于生成默认页入口
//   - kspOhosArm64(core-ksp) 处理 @Page → 生成 kotlin.root.initKuikly 导出
ksp {
    arg("pageName", project.findProperty("pageName") as? String ?: "home")
}

dependencies {
    add("kspOhosArm64", libs.kuikly.core.ksp)
}

// 将 K/N 编译产物同步到 ohosApp, 供 hvigor 链接/打包。
// 产物不入库 (见根 .gitignore), 每次 ohosApp 构建前执行一次即可。
// 用法: cd app/harmonyos && ./gradlew :shared:syncKuiklyOhosApp
tasks.register("syncKuiklyOhosApp") {
    group = "kuikly"
    description = "拷贝 shared 产物 (libshared.so / libshared_api.h) 到 ohosApp"
    dependsOn("linkSharedDebugSharedOhosArm64")
    doLast {
        val bin = layout.buildDirectory.dir("bin/ohosArm64/sharedDebugShared").get().asFile
        val ohosApp = rootProject.projectDir.resolve("ohosApp")
        copy {
            from(bin.resolve("libshared.so"))
            into(ohosApp.resolve("entry/libs/arm64-v8a"))
        }
        copy {
            from(bin.resolve("libshared_api.h"))
            into(ohosApp.resolve("entry/src/main/cpp"))
        }
        logger.lifecycle("已同步 Kuikly 产物到 ohosApp/entry")
    }
}
