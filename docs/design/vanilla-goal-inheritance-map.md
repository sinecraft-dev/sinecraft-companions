# Vanilla Goal Inheritance And Selector Map

Status: reference | Owner: project owner | Last reviewed: 2026-12-18
Review trigger: when the Minecraft source root changes to another version, or when a custom Goal class enters the repository.

## 1. Scope And Method

- Source root: `.gradle/minecraft-sources-26.4`, the deobfuscated Minecraft body that the 26.4 toolchain produces for this repository. It holds 7536 `.java` files; 7107 of them are under `net/minecraft/`.
- Question answered: which classes inherit or implement the vanilla Goal system, where `Mob` owns the goal selectors, and which entry points exist for registering a custom Goal.
- Out of scope by instruction: how to reach the selectors of a live mob from outside, and how to stop or unregister vanilla goals. Section 3 names the owner of that part. This document records declarations only.
- Companion reference: [vanilla-ai-inventory.md](vanilla-ai-inventory.md) lists every Goal with its control flags and role. This document adds the inheritance and interface structure with source positions.

Method:

1. Every `.java` file under the source root was scanned for `class`, `interface`, `enum`, and `record` declarations. Nested types were resolved by brace depth, so a Goal inside `Phantom` is recorded as `Phantom.PhantomGoal`, not as a top-level class.
2. Result: 10044 type declarations. 1116 declarations name a supertype that is not in the source tree, for example `java.lang.Iterable`, or an interface that a loader API injects into the class.
3. A class belongs to the Goal lineage when a chain of `extends` declarations leads to `net.minecraft.world.entity.ai.goal.Goal`.
4. Cross-check: a plain text search for `class <Name> extends Goal {` under `net/minecraft` returns 99 hits. The scan also finds 99 direct subclasses of `Goal`.

Limits:

- Anonymous classes are not recorded. `GoalSelector` holds one anonymous `Goal` subclass in its `NO_GOAL` constant.
- A line number is the line of the declaration in the deobfuscated source. It moves when the source root changes.

## 2. Verified Facts

| Fact | Evidence |
| ---- | ---- |
| `Goal` is an abstract class with no interface. It declares `canUse()` as the only abstract method | `ai/goal/Goal.java:9`, `:12` |
| `Goal.Flag` is a nested enum with `MOVE`, `LOOK`, `JUMP`, `TARGET` | `ai/goal/Goal.java:65` |
| `GoalSelector` is a class with no declared supertype and no subclass in the tree | `ai/goal/GoalSelector.java:12` |
| `GoalSelector.addGoal(int, Goal)` is public and wraps the Goal in a `WrappedGoal` | `ai/goal/GoalSelector.java:28` |
| `GoalSelector.removeGoal(Goal)` removes by instance identity | `ai/goal/GoalSelector.java:42` |
| `GoalSelector.removeAllGoals(Predicate<Goal>)` stops each matching running Goal, then removes it | `ai/goal/GoalSelector.java:32` |
| `GoalSelector.getAvailableGoals()` returns the live set of `WrappedGoal` | `ai/goal/GoalSelector.java:109` |
| `WrappedGoal extends Goal` and delegates every lifecycle method to the Goal it wraps | `ai/goal/WrappedGoal.java:6` |
| A Goal replaces the holder of a flag when the holder `isInterruptable()` and the new priority number is lower | `ai/goal/WrappedGoal.java:16` |
| `Mob.goalSelector` and `Mob.targetSelector` are `protected final` fields of type `GoalSelector` | `Mob.java:135`, `:136` |
| Both selectors are created in the `Mob` constructor | `Mob.java:151`, `:152` |
| `registerGoals()` is `protected` and empty in `Mob` | `Mob.java:164` |
| The constructor calls `registerGoals()` only when the level is a `ServerLevel` | `Mob.java:159` to `:161` |
| `getGoalSelector()` is public and returns the `goalSelector` field | `Mob.java:1432` |
| `Mob.removeAllGoals(Predicate<Goal>)` is public and forwards to `goalSelector` | `Mob.java:1436` |
| `registerGoals()` is overridden by 53 vanilla classes | Text search for `protected void registerGoals()` under `net/minecraft`: 54 hits including `Mob` |

## 3. Ownership

| Part | State | Where |
| ---- | ---- | ---- |
| Brain sensor injection for World Memory | Implemented | `mods/entity-ai/fabric-26.4/.../fabric/WorldMemorySensor.java:17` extends `Sensor<LivingEntity>`; `.../mixin/WorldMemoryBrainMixin.java:18` mixes into `Brain` |
| A class that extends the vanilla `Goal` | Not implemented | No `extends Goal` declaration in `mods/` or `libs/` |
| A call to `GoalSelector.addGoal`, `removeGoal`, or `removeAllGoals` | Not implemented | No reference to `GoalSelector` in `mods/` or `libs/` |
| A `Mob` subclass or a `registerGoals()` override | Not implemented | None in `mods/` or `libs/` |
| Goal side of the Forge and NeoForge projects | Not implemented | Each holds an entry class only |
| Access path from EntityAI code to the selectors of a live mob | Owner of the repository | Not investigated here, by instruction |
| Stopping and unregistering vanilla goals of a mob | Owner of the repository | Not investigated here, by instruction |

Two names in the project look related to this map and are not:

- `EntityMemory.removeGoal(String)` and `MemoryWriter.removeGoal(String)` remove an EntityAI goal id from memory. They do not call `GoalSelector.removeGoal`.
- `memory/Goal.java` is the EntityAI goal type. It shares the name with `net.minecraft.world.entity.ai.goal.Goal` and has no relation to it.

## 4. Entity Side Of The Chain

| Class | Declaration | Interfaces | Source |
| ---- | ---- | ---- | ---- |
| `Entity` | `abstract class` | `Nameable`, `EntityAccess`, `ScoreHolder`, `SyncedDataHolder`, `DataComponentGetter`, `ItemOwner`, `SlotProvider`, `DebugValueSource`, `TypedInstance`, plus four injected interfaces that the source tree does not contain | `Entity.java:164` |
| `LivingEntity` | `abstract class extends Entity` | `Attackable`, `WaypointTransmitter`, `LivingEntityFluidExtension` | `LivingEntity.java:151` |
| `Mob` | `abstract class extends LivingEntity` | `Targeting`, `EquipmentUser`, `Leashable` | `Mob.java:101` |
| `PathfinderMob` | `abstract class extends Mob` | none | `PathfinderMob.java:13` |

- `LivingEntity` has 122 subclasses in the tree and `Mob` has 116 of them, so 6 subclasses of `LivingEntity` are not mobs.
- `Mob` has 5 direct subclasses: `AmbientCreature`, `EnderDragon`, `Ghast`, `Phantom`, and `PathfinderMob`. 110 subclasses sit under `PathfinderMob`, which adds the navigation field.
- Only `Mob` and its subclasses own a goal selector. An entity that extends `LivingEntity` directly has none.
- `RangedAttackMob` is an interface. 8 classes implement it: `Llama`, `SnowGolem`, `WitherBoss`, `Illusioner`, `AbstractSkeleton`, `Witch`, `Drowned`, `RangedZombie`. `CrossbowAttackMob` extends it, and 2 classes implement that interface. Three Goals take a `RangedAttackMob` as constructor parameter.

## 5. GoalSelector Structure

Fields of `GoalSelector` (`ai/goal/GoalSelector.java`):

| Field | Type | Line | Content |
| ---- | ---- | ---- | ---- |
| `NO_GOAL` | `static final WrappedGoal` | 13 | A placeholder that never runs |
| `lockedFlags` | `Map<Goal.Flag, WrappedGoal>` | 24 | The running Goal that holds each flag |
| `availableGoals` | `Set<WrappedGoal>` | 25 | Every Goal added to this selector |
| `disabledFlags` | `EnumSet<Goal.Flag>` | 26 | Flags that the entity turned off |

Methods of `GoalSelector`:

| Method | Modifier | Line | Effect |
| ---- | ---- | ---- | ---- |
| `addGoal(int, Goal)` | public | 28 | Adds a `WrappedGoal` with its priority |
| `removeAllGoals(Predicate<Goal>)` | public | 32 | Stops matching running Goals, then removes them |
| `removeGoal(Goal)` | public | 42 | `removeAllGoals` with an identity test |
| `tick()` | public | 66 | Stops Goals that can no longer run, starts Goals that can, then ticks the running Goals |
| `tickRunningGoals(boolean)` | public | 96 | Ticks running Goals |
| `getAvailableGoals()` | public | 109 | Returns the live set |
| `disableControlFlag`, `enableControlFlag`, `setControlFlag` | public | 113, 117, 121 | Change `disabledFlags` |

- `Mob.serverAiStep()` is `protected final` (`Mob.java:725`). It ticks `targetSelector` and `goalSelector` (`Mob.java:734` to `:744`) and then calls `customServerAiStep` (`Mob.java:752`).
- `Mob` also switches the `MOVE`, `JUMP`, and `LOOK` flags through `setControlFlag` (`Mob.java:370` to `:372`).

## 6. Goal Lineage

Counts:

| Item | Count |
| ---- | ---- |
| Classes that extend `Goal`, directly or indirectly | 204 |
| Direct subclasses of `Goal` | 99 |
| In `ai/goal` | 60 |
| In `ai/goal/target` | 10 |
| Declared inside an entity class, for example `Phantom.PhantomAttackStrategyGoal` | 133 |
| Declared outside `ai/goal` as a top-level class | 1 (`SkeletonTrapGoal`) |
| Abstract bases in the lineage | 9 |
| Goal classes that implement an interface | 0 |

Bases with subclasses. `Direct` counts the classes that name the base in `extends`. `Total` counts every class below it.

| Base | Abstract | Direct | Total | Source |
| ---- | ---- | ---- | ---- | ---- |
| `TargetGoal` | yes | 7 | 23 | `ai/goal/target/TargetGoal:13` |
| `MoveToBlockGoal` | yes | 9 | 10 | `ai/goal/MoveToBlockGoal:8` |
| `RandomStrollGoal` | no | 6 | 9 | `ai/goal/RandomStrollGoal:9` |
| `MeleeAttackGoal` | no | 6 | 8 | `ai/goal/MeleeAttackGoal:11` |
| `NearestAttackableTargetGoal` | no | 12 | 12 | `ai/goal/target/NearestAttackableTargetGoal:14` |
| `HurtByTargetGoal` | no | 4 | 4 | `ai/goal/target/HurtByTargetGoal:18` |
| `Bee.BaseBeeGoal` | yes | 8 | 8 | `animal/bee/Bee:683` |
| `PanicGoal` | no | 6 | 6 | `ai/goal/PanicGoal:17` |
| `AvoidEntityGoal` | no | 5 | 5 | `ai/goal/AvoidEntityGoal:15` |
| `SpellcasterIllager.SpellcasterUseSpellGoal` | yes | 5 | 5 | `monster/illager/SpellcasterIllager:175` |
| `LookAtPlayerGoal` | no | 4 | 4 | `ai/goal/LookAtPlayerGoal:14` |
| `DoorInteractGoal` | yes | 2 | 4 | `ai/goal/DoorInteractGoal:11` |
| `BreedGoal` | no | 3 | 3 | `ai/goal/BreedGoal:10` |
| `TemptGoal` | no | 3 | 3 | `ai/goal/TemptGoal:15` |
| `FloatGoal` | no | 2 | 2 | `ai/goal/FloatGoal:9` |
| `JumpGoal` | yes | 2 | 2 | `ai/goal/JumpGoal:5` |
| `RangedAttackGoal` | no | 2 | 2 | `ai/goal/RangedAttackGoal:11` |
| `Dolphin.ItemGoal` | yes | 2 | 2 | `animal/dolphin/Dolphin:515` |
| `Fox.FoxBehaviorGoal` | yes | 2 | 2 | `animal/fox/Fox:832` |
| `Phantom.PhantomMoveTargetGoal` | yes | 2 | 2 | `monster/Phantom:424` |
| `FleeSunGoal` | no | 1 | 1 | `ai/goal/FleeSunGoal:12` |
| `FollowParentGoal` | no | 1 | 1 | `ai/goal/FollowParentGoal:7` |
| `StrollThroughVillageGoal` | no | 1 | 1 | `ai/goal/StrollThroughVillageGoal:15` |
| `SpellcasterIllager.SpellcasterCastingSpellGoal` | no | 1 | 1 | `monster/illager/SpellcasterIllager:144` |

- The 9 bases marked `yes` are abstract. A custom Goal can extend `Goal` directly or any of these bases.
- The 22 bases of the table are direct subclasses of `Goal`. The other 77 direct subclasses of `Goal` have no subclass. One of the 77 is `WrappedGoal`, the only class in the lineage that the selector itself creates; every other class is a gameplay Goal.

Complete lineage. `Extends` is the declared superclass. The last column is the declaration position relative to `net/minecraft/world/entity/`.

| Class | Extends | Source |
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

## 7. Entry Points For A Custom Goal

| Entry point | Signature | Who uses it in vanilla | Source |
| ---- | ---- | ---- | ---- |
| Declare a Goal | `class X extends Goal` or a base of Section 6 | 99 direct subclasses | `ai/goal/Goal.java:9` |
| Register at mob creation | `goalSelector.addGoal(int, Goal)` or `targetSelector.addGoal(int, Goal)` inside `registerGoals()` | 53 subclasses of `Mob` override `registerGoals()` | `Mob.java:164`, `ai/goal/GoalSelector.java:28` |
| Register later on a live mob | `getGoalSelector().addGoal(int, Goal)` | No vanilla caller of `getGoalSelector()` | `Mob.java:1432` |
| Remove by instance | `getGoalSelector().removeGoal(Goal)` | No vanilla caller | `ai/goal/GoalSelector.java:42` |
| Remove by predicate | `removeAllGoals(Predicate<Goal>)` on `Mob` or on the selector | No vanilla caller | `Mob.java:1436` |

- The text `getGoalSelector()` occurs once under `net/minecraft`, at its declaration. The text `getTargetSelector` does not occur, so `targetSelector` has no getter and stays `protected final` (`Mob.java:136`).
- 59 files under `net/minecraft` contain an `addGoal(` call.
- Section 3 assigns the choice among these entry points, the access path, and the unregister order to the owner of the repository.

## 8. Brain Side, For Contrast

| Type | Declaration | Subclasses | Source |
| ---- | ---- | ---- | ---- |
| `Brain<E extends LivingEntity>` | `class` | 0 | `ai/Brain.java:41` |
| `BehaviorControl<E>` | `interface` | 63 implementors | `ai/behavior/BehaviorControl.java:8` |
| `Behavior<E>` | `abstract class implements BehaviorControl<E>` | 58 | `ai/behavior/Behavior.java:11` |
| `Sensor<E>` | `abstract class` | 23 | `ai/sensing/Sensor.java:13` |
| `SensorType<U>` | registry entry with a factory | 24 registered constants | `ai/sensing/SensorType.java` |

- The Goal system and the Brain system share no type. A `Goal` is not a `BehaviorControl`, and `GoalSelector` does not read memory.
- The only project code that touches either system is on the Brain side: one `Sensor` subclass and one mixin into `Brain`.

## 9. How To Re-Verify

Run from the repository root. Each command reads files only.

```powershell
# Direct subclasses of Goal by text: 99 hits
(Get-ChildItem .gradle\minecraft-sources-26.4\net\minecraft -Recurse -Filter *.java |
  Select-String '\bclass\s+\w+(<[^>]*>)?\s+extends\s+Goal\s*\{').Count

# Classes that override registerGoals: 54 hits, one of them is Mob itself
(Get-ChildItem .gradle\minecraft-sources-26.4\net\minecraft -Recurse -Filter *.java |
  Select-String '^\s*protected void registerGoals\(\)' -List).Count

# Goal wiring in the project sources: no hit under mods or libs
Get-ChildItem mods, libs -Recurse -Filter *.java |
  Where-Object { $_.FullName -notmatch '\\build\\' } |
  Select-String 'GoalSelector|extends Goal\b'
```

The full lineage table of Section 6 comes from a declaration scan. To regenerate it, scan every declaration with its brace depth, then walk from `Goal` over the resolved `extends` references. The count must stay at 204 rows with 99 rows whose `Extends` column is `Goal`.
