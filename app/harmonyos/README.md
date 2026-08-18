# harmonyos — 鸿蒙端 spike(Kuikly,独立构建)

> 状态:✅ **冒烟编译通过** (2026-08-18, 11m56s)。KBA-010 在本机产出鸿蒙 `libshared.so`。
> 工具链/坐标/架构全部对照官方确认。

## 目的

验证「主项目版本栈不动 + 鸿蒙端独立构建」的可行性:
- 主项目 (仓库根 `../..`) 的 Kotlin 2.4.10 / CMP 1.11.1 / JDK 21 **零改动**;
- 鸿蒙端用独立 Gradle + Kuikly KN 工具链 (Kotlin **2.0.21-KBA-010**, JDK 17);
- 共享方式 = **源码级共享**: `shared` 模块 `srcDir` 引用主项目 `core/src/commonMain`(纯 Kotlin, 已验证零依赖)。

## 已验证的事实(2026-08-18, 全部对照官方文档/仓库/制品库)

| 项 | 结论 | 证据 |
|---|---|---|
| Kuikly 最新版 | **2.21.0** (2026-06-02) | 官方 changelog `kuikly.tds.qq.com/ChangeLog/changelog.html` |
| 鸿蒙 Kotlin 工具链 | `2.0.21-KBA-004` / `2.0.21-KBA-010`, **KBA-010 支持 Mac/Win/Linux** | 官方《鸿蒙平台开发方式》`/DevGuide/harmony-dev.html` |
| KBA-010 可从腾讯 maven 拉取 | ✅ (KGP/stdlib 均 200) | `mirrors.tencent.com/nexus/.../org/jetbrains/kotlin/kotlin-gradle-plugin/2.0.21-KBA-010/` |
| 消费坐标 group | `com.tencent.kuikly-open` | 官方 dev-guide |
| 消费坐标版本 | `KUIKLY_VERSION-2.0.21-ohos` | 官方 dev-guide, 四构件均 200 确认 |
| ohpm 渲染器 | `@kuikly-open/render` (版本 = Kuikly 版本) | 官方《鸿蒙工程接入》`/QuickStart/harmony.html` |
| 编译命令 | `./gradlew :shared:linkDebugSharedOhosArm64` | 官方 dev-guide |
| 产物位置 | `shared/build/bin/ohosArm64/debugShared/` (libshared.so + libshared_api.h) | 官方 dev-guide |
| 本机工具链 | JDK 17 ✅ / DevEco 6.0.1 ✅ / OHOS SDK+LLVM ✅ | 本机检测 |
| KMP 侧 maven 源 | 2.5.0+ 必须加 `https://mirrors.tencent.com/nexus/repository/maven-tencent/` | 官方 KMP 接入页 |

## 结构

```text
harmonyos/
├── gradlew / gradle/wrapper/    # Gradle 7.6.3 (官方版本; 主项目 9.1.0 与 KBA 不兼容)
├── settings.gradle.kts          # 独立构建, 只 include :shared (对应官方"方式1: Ohos单独配置编译链")
├── gradle.properties            # JDK17 / KN experimental 内存模型
├── gradle/libs.versions.toml    # Kotlin 2.0.21-KBA-010 + Kuikly 2.21.0 消费坐标
├── shared/                      # KMP 模块: ohosArm64 → libshared.so + 源码引用主项目 core
└── ohosApp/                     # DevEco 鸿蒙壳工程 (hvigor + oh-package)
    ├── .npmrc                   # registry=https://registry.npmjs.org/
    ├── build-profile.json5      # compatibleSdk 5.0.0(12)
    ├── hvigorfile.ts
    ├── entry/
    │   ├── build-profile.json5  # 预留 externalNativeOptions (NAPI C++)
    │   ├── oh-package.json5     # @kuikly-open/render: 2.21.0
    │   └── hvigorfile.ts        # 预留 kuikly-ohos-compile-plugin
    └── hvigor/hvigor-config.json5
```

## 冒烟编译 ✅

```bash
cd harmonyos
JAVA_HOME=$(/usr/libexec/java_home -v 17) \
OHOS_SDK_HOME=/Applications/DevEco-Studio.app/Contents/sdk/default/openharmony \
./gradlew :shared:linkDebugSharedOhosArm64
```

**2026-08-18 结果: BUILD SUCCESSFUL (11m56s)**。
产物 `shared/build/bin/ohosArm64/sharedDebugShared/`:
- `libshared.so` — 13M, ELF ARM aarch64 (鸿蒙 ABI), 含调试信息
- `libshared_api.h` — 导出 `libshared_symbols()` (官方 NAPI 入口所调)

**过程中修的两个坑**:
1. `settings.gradle.kts`: 不能写 Gradle 8+ 的 `includeGroupAndSubgroups` (Gradle 7.6.3 无此 API) → 照官方 settings 去掉 mavenContent 块;
2. `shared/build.gradle.kts`: native-only 工程无 JVM target, `kotlin.compilerOptions { jvmTarget }` 报 Unresolved reference → 删掉 (JDK 17 靠 JAVA_HOME 满足)。

依赖解析也顺带验证了: `com.tencent.kuikly-open:core/core-annotations/compose:2.21.0-2.0.21-ohos` 全部从腾讯 maven 拉取成功。

## 鸿蒙接入完整流程(官方文档摘录)

1. **KMP 侧**: `shared` 模块声明 `ohosArm64 { binaries.sharedLib("shared") }`, 加
   `com.tencent.kuikly-open:core/core-annotations/compose:<ver>-2.0.21-ohos` 依赖;
   写 `@Page("xxx")` 页面 (用 Kuikly Compose DSL), 加 `core-ksp` 到 `kspOhosArm64`。
2. **编译产物**: `linkOhosArm64` → `libshared.so` + `libshared_api.h`。
3. **拷贝**: so → `entry/libs/arm64-v8a/`, header → `entry/src/main/cpp/`。
4. **NAPI**: `entry/src/main/cpp/CMakeLists.txt` 里 `add_library(kuikly_render ALIAS render::kuikly)` +
   IMPORTED `kuikly_shared` → `libshared.so`; `napi_init.cpp` 写 `InitKuikly` 调
   `libshared_symbols()->kotlin.root.initKuikly()` (官方模板直接给)。
5. **ArkTS**: `kuikly/MyNativeManager.ets` (继承 `KuiklyNativeManager.loadNative` → `Napi.initKuikly`)、
   `kuikly/KuiklyViewDelegate.ets`、适配器 (日志/路由必做, 图片/字体/PAG 选做)、
   `pages/Index.ets` 里放 `Kuikly({ pageName, pageData, delegate, nativeManager, ... })` 组件。
6. **联动 (可选)**: `kuikly-ohos-compile-plugin` (npm, latest=`0.0.1-alpha.7`) 在 DevEco 构建时自动
   编译+拷贝产物。需 `local.properties` 配 `kuikly.projectPath` / `kuikly.moduleName` /
   `kuikly.ohosGradleSettings`。
7. **签名**: DevEco → File → Project Structure → Signing Configs (真机/模拟器必须)。

## 隔离保证

- 主项目 `settings.gradle.kts` 未 `include` harmonyos → 根构建完全不感知本目录;
- 本目录所有构建产物 (build/, .hvigor, oh_modules, gradle wrapper 的 .gradle) 已 gitignore;
- 唯一跨目录依赖 = `core/src/commonMain` 源码 (只读引用)。

## 风险

- Kuikly KN 编译慢、内存大 (官方 demo 给 5G 堆; 生产建议更大);
- 双工具链编译同一份源码 → 主项目 CI 与鸿蒙 CI 需分开跑;
- `sharedLogic`/`sharedUI` 是 CMP/JS 的, **不能**源码共享到鸿蒙 (鸿蒙侧用 Kuikly DSL 重新写 UI);
- Kuikly 2.x 版本迭代快, 坐标后缀 (`-2.0.21-ohos`) 与 Kotlin-KBA 版本强绑定, 升级须三端同步。

## 下一步

- [x] 冒烟编译绿 → `libshared.so` 产出 ✅ (2026-08-18)
- [ ] 加 `@Page` TestPage + 启用 `core-ksp` → 编译带 Kuikly DSL 的产物
- [ ] 补 NAPI 胶水 (CMakeLists / napi_init.cpp / MyNativeManager / 适配器)
- [ ] DevEco 打开 ohosApp, ohpm install, 签名, 真机/模拟器跑通
- [ ] 接入 `kuikly-ohos-compile-plugin` 自动化
