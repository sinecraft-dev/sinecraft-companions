# 原版 AI 盘点：Goal、Behavior 与 Sensor

本笔记盘点原版 Minecraft AI 中的 Goal（目标）、Behavior（行为）和 Sensor（传感器）类型，并记录每一类对 EntityAI 的意义。这是一份参考文档：每一行都以类声明、控制标志、生命周期方法和源码中点名的记忆模块为依据。

## 目录

1. [范围与方法](#1-范围与方法)
2. [三个包的工作方式](#2-三个包的工作方式)
3. [Goal 盘点](#3-goal-盘点)
4. [Behavior 盘点](#4-behavior-盘点)
5. [Sensor 盘点](#5-sensor-盘点)
6. [每一类对 EntityAI 的意义](#6-每一类对-entityai-的意义)

## 1. 范围与方法

- 来源：`.gradle/minecraft-sources-26.4/net/minecraft/world/entity/ai`，即 Fabric 26.4 工具链为本仓库生成的反混淆 Minecraft 代码体。
- 覆盖的包：`goal`（73 个文件）、`behavior`（119 个文件）、`sensing`（27 个文件）。下列计数不含 `package-info.java`。
- 盘点之外：`Brain.java` 和 `ActivityData.java` 位于三个包的同级，不在本次范围内。`BodyRotationControl` 等控制类也不在范围内。
- 分类依据：每个文件中第一个类或接口声明、Goal 点名的 `Goal.Flag` 常量、Behavior 或 Sensor 点名的 `MemoryModuleType` 常量，以及每个 Sensor 的 `requires()` 集合。
- 角色列只陈述类名、父类和已点名记忆能够支持的内容。未通读类体的类，不作超出这些事实的断言。

计数：

| 包 | 抽象类或接口 | 组合、调度或工具类型 | 具体实现 |
| ---- | ---- | ---- | ---- |
| `goal` | 5 | 2 | 64（`goal` 下 55 个，`goal/target` 下 9 个） |
| `behavior` | 6 | 11，另有 1 个包装配类 | 98（41 个 `Behavior` 子类，57 个静态工厂类） |
| `sensing` | 2 | 2 | 22 个传感器 |

## 2. 三个包的工作方式

### 2.1 Goal：带控制标志的优先级调度

- `Goal` 声明生命周期：`canUse()`、`canContinueToUse()`、`isInterruptable()`、`start()`、`stop()`、`requiresUpdateEveryTick()` 和 `tick()`。
- `Goal.Flag` 有四个值：`MOVE`、`LOOK`、`JUMP` 和 `TARGET`。Goal 通过 `setFlags` 声明它需要的标志。
- `GoalSelector` 把每个 Goal 包进带整数优先级的 `WrappedGoal`，并在 `lockedFlags` 中为每个标志保存一个运行中的 Goal。
- 每次 `tick()` 时，调度器停止这样的运行中 Goal：它需要的某个标志被禁用，或 `canContinueToUse()` 返回 false。
- 当 `canUse()` 返回 true，且它声明的每个标志都空闲或由可被它替换的 Goal 持有时，该 Goal 启动。调度器停止这些标志的原持有者，把标志锁定给新 Goal，然后调用 `start()`。
- 不声明任何标志的 Goal 不锁定任何通道，也不会被基于标志的替换停止。
- 当 Goal 不要求每刻更新时，`adjustedTickDelay()` 通过 `reducedTickDelay()` 把刻数减半。

### 2.2 Behavior：记忆条件加限时运行

- `BehaviorControl<E>` 是契约：`getStatus()`、`getRequiredMemories()`、`tryStart()`、`tickOrStop()`、`doStop()` 和 `debugString()`。
- `Behavior<E>` 实现该契约，持有一个从 `MemoryModuleType` 到 `MemoryStatus`（`VALUE_PRESENT`、`VALUE_ABSENT`、`REGISTERED`）的入口条件表，以及最短和最长时长。默认时长为 60 刻。
- 当每个入口条件都与 Brain 匹配且 `checkExtraStartConditions()` 返回 true 时，`tryStart()` 成功。它在最短与最长时长之间随机取一个时长，然后调用 `start()`。
- 当行为仍在时长内且 `canStillUse()` 返回 true 时，`tickOrStop()` 调用 `tick()`；否则调用 `doStop()`。
- `GateBehavior<E>` 持有一个带权重的子控制列表、入口条件、退出时擦除的记忆集合、`OrderPolicy`（`ORDERED` 或 `SHUFFLED`）和 `RunningPolicy`（`RUN_ONE` 或 `TRY_ALL`）。`RunOne<E>` 是预设为 `SHUFFLED` 加 `RUN_ONE` 的 `GateBehavior`。
- `OneShot<E>` 在 `tryStart()` 时运行一次 `trigger()`，并在下一次 `tickOrStop()` 时停止。
- `behavior/declarative` 下的 `Trigger`、`MemoryCondition`、`MemoryAccessor` 和 `BehaviorBuilder` 用记忆条件（`Absent`、`Present`、`Registered`）和一个接收匹配记忆值的函数体来构建 `OneShot`。
- 许多 behavior 类是静态工厂：类本身不保存状态，由 `create` 方法返回 `BehaviorControl` 或 `OneShot`。

### 2.3 Sensing：周期性扫描并写入记忆

- `Sensor<E>` 持有扫描频率和一个随机启动延迟。计数器归零时，它的 `tick()` 调用 `doTick()`。
- `Sensor()` 把扫描频率设为 20 刻。`NearestBedSensor` 传入 20，`SecondaryPoiSensor` 传入 40，`GolemSensor` 和 `MobSensor` 通过构造参数接收频率。
- `requires()` 列出传感器读写的记忆。
- `Sensor` 上的静态辅助方法按实体的追踪范围用 `TargetingConditions` 检验目标：`isEntityTargetable`、`isEntityAttackable`、`isEntityAttackableIgnoringLineOfSight` 和 `rememberPositives`。
- `Sensing` 用 `seen` 集合和 `unseen` 集合按刻缓存视线结果。`TargetGoal.canContinueToUse()` 通过 `mustSee` 读取该缓存。
- `SensorType<U>` 是带工厂的注册表条目。它注册了 24 个传感器类型，从 `DUMMY` 和 `NEAREST_ITEMS` 到猪灵、疣猪、青蛙、美西螈、鹦鹉螺、监守者、旋风人和犰狳的物种专用条目。
- 该包中没有以听觉或嗅觉命名的类。其传感器点名的记忆覆盖实体列表、物品和方块搜索、兴趣点、受伤状态、水中状态和诱惑玩家。

## 3. Goal 盘点

Flags 列出类在自己的构造函数中点名的 `Goal.Flag` 值。`inherited` 表示该类未点名任何标志并沿用父类的标志。`none` 表示该类及其父类都未点名标志。

### 3.1 基类与调度类型

| 类 | 种类 | 角色 |
| ---- | ---- | ---- |
| `Goal` | 抽象类 | 每个 Goal 的生命周期与控制标志 |
| `GoalSelector` | 类 | 优先级列表、按标志加锁、Goal 的启动与停止 |
| `WrappedGoal` | 类 | 带优先级和运行状态的 Goal，委托每个生命周期调用 |
| `TargetGoal` | 抽象类 | 目标 Goal 的基类；在保留目标前检查攻击许可、队伍、追踪距离和视线 |
| `MoveToBlockGoal` | 抽象类 | 搜索方块位置并走过去的 Goal 的基类；声明 `MOVE` 和 `JUMP` |
| `DoorInteractGoal` | 抽象类 | 处理当前路径上门的 Goal 的基类 |
| `JumpGoal` | 抽象类 | 以竖直速度离开表面的 Goal 的基类；声明 `MOVE` 和 `JUMP` |

### 3.2 目标 Goal（`goal/target`）

| 类 | 继承 | Flags | 角色 |
| ---- | ---- | ---- | ---- |
| `HurtByTargetGoal` | `TargetGoal` | `TARGET` | 把伤害该实体的实体设为目标 |
| `NearestAttackableTargetGoal` | `TargetGoal` | `TARGET` | 把符合类与目标条件的最近实体设为目标 |
| `NearestAttackableWitchTargetGoal` | `NearestAttackableTargetGoal` | inherited | 把女巫设为目标 |
| `NearestHealableRaiderTargetGoal` | `NearestAttackableTargetGoal` | inherited | 把受伤的袭击者设为目标 |
| `NonTameRandomTargetGoal` | `NearestAttackableTargetGoal` | inherited | 动物未被驯服时把随机的匹配实体设为目标 |
| `OwnerHurtByTargetGoal` | `TargetGoal` | `TARGET` | 把伤害主人的实体设为目标 |
| `OwnerHurtTargetGoal` | `TargetGoal` | `TARGET` | 把主人攻击的实体设为目标 |
| `DefendVillageTargetGoal` | `TargetGoal` | `TARGET` | 把伤害村民或村庄铁傀儡的实体设为目标 |
| `ResetUniversalAngerTargetGoal` | `Goal` | none | 重置普遍愤怒生物的愤怒状态 |

### 3.3 攻击 Goal

| 类 | 继承 | Flags | 角色 |
| ---- | ---- | ---- | ---- |
| `MeleeAttackGoal` | `Goal` | `MOVE`、`LOOK` | 走向目标并在攻击距离内打击 |
| `ZombieAttackGoal` | `MeleeAttackGoal` | inherited | 举臂的近战攻击 |
| `OcelotAttackGoal` | `Goal` | `MOVE`、`LOOK` | 靠近后跳起攻击 |
| `RangedAttackGoal` | `Goal` | `MOVE`、`LOOK` | 保持攻击距离并调用 `RangedAttackMob` |
| `RangedBowAttackGoal` | `Goal` | `MOVE`、`LOOK` | 弓攻击 |
| `RangedCrossbowAttackGoal` | `Goal` | `MOVE`、`LOOK` | 弩攻击 |
| `SwellGoal` | `Goal` | `MOVE` | 在目标附近停止移动并膨胀 |
| `LeapAtTargetGoal` | `Goal` | `JUMP`、`MOVE` | 朝目标跳跃 |
| `SpearUseGoal` | `Goal` | `MOVE`、`LOOK` | 对目标使用长矛 |

### 3.4 移动与导航 Goal

| 类 | 继承 | Flags | 角色 |
| ---- | ---- | ---- | ---- |
| `RandomStrollGoal` | `Goal` | `MOVE` | 走向附近的随机位置 |
| `WaterAvoidingRandomStrollGoal` | `RandomStrollGoal` | inherited | 避开水的随机漫步 |
| `WaterAvoidingRandomFlyingGoal` | `WaterAvoidingRandomStrollGoal` | inherited | 飞行的随机漫步 |
| `RandomSwimmingGoal` | `RandomStrollGoal` | inherited | 随机游动 |
| `GolemRandomStrollInVillageGoal` | `RandomStrollGoal` | inherited | 村庄范围内的随机漫步 |
| `MoveBackToVillageGoal` | `RandomStrollGoal` | inherited | 走向村庄 |
| `MoveThroughVillageGoal` | `Goal` | `MOVE` | 穿过村庄 |
| `StrollThroughVillageGoal` | `Goal` | `MOVE` | 向村庄漫步 |
| `PanicGoal` | `Goal` | `MOVE` | 跑向陆地上的随机位置 |
| `AvoidEntityGoal` | `Goal` | `MOVE` | 远离一定距离内的某类实体 |
| `FollowMobGoal` | `Goal` | `MOVE`、`LOOK` | 跟随另一个生物 |
| `FollowOwnerGoal` | `Goal` | `MOVE`、`LOOK` | 跟随主人 |
| `FollowParentGoal` | `Goal` | none | 幼年动物跟随父代动物 |
| `FollowFlockLeaderGoal` | `Goal` | none | 鱼群跟随领头鱼 |
| `FollowPlayerRiddenEntityGoal` | `Goal` | none | 跟随被玩家骑乘的实体 |
| `LlamaFollowCaravanGoal` | `Goal` | `MOVE` | 羊驼加入另一只羊驼后面的队伍 |
| `MoveTowardsTargetGoal` | `Goal` | `MOVE` | 移向当前目标 |
| `MoveTowardsRestrictionGoal` | `Goal` | `MOVE` | 移向限制位置 |
| `PathfindToRaidGoal` | `Goal` | `MOVE` | 走向袭击 |
| `RunAroundLikeCrazyGoal` | `Goal` | `MOVE` | 被玩家骑乘未驯服坐骑时乱跑 |
| `InteractGoal` | `LookAtPlayerGoal` | `LOOK`、`MOVE` | 看向并移向匹配的实体 |
| `OpenDoorGoal` | `DoorInteractGoal` | none | 开门并在通过后关门 |
| `BreakDoorGoal` | `DoorInteractGoal` | none | 破坏规则与难度检查通过后，破坏路径上关闭的门 |

### 3.5 注视 Goal

| 类 | 继承 | Flags | 角色 |
| ---- | ---- | ---- | ---- |
| `LookAtPlayerGoal` | `Goal` | `LOOK` | 看向范围内最近的匹配实体 |
| `LookAtTradingPlayerGoal` | `LookAtPlayerGoal` | inherited | 看向交易的玩家 |
| `RandomLookAroundGoal` | `Goal` | `MOVE`、`LOOK` | 随机选取注视方向 |
| `BegGoal` | `Goal` | `LOOK` | 看向持有诱惑物品的玩家 |

### 3.6 生存与环境 Goal

| 类 | 继承 | Flags | 角色 |
| ---- | ---- | ---- | ---- |
| `FloatGoal` | `Goal` | `JUMP` | 在液体中跳跃以保持浮在水面 |
| `BreathAirGoal` | `Goal` | `MOVE`、`LOOK` | 空气耗尽时移向空气 |
| `ClimbOnTopOfPowderSnowGoal` | `Goal` | `JUMP` | 爬到细雪顶部 |
| `FleeSunGoal` | `Goal` | `MOVE` | 移向阳光外的位置 |
| `RestrictSunGoal` | `Goal` | none | 为 `FleeSunGoal` 选取阴凉位置 |
| `EatBlockGoal` | `Goal` | `MOVE`、`LOOK`、`JUMP` | 吃草之类的方块 |
| `TryFindLiquidGoal` | `Goal` | none | 寻找附近的液体位置 |
| `DolphinJumpGoal` | `JumpGoal` | inherited | 跃出水面 |
| `RandomStandGoal` | `Goal` | none | 随机站立一段时间 |
| `CatLieOnBlockGoal` | `MoveToBlockGoal` | `JUMP`、`MOVE` | 躺在符合条件的方块上 |
| `CatSitOnBlockGoal` | `MoveToBlockGoal` | inherited | 坐在符合条件的方块上 |
| `RemoveBlockGoal` | `MoveToBlockGoal` | inherited | 走向并移除方块 |

### 3.7 繁殖、归属与交互 Goal

| 类 | 继承 | Flags | 角色 |
| ---- | ---- | ---- | ---- |
| `BreedGoal` | `Goal` | `MOVE`、`LOOK` | 走向伴侣并繁殖 |
| `TemptGoal` | `Goal` | `MOVE`、`LOOK` | 跟随持有诱惑物品的玩家 |
| `SitWhenOrderedToGoal` | `Goal` | `JUMP`、`MOVE` | 被命令时坐下 |
| `LandOnOwnersShoulderGoal` | `Goal` | none | 落到主人肩上 |
| `OfferFlowerGoal` | `Goal` | `MOVE`、`LOOK` | 向玩家献花 |
| `TradeWithPlayerGoal` | `Goal` | `JUMP`、`MOVE` | 与玩家交易 |
| `UseItemGoal` | `Goal` | none | 使用符合谓词的物品 |

## 4. Behavior 盘点

Memories 列出该类点名的 `MemoryModuleType` 常量。Returns 说明工厂产出的是 `OneShot` 还是 `BehaviorControl`。`Behavior` 子类带时长，并在 `start()` 与 `stop()` 之间保存状态。

### 4.1 框架类型

| 类 | 种类 | 角色 |
| ---- | ---- | ---- |
| `BehaviorControl` | 接口 | 每个行为节点的契约 |
| `Behavior` | 抽象类 | 入口条件、随机时长，以及 `start`、`tick`、`stop` 模板 |
| `GateBehavior` | 类 | 带权重子控制列表、顺序与运行策略、退出时擦除记忆 |
| `RunOne` | 类 | 预设 `SHUFFLED` 顺序和 `RUN_ONE` 策略的 `GateBehavior` |
| `OneShot` | 抽象类 | 运行一次触发后停止 |
| `TriggerGate` | 类 | 构建按顺序或乱序运行触发列表的 `OneShot` |
| `DoNothing` | 类 | 启动后无动作即结束的控制 |
| `ShufflingList` | 类 | 可乱序的带权重列表，带 `Codec` |
| `PositionTracker` | 接口 | 为目标提供当前位置 |
| `BlockPosTracker` | 类 | 固定方块位置的追踪器 |
| `EntityTracker` | 类 | 追踪实体的眼睛位置 |
| `BehaviorUtils` | 类 | 共享的注视、行走目标、可见性和攻击范围辅助方法 |
| `LongJumpUtil` | 类 | 跳跃向量计算 |
| `VillagerGoalPackages` | 类 | 组装村民行为列表，为核心、工作、玩耍、休息、集会、空闲、恐慌、袭击前、袭击和躲藏包设定优先级 |

### 4.2 声明式类型（`behavior/declarative`）

| 类 | 种类 | 角色 |
| ---- | ---- | ---- |
| `BehaviorBuilder` | 类 | 用记忆条件链和函数体构建 `OneShot` |
| `Trigger` | 接口 | 接收记忆访问器并在某个游戏时刻运行的一步 |
| `MemoryCondition` | 接口 | `Absent`、`Present` 和 `Registered` 三种条件及其 `MemoryStatus` |
| `MemoryAccessor` | 类 | 读写 Brain 中的一项记忆 |

### 4.3 `Behavior` 子类

| 类 | 记忆 | 角色 |
| ---- | ---- | ---- |
| `AnimalMakeLove` | `BREED_TARGET`、`IS_PANICKING`、`LOOK_TARGET`、`NEAREST_VISIBLE_LIVING_ENTITIES`、`WALK_TARGET` | 走向繁殖伴侣并繁殖 |
| `VillagerMakeLove` | `BREED_TARGET`、`HOME`、`NEAREST_VISIBLE_LIVING_ENTITIES` | 村民繁殖 |
| `AnimalPanic` | `HURT_BY`、`IS_PANICKING`、`WALK_TARGET` | 受伤后逃跑 |
| `VillagerPanicTrigger` | `BREED_TARGET`、`HURT_BY`、`INTERACTION_TARGET`、`LOOK_TARGET`、`NEAREST_HOSTILE`、`PATH`、`WALK_TARGET` | 受伤或附近有敌对生物时设置恐慌状态 |
| `Swim` | 类中未点名 | 使身体保持在水面上 |
| `LookAtTargetSink` | `LOOK_TARGET` | 应用注视目标 |
| `MoveToTargetSink` | `CANT_REACH_WALK_TARGET_SINCE`、`PATH`、`WALK_TARGET` | 计算前往行走目标的路径 |
| `FollowTemptation` | `BREED_TARGET`、`IS_PANICKING`、`LOOK_TARGET`、`TEMPTATION_COOLDOWN_TICKS`、`TEMPTING_PLAYER`、`WALK_TARGET` | 跟随诱惑玩家 |
| `Croak` | `WALK_TARGET` | 鸣叫 |
| `ChargeAttack` | `ATTACK_TARGET`、`CHARGE_COOLDOWN_TICKS` | 带冷却的冲撞攻击 |
| `PrepareRamNearestTarget` | `LOOK_TARGET`、`NEAREST_VISIBLE_LIVING_ENTITIES`、`RAM_COOLDOWN_TICKS`、`RAM_TARGET`、`WALK_TARGET` | 选取冲撞目标 |
| `RamTarget` | `RAM_COOLDOWN_TICKS`、`RAM_TARGET`、`WALK_TARGET` | 冲撞命中与冷却 |
| `LongJumpToRandomPos` | `LONG_JUMP_COOLDOWN_TICKS`、`LONG_JUMP_MID_JUMP`、`LOOK_TARGET` | 为长跳选取落点 |
| `LongJumpToPreferredBlock` | inherited | 长跳向首选方块 |
| `LongJumpMidJump` | `LONG_JUMP_COOLDOWN_TICKS`、`LONG_JUMP_MID_JUMP`、`LOOK_TARGET` | 在空中应用长跳 |
| `CrossbowAttack` | `ATTACK_TARGET`、`LOOK_TARGET` | 弩攻击 |
| `SpearApproach` | `ATTACK_TARGET`、`LOOK_TARGET`、`SPEAR_STATUS` | 持矛接近 |
| `SpearAttack` | `ATTACK_TARGET`、`LOOK_TARGET`、`SPEAR_CHARGE_POSITION`、`SPEAR_ENGAGE_TIME`、`SPEAR_STATUS` | 长矛攻击 |
| `SpearRetreat` | `ATTACK_TARGET`、`LOOK_TARGET`、`SPEAR_FLEEING_POSITION`、`SPEAR_FLEEING_TIME`、`SPEAR_STATUS` | 长矛攻击后撤退 |
| `JumpOnBed` | `NEAREST_BED`、`WALK_TARGET` | 在床上跳 |
| `SleepInBed` | `CANT_REACH_WALK_TARGET_SINCE`、`DOORS_TO_CLOSE`、`HOME`、`LAST_SLEPT`、`LAST_WOKEN`、`NEAREST_LIVING_ENTITIES`、`WALK_TARGET` | 走回家并睡觉 |
| `HarvestFarmland` | `LOOK_TARGET`、`SECONDARY_JOB_SITE`、`WALK_TARGET` | 在次级工作地点收获 |
| `UseBonemeal` | `LOOK_TARGET`、`WALK_TARGET` | 使用骨粉 |
| `WorkAtPoi` | `JOB_SITE`、`LAST_WORKED_AT_POI`、`LOOK_TARGET` | 在工作地点工作 |
| `WorkAtComposter` | `JOB_SITE` | 在堆肥桶工作 |
| `GoToPotentialJobSite` | `POTENTIAL_JOB_SITE` | 走向潜在工作地点 |
| `TradeWithVillager` | `INTERACTION_TARGET`、`NEAREST_VISIBLE_LIVING_ENTITIES` | 与另一个村民交换物品 |
| `ShowTradesToPlayer` | `INTERACTION_TARGET`、`LOOK_TARGET` | 向玩家展示交易 |
| `GiveGiftToHero` | `INTERACTION_TARGET`、`LOOK_TARGET`、`NEAREST_VISIBLE_PLAYER`、`WALK_TARGET` | 向村庄英雄赠送礼物 |
| `GoAndGiveItemsToTarget` | `LOOK_TARGET`、`WALK_TARGET` | 把物品送给目标 |
| `TransportItemsBetweenContainers` | `IS_PANICKING`、`LOOK_TARGET`、`TRANSPORT_ITEMS_COOLDOWN_TICKS`、`UNREACHABLE_TRANSPORT_BLOCK_POSITIONS`、`VISITED_BLOCK_POSITIONS`、`WALK_TARGET` | 在两个容器之间搬运物品 |
| `LookAndFollowTradingPlayerSink` | `LOOK_TARGET`、`WALK_TARGET` | 看向并跟随交易的玩家 |
| `RandomLookAround` | `GAZE_COOLDOWN_TICKS`、`LOOK_TARGET` | 带注视冷却的随机注视 |
| `CelebrateVillagersSurvivedRaid` | 类中未点名 | 村民庆祝 |
| `CountDownCooldownTicks` | 由构造函数传入的冷却记忆 | 递减一项冷却记忆 |
| `PlayTagWithOtherKids` | `INTERACTION_TARGET`、`LOOK_TARGET`、`VISIBLE_VILLAGER_BABIES`、`WALK_TARGET` | 与可见的幼年村民玩追逐 |
| `Digging` | `ATTACK_TARGET`、`WALK_TARGET` | 监守者钻入地下 |
| `Emerging` | `IS_EMERGING`、`LOOK_TARGET`、`WALK_TARGET` | 监守者破土而出 |
| `Roar` | `ATTACK_TARGET`、`ROAR_SOUND_COOLDOWN`、`ROAR_SOUND_DELAY`、`ROAR_TARGET`、`WALK_TARGET` | 监守者咆哮 |
| `SonicBoom` | `ATTACK_COOLING_DOWN`、`ATTACK_TARGET`、`SONIC_BOOM_COOLDOWN`、`SONIC_BOOM_SOUND_COOLDOWN`、`SONIC_BOOM_SOUND_DELAY` | 监守者音波攻击 |
| `Sniffing` | `ATTACK_TARGET`、`DISTURBANCE_LOCATION`、`IS_SNIFFING`、`LOOK_TARGET`、`NEAREST_ATTACKABLE`、`SNIFF_COOLDOWN`、`WALK_TARGET` | 监守者朝扰动位置嗅探 |
| `ForceUnmount` | 类中未点名 | 强制骑乘者下来 |

### 4.4 静态工厂类

| 类 | Returns | 关键记忆 | 角色 |
| ---- | ---- | ---- | ---- |
| `BabyFollowAdult` | `OneShot` | `NEAREST_VISIBLE_ADULT`、`LOOK_TARGET`、`WALK_TARGET` | 幼体跟随最近的可见成年体 |
| `SetEntityLookTarget` | `BehaviorControl`、`OneShot` | `NEAREST_VISIBLE_LIVING_ENTITIES`、`LOOK_TARGET` | 看向附近实体 |
| `SetEntityLookTargetSometimes` | `BehaviorControl` | `NEAREST_VISIBLE_LIVING_ENTITIES`、`LOOK_TARGET` | 按概率看向附近实体 |
| `SetLookAndInteract` | `BehaviorControl` | `INTERACTION_TARGET`、`LOOK_TARGET`、`NEAREST_VISIBLE_LIVING_ENTITIES` | 看向并与匹配实体交互 |
| `InteractWith` | `BehaviorControl` | `NEAREST_VISIBLE_LIVING_ENTITIES`、`LOOK_TARGET`、`WALK_TARGET` | 走向并与匹配实体交互 |
| `SetWalkTargetFromLookTarget` | `OneShot` | `LOOK_TARGET`、`WALK_TARGET` | 由注视目标设置行走目标 |
| `SetWalkTargetFromBlockMemory` | `OneShot` | `WALK_TARGET`、`CANT_REACH_WALK_TARGET_SINCE` | 由方块记忆设置行走目标 |
| `SetWalkTargetFromAttackTargetIfTargetOutOfReach` | `BehaviorControl` | `ATTACK_TARGET`、`NEAREST_VISIBLE_LIVING_ENTITIES`、`WALK_TARGET` | 攻击目标超出范围时朝它设置行走目标 |
| `SetWalkTargetAwayFrom` | `BehaviorControl`、`OneShot` | `WALK_TARGET` | 设置远离某位置或某实体的行走目标 |
| `GoToTargetLocation` | `OneShot` | `ATTACK_TARGET`、`LOOK_TARGET`、`WALK_TARGET` | 设置前往某地点的行走目标 |
| `StayCloseToTarget` | `BehaviorControl` | `LOOK_TARGET`、`WALK_TARGET` | 与目标保持一定距离之内 |
| `BackUpIfTooClose` | `OneShot` | `ATTACK_TARGET`、`NEAREST_VISIBLE_LIVING_ENTITIES`、`WALK_TARGET` | 远离攻击目标 |
| `RandomStroll` | `OneShot`、`BehaviorControl` | `WALK_TARGET` | 陆地、飞行或水中的随机漫步 |
| `InsideBrownianWalk` | `BehaviorControl` | `WALK_TARGET` | 小范围随机走动 |
| `VillageBoundRandomStroll` | `OneShot` | `WALK_TARGET` | 村庄范围内的随机漫步 |
| `StrollToPoi` | `BehaviorControl` | `WALK_TARGET` | 漫步到兴趣点 |
| `StrollToPoiList` | `BehaviorControl` | `WALK_TARGET` | 漫步到列表中的一个兴趣点 |
| `StrollAroundPoi` | `OneShot` | `WALK_TARGET` | 绕兴趣点漫步 |
| `MoveToSkySeeingSpot` | `OneShot` | `WALK_TARGET` | 走向能看到天空的位置 |
| `GoToClosestVillage` | `BehaviorControl` | `WALK_TARGET` | 走向最近的村庄 |
| `SetClosestHomeAsWalkTarget` | `BehaviorControl` | `HOME`、`WALK_TARGET` | 把行走目标设为最近的住所 |
| `LocateHidingPlace` | `OneShot` | `BREED_TARGET`、`HIDING_PLACE`、`HOME`、`INTERACTION_TARGET`、`PATH` | 选取躲藏地点 |
| `TryFindLand` | `BehaviorControl` | `ATTACK_TARGET`、`LOOK_TARGET`、`WALK_TARGET` | 为处于液体中的实体寻找陆地 |
| `TryFindLandNearLiquid` | `BehaviorControl` | `ATTACK_TARGET`、`LOOK_TARGET`、`WALK_TARGET` | 在液体附近寻找陆地 |
| `TryFindLiquid` | `BehaviorControl` | `ATTACK_TARGET`、`LOOK_TARGET`、`WALK_TARGET` | 寻找液体 |
| `TryLaySpawnOnFluidNearLand` | `BehaviorControl` | `IS_PREGNANT`、`ATTACK_TARGET`、`WALK_TARGET` | 寻找产卵的液体位置 |
| `GoToWantedItem` | `BehaviorControl` | `NEAREST_VISIBLE_WANTED_ITEM`、`ITEM_PICKUP_COOLDOWN_TICKS`、`WALK_TARGET` | 走向想要的物品 |
| `Mount` | `BehaviorControl` | `RIDE_TARGET`、`LOOK_TARGET`、`WALK_TARGET` | 骑乘目标 |
| `DismountOrSkipMounting` | `BehaviorControl` | `RIDE_TARGET` | 下坐骑或跳过骑乘 |
| `StartAttacking` | `BehaviorControl` | `ATTACK_TARGET`、`CANT_REACH_WALK_TARGET_SINCE` | 设置攻击目标 |
| `MeleeAttack` | `OneShot` | `ATTACK_TARGET`、`ATTACK_COOLING_DOWN`、`NEAREST_VISIBLE_LIVING_ENTITIES` | 在范围内打击攻击目标 |
| `StopAttackingIfTargetInvalid` | `BehaviorControl` | `ATTACK_TARGET`、`CANT_REACH_WALK_TARGET_SINCE` | 清除无效的攻击目标 |
| `StopBeingAngryIfTargetDead` | `BehaviorControl` | `ANGRY_AT` | 目标死亡时清除愤怒 |
| `StartCelebratingIfTargetDead` | `BehaviorControl` | `ATTACK_TARGET`、`ANGRY_AT`、`CELEBRATE_LOCATION`、`DANCING` | 目标死亡时庆祝 |
| `BecomePassiveIfMemoryPresent` | `BehaviorControl` | `ATTACK_TARGET`、`PACIFIED` | 被安抚时放弃攻击目标 |
| `VillagerCalmDown` | `BehaviorControl` | `HURT_BY`、`HURT_BY_ENTITY`、`NEAREST_HOSTILE` | 平息村民的愤怒 |
| `SetRoarTarget` | `BehaviorControl` | `ATTACK_TARGET`、`ROAR_TARGET`、`CANT_REACH_WALK_TARGET_SINCE` | 设置监守者的咆哮目标 |
| `SetWardenLookTarget` | `BehaviorControl` | `ATTACK_TARGET`、`DISTURBANCE_LOCATION`、`ROAR_TARGET`、`LOOK_TARGET` | 设置监守者的注视目标 |
| `TryToSniff` | `BehaviorControl` | `DISTURBANCE_LOCATION`、`IS_SNIFFING`、`NEAREST_ATTACKABLE`、`SNIFF_COOLDOWN`、`WALK_TARGET` | 让监守者开始嗅探 |
| `InteractWithDoor` | `BehaviorControl` | `DOORS_TO_CLOSE`、`NEAREST_LIVING_ENTITIES`、`PATH` | 开关路径上的门 |
| `AcquirePoi` | `BehaviorControl` | 类中未点名 | 占用一个兴趣点 |
| `AssignProfessionFromJobSite` | `BehaviorControl` | `JOB_SITE`、`POTENTIAL_JOB_SITE` | 依据工作地点分配职业 |
| `ResetProfession` | `BehaviorControl` | `JOB_SITE` | 重置职业 |
| `YieldJobSite` | `BehaviorControl` | `JOB_SITE`、`NEAREST_LIVING_ENTITIES`、`POTENTIAL_JOB_SITE`、`WALK_TARGET` | 让出工作地点 |
| `PoiCompetitorScan` | `BehaviorControl` | `JOB_SITE`、`NEAREST_LIVING_ENTITIES` | 扫描工作地点的竞争者 |
| `ValidateNearbyPoi` | `BehaviorControl` | 类中未点名 | 校验附近的兴趣点 |
| `ReactToBell` | `BehaviorControl` | `HEARD_BELL_TIME` | 对听到的钟声作出反应 |
| `RingBell` | `BehaviorControl` | `MEETING_POINT` | 在集会点敲钟 |
| `SocializeAtBell` | `OneShot` | `MEETING_POINT`、`INTERACTION_TARGET`、`NEAREST_VISIBLE_LIVING_ENTITIES`、`WALK_TARGET` | 在集会点社交 |
| `SetHiddenState` | `BehaviorControl` | `HEARD_BELL_TIME`、`HIDING_PLACE` | 设置躲藏状态 |
| `SetRaidStatus` | `BehaviorControl` | 类中未点名 | 设置袭击状态记忆 |
| `ResetRaidStatus` | `BehaviorControl` | 类中未点名 | 清除袭击状态记忆 |
| `CopyMemoryWithExpiry` | `BehaviorControl` | 类中未点名 | 带过期时间地复制记忆 |
| `EraseMemoryIf` | `BehaviorControl` | 类中未点名 | 谓词成立时擦除记忆 |
| `UpdateActivityFromSchedule` | `BehaviorControl` | 类中未点名 | 依据日程更新当前活动 |
| `WakeUp` | `BehaviorControl` | 类中未点名 | 醒来 |

## 5. Sensor 盘点

扫描频率列中，`default` 表示该类使用 `Sensor()` 构造函数，否则为它传入的值，`constructor` 表示它通过参数接收频率。`requires()` 列出传感器在其 `requires()` 方法中点名的记忆模块。Registered names 是创建该传感器的 `SensorType` 常量。

| 传感器 | 继承 | 扫描频率 | `requires()` | Registered `SensorType` |
| ---- | ---- | ---- | ---- | ---- |
| `NearestLivingEntitySensor` | `Sensor` | default | `NEAREST_LIVING_ENTITIES`、`NEAREST_VISIBLE_LIVING_ENTITIES` | `NEAREST_LIVING_ENTITIES` |
| `NearestVisibleLivingEntitySensor` | `Sensor` | default | `getMemoryToSet()`、`NEAREST_VISIBLE_LIVING_ENTITIES` | 抽象类 |
| `NearestItemSensor` | `Sensor<Mob>` | default | `NEAREST_VISIBLE_WANTED_ITEM` | `NEAREST_ITEMS` |
| `NearestBedSensor` | `Sensor<Mob>` | 20 | `NEAREST_BED` | `NEAREST_BED` |
| `PlayerSensor` | `Sensor` | default | `NEAREST_PLAYERS`、`NEAREST_VISIBLE_PLAYER`、`NEAREST_VISIBLE_ATTACKABLE_PLAYER`、`NEAREST_VISIBLE_ATTACKABLE_PLAYERS` | `NEAREST_PLAYERS` |
| `HurtBySensor` | `Sensor` | default | `HURT_BY`、`HURT_BY_ENTITY` | `HURT_BY` |
| `IsInWaterSensor` | `Sensor` | default | `IS_IN_WATER` | `IS_IN_WATER` |
| `AdultSensor` | `Sensor` | default | `NEAREST_VISIBLE_ADULT`、`NEAREST_VISIBLE_LIVING_ENTITIES` | `NEAREST_ADULT` |
| `AdultSensorAnyType` | `AdultSensor` | inherited | inherited | `NEAREST_ADULT_ANY_TYPE` |
| `TemptingSensor` | `Sensor<PathfinderMob>` | default | `TEMPTING_PLAYER` | `FOOD_TEMPTATIONS`、`FROG_TEMPTATIONS`、`NAUTILUS_TEMPTATIONS` |
| `VillagerBabiesSensor` | `Sensor` | default | `VISIBLE_VILLAGER_BABIES` | `VILLAGER_BABIES` |
| `VillagerHostilesSensor` | `NearestVisibleLivingEntitySensor` | default | inherited | `VILLAGER_HOSTILES` |
| `SecondaryPoiSensor` | `Sensor<Villager>` | 40 | `SECONDARY_JOB_SITE` | `SECONDARY_POIS` |
| `GolemSensor` | `Sensor` | constructor | `NEAREST_LIVING_ENTITIES`、`GOLEM_DETECTED_RECENTLY` | `GOLEM_DETECTED` |
| `MobSensor` | `Sensor` | constructor | `NEAREST_LIVING_ENTITIES` | `ARMADILLO_SCARE_DETECTED` |
| `PiglinSpecificSensor` | `Sensor` | default | `NEAREST_VISIBLE_LIVING_ENTITIES`、`NEAREST_LIVING_ENTITIES`、`NEAREST_VISIBLE_NEMESIS`、`NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD`、`NEAREST_PLAYER_HOLDING_WANTED_ITEM`、`NEAREST_VISIBLE_HUNTABLE_HOGLIN`、`NEAREST_VISIBLE_BABY_HOGLIN`、`NEAREST_VISIBLE_ADULT_PIGLINS`、`NEARBY_ADULT_PIGLINS`、`NEAREST_REPELLENT`、`VISIBLE_ADULT_PIGLIN_COUNT`、`VISIBLE_ADULT_HOGLIN_COUNT`、`NEAREST_VISIBLE_ZOMBIFIED` | `PIGLIN_SPECIFIC_SENSOR` |
| `PiglinBruteSpecificSensor` | `Sensor` | default | `NEAREST_VISIBLE_LIVING_ENTITIES`、`NEAREST_VISIBLE_NEMESIS`、`NEARBY_ADULT_PIGLINS` | `PIGLIN_BRUTE_SPECIFIC_SENSOR` |
| `HoglinSpecificSensor` | `Sensor<Hoglin>` | default | `NEAREST_VISIBLE_LIVING_ENTITIES`、`NEAREST_REPELLENT`、`NEAREST_VISIBLE_ADULT_PIGLIN`、`NEAREST_VISIBLE_ADULT_HOGLINS`、`VISIBLE_ADULT_PIGLIN_COUNT`、`VISIBLE_ADULT_HOGLIN_COUNT` | `HOGLIN_SPECIFIC_SENSOR` |
| `AxolotlAttackablesSensor` | `NearestVisibleLivingEntitySensor` | default | inherited、`HAS_HUNTING_COOLDOWN` | `AXOLOTL_ATTACKABLES` |
| `FrogAttackablesSensor` | `NearestVisibleLivingEntitySensor` | default | inherited、`UNREACHABLE_TONGUE_TARGETS` | `FROG_ATTACKABLES` |
| `WardenEntitySensor` | `NearestLivingEntitySensor<Warden>` | default | inherited、`NEAREST_ATTACKABLE` | `WARDEN_ENTITY_SENSOR` |
| `BreezeAttackEntitySensor` | `NearestLivingEntitySensor<Breeze>` | default | inherited、`NEAREST_ATTACKABLE` | `BREEZE_ATTACK_ENTITY_SENSOR` |
| `DummySensor` | `Sensor` | default | 无 | `DUMMY` |

`Sensing` 和 `SensorType` 不是传感器：`Sensing` 是按刻计算的视线缓存，`SensorType` 是带工厂的注册表条目。

## 6. 每一类对 EntityAI 的意义

- Sensor（传感器）是感知来源。一个传感器有扫描频率、与追踪范围绑定的距离、视线检查，以及它在 `requires()` 中点名的一组固定记忆。在 EntityAI 中，每个感知通道把这些值作为代价与限制参数；传感器结果是短期感知，只有经过决策筛选和编排确认后才进入中期记忆。
- Goal 是带控制通道的行为方案。`Goal.Flag` 给出了原版锁定的四个通道：移动、注视、跳跃和目标。EntityAI 不把原版 Goal 注册为能力工具：其中的移动、攻击和方块操作是 core 工具的候选，条件和目标选择属于玩法定义的目标与决策步骤。
- Behavior 是由记忆驱动的行为方案。值得保留的是入口条件表、退出时擦除的记忆集合以及最短和最长时长：行为从记忆状态启动，因超时或 `canStillUse` 检查失败而结束。这与 EntityAI 的规则一致：记忆变化触发重新决策，目标未变则保持当前计划。
- `VillagerGoalPackages` 按活动把行为组装成带优先级的包。EntityAI 在玩法模组层面保留这种分组方式：由模组定义目标包，由决策步骤在其中选择。
- 三个包中没有任何类在目标之间做仲裁。`GoalSelector` 只通过优先级和标志替换解决冲突。EntityAI 让 core 不参与仲裁，并按项目规则通过决策与沙箱规则应用抢占矩阵。
