# 同行（Let's Go）

> 一个以 Kotlin Multiplatform 为核心、围绕“计划—执行—记录—复盘—反馈”学习闭环构建的跨平台项目。

## 当前版本

- 目标版本：`1.0.0`
- 版本主题：个人学习闭环 MVP
- 当前阶段：产品定义
- 首发范围：Android、服务端、KMP 共享核心
- 后续平台：iOS、Desktop、鸿蒙、Web 管理后台

当前尚未进入编码阶段。开始搭建工程前，需要完成 `1.0.0` 的业务规则、领域模型、接口边界与技术选型。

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
├── docs/
│   ├── README.md
│   ├── overall/
│   ├── version/
│   ├── highlight/
│   └── tech/
└── <工程代码将在技术选型完成后建立>
```

## 开发环境

技术栈尚未最终确定，因此暂不锁定 JDK、Gradle、Android SDK、Xcode、数据库和容器版本。选型确定后，本节应提供：

- 必需软件及准确版本；
- Android、iOS、Desktop 和服务端的启动命令；
- 本地数据库与环境变量配置方式；
- 测试、静态检查和格式化命令；
- 常见环境问题及解决办法。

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

现在的首要任务不是创建大量工程模块，而是把 `1.0.0` 需求转化为清晰的领域模型、状态转换和可验收用例。
