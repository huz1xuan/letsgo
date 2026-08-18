# 项目架构总览

> 跨版本持续有效的工程结构与模块职责。当前反映 2026-08 初始化工程基线；随着模块演进，本文档同步更新，具体技术选型与理由见各版本 `tech` 文档。

## 一、架构图

### 渲染图（Mermaid）

```mermaid
flowchart TB
    subgraph Clients["客户端"]
        Android["Android App<br/>(androidApp)"]
        Desktop["Desktop App<br/>(desktopApp)"]
        iOS["iOS App<br/>(iosApp, Xcode)"]
        Web["Web<br/>(webApp, React)"]
        Harmony["HarmonyOS App<br/>(app/harmonyos, Kuikly)"]
    end

    subgraph Shared["共享层"]
        UI["sharedUI<br/>Compose Multiplatform UI"]
        Logic["sharedLogic<br/>平台能力 + 业务逻辑"]
        Core["core<br/>领域模型 / 通用逻辑"]
    end

    subgraph Server["服务端"]
        ServerApp["server<br/>Ktor + Netty"]
    end

    Android --> UI
    Desktop --> UI
    iOS --> UI
    UI --> Logic
    Logic --> Core
    Web -->|"JS 产物 + TypeScript 声明"| Logic
    Harmony -->|"源码共享 core/src/commonMain<br/>+ NAPI 桥接"| Core
    ServerApp --> Core
```

### 终端 ASCII 版

```text
┌────────────────────┐   ┌────────────────────┐   ┌────────────────────┐   ┌────────────────────┐   ┌──────────────────────────┐
│    Android App     │   │   Desktop App      │   │   iOS App          │   │   Web (React)      │   │   HarmonyOS App         │
│   app/androidApp   │   │   app/desktopApp   │   │   app/iosApp       │   │   app/webApp       │   │   app/harmonyos (独立)  │
│   CMP @Android     │   │   compose.desktop  │   │   CMP @iOS         │   │   Vite + TS        │   │   Kuikly 渲染栈         │
└─────────┬──────────┘   └─────────┬──────────┘   └─────────┬──────────┘   └─────────┬──────────┘   └──────────┬───────────────┘
          │                        │                        │                       │ NPM workspace /          │ NAPI 桥接
          │                        │                        │                       │ JS 库 + .d.ts             │ (libshared.so initKuikly)
          └────────────┬───────────┴────────────────────────┘                       │                           │
                       ▼                                                             ▼                           ▼
              ┌────────────────────┐                                        ┌────────────────┐        ┌─────────────────────┐
              │  sharedUI (CMP UI) │                                        │   sharedLogic  │        │  core/src/commonMain │
              │  app/sharedUI      │──────────────────────────────────────▶│   app/sharedLogic│◀───────│  (源码共享, 只读)    │
              └────────────────────┘                                        └───────┬────────┘        └─────────────────────┘
                                                                                     │ api
                                                                                     ▼
                                                                             ┌──────────────┐         ┌─────────────────────┐
                                                                             │   core       │◀────────│  server (Ktor)       │
                                                                             │  :core       │         │  业务 API + 数据层    │
                                                                             └──────────────┘         └─────────────────────┘
```

## 二、模块职责

| 模块 | 类型 | 目标平台 | 职责 | 上游依赖 |
|---|---|---|---|---|
| `:core` | KMP 库 | android / jvm / js / ios | 领域模型、通用逻辑、平台无关纯逻辑 | 无（依赖最少的一层） |
| `:app:sharedLogic` | KMP 库 | android / jvm / js / ios | 平台能力抽象（expect/actual）、可共享业务逻辑；产出 JS 库 + TypeScript 声明供 Web 消费 | `api(:core)` |
| `:app:sharedUI` | Compose Multiplatform 库 | android / jvm / ios | 共享 UI 层，CMP 组件与页面编排 | `api(:app:sharedLogic)` |
| `:app:androidApp` | Android 应用 | android | 平台入口与生命周期，装配共享 UI | `:app:sharedUI` |
| `:app:desktopApp` | JVM 桌面应用 | jvm | compose.desktop 入口与打包（dmg/msi/deb） | `:app:sharedUI` |
| `:app:iosApp` | Xcode 工程 | ios | Swift 入口，消费 `SharedUI.framework` | SharedUI.framework |
| `:app:webApp` | Web 前端 | 浏览器 | React + Vite + TS，消费 sharedLogic 的 JS 产物 | sharedLogic JS 库 |
| `:server` | JVM 服务端 | jvm | Ktor + Netty 业务 API、鉴权、数据访问 | `:core` |
| `app/harmonyos` | 独立构建（非 Gradle 子模块） | ohosArm64 | 鸿蒙客户端，K/N + Kuikly 渲染，源码共享 `core` | `core/src/commonMain`（源码） |

### 依赖方向规则

- 依赖只允许**向下**：`应用 → sharedUI → sharedLogic → core`，`server → core`。
- `core` 不依赖任何业务模块，是整棵依赖树的根。
- `sharedLogic` 用 `api` 暴露 `core`（`api(project(":core"))`），使下游无需重复声明。
- `sharedUI` 用 `api` 暴露 `sharedLogic`。
- 反向依赖（平台模块被共享层引用）不允许出现。

## 三、源码目录约定

采用 KMP 标准 `src/<target>Main` 分层，外加两处特殊共享：

```text
core/src/commonMain/kotlin        # 纯共享逻辑
app/sharedLogic/src/
  commonMain / androidMain / iosMain / jsMain / jvmMain / webTest / ...
app/sharedUI/src/
  commonMain (composeResources 资源 + App.kt) / iosMain (MainViewController.kt) / ...
server/src/main/kotlin             # Ktor Application
app/webApp/src                    # React 前端
app/harmonyos/
  shared/src/commonMain/kotlin    # Kuikly 页面 (K/N), 通过 kotlin.srcDir 引用 core
  ohosApp/entry/src/main/ets      # ArkTS UI / 入口
  ohosApp/entry/src/main/cpp      # NAPI 桥接
```

### 鸿蒙端的源码共享方式

`app/harmonyos` 是**独立 Gradle 工程**（不在根 `settings.gradle.kts` 中，不参与主项目构建版本）。它与主项目唯一且主动的耦合，是把 `core/src/commonMain/kotlin` 作为**只读源码目录**挂进鸿蒙 `shared` 模块的 commonMain（`kotlin.srcDir(coreSrcDir)`）：

- 主项目升级 Kotlin / Compose / 任何依赖，**不影响**鸿蒙端构建（鸿蒙端持有自己的 Kotlin `2.0.21-KBA-010` + Kuikly 版本栈）；
- 鸿蒙端对 `core` 的修改**不会写回**主项目源码（源码目录只读引用）；
- 两边共享的是领域模型这类“只读的、平台无关的知识”，而非可执行框架。

## 四、跨端消费方式

| 端 | 消费的共享产物 | 桥接方式 |
|---|---|---|
| Android | `sharedUI`（KMP Android target） | Gradle 依赖 + CMP 编译进 APK |
| Desktop | `sharedUI`（jvm target） | compose.desktop 打包 |
| iOS | `SharedUI.framework`（静态库） | Xcode 工程链接 framework |
| Web | `sharedLogic` JS 库 + 生成的 `.d.ts` | npm workspace 指向 `sharedLogic/build/dist/js/developmentLibrary` |
| HarmonyOS | `core` 源码 + Kuikly 页面 | NAPI：`napi_init.cpp → libshared.so 的 initKuikly() → @Page` |

Web 的构建链（根 `package.json`）：

```text
npm run build:shared  →  ./gradlew :app:sharedLogic:jsBrowserDevelopmentLibraryDistribution
npm run build         →  build:shared && vite build (webApp)
```

## 五、版本与构建环境

主项目（`gradle/libs.versions.toml` 为唯一事实来源）：

| 组件 | 版本 |
|---|---|
| Gradle / JDK | 9.1.0 / 21 |
| Kotlin | 2.4.10 |
| AGP | 9.0.1 |
| compileSdk / targetSdk / minSdk | 36 / 36 / 24 |
| Compose Multiplatform | 1.11.1 |
| Ktor / Coroutines | 3.5.1 / 1.11.0 |

鸿蒙端（`app/harmonyos/gradle/libs.versions.toml` 独立）：

| 组件 | 版本 |
|---|---|
| Kotlin（腾讯 K/N fork） | 2.0.21-KBA-010（含 ohosArm64 target） |
| KSP | 2.0.21-1.0.27 |
| Kuikly | 2.21.0-2.0.21-ohos（`maven-tencent` 仓库） |
| ArkTS 渲染器 | `@kuikly-open/render@2.21.0` |

## 六、关键决策摘要

1. **共享层分层**：`core → sharedLogic → sharedUI` 三级，职责从“领域纯逻辑”到“平台能力抽象”再到“UI”。共享以“平台无关知识”为主，平台能力（存储、通知、生命周期）留在各平台侧。
2. **服务端独立但复用 core**：`server` 不依赖客户端模块，只消费 `:core`，避免 UI 逻辑泄漏到服务端。
3. **Web 用 JS 产物桥接**：sharedLogic 编译为 JS 库并导出 TypeScript 声明，React 侧强类型消费，不共享 CMP。
4. **鸿蒙独立构建栈**：主项目版本不降级、不受影响；鸿蒙端以源码级共享 `core` + 独立 Kuikly 渲染栈实现跨端一致。这是当前架构中最特殊的一条边界，后续若鸿蒙端需要共享更多逻辑，优先扩展 `core` 的纯逻辑边界，而非引入框架耦合。

## 七、演进注意

- 本文档只描述**结构事实**，不重复业务规则（见 `overall/README.md`）与选型理由（见各版本 `tech`）。
- 新增模块时按依赖方向规则落位；若出现“必须让共享层反向依赖平台”的需求，先回到 `overall/README.md` 的核心原则判断是否架构需要调整。
- 鸿蒙端构建产物（`libshared.so`、`libshared_api.h`）不入库，每次构建前执行 `app/harmonyos` 下的 `./gradlew :shared:syncKuiklyOhosApp` 同步。
