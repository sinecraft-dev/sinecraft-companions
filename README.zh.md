# sinecraft-companions

[English](README.md) | 中文

Minecraft **26.4**（Fabric / NeoForge / Forge，Java 25）实体 AI 与傀儡多 mod 套件。总工程名 `sinecraft-companions`，内置两个模组：实体 AI 框架 `sinecraft-entity-ai` 与傀儡 `golems`；另有三个独立模组以 git 子模块形式纳入同一仓库管理：`autoi18n`、`autoupgrade` 与 `conflict-resolution`。

## 模块

| 路径 | Mod ID | 职责 |
| --- | --- | --- |
| `mods/entity-ai` | `sinecraft_entity_ai` | 实体 AI 框架：知识 / 记忆 / 编排（含决策）/ 行为能力分层。并入算法与能力工具（原 core：危险评估、价值评分、代价计算、比较 / 衰减 / 阈值 / 派生纯函数、世界查询，移动 / 攻击 / 传感等工具抽象为 MCP 式接口）与调度存储（原 team：虚拟实体、外部控制契约、编排调度、记忆存储）。纯代码，无模型自由推理 |
| `mods/golems` | `companion_golems` | 傀儡模组：铁 / 铜 / 金主从傀儡与后续傀儡实体扩展；依赖 entity-ai 框架，不在模组内自建 AI 框架 |

依赖方向：`golems` 依赖 `sinecraft-entity-ai`；entity-ai 不依赖 golems。

## 子模块模组

以下模组各自保留独立仓库、提交历史与发布流程，本仓库只固定它们当前检出的提交。

| 路径 | 仓库 | 职责 |
| --- | --- | --- |
| `mods/autoi18n` | [sinecraft-dev/autoi18n](https://github.com/sinecraft-dev/autoi18n) | 支持 Fabric、NeoForge、Forge 与 Minecraft 1.20.1 至 26.4 的客户端运行时国际化 |
| `mods/autoupgrade` | [sinecraft-dev/autoupgrade](https://github.com/sinecraft-dev/autoupgrade) | 实例整合包升级与兼容 AutoModpack 的服务器模组同步 |
| `mods/conflict-resolution` | [sinecraft-dev/ConflictResolution](https://github.com/sinecraft-dev/ConflictResolution) | 按键绑定界面的冲突解决页面 |

克隆时使用 `git clone --recurse-submodules`，或克隆后执行 `git submodule update --init --recursive`。子模块内的改动先在它自己的仓库提交并推送，再在本仓库记录新提交。

已取消（不再保留模块与依赖）：`follow`、`patrol`、`team-assist`、`goal-extension`、`animal-transport`、`animal-flocks`、`companions-all`。

## 分层口径

- **知识**：结构化记录，非自然语言——食物 / 敌对 / 友好 / 中立实体 ID 清单、可用能力 ID、阈值与转化条件、感知通道配置；独立于记忆，规则更新需用户确认。
- **记忆**：实体表、长期目标、中期状态、短期感知与有限世界数据；全部为数值与状态标识，不存文字；决策提供变更判定，记忆系统按策略执行回写。
- **决策（编排内能力）**：定目标与优先级，发起目标与计划变更；记忆回写由记忆系统按策略执行，决策不持有记忆系统；目标变更由决策按价值 / 证据 / 等级发起。打断由沙箱安全策略前置检测危险、受击、违规与不可行事件后触发并中止上报，决策重评估目标与优先级；重新编排发起者待确认，材料不自行假设。
- **编排**：组织能力 / 工具与合法动作序列；目标由编排内决策交付，编排不拥有目标生命周期控制权；子目标执行流程按父目标依赖展开，不是独立长期目标。
- **行为能力**：动作、工具、感知 / 通信 / 寻路 / 评估等非改变能力；能力不自动触发，按需调用。
- **core 算法 / 工具**：提供纯算法与世界查询，不统一裁决；不持运行时状态。
- **MC 规则沙箱**：能力接口白名单、参数校验、确定性执行、权限治理；不做决策，只约束编排与行为执行。
- **模型接入（当前未接入）**：原型阶段通用模型（DeepSeek / Flash）经 MCP 客户端调用 MCPServer，能力封装为 MCP 工具（名称、功能、参数 schema、代价、适用条件），沙箱校验权限策略；最终极小模型经 JVM 内 JNI 接入，受同一接口约束；不引入 LLM 编排，模型输出函数选择与参数经校验＋沙箱后执行。

## 目录约定

```
mods/entity-ai/              实体 AI 框架
  src/main/java             与加载器无关的公共实现
  src/main/resources        公共资源
  <loader>-26.4/            加载器项目：入口类、元数据、平台代码
mods/golems/                傀儡模组（结构同上）
mods/autoi18n/              autoi18n 子模块，使用自身的 Gradle 构建
mods/autoupgrade/           autoupgrade 子模块，使用自身的 Gradle 构建
mods/conflict-resolution/   conflict-resolution 子模块，使用自身的 Gradle 构建
gradle/<loader>-26.4.gradle  各加载器共享 Gradle 配置
```

## 构建

```powershell
.\gradlew.bat :mods:entity-ai:fabric-26.4:build
.\gradlew.bat :mods:entity-ai:neoforge-26.4:build
.\gradlew.bat :mods:entity-ai:forge-26.4:build
.\gradlew.bat :mods:golems:fabric-26.4:build
```

产物在各自项目 `build/libs/` 下。三个子模块模组不属于本 Gradle 构建，需进入各自目录使用各自的 `gradlew.bat` 构建。

## 分层框架核心（纯 Java）

与加载器无关的 `mods/entity-ai/src/main/java` 已包含供玩法模组复用的纯代码分层框架，不依赖 Minecraft，可直接在 JVM 单测中运行：

- `knowledge`：不可变 `KnowledgeBase`，以结构化 `SpeciesTemplate` 保存食物、猎物、敌对、友好、中立、能力、阈值与 `SensingChannel`；规则更新必须携带已确认的 `KnowledgeUpdate` 并产生新版本。
- `memory`：每实体一个 `EntityMemory`，包含有界 TTL 短期感知、按目标分别记录且受 LRU 淘汰的关系分对、长期 `Goal`、中期 `PhysicalState` / `MentalState` 与有界 `ActionOutcome` 环；读经 `MemoryView`，写经 `MemoryWriter`。
- `decision`：`DecisionEngine` 先执行硬抑制，危险超过容忍上限时生成 `EMERGENCY` 避险目标，否则按优先级、物种亲和、局部关系分、仇恨带、较低代价逐项字典序比较，不做线性求和；阈值来自玩法模组提供的 `DecisionConfig`。
- `orchestration`：`Orchestrator` 经现有 `CapabilitySandbox` 逐步执行 `PlanStep`，通过 `PriorityArbiter` 执行 `NORMAL` / `LOCKED` / `EMERGENCY` 抢占，在 `SafetyPolicy` 报告中断时暂停并保留断点以便原地恢复，结果通过 `OrchestrationListener` 上报而不直接写记忆。

测试命令：

```powershell
.\gradlew.bat --offline --configure-on-demand :mods:entity-ai:fabric-26.4:test
```

Fabric 实体智能体仍运行在模型驱动的最小循环原型上；把智能体接到分层核心以及组装 NeoForge / Forge 端是下一步。Fabric 的 `/sinecraft-entity-ai gather` 改为收集 16 格内全部非玩家 `LivingEntity` 并让它们直接靠近玩家（不调用模型，旧的 `gather <model>` 仍被接受但忽略模型参数），`status` 会输出直接靠近的实体数量与宿主 tick 的平均、最大、最近耗时（毫秒），用于观察开销。

## 智能体协作

规则、参考、技能、模板、笔记、任务板与议会位于 [.agents](.agents/AGENTS.md)，先读 [AGENTS.md](AGENTS.md)。

## 参考文档

- 设计与实现清单：[docs/implementation-checklist.md](docs/implementation-checklist.md)
- 想法记录：[docs/ideas.md](docs/ideas.md)
- 26.4 原版生物清单：[docs/mob-inventory.md](docs/mob-inventory.md)
- 架构图：[docs/state-behavior-diagram.png](docs/state-behavior-diagram.png)、[docs/module-diagram.png](docs/module-diagram.png)

## 当前状态

- `mods/entity-ai` 已包含纯 Java 最小循环原型与分层框架核心（知识 / 记忆 / 决策 / 编排），并配有纯 Java 单测；Fabric 端已接入演示能力，NeoForge / Forge 端仍为最小入口尚未组装。Fabric 实体智能体仍运行在模型驱动循环上；Rust、JNI、持久化存储、世界查询 / 适配层接线及清单中的其余项尚未实现。
- 旧 `libs/companion-core` 与 `bundles/companions-all` 为迁移前空壳 / 旧目录，待按两模组结构迁移；新 maven_group 包名待确认。
