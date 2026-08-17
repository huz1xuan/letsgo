# 同行（Let's Go）

> 一个以 Kotlin Multiplatform 为核心、围绕“计划—执行—记录—复盘—反馈”学习闭环构建的跨平台项目。

## 当前版本

- 目标版本：`1.0.0`
- 版本主题：个人学习闭环 MVP
- 当前阶段：工程初始化
- 首发范围：Android、服务端、KMP 共享核心
- 后续平台：iOS、Desktop、鸿蒙、Web 管理后台

Kotlin Multiplatform 基础工程已经建立。下一步是在保留可运行基线的前提下，确认 `1.0.0` 领域模型、状态转换和接口边界，再逐步替换模板示例代码。

## 文档入口

| 文档 | 用途 |
|---|---|
| [文档中心](./docs/README.md) | 文档目录、命名规范与维护规则 |
| [项目总览](./docs/overall/README.md) | 产品立意、目标用户、核心闭环与长期原则 |
| [版本路线图](./docs/overall/VERSION_PLAN.md) | 从 1.0.0 到 3.0.0 的演进方向 |
| [1.0.0 PRD](./docs/version/1.0.0-mvp.md) | MVP 的需求范围、业务规则与验收标准 |
| [1.0.0 重点与难点](./docs/highlight/1.0.0-mvp.md) | 当前版本的技术挑战、项目重点与面试亮点 |
| [1.0.0 技术栈](./docs/tech/1.0.0-foundation.md) | 已确认技术方向、待选项和选型标准 |

## 仓库结构

```text
letsgo/
├── README.md
├── app/
│   ├── androidApp/
│   ├── desktopApp/
│   ├── iosApp/
│   ├── sharedLogic/
│   ├── sharedUI/
│   └── webApp/
├── core/
├── server/
├── gradle/
├── docs/
│   ├── README.md
│   ├── overall/
│   ├── version/
│   ├── highlight/
│   └── tech/
└── settings.gradle.kts
```

## 开发环境

### 已初始化环境

- JDK 21（Gradle Daemon Toolchain）；
- Gradle 9.1.0 Wrapper；
- Kotlin 2.4.10；
- Android compileSdk/targetSdk 36，minSdk 24；
- Compose Multiplatform 1.11.1；
- Ktor 3.5.1；
- iOS 开发需要 Xcode；
- Web 开发需要 Node.js 与 npm；
- JS 浏览器测试默认需要 Google Chrome，或者显式配置 `CHROME_BIN`。

Android SDK 的本机路径写在不会提交的 `local.properties` 中。

### 常用命令

```bash
# Android Debug 构建
./gradlew :app:androidApp:assembleDebug

# Desktop 运行
./gradlew :app:desktopApp:run

# 服务端运行（默认端口 3000）
./gradlew :server:run

# Gradle 项目测试
./gradlew check

# Web 运行（默认端口 8080）
# 注意：先构建 sharedLogic 再安装依赖，否则 npm 会把 sharedLogic 当成
# registry 包拉取并报 E404（sharedLogic@0.0.0-unspecified is not in this registry）。
npm run build:shared
npm install
npm run start
```

iOS 使用 Xcode 打开 `app/iosApp` 后运行。

选型过程与结果记录在 [1.0.0 技术栈文档](./docs/tech/1.0.0-foundation.md)。

## 提交约定

每次提交只解决一个清晰问题，提交前检查改动内容：

```bash
git status
git diff
git add <需要提交的文件>
git commit -m "type: concise description"
git push
```

建议使用的提交类型：

- `docs`：文档；
- `feat`：新功能；
- `fix`：缺陷修复；
- `refactor`：不改变行为的重构；
- `test`：测试；
- `build`：构建或依赖；
- `chore`：其他维护工作。

## 项目状态

基础工程已初始化，但其中仍包含生成器示例代码。当前首要任务是验证各目标端能够构建，再把 `1.0.0` 需求转化为领域模型、状态转换和可验收用例。
