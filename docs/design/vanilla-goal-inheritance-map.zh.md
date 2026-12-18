# 原版 Goal 继承结构与选择器映射

状态：参考 | 负责人：项目负责人 | 最后复核：2026-12-18
复核触发条件：Minecraft 源码根切换到其他版本，或仓库中加入自定义 Goal 类。

## 1. 范围与方法

- 源码根：`.gradle/minecraft-sources-26.4`，即 26.4 工具链为本仓库生成的反混淆 Minecraft 源码。共 7536 个 `.java` 文件，其中 7107 个位于 `net/minecraft/` 下。
- 回答的问题：哪些类继承或实现了原版 Goal（目标）系统，`Mob` 在哪里持有目标选择器，注册自定义 Goal 存在哪些入口。
- 按指示不纳入：如何从外部拿到某个存活实体的选择器，以及如何停止或注销原版 Goal。第 3 节标明这部分归谁负责。本文只记录声明。
- 配套参考：[vanilla-ai-inventory.zh.md](vanilla-ai-inventory.zh.md) 按控制标志和职责逐个列出 Goal。本文补充继承与接口实现结构，并附源码位置。

方法：

1. 扫描源码根下每个 `.java` 文件的 `class`、`interface`、`enum`、`record` 声明。嵌套类型按花括号深度还原，所以 `Phantom` 内部的 Goal 记为 `Phantom.PhantomGoal`，而不是顶层类。
2. 结果：10044 个类型声明。其中 1116 个声明引用了源码树中不存在的父类型，例如 `java.lang.Iterable`，或由加载器 API 注入到类里的接口。
3. 当一条 `extends` 声明链能到达 `net.minecraft.world.entity.ai.goal.Goal` 时，该类属于 Goal 谱系。
4. 交叉核对：在 `net/minecraft` 下用纯文本检索 `class <Name> extends Goal {`，得到 99 处命中。扫描得到的 `Goal` 直接子类同样是 99 个。

局限：

- 匿名类不记录。`GoalSelector` 的 `NO_GOAL` 常量持有一个匿名的 `Goal` 子类。
- 行号是声明在反混淆源码中的行号。源码根变化后行号会移动。

## 2. 已核验事实

| 事实 | 证据 |
| ---- | ---- |
| `Goal` 是抽象类，不实现任何接口。唯一的抽象方法是 `canUse()` | `ai/goal/Goal.java:9`、`:12` |
| `Goal.Flag` 是嵌套枚举，含 `MOVE`、`LOOK`、`JUMP`、`TARGET` | `ai/goal/Goal.java:65` |
| `GoalSelector` 是一个类，没有声明父类型，树中也没有它的子类 | `ai/goal/GoalSelector.java:12` |
| `GoalSelector.addGoal(int, Goal)` 是 public，把 Goal 包装成 `WrappedGoal` | `ai/goal/GoalSelector.java:28` |
| `GoalSelector.removeGoal(Goal)` 按实例同一性移除 | `ai/goal/GoalSelector.java:42` |
| `GoalSelector.removeAllGoals(Predicate<Goal>)` 先停止每个匹配的运行中 Goal，再移除 | `ai/goal/GoalSelector.java:32` |
| `GoalSelector.getAvailableGoals()` 返回存活的 `WrappedGoal` 集合 | `ai/goal/GoalSelector.java:109` |
| `WrappedGoal extends Goal`，把每个生命周期方法委托给被包装的 Goal | `ai/goal/WrappedGoal.java:6` |
| 当某标志的持有者 `isInterruptable()` 为真且新 Goal 的优先级数字更小时，新 Goal 取代该持有者 | `ai/goal/WrappedGoal.java:16` |
| `Mob.goalSelector` 与 `Mob.targetSelector` 是 `protected final` 字段，类型为 `GoalSelector` | `Mob.java:135`、`:136` |
| 两个选择器都在 `Mob` 构造器中创建 | `Mob.java:151`、`:152` |
| `registerGoals()` 是 `protected`，在 `Mob` 中为空方法 | `Mob.java:164` |
| 构造器只在 level 为 `ServerLevel` 时调用 `registerGoals()` | `Mob.java:159` 至 `:161` |
| `getGoalSelector()` 是 public，返回 `goalSelector` 字段 | `Mob.java:1432` |
| `Mob.removeAllGoals(Predicate<Goal>)` 是 public，转发到 `goalSelector` | `Mob.java:1436` |
| 53 个原版类覆盖了 `registerGoals()` | 在 `net/minecraft` 下检索 `protected void registerGoals()`：54 处命中，含 `Mob` 自身的空方法 |

## 3. 归属

| 部分 | 状态 | 位置 |
| ---- | ---- | ---- |
| World Memory 的 Brain 传感器注入 | 已实现 | `mods/entity-ai/fabric-26.4/.../fabric/WorldMemorySensor.java:17` 继承 `Sensor<LivingEntity>`；`.../mixin/WorldMemoryBrainMixin.java:18` 注入 `Brain` |
| 继承原版 `Goal` 的类 | 未实现 | `mods/` 与 `libs/` 中没有 `extends Goal` 声明 |
| 对 `GoalSelector.addGoal`、`removeGoal`、`removeAllGoals` 的调用 | 未实现 | `mods/` 与 `libs/` 中没有 `GoalSelector` 引用 |
| `Mob` 子类或 `registerGoals()` 覆盖 | 未实现 | `mods/` 与 `libs/` 中均无 |
| Forge 与 NeoForge 工程的 Goal 部分 | 未实现 | 各自只有入口类 |
| 从 EntityAI 代码到存活实体选择器的访问路径 | 仓库负责人自行负责 | 按指示本文不调查 |
| 停止并注销实体的原版 Goal | 仓库负责人自行负责 | 按指示本文不调查 |

项目中两个名称看似与本映射有关，实际无关：

- `EntityMemory.removeGoal(String)` 与 `MemoryWriter.removeGoal(String)` 从记忆中移除一个 EntityAI 目标 id。它们不调用 `GoalSelector.removeGoal`。
- `memory/Goal.java` 是 EntityAI 的目标类型。它与 `net.minecraft.world.entity.ai.goal.Goal` 同名，没有关系。

## 4. 继承链的实体一侧

| 类 | 声明 | 实现的接口 | 源码 |
| ---- | ---- | ---- | ---- |
| `Entity` | `abstract class` | `Nameable`、`EntityAccess`、`ScoreHolder`、`SyncedDataHolder`、`DataComponentGetter`、`ItemOwner`、`SlotProvider`、`DebugValueSource`、`TypedInstance`，另有 4 个源码树中不存在的注入接口 | `Entity.java:164` |
| `LivingEntity` | `abstract class extends Entity` | `Attackable`、`WaypointTransmitter`、`LivingEntityFluidExtension` | `LivingEntity.java:151` |
| `Mob` | `abstract class extends LivingEntity` | `Targeting`、`EquipmentUser`、`Leashable` | `Mob.java:101` |
| `PathfinderMob` | `abstract class extends Mob` | 无 | `PathfinderMob.java:13` |

- `LivingEntity` 在树中有 122 个子类，其中 116 个属于 `Mob`，所以有 6 个 `LivingEntity` 子类不是 Mob。
- `Mob` 有 5 个直接子类：`AmbientCreature`、`EnderDragon`、`Ghast`、`Phantom`、`PathfinderMob`。110 个子类位于 `PathfinderMob` 之下，后者增加了导航字段。
- 只有 `Mob` 及其子类持有目标选择器。直接继承 `LivingEntity` 的实体没有选择器。
- `RangedAttackMob` 是接口，8 个类实现它：`Llama`、`SnowGolem`、`WitherBoss`、`Illusioner`、`AbstractSkeleton`、`Witch`、`Drowned`、`RangedZombie`。`CrossbowAttackMob` 继承该接口，有 2 个类实现后者。有 3 个 Goal 的构造器以 `RangedAttackMob` 为参数。

## 5. GoalSelector 结构

`GoalSelector` 的字段（`ai/goal/GoalSelector.java`）：

| 字段 | 类型 | 行 | 内容 |
| ---- | ---- | ---- | ---- |
| `NO_GOAL` | `static final WrappedGoal` | 13 | 永不运行的占位对象 |
| `lockedFlags` | `Map<Goal.Flag, WrappedGoal>` | 24 | 当前持有每个标志的运行中 Goal |
| `availableGoals` | `Set<WrappedGoal>` | 25 | 加入该选择器的全部 Goal |
| `disabledFlags` | `EnumSet<Goal.Flag>` | 26 | 实体已关闭的标志 |

`GoalSelector` 的方法：

| 方法 | 修饰符 | 行 | 作用 |
| ---- | ---- | ---- | ---- |
| `addGoal(int, Goal)` | public | 28 | 以给定优先级加入一个 `WrappedGoal` |
| `removeAllGoals(Predicate<Goal>)` | public | 32 | 停止匹配的运行中 Goal，然后移除 |
| `removeGoal(Goal)` | public | 42 | 以实例同一性判断的 `removeAllGoals` |
| `tick()` | public | 66 | 停止无法继续的 Goal，启动可以运行的 Goal，再 tick 运行中的 Goal |
| `tickRunningGoals(boolean)` | public | 96 | tick 运行中的 Goal |
| `getAvailableGoals()` | public | 109 | 返回存活集合 |
| `disableControlFlag`、`enableControlFlag`、`setControlFlag` | public | 113、117、121 | 修改 `disabledFlags` |

- `Mob.serverAiStep()` 是 `protected final`（`Mob.java:725`）。它 tick `targetSelector` 与 `goalSelector`（`Mob.java:734` 至 `:744`），然后调用 `customServerAiStep`（`Mob.java:752`）。
- `Mob` 还通过 `setControlFlag` 切换 `MOVE`、`JUMP`、`LOOK` 标志（`Mob.java:370` 至 `:372`）。

## 6. Goal 谱系

数量：

| 项目 | 数量 |
| ---- | ---- |
| 直接或间接继承 `Goal` 的类 | 204 |
| `Goal` 的直接子类 | 99 |
| 位于 `ai/goal` | 60 |
| 位于 `ai/goal/target` | 10 |
| 声明在实体类内部，例如 `Phantom.PhantomAttackStrategyGoal` | 133 |
| 位于 `ai/goal` 之外的顶层类 | 1（`SkeletonTrapGoal`） |
| 谱系中的抽象基类 | 9 |
| 实现了接口的 Goal 类 | 0 |

有子类的基类。`直接` 指在 `extends` 中写明该基类的类数量，`合计` 指其下每一层的全部类。

| 基类 | 抽象 | 直接 | 合计 | 源码 |
| ---- | ---- | ---- | ---- | ---- |
| `TargetGoal` | 是 | 7 | 23 | `ai/goal/target/TargetGoal:13` |
| `MoveToBlockGoal` | 是 | 9 | 10 | `ai/goal/MoveToBlockGoal:8` |
| `RandomStrollGoal` | 否 | 6 | 9 | `ai/goal/RandomStrollGoal:9` |
| `MeleeAttackGoal` | 否 | 6 | 8 | `ai/goal/MeleeAttackGoal:11` |
| `NearestAttackableTargetGoal` | 否 | 12 | 12 | `ai/goal/target/NearestAttackableTargetGoal:14` |
| `HurtByTargetGoal` | 否 | 4 | 4 | `ai/goal/target/HurtByTargetGoal:18` |
| `Bee.BaseBeeGoal` | 是 | 8 | 8 | `animal/bee/Bee:683` |
| `PanicGoal` | 否 | 6 | 6 | `ai/goal/PanicGoal:17` |
| `AvoidEntityGoal` | 否 | 5 | 5 | `ai/goal/AvoidEntityGoal:15` |
| `SpellcasterIllager.SpellcasterUseSpellGoal` | 是 | 5 | 5 | `monster/illager/SpellcasterIllager:175` |
| `LookAtPlayerGoal` | 否 | 4 | 4 | `ai/goal/LookAtPlayerGoal:14` |
| `DoorInteractGoal` | 是 | 2 | 4 | `ai/goal/DoorInteractGoal:11` |
| `BreedGoal` | 否 | 3 | 3 | `ai/goal/BreedGoal:10` |
| `TemptGoal` | 否 | 3 | 3 | `ai/goal/TemptGoal:15` |
| `FloatGoal` | 否 | 2 | 2 | `ai/goal/FloatGoal:9` |
| `JumpGoal` | 是 | 2 | 2 | `ai/goal/JumpGoal:5` |
| `RangedAttackGoal` | 否 | 2 | 2 | `ai/goal/RangedAttackGoal:11` |
| `Dolphin.ItemGoal` | 是 | 2 | 2 | `animal/dolphin/Dolphin:515` |
| `Fox.FoxBehaviorGoal` | 是 | 2 | 2 | `animal/fox/Fox:832` |
| `Phantom.PhantomMoveTargetGoal` | 是 | 2 | 2 | `monster/Phantom:424` |
| `FleeSunGoal` | 否 | 1 | 1 | `ai/goal/FleeSunGoal:12` |
| `FollowParentGoal` | 否 | 1 | 1 | `ai/goal/FollowParentGoal:7` |
| `StrollThroughVillageGoal` | 否 | 1 | 1 | `ai/goal/StrollThroughVillageGoal:15` |
| `SpellcasterIllager.SpellcasterCastingSpellGoal` | 否 | 1 | 1 | `monster/illager/SpellcasterIllager:144` |

- 标为 `是` 的 9 个基类是抽象类。自定义 Goal 可以直接继承 `Goal`，也可以继承这些基类中的任何一个。
- 表中 22 个基类都是 `Goal` 的直接子类。`Goal` 其余 77 个直接子类没有子类。这 77 个中有 `WrappedGoal`，它是谱系中唯一由选择器自身创建的类；其余都是玩法 Goal。

完整谱系。`继承` 是声明的父类。最后一列是声明位置，相对于 `net/minecraft/world/entity/`。

| 类 | 继承 | 源码 |
| ---- | ---- | ---- |
| `AbstractCubeMob.CubeMobAttackGoal` | `Goal` | `monster/cubemob/AbstractCubeMob:331` |
| `AbstractCubeMob.CubeMobFloatGoal` | `Goal` | `monster/cubemob/AbstractCubeMob:384` |
| `AbstractCubeMob.CubeMobKeepOnJumpingGoal` | `Goal` | `monster/cubemob/AbstractCubeMob:415` |
| `AbstractCubeMob.CubeMobRandomDirectionGoal` | `Goal` | `monster/cubemob/AbstractCubeMob:489` |
| `AvoidEntityGoal` | `Goal` | `ai/goal/AvoidEntityGoal:15` |
| `Cat.CatAvoidEntityGoal` | `AvoidEntityGoal` | `animal/feline/Cat:507` |
| `Ocelot.OcelotAvoidEntityGoal` | `AvoidEntityGoal` | `animal/feline/Ocelot:282` |
| `Panda.PandaAvoidGoal` | `AvoidEntityGoal` | `animal/panda/Panda:781` |
| `Rabbit.RabbitAvoidEntityGoal` | `AvoidEntityGoal` | `animal/rabbit/Rabbit:491` |
| `Wolf.WolfAvoidEntityGoal` | `AvoidEntityGoal` | `animal/wolf/Wolf:669` |
| `Bee.BaseBeeGoal` | `Goal` | `animal/bee/Bee:683` |
| `Bee.BeeEnterHiveGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:742` |
| `Bee.BeeGoToHiveGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:774` |
| `Bee.BeeGoToKnownFlowerGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:889` |
| `Bee.BeeGrowCropGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:941` |
| `Bee.BeeLocateHiveGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:1018` |
| `Bee.BeePollinateGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:1075` |
| `Bee.ValidateFlowerGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:1294` |
| `Bee.ValidateHiveGoal` | `Bee.BaseBeeGoal` | `animal/bee/Bee:1322` |
| `Bee.BeeWanderGoal` | `Goal` | `animal/bee/Bee:1249` |
| `BegGoal` | `Goal` | `ai/goal/BegGoal:13` |
| `Blaze.BlazeAttackGoal` | `Goal` | `monster/Blaze:156` |
| `BreathAirGoal` | `Goal` | `ai/goal/BreathAirGoal:13` |
| `BreedGoal` | `Goal` | `ai/goal/BreedGoal:10` |
| `Fox.FoxBreedGoal` | `BreedGoal` | `animal/fox/Fox:850` |
| `Panda.PandaBreedGoal` | `BreedGoal` | `animal/panda/Panda:795` |
| `Turtle.TurtleBreedGoal` | `BreedGoal` | `animal/turtle/Turtle:292` |
| `Cat.CatRelaxOnOwnerGoal` | `Goal` | `animal/feline/Cat:526` |
| `ClimbOnTopOfPowderSnowGoal` | `Goal` | `ai/goal/ClimbOnTopOfPowderSnowGoal:12` |
| `Dolphin.DolphinSwimToTreasureGoal` | `Goal` | `animal/dolphin/Dolphin:378` |
| `Dolphin.DolphinSwimWithPlayerGoal` | `Goal` | `animal/dolphin/Dolphin:467` |
| `Dolphin.ItemGoal` | `Goal` | `animal/dolphin/Dolphin:515` |
| `Dolphin.MoveToItemGoal` | `Dolphin.ItemGoal` | `animal/dolphin/Dolphin:546` |
| `Dolphin.PlayWithItemsGoal` | `Dolphin.ItemGoal` | `animal/dolphin/Dolphin:593` |
| `DoorInteractGoal` | `Goal` | `ai/goal/DoorInteractGoal:11` |
| `BreakDoorGoal` | `DoorInteractGoal` | `ai/goal/BreakDoorGoal:9` |
| `Vindicator.VindicatorBreakDoorGoal` | `BreakDoorGoal` | `monster/illager/Vindicator:182` |
| `OpenDoorGoal` | `DoorInteractGoal` | `ai/goal/OpenDoorGoal:5` |
| `AbstractIllager.RaiderOpenDoorGoal` | `OpenDoorGoal` | `monster/illager/AbstractIllager:51` |
| `Drowned.DrownedGoToWaterGoal` | `Goal` | `monster/zombie/Drowned:411` |
| `Drowned.DrownedSwimUpGoal` | `Goal` | `monster/zombie/Drowned:512` |
| `EatBlockGoal` | `Goal` | `ai/goal/EatBlockGoal:14` |
| `Enderman.EndermanFreezeWhenLookedAt` | `Goal` | `monster/Enderman:417` |
| `Enderman.EndermanLeaveBlockGoal` | `Goal` | `monster/Enderman:448` |
| `Enderman.EndermanTakeBlockGoal` | `Goal` | `monster/Enderman:590` |
| `FleeSunGoal` | `Goal` | `ai/goal/FleeSunGoal:12` |
| `Fox.SeekShelterGoal` | `FleeSunGoal` | `animal/fox/Fox:1354` |
| `FloatGoal` | `Goal` | `ai/goal/FloatGoal:9` |
| `Fox.FoxFloatGoal` | `FloatGoal` | `animal/fox/Fox:986` |
| `HappyGhast.HappyGhastFloatGoal` | `FloatGoal` | `animal/happyghast/HappyGhast:622` |
| `FollowFlockLeaderGoal` | `Goal` | `ai/goal/FollowFlockLeaderGoal:8` |
| `FollowMobGoal` | `Goal` | `ai/goal/FollowMobGoal:15` |
| `FollowOwnerGoal` | `Goal` | `ai/goal/FollowOwnerGoal:12` |
| `FollowParentGoal` | `Goal` | `ai/goal/FollowParentGoal:7` |
| `Fox.FoxFollowParentGoal` | `FollowParentGoal` | `animal/fox/Fox:1003` |
| `FollowPlayerRiddenEntityGoal` | `Goal` | `ai/goal/FollowPlayerRiddenEntityGoal:12` |
| `Fox.FaceplantGoal` | `Goal` | `animal/fox/Fox:782` |
| `Fox.FoxBehaviorGoal` | `Goal` | `animal/fox/Fox:832` |
| `Fox.PerchAndSearchGoal` | `Fox.FoxBehaviorGoal` | `animal/fox/Fox:1294` |
| `Fox.SleepGoal` | `Fox.FoxBehaviorGoal` | `animal/fox/Fox:1386` |
| `Fox.FoxSearchForItemsGoal` | `Goal` | `animal/fox/Fox:1223` |
| `Fox.StalkPreyGoal` | `Goal` | `animal/fox/Fox:1431` |
| `Ghast.GhastLookGoal` | `Goal` | `monster/Ghast:203` |
| `Ghast.GhastShootFireballGoal` | `Goal` | `monster/Ghast:321` |
| `Ghast.RandomFloatAroundGoal` | `Goal` | `monster/Ghast:386` |
| `Guardian.GuardianAttackGoal` | `Goal` | `monster/Guardian:338` |
| `JumpGoal` | `Goal` | `ai/goal/JumpGoal:5` |
| `DolphinJumpGoal` | `JumpGoal` | `ai/goal/DolphinJumpGoal:13` |
| `Fox.FoxPounceGoal` | `JumpGoal` | `animal/fox/Fox:1121` |
| `LandOnOwnersShoulderGoal` | `Goal` | `ai/goal/LandOnOwnersShoulderGoal:6` |
| `LeapAtTargetGoal` | `Goal` | `ai/goal/LeapAtTargetGoal:8` |
| `LlamaFollowCaravanGoal` | `Goal` | `ai/goal/LlamaFollowCaravanGoal:11` |
| `LookAtPlayerGoal` | `Goal` | `ai/goal/LookAtPlayerGoal:14` |
| `Fox.FoxLookAtPlayerGoal` | `LookAtPlayerGoal` | `animal/fox/Fox:1037` |
| `InteractGoal` | `LookAtPlayerGoal` | `ai/goal/InteractGoal:7` |
| `LookAtTradingPlayerGoal` | `LookAtPlayerGoal` | `ai/goal/LookAtTradingPlayerGoal:6` |
| `Panda.PandaLookAtPlayerGoal` | `LookAtPlayerGoal` | `animal/panda/Panda:906` |
| `MeleeAttackGoal` | `Goal` | `ai/goal/MeleeAttackGoal:11` |
| `Bee.BeeAttackGoal` | `MeleeAttackGoal` | `animal/bee/Bee:699` |
| `Fox.FoxMeleeAttackGoal` | `MeleeAttackGoal` | `animal/fox/Fox:1071` |
| `Panda.PandaAttackGoal` | `MeleeAttackGoal` | `animal/panda/Panda:767` |
| `PolarBear.PolarBearMeleeAttackGoal` | `MeleeAttackGoal` | `animal/polarbear/PolarBear:304` |
| `Spider.SpiderAttackGoal` | `MeleeAttackGoal` | `monster/spider/Spider:177` |
| `ZombieAttackGoal` | `MeleeAttackGoal` | `ai/goal/ZombieAttackGoal:5` |
| `Drowned.DrownedAttackGoal` | `ZombieAttackGoal` | `monster/zombie/Drowned:353` |
| `RangedZombie.RangedZombieMeleeAttackGoal` | `ZombieAttackGoal` | `monster/zombie/RangedZombie:107` |
| `MoveThroughVillageGoal` | `Goal` | `ai/goal/MoveThroughVillageGoal:24` |
| `MoveToBlockGoal` | `Goal` | `ai/goal/MoveToBlockGoal:8` |
| `CatLieOnBlockGoal` | `MoveToBlockGoal` | `ai/goal/CatLieOnBlockGoal:10` |
| `CatSitOnBlockGoal` | `MoveToBlockGoal` | `ai/goal/CatSitOnBlockGoal:18` |
| `Drowned.DrownedGoToBeachGoal` | `MoveToBlockGoal` | `monster/zombie/Drowned:372` |
| `Fox.FoxEatBerriesGoal` | `MoveToBlockGoal` | `animal/fox/Fox:900` |
| `Rabbit.RaidGardenGoal` | `MoveToBlockGoal` | `animal/rabbit/Rabbit:592` |
| `RemoveBlockGoal` | `MoveToBlockGoal` | `ai/goal/RemoveBlockGoal:23` |
| `Zombie.ZombieAttackTurtleEggGoal` | `RemoveBlockGoal` | `monster/zombie/Zombie:579` |
| `Strider.StriderGoToLavaGoal` | `MoveToBlockGoal` | `monster/Strider:494` |
| `Turtle.TurtleGoToWaterGoal` | `MoveToBlockGoal` | `animal/turtle/Turtle:398` |
| `Turtle.TurtleLayEggGoal` | `MoveToBlockGoal` | `animal/turtle/Turtle:433` |
| `MoveTowardsRestrictionGoal` | `Goal` | `ai/goal/MoveTowardsRestrictionGoal:8` |
| `MoveTowardsTargetGoal` | `Goal` | `ai/goal/MoveTowardsTargetGoal:10` |
| `OcelotAttackGoal` | `Goal` | `ai/goal/OcelotAttackGoal:7` |
| `OfferFlowerGoal` | `Goal` | `ai/goal/OfferFlowerGoal:15` |
| `Panda.PandaLieOnBackGoal` | `Goal` | `animal/panda/Panda:873` |
| `Panda.PandaRollGoal` | `Goal` | `animal/panda/Panda:988` |
| `Panda.PandaSitGoal` | `Goal` | `animal/panda/Panda:1034` |
| `Panda.PandaSneezeGoal` | `Goal` | `animal/panda/Panda:1099` |
| `PanicGoal` | `Goal` | `ai/goal/PanicGoal:17` |
| `AbstractHorse.MountPanicGoal` | `PanicGoal` | `animal/equine/AbstractHorse:1025` |
| `Fox.FoxPanicGoal` | `PanicGoal` | `animal/fox/Fox:1110` |
| `Panda.PandaPanicGoal` | `PanicGoal` | `animal/panda/Panda:969` |
| `Rabbit.RabbitPanicGoal` | `PanicGoal` | `animal/rabbit/Rabbit:577` |
| `TamableAnimal.TamableAnimalPanicGoal` | `PanicGoal` | `TamableAnimal:299` |
| `Turtle.TurtlePanicGoal` | `PanicGoal` | `animal/turtle/Turtle:530` |
| `PathfindToRaidGoal` | `Goal` | `ai/goal/PathfindToRaidGoal:14` |
| `PatrollingMonster.LongDistancePatrolGoal` | `Goal` | `monster/PatrollingMonster:141` |
| `Phantom.PhantomAttackPlayerTargetGoal` | `Goal` | `monster/Phantom:207` |
| `Phantom.PhantomAttackStrategyGoal` | `Goal` | `monster/Phantom:242` |
| `Phantom.PhantomMoveTargetGoal` | `Goal` | `monster/Phantom:424` |
| `Phantom.PhantomCircleAroundAnchorGoal` | `Phantom.PhantomMoveTargetGoal` | `monster/Phantom:302` |
| `Phantom.PhantomSweepAttackGoal` | `Phantom.PhantomMoveTargetGoal` | `monster/Phantom:434` |
| `Pufferfish.PufferfishPuffGoal` | `Goal` | `animal/fish/Pufferfish:192` |
| `Raider.HoldGroundAttackGoal` | `Goal` | `raid/Raider:271` |
| `Raider.ObtainRaidLeaderBannerGoal` | `Goal` | `raid/Raider:341` |
| `Raider.RaiderCelebration` | `Goal` | `raid/Raider:436` |
| `Raider.RaiderMoveThroughVillageGoal` | `Goal` | `raid/Raider:476` |
| `RandomLookAroundGoal` | `Goal` | `ai/goal/RandomLookAroundGoal:6` |
| `RandomStandGoal` | `Goal` | `ai/goal/RandomStandGoal:6` |
| `RandomStrollGoal` | `Goal` | `ai/goal/RandomStrollGoal:9` |
| `GolemRandomStrollInVillageGoal` | `RandomStrollGoal` | `ai/goal/GolemRandomStrollInVillageGoal:18` |
| `MoveBackToVillageGoal` | `RandomStrollGoal` | `ai/goal/MoveBackToVillageGoal:12` |
| `RandomSwimmingGoal` | `RandomStrollGoal` | `ai/goal/RandomSwimmingGoal:8` |
| `AbstractFish.FishSwimGoal` | `RandomSwimmingGoal` | `animal/fish/AbstractFish:194` |
| `Silverfish.SilverfishMergeWithStoneGoal` | `RandomStrollGoal` | `monster/Silverfish:126` |
| `Turtle.TurtleRandomStrollGoal` | `RandomStrollGoal` | `animal/turtle/Turtle:566` |
| `WaterAvoidingRandomStrollGoal` | `RandomStrollGoal` | `ai/goal/WaterAvoidingRandomStrollGoal:8` |
| `WaterAvoidingRandomFlyingGoal` | `WaterAvoidingRandomStrollGoal` | `ai/goal/WaterAvoidingRandomFlyingGoal:9` |
| `Parrot.ParrotWanderGoal` | `WaterAvoidingRandomFlyingGoal` | `animal/parrot/Parrot:463` |
| `RangedAttackGoal` | `Goal` | `ai/goal/RangedAttackGoal:11` |
| `Drowned.DrownedTridentAttackGoal` | `RangedAttackGoal` | `monster/zombie/Drowned:561` |
| `RangedZombie.RangedZombieRangedAttackGoal` | `RangedAttackGoal` | `monster/zombie/RangedZombie:136` |
| `RangedBowAttackGoal` | `Goal` | `ai/goal/RangedBowAttackGoal:12` |
| `RangedCrossbowAttackGoal` | `Goal` | `ai/goal/RangedCrossbowAttackGoal:17` |
| `ResetUniversalAngerTargetGoal` | `Goal` | `ai/goal/target/ResetUniversalAngerTargetGoal:13` |
| `RestrictSunGoal` | `Goal` | `ai/goal/RestrictSunGoal:8` |
| `RunAroundLikeCrazyGoal` | `Goal` | `ai/goal/RunAroundLikeCrazyGoal:10` |
| `Shulker.ShulkerAttackGoal` | `Goal` | `monster/Shulker:596` |
| `Shulker.ShulkerPeekGoal` | `Goal` | `monster/Shulker:738` |
| `Silverfish.SilverfishWakeUpFriendsGoal` | `Goal` | `monster/Silverfish:182` |
| `SitWhenOrderedToGoal` | `Goal` | `ai/goal/SitWhenOrderedToGoal:7` |
| `SkeletonTrapGoal` | `Goal` | `animal/equine/SkeletonTrapGoal:19` |
| `SpearUseGoal` | `Goal` | `ai/goal/SpearUseGoal:16` |
| `SpellcasterIllager.SpellcasterCastingSpellGoal` | `Goal` | `monster/illager/SpellcasterIllager:144` |
| `Evoker.EvokerCastingSpellGoal` | `SpellcasterIllager.SpellcasterCastingSpellGoal` | `monster/illager/Evoker:217` |
| `SpellcasterIllager.SpellcasterUseSpellGoal` | `Goal` | `monster/illager/SpellcasterIllager:175` |
| `Evoker.EvokerAttackSpellGoal` | `SpellcasterIllager.SpellcasterUseSpellGoal` | `monster/illager/Evoker:133` |
| `Evoker.EvokerSummonSpellGoal` | `SpellcasterIllager.SpellcasterUseSpellGoal` | `monster/illager/Evoker:228` |
| `Evoker.EvokerWololoSpellGoal` | `SpellcasterIllager.SpellcasterUseSpellGoal` | `monster/illager/Evoker:288` |
| `Illusioner.IllusionerBlindnessSpellGoal` | `SpellcasterIllager.SpellcasterUseSpellGoal` | `monster/illager/Illusioner:201` |
| `Illusioner.IllusionerMirrorSpellGoal` | `SpellcasterIllager.SpellcasterUseSpellGoal` | `monster/illager/Illusioner:252` |
| `Squid.SquidFleeGoal` | `Goal` | `animal/squid/Squid:240` |
| `Squid.SquidRandomMovementGoal` | `Goal` | `animal/squid/Squid:300` |
| `StrollThroughVillageGoal` | `Goal` | `ai/goal/StrollThroughVillageGoal:15` |
| `Fox.FoxStrollThroughVillageGoal` | `StrollThroughVillageGoal` | `animal/fox/Fox:1268` |
| `SulfurCube.SulfurCubeSearchForItemsGoal` | `Goal` | `monster/cubemob/SulfurCube:1035` |
| `SwellGoal` | `Goal` | `ai/goal/SwellGoal:8` |
| `TargetGoal` | `Goal` | `ai/goal/target/TargetGoal:13` |
| `DefendVillageTargetGoal` | `TargetGoal` | `ai/goal/target/DefendVillageTargetGoal:15` |
| `HurtByTargetGoal` | `TargetGoal` | `ai/goal/target/HurtByTargetGoal:18` |
| `Bee.BeeHurtByOtherGoal` | `HurtByTargetGoal` | `animal/bee/Bee:1000` |
| `Llama.LlamaHurtByTargetGoal` | `HurtByTargetGoal` | `animal/equine/Llama:477` |
| `Panda.PandaHurtByTargetGoal` | `HurtByTargetGoal` | `animal/panda/Panda:847` |
| `PolarBear.PolarBearHurtByTargetGoal` | `HurtByTargetGoal` | `animal/polarbear/PolarBear:282` |
| `NearestAttackableTargetGoal` | `TargetGoal` | `ai/goal/target/NearestAttackableTargetGoal:14` |
| `Bee.BeeBecomeAngryTargetGoal` | `NearestAttackableTargetGoal` | `animal/bee/Bee:715` |
| `Enderman.EndermanLookForPlayerGoal` | `NearestAttackableTargetGoal` | `monster/Enderman:498` |
| `Fox.DefendTrustedTargetGoal` | `NearestAttackableTargetGoal` | `animal/fox/Fox:735` |
| `Llama.LlamaAttackWolfGoal` | `NearestAttackableTargetGoal` | `animal/equine/Llama:457` |
| `NearestAttackableWitchTargetGoal` | `NearestAttackableTargetGoal` | `ai/goal/target/NearestAttackableWitchTargetGoal:8` |
| `NearestHealableRaiderTargetGoal` | `NearestAttackableTargetGoal` | `ai/goal/target/NearestHealableRaiderTargetGoal:8` |
| `NonTameRandomTargetGoal` | `NearestAttackableTargetGoal` | `ai/goal/target/NonTameRandomTargetGoal:8` |
| `PolarBear.PolarBearAttackPlayersGoal` | `NearestAttackableTargetGoal` | `animal/polarbear/PolarBear:254` |
| `Shulker.ShulkerDefenseAttackGoal` | `NearestAttackableTargetGoal` | `monster/Shulker:659` |
| `Shulker.ShulkerNearestAttackGoal` | `NearestAttackableTargetGoal` | `monster/Shulker:715` |
| `Spider.SpiderTargetGoal` | `NearestAttackableTargetGoal` | `monster/spider/Spider:216` |
| `Vindicator.VindicatorJohnnyAttackGoal` | `NearestAttackableTargetGoal` | `monster/illager/Vindicator:207` |
| `OwnerHurtByTargetGoal` | `TargetGoal` | `ai/goal/target/OwnerHurtByTargetGoal:11` |
| `OwnerHurtTargetGoal` | `TargetGoal` | `ai/goal/target/OwnerHurtTargetGoal:9` |
| `TraderLlama.TraderLlamaDefendWanderingTraderGoal` | `TargetGoal` | `animal/equine/TraderLlama:132` |
| `Vex.VexCopyOwnerTargetGoal` | `TargetGoal` | `monster/Vex:280` |
| `TemptGoal` | `Goal` | `ai/goal/TemptGoal:15` |
| `Cat.CatTemptGoal` | `TemptGoal` | `animal/feline/Cat:660` |
| `Ocelot.OcelotTemptGoal` | `TemptGoal` | `animal/feline/Ocelot:303` |
| `TemptGoal.ForNonPathfinders` | `TemptGoal` | `ai/goal/TemptGoal:132` |
| `SulfurCube.SulfurCubeTemptGoal` | `TemptGoal.ForNonPathfinders` | `monster/cubemob/SulfurCube:1069` |
| `TradeWithPlayerGoal` | `Goal` | `ai/goal/TradeWithPlayerGoal:7` |
| `TryFindLiquidGoal` | `Goal` | `ai/goal/TryFindLiquidGoal:9` |
| `Turtle.TurtleGoHomeGoal` | `Goal` | `animal/turtle/Turtle:329` |
| `Turtle.TurtleTravelGoal` | `Goal` | `animal/turtle/Turtle:580` |
| `UseItemGoal` | `Goal` | `ai/goal/UseItemGoal:11` |
| `Vex.VexChargeAttackGoal` | `Goal` | `monster/Vex:222` |
| `Vex.VexRandomMoveGoal` | `Goal` | `monster/Vex:329` |
| `WanderingTrader.WanderToPositionGoal` | `Goal` | `npc/wanderingtrader/WanderingTrader:223` |
| `WitherBoss.WitherDoNothingGoal` | `Goal` | `boss/wither/WitherBoss:549` |
| `WrappedGoal` | `Goal` | `ai/goal/WrappedGoal:6` |

## 7. 自定义 Goal 的入口

| 入口 | 签名 | 原版中的使用者 | 源码 |
| ---- | ---- | ---- | ---- |
| 声明一个 Goal | `class X extends Goal`，或继承第 6 节的某个基类 | 99 个直接子类 | `ai/goal/Goal.java:9` |
| 在实体创建时注册 | 在 `registerGoals()` 内调用 `goalSelector.addGoal(int, Goal)` 或 `targetSelector.addGoal(int, Goal)` | 53 个 `Mob` 子类覆盖了 `registerGoals()` | `Mob.java:164`、`ai/goal/GoalSelector.java:28` |
| 稍后向存活实体注册 | `getGoalSelector().addGoal(int, Goal)` | 原版中没有 `getGoalSelector()` 的调用者 | `Mob.java:1432` |
| 按实例移除 | `getGoalSelector().removeGoal(Goal)` | 原版中没有调用者 | `ai/goal/GoalSelector.java:42` |
| 按条件移除 | 对 `Mob` 或对选择器调用 `removeAllGoals(Predicate<Goal>)` | 原版中没有调用者 | `Mob.java:1436` |

- 文本 `getGoalSelector()` 在 `net/minecraft` 下只出现一次，即其声明处。文本 `getTargetSelector` 没有出现，所以 `targetSelector` 没有 getter，保持 `protected final`（`Mob.java:136`）。
- `net/minecraft` 下有 59 个文件含有 `addGoal(` 调用。
- 第 3 节把这些入口的选择、访问路径和注销顺序交给仓库负责人。

## 8. 对照：Brain 一侧

| 类型 | 声明 | 子类 | 源码 |
| ---- | ---- | ---- | ---- |
| `Brain<E extends LivingEntity>` | `class` | 0 | `ai/Brain.java:41` |
| `BehaviorControl<E>` | `interface` | 63 个实现者 | `ai/behavior/BehaviorControl.java:8` |
| `Behavior<E>` | `abstract class implements BehaviorControl<E>` | 58 | `ai/behavior/Behavior.java:11` |
| `Sensor<E>` | `abstract class` | 23 | `ai/sensing/Sensor.java:13` |
| `SensorType<U>` | 带工厂的注册表条目 | 24 个已注册常量 | `ai/sensing/SensorType.java` |

- Goal 系统与 Brain 系统没有共同的类型。`Goal` 不是 `BehaviorControl`，`GoalSelector` 不读取记忆。
- 项目代码中触及这两个系统的只有 Brain 一侧：一个 `Sensor` 子类和一个注入 `Brain` 的 mixin。

## 9. 复核方法

在仓库根目录运行。每条命令只读取文件。

```powershell
# 用文本检索 Goal 的直接子类：99 处命中
(Get-ChildItem .gradle\minecraft-sources-26.4\net\minecraft -Recurse -Filter *.java |
  Select-String '\bclass\s+\w+(<[^>]*>)?\s+extends\s+Goal\s*\{').Count

# 覆盖 registerGoals 的类：54 处命中，其中一处是 Mob 自身
(Get-ChildItem .gradle\minecraft-sources-26.4\net\minecraft -Recurse -Filter *.java |
  Select-String '^\s*protected void registerGoals\(\)' -List).Count

# 项目源码中的 Goal 接线：在 mods 或 libs 下无命中
Get-ChildItem mods, libs -Recurse -Filter *.java |
  Where-Object { $_.FullName -notmatch '\\build\\' } |
  Select-String 'GoalSelector|extends Goal\b'
```

第 6 节的完整谱系表来自声明扫描。重新生成时，按花括号深度扫描每个声明，再从 `Goal` 沿解析后的 `extends` 引用向下遍历。结果应保持为 204 行，其中 99 行的 `继承` 列为 `Goal`。
