# EntityAI 目标、计划、记忆、World Memory 与编排驱动详细设计

[English](entity-ai-goal-plan-memory.md) | 中文

状态：草案 | 负责人：项目负责人 | 最后评审：2026-12-18
评审触发：实现单元落地或负责人答复 C-001 至 C-007 时。

## 背景与链接

- 背景：EntityAI 框架（`sinecraft-entity-ai`）已有可运行的目标、计划、记忆、决策与编排核心，负责人已确认目标、计划、优先级、子目标、记忆存储、World Memory 与编排驱动之间的关系。本文在任何代码改动之前记录该设计。
- 需求：[任务板 T-005](../../.agents/queue/task.md)
- 概要设计：实现清单第 2.4 节的[实体 AI 分层机制](../implementation-checklist.md)。`docs/architecture.md` 尚不存在。
- 页面规格：无：不涉及页面改动

## 目标与非目标

目标：

- 固定优先级的归属：它是目标的属性，由计划读取。
- 定义唯一激活目标、其计划与子目标之间的关系。
- 定义短期感知到中期状态、再到长期目标的晋升路径，以及目标生命周期。
- 定义运行时内存与世界存档之间的存储边界，包括目标持久化与恢复条件。
- 把 World Memory 定义为共享、中立的世界记忆服务，并给出它的采集范围、存储字段、结构与访问规则。
- 定义一个编排驱动接口，模型驱动与代码或脚本驱动共用同一套规则。
- 区分代码当前已实现的内容与本次设计新增的内容。

非目标：

- EMERGENCY 与 LOCKED 等级的触发条件：[C-001](../../CONFIRM.md) 与 [C-002](../../CONFIRM.md) 待确认。
- 代码或脚本驱动所用脚本的语言与格式。
- 实现清单第 7 节的未决事项，包括原版能力注册命名。本文不关闭这些事项。
- golems 模组的玩法目标。
- World Memory 的世界级共享数据：由它自身的服务拥有。EntityAI 只查询它。
- 一条历史路径栈的容量、时间窗口与采样间隔：[C-005](../../CONFIRM.md) 待确认。
- 关键地形变化的判定规则，以及是否记录容器变化：[C-006](../../CONFIRM.md) 待确认。
- 嗅探查询范围的各项参数：[C-007](../../CONFIRM.md) 待确认。

## 术语

| English | 中文 | 在本文中的含义 |
| ---- | ---- | ---- |
| Goal | 目标 | 实体想要达成的事项，包含对象、参数、完成条件与优先级 |
| Plan | 计划 | 接下来如何达成一个目标：有序的能力调用与子目标 |
| Sub-goal | 子目标 | 只存在于父目标计划内部的目标 |
| Priority | 优先级 | 目标的抢占等级：NORMAL、LOCKED 或 EMERGENCY |
| Decision engine | 决策器 | 依据知识、记忆与感知选出目标及其等级的代码 |
| Orchestrator | 编排器 | 生成、维护、调整计划并执行计划步骤的组件 |
| Driver | 驱动器 | 为编排器产出计划的部分：模型或代码 |
| Short-term perception | 短期感知 | 带存活时长的临时感知数据 |
| Mid-term state | 中期状态 | 当前的物理与心理数值以及关系对 |
| Long-term goal | 长期目标 | 跨会话持续有效、直到结束才失效的目标 |
| Knowledge | 知识 | 结构化规则与清单：食物 ID、默认关系、阈值 |
| Runtime memory | 运行时内存 | 正在运行的游戏进程的内存 |
| World save | 世界存档 | Minecraft 世界的持久化数据 |
| World Memory | 世界记忆 | 共享、中立的世界记忆服务，保存有界历史路径并回答只读查询 |
| Olfactory Sniff | 嗅探 | 嗅觉通道对 World Memory 中位置轨迹的查询 |

## 当前实现与设计扩展

本节路径相对于 `mods/entity-ai/src/main/java/dev/sinecraft/companions/entityai/`。

| 领域 | 当前已实现 | 本次设计新增 |
| ---- | ---- | ---- |
| 记忆（`memory/EntityMemory.java`） | 内存存储：带存活时长的感知（默认上限 64）、关系对（默认上限 32）、无上限的目标、唯一激活目标 ID、物理与心理状态、动作结果环（默认上限 16）。无持久化。 | 存储边界、世界存档快照、目标保留规则与恢复过滤。 |
| 目标（`memory/Goal.java`） | 字段：ID、类型、对象、价值、优先级、创建 tick、过期 tick。 | `persistence` 属性，区分长期目标与逃生等会话目标。 |
| 计划（`orchestration/Plan.java`） | 针对一个目标的扁平能力步骤列表，带步骤下标与状态。计划通过构造参数接收优先级。 | 计划内的子目标，以及计划读取所属目标的优先级、自身不持有副本的规则。 |
| 优先级（`orchestration/Priority.java`、`PriorityArbiter.java`） | 三个等级：NORMAL、LOCKED、EMERGENCY。LOCKED 抢占 NORMAL，只有 EMERGENCY 能抢占 LOCKED。 | 抢占矩阵不变。产生 LOCKED 与低血量 EMERGENCY 的条件仍待确认。 |
| 决策（`decision/DecisionEngine.java`） | 纯代码引擎：硬抑制、危险超过容忍上限时生成 EMERGENCY 逃生目标、按字典序排序且不求和。它只返回决策，不写记忆。 | 无改动。 |
| 编排（`orchestration/Orchestrator.java`） | 一个激活计划与一个暂停计划，每步执行前做沙箱校验，安全中断会暂停计划，并从保存的步骤恢复。 | 驱动接口：计划的生成、维护与调整移到同一个接口之后，由两种驱动实现。 |
| 模型循环（`loop/MinimalAgentLoop.java`、`model/`） | 模型客户端与最小智能体循环，在允许的能力中做选择。 | 明确为模型驱动。代码或脚本驱动属于后续工作。 |
| World Memory | 无代码。 | `EntityMemory` 之外的新服务，范围、字段、结构与访问规则见本文。 |

## 目标、计划与优先级

### 优先级的归属

- 优先级是 Goal 的属性。Plan 自身没有优先级。
- 计划在每次抢占检查时读取所属目标的优先级，因此目标等级的变更直接作用于运行中的计划，不需要第二份副本。
- `PriorityArbiter.canPreempt(candidate, current)` 的矩阵保持不变：NORMAL 可被 LOCKED 与 EMERGENCY 抢占，LOCKED 只能被 EMERGENCY 抢占，EMERGENCY 不被任何等级抢占。

### 唯一激活目标与其子目标

- 一个实体同一时刻只有一个激活目标，以及执行该目标的一个计划。
- 未激活的候选目标留在记忆中。是否由其中一个替换激活目标，由决策器决定。
- Goal 回答要达成什么。Plan 回答接下来怎么做。能力回答可以用什么。
- 计划的步骤要么是一次能力调用，要么是一个子目标。子目标有自己的计划。
- 子目标属于父目标的计划。它不是长期目标，记忆不把它当作长期目标存储，世界存档也从不包含它。
- 编排器创建、维护、调整子目标。它不修改长期记忆，也不修改父目标。
- 子目标完成或失效时，结果回传父目标。编排器汇总各子目标的结果，判断父目标是否达成。

下表展示一个目标的各个组成部分。

| 部分 | 内容 | 归属 |
| ---- | ---- | ---- |
| 目标 | 与实体 E 保持至少 N 格距离，并带优先级 | 决策器 |
| 计划 | 计算逃离方向、选择移动方式、选择寻路策略、每 tick 检查距离 | 编排器（经其驱动器） |
| 能力 | 原版逃生行为、移动、寻路 | 能力层 |

### 目标生命周期

| 事件 | 由谁检测 | 对目标的影响 | 对计划的影响 |
| ---- | ---- | ---- | ---- |
| 决策器选定一个目标 | 决策器 | 该目标成为激活目标 | 编排器生成计划 |
| 完成条件成立 | 编排器每 tick 检查，或工具结果 | 目标完成 | 计划完成 |
| 对象消失 | 传感器或工具结果，交给决策器 | 目标以消失结束 | 计划取消 |
| 目标不可行，例如路径不可达或能力被拒绝 | 沙箱或工具结果，交给决策器 | 目标以不可行结束 | 计划失败 |
| 被更高等级的目标抢占 | 决策器与 `PriorityArbiter` | 更高等级的目标成为激活目标 | 较低等级的计划暂停，并可恢复 |

- 主循环运行到实体销毁为止。目标结束只结束其计划，从不停止主循环。

## 记忆分层与存储边界

| 层级 | 内容 | 存在于 | 是否写入世界存档 | 刷新与淘汰 |
| ---- | ---- | ---- | ---- | ---- |
| 短期感知 | 感知条目：实体 ID、类型与位置，脚下方块，带存活时长的消息 ID。动作结果也放在这里。 | 只在运行时内存，感知产生后自然留在这里 | 从不写入。重启后传感器每 tick 重新采集感知，这是每个会话本来就有感知开销 | 每 tick 随感知刷新，存活时长结束时移除，按 ID 去重，达到上限时淘汰最旧条目（感知 64 条，动作结果 16 条） |
| 中期状态 | 物理状态、心理状态与关系对 | 运行时内存 | 默认不写入。可选缓存待 [C-003](../../CONFIRM.md) 确认。 | 随每次状态变化更新，按有效期与失效条件刷新或淘汰，达到上限时淘汰最旧的关系（32 条） |
| 长期目标 | `persistence` 为 `world` 的目标 | 以运行时内存为主路径 | 是：在存档检查点且满足保留规则时写入快照 | 无上限。目标只在结束时离开记忆 |
| 已确认知识 | 经多次验证并经负责人确认后从记忆晋升的结构化条目，带来源与版本 | 运行时内存，由模组配置加载 | 是：随同一份快照写入 | 知识版本变更时替换 |

World Memory 不是本表中的一行。它不是实体的记忆，也不属于 `EntityMemory`。[World Memory](#world-memory) 一节对它作出定义。

### 晋升

- 感知条目是临时感知数据。只有在决策器筛选、且编排器确认相关结果之后，记忆系统才把它写入中期状态或长期目标。
- 工具返回原始结果，例如方块被破坏或路径不可达。决策器核验结果后把变更交给记忆系统，由记忆系统执行写入。行为与编排不写记忆。
- 条目只有在多次验证并经负责人确认之后才成为结构化知识。条目保留来源与版本。

### 运行时内存与存档检查点

- 游戏运行期间，目标与中期状态以 tick 频率在运行时内存中读写，并随实体状态变化而更新。
- 框架不按 tick 写入任何存档数据。
- 加载器适配层在世界存档写入数据时调用框架的唯一保存钩子：自动保存时或世界关闭时。框架从不自行按时间调用该钩子。
- 钩子写入通过保留规则的目标快照与已确认知识快照。按实体的脏标记跳过自上次快照以来目标与知识都没有变化的实体。
- 框架用纯 Java 定义与加载器无关的快照存储契约。各加载器适配层把该契约绑定到世界的持久化数据。框架不写普通外部文件。

## World Memory

### 角色与边界

| 类别 | 范围 | 内容 | 谁可以写入 |
| ---- | ---- | ---- | ---- |
| `EntityMemory` | 单个实体 | 短期感知、中期状态与长期目标 | 该实体的记忆系统 |
| World Memory | 世界，面向它所采集的实体 | 带时间戳与过期失效的有界历史路径，以及由路径衍生的嗅觉痕迹强度 | 只有 World Memory 自身，且只能通过它自己的采集与失效清理机制 |
| 完整 Replay | 整个世界 | 全部世界事件、时间轴存储与回放渲染 | Replay 模组。EntityAI 不构建它 |

- World Memory（世界记忆）是该能力的正式名称。它的职责与接口是历史路径存储（historical path storage），也称为路径历史提供能力（path history provider）。它不叫 Replay。
- World Memory 是客观、中立的世界记忆服务。它独立于 `EntityMemory`，定位类似 MCP 服务或共享知识库。
- World Memory 不是单个实体的私有记忆，也不是完整 Replay。它不做决策、不定义 Goal、不修改世界。
- 每个实体都可以通过查询接口查询 World Memory。任何实体都不能修改其中的记录。只有 World Memory 自身的采集与失效清理机制可以写入或淘汰记录。
- 被查询时，World Memory 只返回经过有效性校验的有界轨迹。超出时间窗口的节点与已消失实体的节点不会返回。
- Goal、计划与优先级抢占留在 EntityAI 的决策器与编排器中。World Memory 只提供感知输入，位置与传感器结果相同。
- 方向：项目不自行重做完整的 Replay 模组。现有 Replay 模组已经覆盖全量世界事件采集、时间轴存储与回放渲染。EntityAI 需要的是历史位置轨迹能力，而不是完整录像重放。
- 默认由开放只读路径查询的现有 Replay 模组充当 World Memory 背后的实现。EntityAI 不接管存储，也不实现重放。
- 只有在现有模组无法提供必要数据，或不满足命名空间、实体消亡清理等约束时，项目才评估一个极小的专用路径历史提供组件。另做完整 Replay 不予采用。
- 本文不选定具体的实现。

### 采集范围

World Memory 的默认范围只有两类记录：实体的有界历史路径，以及由该路径衍生的嗅觉痕迹强度。其他记录都是可选的，只有在负责人以单独的任务行确认后才进入 World Memory。

| 对象 | World Memory 采集什么 | 状态 |
| ---- | ---- | ---- |
| 实体与玩家 | 每个被采集实体的一条有界历史路径 | 已拍板：覆盖范围为全局 |
| 实体的位置 | 每次采样得到一个路径节点 | 已拍板。采样间隔待确认：[C-005](../../CONFIRM.md) |
| 一条历史路径 | 由该路径衍生的嗅觉痕迹强度及其衰减 | 归属已拍板。公式与衰减速率待确认：[C-004](../../CONFIRM.md) |
| 关键地形变化的摘要 | 该变化的结构化摘要 | 可选，不在默认范围内。待确认：[C-006](../../CONFIRM.md) |
| 重要容器变化 | 该变化的结构化记录 | 可选，不在默认范围内。待确认：[C-006](../../CONFIRM.md) |
| 实体死亡或消失 | 不采集数据。该事件删除该实体的整条历史路径 | 已拍板 |
| 声音、粒子、区块细节与其他世界事件 | 不采集 | 已拍板：默认排除 |
| 世界的完整 Replay | 不采集。由 Replay 模组负责 | 已拍板 |

### 相对完整 Replay 的精简采集

Replay 文件是按毫秒时间戳组织的原始网络数据包流，而不是结构化事件清单。公开资料把它的内容概括为玩家状态、实体位置与动画、方块与区块数据。World Memory 只把这些原始类别当作参考，从中筛选有价值的结构化结论，不保存数据包流。

World Memory 的硬约束：

- 每条历史路径的容量有界。
- 每个节点都会随时间失效。
- 向已满的栈压入时淘汰最旧的节点。
- World Memory 不长期保存任何内容。每条记录都通过淘汰或删除离开，不会有记录无限期驻留。
- World Memory 只少量占用设备资源。它没有全量事件流，也没有无限增长的存储。总大小以被采集实体数乘以单条历史路径容量为上界。

| Replay 中的原始类别 | World Memory 可以保留的结构化结论 | 状态 | 保留与淘汰 | 资源控制 |
| ---- | ---- | ---- | ---- | ---- |
| 实体位置与动画 | 实体的精简历史路径：带位置与时间的路径节点 | 已拍板 | 达到容量时淘汰最旧节点，超出时间窗口的节点失效。实体死亡或消失时删除整个栈 | 每个实体一个有界栈。容量待确认：[C-005](../../CONFIRM.md) |
| 实体位置与动画 | 由历史路径衍生的嗅觉痕迹强度及其衰减 | 归属已拍板。公式与衰减速率待确认：[C-004](../../CONFIRM.md) | 随历史路径保留与淘汰 | 每条历史路径一个数值 |
| 方块与区块数据 | 关键地形变化的摘要 | 可选，不在默认范围内：[C-006](../../CONFIRM.md) | 若采纳：超出时间窗口的记录失效，达到数量上限时淘汰最旧记录 | 若采纳：有界数量的记录 |
| 玩家状态 | 不保留 | 已拍板：不采集 | 不存储 | 无存储 |
| 声音、粒子与区块细节 | 不保留 | 已拍板：默认排除 | 不存储 | 无存储 |
| 完整数据包流 | 不保留 | 已拍板：留给 Replay | 不存储 | 无存储 |
| 其他任何原始类别 | 不保留，除非负责人在后续任务行中添加 | 已拍板：默认排除 | 不存储 | 无存储 |

### 推荐记录

下表列出对决策有价值的记录及其最小字段集。前两类构成默认范围。其余两类为可选记录，只有在负责人确认后才采集。不在表中的记录不予采集。

| 记录 | 价值 | 最小字段 | 与 `EntityMemory` 的分工 | 保留与淘汰 | 状态 |
| ---- | ---- | ---- | ---- | ---- | ---- |
| 实体历史路径 | 读取者可以追踪某个实体到过哪里 | 实体 ID、实体类型、时间、实体位置、方块位置、采样有效性 | World Memory 保存关于世界的事实。`EntityMemory` 只保存引用该路径的目标或感知线索 | 容量有界、时间窗口、淘汰最旧节点，实体死亡或消失时删除该栈 | 已拍板：默认范围 |
| 嗅觉痕迹强度 | 把路径一次性转化为线索，不必在每个实体中重复计算 | 强度、衰减、最后更新时间 | World Memory 保存该数值。每个实体读取后自行决策 | 随历史路径保留与淘汰 | 已拍板为默认范围的一部分。公式与衰减速率待确认：[C-004](../../CONFIRM.md) |
| 关键地形变化摘要 | 实体无需重新感知该地点，就能知道路线、资源或危险发生了变化 | 区域位置、变化类型、变化前方块、变化后方块、时间 | World Memory 保存摘要。`EntityMemory` 保存使用它的目标 | 数量有界、随时间失效、淘汰最旧记录 | 可选，不在默认范围内：[C-006](../../CONFIRM.md) |
| 重要容器变化 | 实体得知它依赖的容器发生了变化 | 位置、时间、变化类型 | World Memory 保存该变化。`EntityMemory` 保存使用它的目标 | 数量有界、随时间失效、淘汰最旧记录 | 可选，不在默认范围内：[C-006](../../CONFIRM.md) |

留待负责人决定的事项：

- 嗅觉痕迹强度的公式与衰减速率：[C-004](../../CONFIRM.md)。
- 历史路径的容量、时间窗口与采样间隔：[C-005](../../CONFIRM.md)。
- 哪些地形变化算关键变化，是否记录重要容器变化，以及这些记录的数量上限与时间窗口：[C-006](../../CONFIRM.md)。
- 其他任何记录，例如掉落物：只有在负责人提出新的任务行后才进入 World Memory。

### 关键地形变化

- 本节为可选内容。只有当 [C-006](../../CONFIRM.md) 采纳地形摘要时才适用。默认范围不包含它。
- World Memory 只保存关键地形变化的摘要。关键变化指影响导航、资源利用或危险评估的变化。
- World Memory 不保存全量方块更新。普通地形细节留给 Replay。
- 实体自己感知到的地形变化是该实体的感知条目，留在 `EntityMemory` 中。World Memory 只保存共享的摘要。

| 事项 | 规则 | 状态 |
| ---- | ---- | ---- |
| 范围 | 只保存关键地形变化的摘要。不保存全量方块更新 | 可选：是否保留该记录由负责人在 [C-006](../../CONFIRM.md) 中决定 |
| 纳入条件 | 只有影响导航、资源利用或危险评估，且符合关键变化判定规则的变化才纳入 | 三类影响已拍板。关键变化判定规则待确认：[C-006](../../CONFIRM.md) |
| 最小字段 | 区域位置、变化类型（导航、资源或危险）、变化前方块、变化后方块、时间 | 本文建议 |
| 淘汰 | 数量有界、随时间失效、淘汰最旧记录 | 机制已拍板。数值待确认：[C-006](../../CONFIRM.md) |
| 查询 | 按区域或按变化类型的只读查询。只返回有效的摘要 | 本文建议 |
| 在 EntityAI 中的使用 | EntityAI 把摘要转换为感知线索。使用该线索的目标留在 `EntityMemory` 中 | 本文建议 |

### Olfactory Sniff

- 实体不直接读取视觉画面。嗅觉通道读取目标的历史路径以及由路径衍生的嗅觉痕迹：强度、方向与衰减。
- 原版 Minecraft 在 Warden 上有两种不同的通道。振动由世界事件产生，例如移动、投掷物品或交互。嗅觉是周期性的 sniff，它沿位置痕迹追踪，即使目标保持静默也能提高嫌疑状态。
- `WardenGoal` 按周期启动 sniff。Bedrock 的 `behavior.sniff` 设定嗅探半径、冷却、持续时间与嫌疑状态。
- EntityAI 严格区分这两种通道。振动事件走原版传感器与原版振动系统。World Memory 不保存振动事件，只提供历史路径与嗅觉痕迹的衰减。
- Warden 只是参考。本设计并不表示所有原版生物都有嗅觉。
- EntityAI 把它的嗅觉传感器命名为 Olfactory Sniff（嗅探），并参照 Warden 的 sniff 建模。触发条件、检测范围、冷却与目标状态更新沿用 Warden 的模式。数值来自物种模板，只有模板授予嗅觉通道的物种才拥有该传感器。
- Olfactory Sniff 扩展为读取 World Memory 的路径栈。它按通道采样，查询其范围内的路径，按实体 ID 对节点分组，并把它们连接成每个候选实体的路径。它依据最新节点读取路径的新鲜度。
- Olfactory Sniff 依据位置痕迹提高目标的嫌疑状态，目标静默时同样如此。
- 视觉仍由各实体自身的传感器负责。World Memory 不保存视觉痕迹。

### 存储字段

| 字段 | 内容 | 状态 |
| ---- | ---- | ---- |
| 实体 ID | 发生移动的实体 ID | 已拍板 |
| 实体类型 | 实体的类型 | 已拍板 |
| 时间 | 时刻或相对时间戳 | 已拍板。由实现选择其中一种形式 |
| 实体位置 | 实体的精确位置 | 已拍板 |
| 方块位置 | 与实体位置对应的方块位置 | 已拍板 |
| 采样有效性 | 该采样是否有效 | 已拍板 |
| 嗅觉痕迹强度与衰减 | 每个节点保存的衰减强度 | 待确认：公式与衰减速率见 [C-004](../../CONFIRM.md) |
| 采样来源 | 产生该节点的采集来源 | 已拍板 |
| 地形变化摘要 | 区域位置、变化类型、变化前方块、变化后方块、时间 | 可选：只有 [C-006](../../CONFIRM.md) 采纳地形摘要时才存在 |
| 容器变化记录 | 位置、时间、变化类型 | 待确认：只有 [C-006](../../CONFIRM.md) 采纳容器变化时才存在 |

### 栈结构与访问

- 单个实体的路径节点构成一个有界栈。栈的容量是一条历史路径保留节点数量的上限。该数值尚未确定：[C-005](../../CONFIRM.md)。
- 新节点从栈顶压入。
- 读取时从栈顶向栈底遍历，因此先得到最新的节点，随后是较旧的节点。
- 栈满后，压入操作淘汰栈底最旧的节点。该栈不是先进先出的队列。
- 节点离开历史路径的时间窗口后失效。时间窗口的长度尚未确定：[C-005](../../CONFIRM.md)。
- 只有 World Memory 的采集会压入节点。只有它的失效清理会移除失效节点，并在实体死亡或消失时删除该实体的整个栈。
- 每个实体都通过查询接口读取，不写入任何内容。

存储结构：

- World Memory 不是向量库。它为每个实体保存一条有界位置轨迹。
- 区块只是索引与查询容器。轨迹仍按实体组织。
- 同一位置在不同时间戳可以关联不同的经过实体。同一时间戳也可以记录多个经过该位置的实体。
- World Memory 不保存全量事件流，也不在此结构中保存语义向量。

### 用代码展示存储结构

以下代码是使用 Yarn 名称的设计示例。它不改动任何项目源码。所有限制都保持可配置，且没有任何数值已拍板。

```java
/** Design sketch only: no project source is changed by this document. */
public enum SampleSource { MOVEMENT, TELEPORT, VEHICLE }

/** One node of a history path. */
public record PathNode(
        UUID entityId,
        EntityType<?> entityType,
        Vec3d entityPos,
        BlockPos blockPos,
        long tick,
        SampleSource source,
        double decay) {

    /** The node is valid while it stays inside the time window. */
    boolean isValid(long nowTick, long windowTicks) {
        return nowTick - tick <= windowTicks;
    }
}

/** One bounded stack per entity: the newest node is on top, the oldest at the bottom. */
public final class PathStack {
    private final ArrayDeque<PathNode> stack = new ArrayDeque<>();
    private final int capacity;

    PathStack(int capacity) {
        this.capacity = capacity;
    }

    /** Only the collection of World Memory calls this method. */
    void push(PathNode node) {
        stack.addFirst(node);
        while (stack.size() > capacity) {
            stack.removeLast();
        }
    }

    /** Only the invalidation cleanup of World Memory calls this method. */
    void evictExpired(long nowTick, long windowTicks) {
        stack.removeIf(node -> !node.isValid(nowTick, windowTicks));
    }

    /** A read walks from the top to the bottom, so the newest node comes first. */
    List<PathNode> newestFirst() {
        return List.copyOf(stack);
    }
}

/** The storage of World Memory. It is not a vector store. */
public final class WorldMemoryStore {
    /** Entity index: one ordered path for each entity. */
    private final Map<UUID, PathStack> byEntity = new HashMap<>();
    /** Chunk index: the nodes of one chunk. A chunk is only a query container. */
    private final Map<ChunkPos, List<PathNode>> byChunk = new HashMap<>();

    /** Low level: the complete valid path of one entity. A Goal does not call it by default. */
    List<PathNode> pathOf(UUID entityId, long nowTick, long windowTicks) {
        PathStack path = byEntity.get(entityId);
        return path == null ? List.of()
                : path.newestFirst().stream()
                        .filter(node -> node.isValid(nowTick, windowTicks))
                        .toList();
    }

    /** Upper level: the valid nodes of a box. The Olfactory Sniff uses this query only. */
    List<PathNode> nodesIn(BlockPos min, BlockPos max, long nowTick, long windowTicks) {
        List<PathNode> result = new ArrayList<>();
        for (List<PathNode> nodes : byChunk.values()) {
            for (PathNode node : nodes) {
                if (inBox(node.blockPos(), min, max) && node.isValid(nowTick, windowTicks)) {
                    result.add(node);
                }
            }
        }
        return result;
    }
}
```

```java
/** The parameters of a sniff. Every value is configurable, and no value is decided. */
public record SniffRange(
        int candidateRegion,
        int subRange,
        long windowTicks,
        int capacity,
        Set<EntityType<?>> entityTypes) {
}

/** Low level: World Memory itself, and framework code that the owner authorizes. */
public interface WorldMemoryLowLevel {
    List<PathNode> pathOf(UUID entityId);

    List<PathNode> nodesIn(BlockPos min, BlockPos max);
}

/** Upper level, the default: the only interface that serves the olfactory capability. */
public interface WorldMemorySniffApi {
    /** A query by position. The interface has no write operation and no query by entity id. */
    List<PathNode> sniff(BlockPos center, SniffRange range);
}
```

```java
/** One candidate that the olfactory capability returns. */
public record Candidate(UUID entityId, Vec3d latestPos, double freshness) {
}

/** The olfactory capability of EntityAI. It separates one path for each entity. */
public final class OlfactorySniff {
    private final WorldMemorySniffApi worldMemory;

    List<Candidate> sniff(BlockPos center, SniffRange range, long nowTick) {
        Map<UUID, List<PathNode>> nodesByEntity = new LinkedHashMap<>();
        for (PathNode node : worldMemory.sniff(center, range)) {
            if (range.entityTypes().contains(node.entityType())) {
                nodesByEntity.computeIfAbsent(node.entityId(), id -> new ArrayList<>()).add(node);
            }
        }
        List<Candidate> result = new ArrayList<>();
        for (Map.Entry<UUID, List<PathNode>> entry : nodesByEntity.entrySet()) {
            List<PathNode> path = entry.getValue().stream()
                    .distinct()
                    .sorted(Comparator.comparingLong(PathNode::tick).reversed())
                    .toList();
            result.add(new Candidate(entry.getKey(), path.get(0).entityPos(), freshness(path, nowTick)));
        }
        return result;
    }

    double freshness(List<PathNode> path, long nowTick) {
        throw new UnsupportedOperationException("formula not decided: C-004");
    }
}
```

- `PathNode` 保存实体 ID、实体类型、实体位置、方块位置、tick、采样来源与衰减强度。
- `PathStack` 是有界栈：向已满的栈压入时淘汰最旧的节点，清理时移除离开时间窗口的节点。
- `WorldMemoryStore` 维护两个索引。实体索引把实体 ID 映射到有序路径。区块索引把区块映射到其中的节点，因此一个位置可以关联多个实体与多个时间戳。
- `WorldMemoryLowLevel` 支持按实体查询。`WorldMemorySniffApi` 是 Goal 与玩法代码默认使用的接口，它没有按实体 ID 的查询。
- `OlfactorySniff` 按实体 ID 对节点分组，每个节点只保留一次，把每条路径从最新的节点排起，并为每个实体返回一个候选。是否追随某个候选，由决策器与编排器决定。

### 查询

| 查询 | 输入 | 结果 | 谁可以使用 |
| ---- | ---- | ---- | ---- |
| 按位置 | 一个区域、时间窗口与实体类型过滤 | 该区域内有效的路径节点：实体 ID、实体类型、位置与时间戳 | EntityAI 的嗅觉能力，即 Olfactory Sniff |
| 按实体 | 一个实体 ID | 该实体完整有效的路径 | World Memory 的底层。默认不向 Goal 或玩法代码开放 |

两种查询的规则：

- World Memory 只返回有效的节点：位于时间窗口之内且未被淘汰。
- World Memory 支持这两种查询。限制针对调用方：Goal 与玩法代码不按实体 ID 直接获取某个实体的完整路径。它们只能通过 Olfactory Sniff 获得路径。
- 正常流程分为四步。Olfactory Sniff 查询其范围内的方块或位置。World Memory 返回大量带时间戳的路径节点。嗅觉能力按实体 ID 对节点分组，分离出每个实体的路径，并计算路径新鲜度。它把候选实体交给决策器与编排器，由它们决定是否追踪。
- 嗅觉能力的每个结果中，每个实体只出现一次。同一次查询的两个子范围都返回的节点只保留一次。
- 实体的路径新鲜度取自其最新节点的时间戳。公式待确认：[C-004](../../CONFIRM.md)。
- 实体类型过滤、时间窗口与路径栈容量在 World Memory 返回结果之前限制结果。

| 访问层级 | 查询 | 调用方 | 授权 |
| ---- | ---- | ---- | ---- |
| 底层 | 按位置与按实体 | World Memory 自身，以及负责人授权的框架代码 | 支持按实体 ID 获取完整路径。Goal 不使用该层级绕过 Olfactory Sniff |
| 上层，默认 | 范围嗅探，即按位置查询 | 嗅觉能力，它为决策器与编排器服务 | Goal 与玩法代码只能以嗅觉能力的结果形式获得路径 |

### Olfactory Sniff 的查询范围

- Olfactory Sniff（嗅探）是嗅觉通道的查询。它查询区块内某位置经过的大量实体的位置轨迹。它不是视觉检测，也不是振动检测。
- Olfactory Sniff 取一个候选区域，并查询其中实体的路径痕迹。
- 候选区域是 256×256 格的水平范围，对应 16×16 个区块。
- 在候选区域之内，Olfactory Sniff 查询 16×16×16 的子范围，或由实现定义的位置粒度。
- 16×16×16 的子范围是查询范围。它不是 World Memory 存储的体积。
- 该范围是可配置参数。Olfactory Sniff 结合时间衰减、路径栈容量与实体类型过滤，返回候选实体及其最新位置与路径新鲜度。
- 这些范围由负责人提出，尚未最终拍板：[C-007](../../CONFIRM.md)。

### EntityAI 的访问

- EntityAI 不提供路径或事件存储能力，也不实现 Replay 或录屏。它只有一个按位置查询 World Memory 的能力，只有读操作。
- EntityAI 在 `EntityMemory` 之外，只在本地保留决策所需的查询引用或结构化结果。它不复制该存储，也不把世界事件放进单个实体的记忆。
- 本地引用失效后即丢弃，EntityAI 需要时重新查询 World Memory。EntityAI 不保留已消失实体的历史路径。
- 短期感知、物理与心理状态、关系对、长期目标、计划与子目标只存在 `EntityMemory` 中。World Memory 不保存其中任何一项。
- Goal 与玩法代码收到 Olfactory Sniff 的结果：带已分离路径与新鲜度的候选实体。默认情况下，它们不按实体 ID 直接获取某个实体的完整路径。

### 待拍板场景：通过路径数据追踪

- 状态：负责人尚未拍板的场景。问题记录在 [C-004](../../CONFIRM.md)。负责人回答之前，该场景不属于已确认设计。
- 原版 Minecraft 只有 Warden 具有 sniff。没有原版生物会凭嗅觉追踪另一个实体的轨迹。该场景是 World Memory 提供的历史路径数据的一种应用。驯服的狼在其范围内进行 Olfactory Sniff，嗅觉能力从返回的节点中分离出主人的路径，效果类似凭嗅觉追踪。
- EntityAI 把读取到的轨迹转换为结构化感知线索，例如轨迹的方向。决策器把这些线索作为感知输入。
- EntityAI 仍然不记录、不向 World Memory 写入，不在单个实体的记忆中保留完整路径，也不把其他世界事件放进该记忆。
- 轨迹的长度与采样粒度尚未确定。
- 该场景不改变 World Memory 的规则：一个有界栈，从栈顶压入、从栈顶向栈底读取，淘汰最旧节点，带时间窗口，实体死亡或消失时由 World Memory 删除该栈。

## 目标持久化与恢复

### 快照内容

单个实体的快照包含：

- 通过保留规则的长期目标，带对象、参数、优先级与过期 tick。
- 激活目标的 ID。
- 已确认知识条目，带来源与版本。

快照从不包含：

- 短期感知与动作结果。
- 中期状态，除非 [C-003](../../CONFIRM.md) 选择可选缓存。
- 计划、子目标、子目标进度与暂停的计划。
- World Memory 的历史路径。World Memory 拥有自己的存储。

### 保存时的保留条件

钩子只有在以下条件全部成立时才写入一个目标：

1. `persistence` 属性为 `world`。会话目标（包括逃生目标）从不写入。
2. 目标在保存 tick 未过期。
3. 目标未完成、未失败、未取消。

### 加载时的恢复条件

框架只有在以下条件全部成立时才恢复一个已存储的目标：

1. 目标在当前 tick 未过期。
2. 对象引用可解析：目标实体存在，或目标位置有效。
3. 目标记录的知识版本与已加载的知识库一致。

- 不满足任一条件的目标不予恢复。它以过期、消失或不可行结束，不再作为候选目标出现。
- 框架优先恢复保存的激活目标。决策器结合当前感知确认该目标，随后编排器为它生成新计划。紧急抢占的规则与运行中的会话相同。
- 计划与子目标进度不存储。编排器依据恢复后的目标重建计划。
- 原版 Minecraft 移除实体时，框架丢弃其运行时内存，并在下一个检查点移除其快照条目。框架不阻止移除。

## 编排驱动

- 编排器有一个驱动接口。驱动器负责生成、维护、调整目标的计划。
- 接口之后存在两种驱动。当前阶段使用模型驱动，因为实现更简单。代码或脚本驱动属于后续工作，运行开销更低。

| 驱动 | 状态 | 计划如何产生 | 开销 |
| ---- | ---- | ---- | ---- |
| 模型驱动 | 当前 | 模型在允许集合内选择能力与参数，由框架组装计划 | 每次计划请求调用一次模型，带来延迟与服务成本 |
| 代码或脚本驱动 | 未来 | 按目标类型编写的计划规则或模板，用代码或脚本实现 | 不调用模型，运行开销更低 |

- 两种驱动都经过同一套 Goal、Plan、优先级抢占、完成检测、沙箱校验与安全策略。
- 在两种驱动之间切换，不改变实体的行为语义。
- 模型从不直接控制游戏。它的输出是在允许能力中做选择，并且只有在参数校验与沙箱通过之后才执行。

## 接口

| 调用方 | 方向 | 契约 | 状态 |
| ---- | ---- | ---- | ---- |
| 决策器到记忆 | 出站调用 | `MemoryWriter.saveGoal(Goal)`、`setActiveGoal(String)`、`removeGoal(String)` 存储决策选出的目标 | 已实现 |
| 编排器到记忆 | 出站调用 | `Orchestrator.submit(String goalId, List<PlanStep> steps)` 通过 `MemoryView.goal(goalId)` 读取优先级 | 建议：取代 `submit` 的优先级参数 |
| 驱动器到编排器 | 入站调用 | 驱动器把目标的步骤与子目标作为计划提案返回；编排器校验并执行 | 建议 |
| 编排器到能力 | 出站调用 | 先执行 `CapabilitySandbox.validate(capabilityId, arguments)`，再执行 `Capability.execute(arguments)` | 已实现 |
| 编排器到监听器 | 事件 | `onStepFinished`、`onPlanFinished`、`onInterrupted` 汇报进度与中断 | 已实现 |
| 加载器适配层到框架 | 入站调用 | 快照存储契约 `save(entityId, snapshot)` 与 `load(entityId)`，在世界存档与实体加载时调用 | 建议 |
| EntityAI 到 World Memory | 出站调用 | MCP 式只读的位置查询，返回带时间戳的有效路径节点。该接口没有写操作。按实体查询完整路径只存在于底层 | 外部依赖：World Memory 拥有自己的存储 |

## 数据

| 数据 | 存储位置 | 归属 | 迁移 |
| ---- | ---- | ---- | ---- |
| 感知条目 | 运行时内存，`EntityMemory` | 记忆 | 无 |
| 动作结果 | 运行时内存，`EntityMemory` | 记忆 | 无 |
| 物理与心理状态 | 运行时内存，`EntityMemory` | 记忆 | 无 |
| 关系对 | 运行时内存，`EntityMemory` | 记忆 | 无 |
| 目标 | 运行时内存；`persistence` 为 `world` 时经快照写入世界存档 | 记忆 | 增量：`Goal` 增加 `persistence` 字段；逃生目标设为 `session` |
| 已确认知识条目 | 模组配置，并经快照写入世界存档 | 知识 | 增量：每个晋升条目带来源与版本 |
| 计划与子目标 | 运行时内存，`Plan` | 编排 | 无 |
| 目标快照 | 世界存档，经加载器适配层 | 记忆 | 新增：带版本字段的快照格式 |
| 历史路径节点 | World Memory 的存储 | World Memory | 无：EntityAI 不写入 |
| 本地查询引用或结果 | 读取实体的运行时内存，不属于 `EntityMemory` | 查询 World Memory 的能力 | 无 |

## 流程

1. 目标选择：感知自然留在运行时内存，决策器读取知识、记忆与感知，返回带等级的目标。
2. 记忆写入：记忆系统存储该目标并把它设为激活目标。
3. 计划生成：编排器向其驱动器请求计划，计划包含能力步骤与子目标。
4. 执行：每个 tick 编排器检查安全策略，在沙箱中校验步骤，执行步骤，并把结果汇报给监听器。
5. 完成：编排器检查目标与各子目标的完成条件，目标达成时结束计划。
6. 存档检查点：世界存档时，加载器适配层调用保存钩子，钩子写入每个有变更实体的快照。
7. 恢复：实体加载时，加载器适配层调用 `load`，框架应用恢复条件，决策器确认恢复的激活目标。

- 异常：安全策略中断某一步骤。计划带着步骤下标暂停，决策器重新评估目标与等级，决策器确认目标后计划从保存的步骤恢复。
- 异常：某一步骤校验或执行失败。计划失败，决策器重新评估目标。

## 失败模式

| 条件 | 信号 | 响应 | 恢复 |
| ---- | ---- | ---- | ---- |
| 世界存档期间快照写入失败 | 加载器适配层报告异常 | 框架记录失败并保留运行时内存，世界存档继续进行 | 下一个检查点重新写入快照 |
| 快照无法读取或版本未知 | 解析或版本检查失败 | 框架丢弃快照，以空目标集合启动 | 负责人查看日志；实体依据当前感知决策 |
| 恢复的目标缺少对象 | 恢复校验失败 | 目标不予恢复，以消失结束 | 决策器依据当前感知选择目标 |
| 模型驱动失败或超时 | `ModelException` | 编排器保留之前的计划或不产生计划，目标保持激活 | 下一个决策 tick 重新请求计划 |
| 驱动器提出允许能力之外的步骤 | `ValidationResult` 被拒绝 | 步骤失败，计划失败 | 决策器重新评估目标 |
| 没有 World Memory 的实现 | 查询能力找不到服务 | EntityAI 在没有历史路径数据的情况下运行 | 负责人安装实现，或接受降级行为 |
| 本地引用指向已消失的实体 | 引用无法解析 | EntityAI 丢弃该引用 | 需要时重新查询 World Memory |

## 测试计划

| 层级 | 证明内容 | 位置 |
| ---- | ---- | ---- |
| 单元 | 计划读取所属目标的优先级，等级变更作用于运行中的计划 | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/orchestration/OrchestratorTest.java` |
| 单元 | 子目标结果汇总到父目标 | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/orchestration/OrchestratorTest.java` |
| 单元 | 保留规则写入长期目标，并跳过已过期、已完成与会话目标 | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/memory/EntityMemoryTest.java` |
| 单元 | 恢复过滤拒绝已过期目标与对象缺失的目标 | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/memory/MemorySnapshotTest.java`（建议新增） |
| 单元 | 失效的本地引用被丢弃，重新查询返回有效的历史路径 | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/framework/FrameworkIntegrationTest.java` |
| 集成 | 决策、记忆与编排遵循同一套目标生命周期 | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/framework/FrameworkIntegrationTest.java` |
| 手动 | 长期目标在重启后继续，逃生目标不再出现 | 启动无界面开发服务器，让一个实体持有长期目标，执行 `save-all`，停止并重启服务器，观察该实体 |

## 待确认问题

| 问题 | 需要谁回答 | 阻塞内容 |
| ---- | ---- | ---- |
| C-001：除危险超过容忍上限之外，哪些条件把目标提升为 EMERGENCY | 项目负责人 | EMERGENCY 触发条件的实现 |
| C-002：哪些条件把目标提升为 LOCKED | 项目负责人 | LOCKED 触发条件的实现 |
| C-003：中期状态是否作为可选的启动缓存写入世界存档 | 项目负责人 | 最终的记忆存储契约与保存恢复单元 |
| C-004：是否采纳通过路径数据追踪，以及嗅觉痕迹强度的公式与衰减速率 | 项目负责人 | 该场景的感知线索 |
| C-005：一条历史路径栈的容量、时间窗口与采样间隔 | 项目负责人 | World Memory 的各项上限 |
| C-006：哪些地形变化算关键变化，是否记录容器变化，以及这些记录的数量上限与时间窗口 | 项目负责人 | World Memory 的地形与容器记录 |
| C-007：Olfactory Sniff 查询范围的各项参数 | 项目负责人 | 嗅觉通道的范围 |

待确认问题记录在[确认清单](../../CONFIRM.md)。

## 交付

| 单元 | 任务行 | 路径 |
| ---- | ---- | ---- |
| 本设计记录 | T-005 | `docs/design/entity-ai-goal-plan-memory.md`、`docs/design/entity-ai-goal-plan-memory.zh.md` |

本设计的各实现单元尚未入队。负责人要求实现时，每个单元作为独立的一行进入任务板。

## 决策

- [EntityAI 目标优先级归属](../../.agents/notes/proposed/architecture/entity-ai-goal-priority.md)
- [EntityAI 激活目标与子目标计划](../../.agents/notes/proposed/architecture/entity-ai-goal-subgoal-plan.md)
- [EntityAI 记忆晋升](../../.agents/notes/proposed/architecture/entity-ai-memory-promotion.md)
- [记忆存储边界](../../.agents/notes/proposed/architecture/entity-ai-memory-storage-boundary.md)
- [EntityAI 目标持久化快照](../../.agents/notes/proposed/architecture/entity-ai-goal-persistence.md)
- [World Memory 作为历史路径的来源](../../.agents/notes/proposed/architecture/entity-ai-position-data-source.md)
- [EntityAI World Memory 存储结构](../../.agents/notes/proposed/architecture/entity-ai-world-memory-storage.md)
- [EntityAI 基于 World Memory 的嗅觉嗅探](../../.agents/notes/proposed/architecture/entity-ai-olfactory-sniff.md)
- [EntityAI 编排驱动](../../.agents/notes/proposed/architecture/entity-ai-orchestration-drivers.md)
