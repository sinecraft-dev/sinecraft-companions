# Vanilla AI Inventory: Goals, Behaviors, And Sensors

This note inventories the Goal, Behavior, and Sensor types of the vanilla Minecraft AI and records what each kind contributes to EntityAI. It is a reference: every row rests on the class declaration, the control flags, the lifecycle methods, and the memory modules named in the source.

## Table Of Contents

1. [Scope And Method](#1-scope-and-method)
2. [How The Three Packages Work](#2-how-the-three-packages-work)
3. [Goal Inventory](#3-goal-inventory)
4. [Behavior Inventory](#4-behavior-inventory)
5. [Sensor Inventory](#5-sensor-inventory)
6. [What Each Kind Means For EntityAI](#6-what-each-kind-means-for-entityai)

## 1. Scope And Method

- Source: `.gradle/minecraft-sources-26.4/net/minecraft/world/entity/ai`, the deobfuscated Minecraft body that the Fabric 26.4 toolchain produces for this repository.
- Packages covered: `goal` (73 files), `behavior` (119 files), `sensing` (27 files). The counts below exclude `package-info.java`.
- Types outside the inventory: `Brain.java` and `ActivityData.java` sit beside the three packages. Control classes such as `BodyRotationControl` are outside the inventory.
- Classification basis: the first class or interface declaration in each file, the `Goal.Flag` constants that a Goal names, the `MemoryModuleType` constants that a Behavior or a Sensor names, and the `requires()` set of each Sensor.
- A role states what the class name, its parents, and its named memories support. A class body that was not read in full carries no claim beyond those facts.

Counts:

| Package | Abstract or interface | Composite, scheduler, or utility | Concrete implementations |
| ---- | ---- | ---- | ---- |
| `goal` | 5 | 2 | 64 (55 in `goal`, 9 in `goal/target`) |
| `behavior` | 6 | 11, plus 1 package assembler | 98 (41 `Behavior` subclasses, 57 static-factory classes) |
| `sensing` | 2 | 2 | 22 sensors |

## 2. How The Three Packages Work

### 2.1 Goal: priority scheduling with control flags

- `Goal` declares the lifecycle: `canUse()`, `canContinueToUse()`, `isInterruptable()`, `start()`, `stop()`, `requiresUpdateEveryTick()`, and `tick()`.
- `Goal.Flag` has four values: `MOVE`, `LOOK`, `JUMP`, and `TARGET`. A Goal names the flags it needs through `setFlags`.
- `GoalSelector` stores each Goal in a `WrappedGoal` with an integer priority. It keeps one running Goal per flag in `lockedFlags`.
- On each `tick()`, the selector stops a running Goal when a flag it needs is disabled or when `canContinueToUse()` returns false.
- A Goal starts when `canUse()` returns true and every flag it names is free or held by a Goal that the new one can replace. The selector stops the holder of each flag, locks the flags to the new Goal, and calls `start()`.
- A Goal that names no flag locks no channel. No flag-based replacement stops it.
- `adjustedTickDelay()` halves a tick count through `reducedTickDelay()` when the Goal does not require an update on every tick.

### 2.2 Behavior: memory conditions plus a timed run

- `BehaviorControl<E>` is the contract: `getStatus()`, `getRequiredMemories()`, `tryStart()`, `tickOrStop()`, `doStop()`, and `debugString()`.
- `Behavior<E>` implements the contract with an entry condition map from `MemoryModuleType` to `MemoryStatus` (`VALUE_PRESENT`, `VALUE_ABSENT`, `REGISTERED`) and a minimum and maximum duration. The default duration is 60 ticks.
- `tryStart()` succeeds when every entry condition matches the brain and `checkExtraStartConditions()` returns true. It picks a random duration between the minimum and the maximum, then calls `start()`.
- `tickOrStop()` calls `tick()` while the behavior is inside its duration and `canStillUse()` returns true. Otherwise it calls `doStop()`.
- `GateBehavior<E>` holds a weighted list of child controls, an entry condition, a set of memories to erase on exit, an `OrderPolicy` (`ORDERED` or `SHUFFLED`), and a `RunningPolicy` (`RUN_ONE` or `TRY_ALL`). `RunOne<E>` is a `GateBehavior` preset to `SHUFFLED` plus `RUN_ONE`.
- `OneShot<E>` runs `trigger()` once on `tryStart()` and stops on the next `tickOrStop()`.
- `Trigger`, `MemoryCondition`, `MemoryAccessor`, and `BehaviorBuilder` under `behavior/declarative` build a `OneShot` from memory conditions (`Absent`, `Present`, `Registered`) and a body that receives the matched memory values.
- Many behavior classes are static factories: the class holds no state and a `create` method returns a `BehaviorControl` or a `OneShot`.

### 2.3 Sensing: periodic scans that write memory

- `Sensor<E>` holds a scan rate and a random start delay. Its final `tick()` calls `doTick()` when the counter runs out.
- `Sensor()` sets the scan rate to 20 ticks. `NearestBedSensor` passes 20, `SecondaryPoiSensor` passes 40, and `GolemSensor` and `MobSensor` take the rate as a constructor parameter.
- `requires()` names the memories that a sensor reads or writes.
- Static helpers on `Sensor` test targets with `TargetingConditions` at the follow range of the entity: `isEntityTargetable`, `isEntityAttackable`, `isEntityAttackableIgnoringLineOfSight`, and `rememberPositives`.
- `Sensing` caches line-of-sight results per tick in a `seen` set and an `unseen` set. `TargetGoal.canContinueToUse()` reads this cache through `mustSee`.
- `SensorType<U>` is a registry entry with a factory. It registers 24 sensor types, from `DUMMY` and `NEAREST_ITEMS` to the species-specific entries for piglin, hoglin, frog, axolotl, nautilus, warden, breeze, and armadillo.
- The package names no class for hearing or smell. The memories that its sensors name cover entity lists, item and block searches, points of interest, the damage state, the water state, and tempting players.

## 3. Goal Inventory

Flags lists the `Goal.Flag` values that a class names in its own constructor. `inherited` means the class names no flag and keeps the flags of its parent. `none` means neither the class nor its parent names a flag.

### 3.1 Base And Scheduler Types

| Class | Kind | Role |
| ---- | ---- | ---- |
| `Goal` | abstract class | Lifecycle and control flags of every Goal |
| `GoalSelector` | class | Priority list, per-flag locks, start and stop of Goals |
| `WrappedGoal` | class | A Goal with its priority and running state; delegates every lifecycle call |
| `TargetGoal` | abstract class | Base for target Goals; checks attack permission, team, follow distance, and line of sight before it keeps a target |
| `MoveToBlockGoal` | abstract class | Base for Goals that search a block position and walk to it; names `MOVE` and `JUMP` |
| `DoorInteractGoal` | abstract class | Base for Goals that handle a door on the current path |
| `JumpGoal` | abstract class | Base for Goals that leave the surface with vertical speed; names `MOVE` and `JUMP` |

### 3.2 Target Goals (`goal/target`)

| Class | Extends | Flags | Role |
| ---- | ---- | ---- | ---- |
| `HurtByTargetGoal` | `TargetGoal` | `TARGET` | Targets the entity that damaged the body |
| `NearestAttackableTargetGoal` | `TargetGoal` | `TARGET` | Targets the nearest entity that matches a class and targeting conditions |
| `NearestAttackableWitchTargetGoal` | `NearestAttackableTargetGoal` | inherited | Targets a witch |
| `NearestHealableRaiderTargetGoal` | `NearestAttackableTargetGoal` | inherited | Targets a wounded raider |
| `NonTameRandomTargetGoal` | `NearestAttackableTargetGoal` | inherited | Targets a random matching entity when the animal is not tamed |
| `OwnerHurtByTargetGoal` | `TargetGoal` | `TARGET` | Targets the entity that damaged the owner |
| `OwnerHurtTargetGoal` | `TargetGoal` | `TARGET` | Targets the entity the owner attacked |
| `DefendVillageTargetGoal` | `TargetGoal` | `TARGET` | Targets the entity that hurt a villager or an iron golem in the village |
| `ResetUniversalAngerTargetGoal` | `Goal` | none | Resets the anger state of a universally angry mob |

### 3.3 Attack Goals

| Class | Extends | Flags | Role |
| ---- | ---- | ---- | ---- |
| `MeleeAttackGoal` | `Goal` | `MOVE`, `LOOK` | Walks to the target and hits it inside attack range |
| `ZombieAttackGoal` | `MeleeAttackGoal` | inherited | Melee attack with raised arms |
| `OcelotAttackGoal` | `Goal` | `MOVE`, `LOOK` | Approach and jump attack |
| `RangedAttackGoal` | `Goal` | `MOVE`, `LOOK` | Keeps attack distance and calls a `RangedAttackMob` |
| `RangedBowAttackGoal` | `Goal` | `MOVE`, `LOOK` | Bow attack |
| `RangedCrossbowAttackGoal` | `Goal` | `MOVE`, `LOOK` | Crossbow attack |
| `SwellGoal` | `Goal` | `MOVE` | Stops movement and swells near the target |
| `LeapAtTargetGoal` | `Goal` | `JUMP`, `MOVE` | Jumps toward the target |
| `SpearUseGoal` | `Goal` | `MOVE`, `LOOK` | Spear use against the target |

### 3.4 Movement And Navigation Goals

| Class | Extends | Flags | Role |
| ---- | ---- | ---- | ---- |
| `RandomStrollGoal` | `Goal` | `MOVE` | Walks to a random nearby position |
| `WaterAvoidingRandomStrollGoal` | `RandomStrollGoal` | inherited | Random stroll that avoids water |
| `WaterAvoidingRandomFlyingGoal` | `WaterAvoidingRandomStrollGoal` | inherited | Flying random stroll |
| `RandomSwimmingGoal` | `RandomStrollGoal` | inherited | Random swim |
| `GolemRandomStrollInVillageGoal` | `RandomStrollGoal` | inherited | Random stroll inside village bounds |
| `MoveBackToVillageGoal` | `RandomStrollGoal` | inherited | Walks toward the village |
| `MoveThroughVillageGoal` | `Goal` | `MOVE` | Walks through a village |
| `StrollThroughVillageGoal` | `Goal` | `MOVE` | Strolls toward a village |
| `PanicGoal` | `Goal` | `MOVE` | Runs to a random position on land |
| `AvoidEntityGoal` | `Goal` | `MOVE` | Moves away from a class of entities inside a distance |
| `FollowMobGoal` | `Goal` | `MOVE`, `LOOK` | Follows another mob |
| `FollowOwnerGoal` | `Goal` | `MOVE`, `LOOK` | Follows the owner |
| `FollowParentGoal` | `Goal` | none | Animal young follow a parent animal |
| `FollowFlockLeaderGoal` | `Goal` | none | Fish follow a school leader |
| `FollowPlayerRiddenEntityGoal` | `Goal` | none | Follows an entity that a player rides |
| `LlamaFollowCaravanGoal` | `Goal` | `MOVE` | Llama joins a caravan behind another llama |
| `MoveTowardsTargetGoal` | `Goal` | `MOVE` | Moves toward the current target |
| `MoveTowardsRestrictionGoal` | `Goal` | `MOVE` | Moves toward the restriction position |
| `PathfindToRaidGoal` | `Goal` | `MOVE` | Walks to a raid |
| `RunAroundLikeCrazyGoal` | `Goal` | `MOVE` | Runs while a player rides an untamed mount |
| `InteractGoal` | `LookAtPlayerGoal` | `LOOK`, `MOVE` | Looks at and moves toward a matching entity |
| `OpenDoorGoal` | `DoorInteractGoal` | none | Opens a door and closes it after passing |
| `BreakDoorGoal` | `DoorInteractGoal` | none | Breaks a closed door on the path when the griefing and difficulty checks pass |

### 3.5 Look Goals

| Class | Extends | Flags | Role |
| ---- | ---- | ---- | ---- |
| `LookAtPlayerGoal` | `Goal` | `LOOK` | Looks at the nearest matching entity inside range |
| `LookAtTradingPlayerGoal` | `LookAtPlayerGoal` | inherited | Looks at the trading player |
| `RandomLookAroundGoal` | `Goal` | `MOVE`, `LOOK` | Picks a random look direction |
| `BegGoal` | `Goal` | `LOOK` | Looks at a player with a tempting item |

### 3.6 Survival And Environment Goals

| Class | Extends | Flags | Role |
| ---- | ---- | ---- | ---- |
| `FloatGoal` | `Goal` | `JUMP` | Jumps in liquid to stay above the surface |
| `BreathAirGoal` | `Goal` | `MOVE`, `LOOK` | Moves to air when the air supply runs out |
| `ClimbOnTopOfPowderSnowGoal` | `Goal` | `JUMP` | Climbs on top of powder snow |
| `FleeSunGoal` | `Goal` | `MOVE` | Moves to a position out of the sun |
| `RestrictSunGoal` | `Goal` | none | Picks a shaded position for `FleeSunGoal` |
| `EatBlockGoal` | `Goal` | `MOVE`, `LOOK`, `JUMP` | Eats a block such as grass |
| `TryFindLiquidGoal` | `Goal` | none | Finds a nearby liquid position |
| `DolphinJumpGoal` | `JumpGoal` | inherited | Jumps out of water |
| `RandomStandGoal` | `Goal` | none | Stands for a random period |
| `CatLieOnBlockGoal` | `MoveToBlockGoal` | `JUMP`, `MOVE` | Lies on a block that matches a condition |
| `CatSitOnBlockGoal` | `MoveToBlockGoal` | inherited | Sits on a block that matches a condition |
| `RemoveBlockGoal` | `MoveToBlockGoal` | inherited | Walks to and removes a block |

### 3.7 Breeding, Ownership, And Interaction Goals

| Class | Extends | Flags | Role |
| ---- | ---- | ---- | ---- |
| `BreedGoal` | `Goal` | `MOVE`, `LOOK` | Moves to a partner and breeds |
| `TemptGoal` | `Goal` | `MOVE`, `LOOK` | Follows a player with a tempting item |
| `SitWhenOrderedToGoal` | `Goal` | `JUMP`, `MOVE` | Sits while ordered |
| `LandOnOwnersShoulderGoal` | `Goal` | none | Lands on the shoulder of the owner |
| `OfferFlowerGoal` | `Goal` | `MOVE`, `LOOK` | Offers a flower to a player |
| `TradeWithPlayerGoal` | `Goal` | `JUMP`, `MOVE` | Trades with a player |
| `UseItemGoal` | `Goal` | none | Uses an item that matches a predicate |

## 4. Behavior Inventory

Memories lists the `MemoryModuleType` constants that the class names. Returns states whether a factory produces a `OneShot` or a `BehaviorControl`. A `Behavior` subclass has a duration and keeps state between `start()` and `stop()`.

### 4.1 Framework Types

| Class | Kind | Role |
| ---- | ---- | ---- |
| `BehaviorControl` | interface | Contract of every behavior node |
| `Behavior` | abstract class | Entry conditions, random duration, and the `start`, `tick`, `stop` template |
| `GateBehavior` | class | Weighted list of child controls with order and running policies and exit-erased memories |
| `RunOne` | class | `GateBehavior` preset with `SHUFFLED` order and `RUN_ONE` policy |
| `OneShot` | abstract class | Runs one trigger and stops |
| `TriggerGate` | class | Builds a `OneShot` that runs a trigger list in order or shuffled |
| `DoNothing` | class | A control that starts and ends without action |
| `ShufflingList` | class | Weighted list with shuffle and a `Codec` |
| `PositionTracker` | interface | Supplies a current position for a target |
| `BlockPosTracker` | class | Fixed block position tracker |
| `EntityTracker` | class | Tracks the eye position of an entity |
| `BehaviorUtils` | class | Shared look, walk target, visibility, and attack-range helpers |
| `LongJumpUtil` | class | Jump vector calculation |
| `VillagerGoalPackages` | class | Assembles villager behavior lists with priorities for core, work, play, rest, meet, idle, panic, pre-raid, raid, and hide packages |

### 4.2 Declarative Types (`behavior/declarative`)

| Class | Kind | Role |
| ---- | ---- | ---- |
| `BehaviorBuilder` | class | Builds a `OneShot` from a chain of memory conditions and a body |
| `Trigger` | interface | A step that receives memory accessors and runs at a game timestamp |
| `MemoryCondition` | interface | `Absent`, `Present`, and `Registered` conditions with their `MemoryStatus` |
| `MemoryAccessor` | class | Reads and writes one memory of the brain |

### 4.3 `Behavior` Subclasses

| Class | Memories | Role |
| ---- | ---- | ---- |
| `AnimalMakeLove` | `BREED_TARGET`, `IS_PANICKING`, `LOOK_TARGET`, `NEAREST_VISIBLE_LIVING_ENTITIES`, `WALK_TARGET` | Walks to the breed partner and breeds |
| `VillagerMakeLove` | `BREED_TARGET`, `HOME`, `NEAREST_VISIBLE_LIVING_ENTITIES` | Villager breeding |
| `AnimalPanic` | `HURT_BY`, `IS_PANICKING`, `WALK_TARGET` | Runs away when hurt |
| `VillagerPanicTrigger` | `BREED_TARGET`, `HURT_BY`, `INTERACTION_TARGET`, `LOOK_TARGET`, `NEAREST_HOSTILE`, `PATH`, `WALK_TARGET` | Sets the panic state when hurt or near a hostile |
| `Swim` | none named in the class | Keeps the body above water |
| `LookAtTargetSink` | `LOOK_TARGET` | Applies the look target |
| `MoveToTargetSink` | `CANT_REACH_WALK_TARGET_SINCE`, `PATH`, `WALK_TARGET` | Computes a path to the walk target |
| `FollowTemptation` | `BREED_TARGET`, `IS_PANICKING`, `LOOK_TARGET`, `TEMPTATION_COOLDOWN_TICKS`, `TEMPTING_PLAYER`, `WALK_TARGET` | Follows the tempting player |
| `Croak` | `WALK_TARGET` | Croak |
| `ChargeAttack` | `ATTACK_TARGET`, `CHARGE_COOLDOWN_TICKS` | Charge attack with a cooldown |
| `PrepareRamNearestTarget` | `LOOK_TARGET`, `NEAREST_VISIBLE_LIVING_ENTITIES`, `RAM_COOLDOWN_TICKS`, `RAM_TARGET`, `WALK_TARGET` | Picks a ram target |
| `RamTarget` | `RAM_COOLDOWN_TICKS`, `RAM_TARGET`, `WALK_TARGET` | Ram impact and cooldown |
| `LongJumpToRandomPos` | `LONG_JUMP_COOLDOWN_TICKS`, `LONG_JUMP_MID_JUMP`, `LOOK_TARGET` | Picks a landing position for a long jump |
| `LongJumpToPreferredBlock` | inherited | Long jump toward a preferred block |
| `LongJumpMidJump` | `LONG_JUMP_COOLDOWN_TICKS`, `LONG_JUMP_MID_JUMP`, `LOOK_TARGET` | Applies the long jump in the air |
| `CrossbowAttack` | `ATTACK_TARGET`, `LOOK_TARGET` | Crossbow attack |
| `SpearApproach` | `ATTACK_TARGET`, `LOOK_TARGET`, `SPEAR_STATUS` | Closes distance with a spear |
| `SpearAttack` | `ATTACK_TARGET`, `LOOK_TARGET`, `SPEAR_CHARGE_POSITION`, `SPEAR_ENGAGE_TIME`, `SPEAR_STATUS` | Spear attack |
| `SpearRetreat` | `ATTACK_TARGET`, `LOOK_TARGET`, `SPEAR_FLEEING_POSITION`, `SPEAR_FLEEING_TIME`, `SPEAR_STATUS` | Retreats after a spear attack |
| `JumpOnBed` | `NEAREST_BED`, `WALK_TARGET` | Jumps on a bed |
| `SleepInBed` | `CANT_REACH_WALK_TARGET_SINCE`, `DOORS_TO_CLOSE`, `HOME`, `LAST_SLEPT`, `LAST_WOKEN`, `NEAREST_LIVING_ENTITIES`, `WALK_TARGET` | Walks home and sleeps |
| `HarvestFarmland` | `LOOK_TARGET`, `SECONDARY_JOB_SITE`, `WALK_TARGET` | Harvests at the secondary job site |
| `UseBonemeal` | `LOOK_TARGET`, `WALK_TARGET` | Applies bonemeal |
| `WorkAtPoi` | `JOB_SITE`, `LAST_WORKED_AT_POI`, `LOOK_TARGET` | Works at the job site |
| `WorkAtComposter` | `JOB_SITE` | Works at a composter |
| `GoToPotentialJobSite` | `POTENTIAL_JOB_SITE` | Walks to a potential job site |
| `TradeWithVillager` | `INTERACTION_TARGET`, `NEAREST_VISIBLE_LIVING_ENTITIES` | Trades items with another villager |
| `ShowTradesToPlayer` | `INTERACTION_TARGET`, `LOOK_TARGET` | Shows trades to a player |
| `GiveGiftToHero` | `INTERACTION_TARGET`, `LOOK_TARGET`, `NEAREST_VISIBLE_PLAYER`, `WALK_TARGET` | Gives a gift to a hero of the village |
| `GoAndGiveItemsToTarget` | `LOOK_TARGET`, `WALK_TARGET` | Carries items to a target |
| `TransportItemsBetweenContainers` | `IS_PANICKING`, `LOOK_TARGET`, `TRANSPORT_ITEMS_COOLDOWN_TICKS`, `UNREACHABLE_TRANSPORT_BLOCK_POSITIONS`, `VISITED_BLOCK_POSITIONS`, `WALK_TARGET` | Moves items between two containers |
| `LookAndFollowTradingPlayerSink` | `LOOK_TARGET`, `WALK_TARGET` | Looks at and follows the trading player |
| `RandomLookAround` | `GAZE_COOLDOWN_TICKS`, `LOOK_TARGET` | Random look with a gaze cooldown |
| `CelebrateVillagersSurvivedRaid` | none named in the class | Villager celebration |
| `CountDownCooldownTicks` | cooldown memory passed by the constructor | Decrements a cooldown memory |
| `PlayTagWithOtherKids` | `INTERACTION_TARGET`, `LOOK_TARGET`, `VISIBLE_VILLAGER_BABIES`, `WALK_TARGET` | Plays tag with visible baby villagers |
| `Digging` | `ATTACK_TARGET`, `WALK_TARGET` | Warden digs down |
| `Emerging` | `IS_EMERGING`, `LOOK_TARGET`, `WALK_TARGET` | Warden emerges |
| `Roar` | `ATTACK_TARGET`, `ROAR_SOUND_COOLDOWN`, `ROAR_SOUND_DELAY`, `ROAR_TARGET`, `WALK_TARGET` | Warden roar |
| `SonicBoom` | `ATTACK_COOLING_DOWN`, `ATTACK_TARGET`, `SONIC_BOOM_COOLDOWN`, `SONIC_BOOM_SOUND_COOLDOWN`, `SONIC_BOOM_SOUND_DELAY` | Warden sonic boom attack |
| `Sniffing` | `ATTACK_TARGET`, `DISTURBANCE_LOCATION`, `IS_SNIFFING`, `LOOK_TARGET`, `NEAREST_ATTACKABLE`, `SNIFF_COOLDOWN`, `WALK_TARGET` | Warden sniffs toward a disturbance |
| `ForceUnmount` | none named in the class | Forces a rider to dismount |

### 4.4 Static Factory Classes

| Class | Returns | Key memories | Role |
| ---- | ---- | ---- | ---- |
| `BabyFollowAdult` | `OneShot` | `NEAREST_VISIBLE_ADULT`, `LOOK_TARGET`, `WALK_TARGET` | Young follows the nearest visible adult |
| `SetEntityLookTarget` | `BehaviorControl`, `OneShot` | `NEAREST_VISIBLE_LIVING_ENTITIES`, `LOOK_TARGET` | Looks at a nearby entity |
| `SetEntityLookTargetSometimes` | `BehaviorControl` | `NEAREST_VISIBLE_LIVING_ENTITIES`, `LOOK_TARGET` | Looks at a nearby entity with a probability |
| `SetLookAndInteract` | `BehaviorControl` | `INTERACTION_TARGET`, `LOOK_TARGET`, `NEAREST_VISIBLE_LIVING_ENTITIES` | Looks at and interacts with a matching entity |
| `InteractWith` | `BehaviorControl` | `NEAREST_VISIBLE_LIVING_ENTITIES`, `LOOK_TARGET`, `WALK_TARGET` | Walks to and interacts with a matching entity |
| `SetWalkTargetFromLookTarget` | `OneShot` | `LOOK_TARGET`, `WALK_TARGET` | Sets the walk target from the look target |
| `SetWalkTargetFromBlockMemory` | `OneShot` | `WALK_TARGET`, `CANT_REACH_WALK_TARGET_SINCE` | Sets the walk target from a block memory |
| `SetWalkTargetFromAttackTargetIfTargetOutOfReach` | `BehaviorControl` | `ATTACK_TARGET`, `NEAREST_VISIBLE_LIVING_ENTITIES`, `WALK_TARGET` | Sets a walk target toward an out-of-reach attack target |
| `SetWalkTargetAwayFrom` | `BehaviorControl`, `OneShot` | `WALK_TARGET` | Sets a walk target away from a position or an entity |
| `GoToTargetLocation` | `OneShot` | `ATTACK_TARGET`, `LOOK_TARGET`, `WALK_TARGET` | Sets a walk target to a location |
| `StayCloseToTarget` | `BehaviorControl` | `LOOK_TARGET`, `WALK_TARGET` | Keeps within a distance of a target |
| `BackUpIfTooClose` | `OneShot` | `ATTACK_TARGET`, `NEAREST_VISIBLE_LIVING_ENTITIES`, `WALK_TARGET` | Backs away from the attack target |
| `RandomStroll` | `OneShot`, `BehaviorControl` | `WALK_TARGET` | Random stroll on land, in flight, or in water |
| `InsideBrownianWalk` | `BehaviorControl` | `WALK_TARGET` | Small random walk |
| `VillageBoundRandomStroll` | `OneShot` | `WALK_TARGET` | Random stroll inside village bounds |
| `StrollToPoi` | `BehaviorControl` | `WALK_TARGET` | Strolls to a point of interest |
| `StrollToPoiList` | `BehaviorControl` | `WALK_TARGET` | Strolls to one point of a list |
| `StrollAroundPoi` | `OneShot` | `WALK_TARGET` | Strolls around a point of interest |
| `MoveToSkySeeingSpot` | `OneShot` | `WALK_TARGET` | Walks to a spot with sky above |
| `GoToClosestVillage` | `BehaviorControl` | `WALK_TARGET` | Walks toward the closest village |
| `SetClosestHomeAsWalkTarget` | `BehaviorControl` | `HOME`, `WALK_TARGET` | Sets the walk target to the closest home |
| `LocateHidingPlace` | `OneShot` | `BREED_TARGET`, `HIDING_PLACE`, `HOME`, `INTERACTION_TARGET`, `PATH` | Picks a hiding place |
| `TryFindLand` | `BehaviorControl` | `ATTACK_TARGET`, `LOOK_TARGET`, `WALK_TARGET` | Finds land for an entity in liquid |
| `TryFindLandNearLiquid` | `BehaviorControl` | `ATTACK_TARGET`, `LOOK_TARGET`, `WALK_TARGET` | Finds land near liquid |
| `TryFindLiquid` | `BehaviorControl` | `ATTACK_TARGET`, `LOOK_TARGET`, `WALK_TARGET` | Finds liquid |
| `TryLaySpawnOnFluidNearLand` | `BehaviorControl` | `IS_PREGNANT`, `ATTACK_TARGET`, `WALK_TARGET` | Finds a fluid position to lay spawn |
| `GoToWantedItem` | `BehaviorControl` | `NEAREST_VISIBLE_WANTED_ITEM`, `ITEM_PICKUP_COOLDOWN_TICKS`, `WALK_TARGET` | Walks to a wanted item |
| `Mount` | `BehaviorControl` | `RIDE_TARGET`, `LOOK_TARGET`, `WALK_TARGET` | Mounts a ride target |
| `DismountOrSkipMounting` | `BehaviorControl` | `RIDE_TARGET` | Dismounts or skips mounting |
| `StartAttacking` | `BehaviorControl` | `ATTACK_TARGET`, `CANT_REACH_WALK_TARGET_SINCE` | Sets the attack target |
| `MeleeAttack` | `OneShot` | `ATTACK_TARGET`, `ATTACK_COOLING_DOWN`, `NEAREST_VISIBLE_LIVING_ENTITIES` | Hits the attack target inside range |
| `StopAttackingIfTargetInvalid` | `BehaviorControl` | `ATTACK_TARGET`, `CANT_REACH_WALK_TARGET_SINCE` | Clears an invalid attack target |
| `StopBeingAngryIfTargetDead` | `BehaviorControl` | `ANGRY_AT` | Clears anger at a dead target |
| `StartCelebratingIfTargetDead` | `BehaviorControl` | `ATTACK_TARGET`, `ANGRY_AT`, `CELEBRATE_LOCATION`, `DANCING` | Celebrates a dead target |
| `BecomePassiveIfMemoryPresent` | `BehaviorControl` | `ATTACK_TARGET`, `PACIFIED` | Drops the attack target when pacified |
| `VillagerCalmDown` | `BehaviorControl` | `HURT_BY`, `HURT_BY_ENTITY`, `NEAREST_HOSTILE` | Clears villager anger |
| `SetRoarTarget` | `BehaviorControl` | `ATTACK_TARGET`, `ROAR_TARGET`, `CANT_REACH_WALK_TARGET_SINCE` | Sets the roar target of the warden |
| `SetWardenLookTarget` | `BehaviorControl` | `ATTACK_TARGET`, `DISTURBANCE_LOCATION`, `ROAR_TARGET`, `LOOK_TARGET` | Sets the look target of the warden |
| `TryToSniff` | `BehaviorControl` | `DISTURBANCE_LOCATION`, `IS_SNIFFING`, `NEAREST_ATTACKABLE`, `SNIFF_COOLDOWN`, `WALK_TARGET` | Starts a sniff of the warden |
| `InteractWithDoor` | `BehaviorControl` | `DOORS_TO_CLOSE`, `NEAREST_LIVING_ENTITIES`, `PATH` | Opens and closes doors on the path |
| `AcquirePoi` | `BehaviorControl` | none named in the class | Claims a point of interest |
| `AssignProfessionFromJobSite` | `BehaviorControl` | `JOB_SITE`, `POTENTIAL_JOB_SITE` | Assigns a profession from the job site |
| `ResetProfession` | `BehaviorControl` | `JOB_SITE` | Resets the profession |
| `YieldJobSite` | `BehaviorControl` | `JOB_SITE`, `NEAREST_LIVING_ENTITIES`, `POTENTIAL_JOB_SITE`, `WALK_TARGET` | Gives up a job site |
| `PoiCompetitorScan` | `BehaviorControl` | `JOB_SITE`, `NEAREST_LIVING_ENTITIES` | Scans competitors for a job site |
| `ValidateNearbyPoi` | `BehaviorControl` | none named in the class | Validates a nearby point of interest |
| `ReactToBell` | `BehaviorControl` | `HEARD_BELL_TIME` | Reacts to a heard bell |
| `RingBell` | `BehaviorControl` | `MEETING_POINT` | Rings the bell at the meeting point |
| `SocializeAtBell` | `OneShot` | `MEETING_POINT`, `INTERACTION_TARGET`, `NEAREST_VISIBLE_LIVING_ENTITIES`, `WALK_TARGET` | Socializes at the meeting point |
| `SetHiddenState` | `BehaviorControl` | `HEARD_BELL_TIME`, `HIDING_PLACE` | Sets the hidden state |
| `SetRaidStatus` | `BehaviorControl` | none named in the class | Sets raid status memories |
| `ResetRaidStatus` | `BehaviorControl` | none named in the class | Clears raid status memories |
| `CopyMemoryWithExpiry` | `BehaviorControl` | none named in the class | Copies a memory with an expiry |
| `EraseMemoryIf` | `BehaviorControl` | none named in the class | Erases a memory when a predicate holds |
| `UpdateActivityFromSchedule` | `BehaviorControl` | none named in the class | Updates the active activity from the schedule |
| `WakeUp` | `BehaviorControl` | none named in the class | Wakes up |

## 5. Sensor Inventory

Scan rate is `default` when the class uses the `Sensor()` constructor, else the value it passes or `constructor` when it takes the rate as a parameter. `requires()` lists the memory modules that the sensor names in its `requires()` method. Registered names are the `SensorType` constants that create the sensor.

| Sensor | Extends | Scan rate | `requires()` | Registered `SensorType` |
| ---- | ---- | ---- | ---- | ---- |
| `NearestLivingEntitySensor` | `Sensor` | default | `NEAREST_LIVING_ENTITIES`, `NEAREST_VISIBLE_LIVING_ENTITIES` | `NEAREST_LIVING_ENTITIES` |
| `NearestVisibleLivingEntitySensor` | `Sensor` | default | `getMemoryToSet()`, `NEAREST_VISIBLE_LIVING_ENTITIES` | abstract |
| `NearestItemSensor` | `Sensor<Mob>` | default | `NEAREST_VISIBLE_WANTED_ITEM` | `NEAREST_ITEMS` |
| `NearestBedSensor` | `Sensor<Mob>` | 20 | `NEAREST_BED` | `NEAREST_BED` |
| `PlayerSensor` | `Sensor` | default | `NEAREST_PLAYERS`, `NEAREST_VISIBLE_PLAYER`, `NEAREST_VISIBLE_ATTACKABLE_PLAYER`, `NEAREST_VISIBLE_ATTACKABLE_PLAYERS` | `NEAREST_PLAYERS` |
| `HurtBySensor` | `Sensor` | default | `HURT_BY`, `HURT_BY_ENTITY` | `HURT_BY` |
| `IsInWaterSensor` | `Sensor` | default | `IS_IN_WATER` | `IS_IN_WATER` |
| `AdultSensor` | `Sensor` | default | `NEAREST_VISIBLE_ADULT`, `NEAREST_VISIBLE_LIVING_ENTITIES` | `NEAREST_ADULT` |
| `AdultSensorAnyType` | `AdultSensor` | inherited | inherited | `NEAREST_ADULT_ANY_TYPE` |
| `TemptingSensor` | `Sensor<PathfinderMob>` | default | `TEMPTING_PLAYER` | `FOOD_TEMPTATIONS`, `FROG_TEMPTATIONS`, `NAUTILUS_TEMPTATIONS` |
| `VillagerBabiesSensor` | `Sensor` | default | `VISIBLE_VILLAGER_BABIES` | `VILLAGER_BABIES` |
| `VillagerHostilesSensor` | `NearestVisibleLivingEntitySensor` | default | inherited | `VILLAGER_HOSTILES` |
| `SecondaryPoiSensor` | `Sensor<Villager>` | 40 | `SECONDARY_JOB_SITE` | `SECONDARY_POIS` |
| `GolemSensor` | `Sensor` | constructor | `NEAREST_LIVING_ENTITIES`, `GOLEM_DETECTED_RECENTLY` | `GOLEM_DETECTED` |
| `MobSensor` | `Sensor` | constructor | `NEAREST_LIVING_ENTITIES` | `ARMADILLO_SCARE_DETECTED` |
| `PiglinSpecificSensor` | `Sensor` | default | `NEAREST_VISIBLE_LIVING_ENTITIES`, `NEAREST_LIVING_ENTITIES`, `NEAREST_VISIBLE_NEMESIS`, `NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD`, `NEAREST_PLAYER_HOLDING_WANTED_ITEM`, `NEAREST_VISIBLE_HUNTABLE_HOGLIN`, `NEAREST_VISIBLE_BABY_HOGLIN`, `NEAREST_VISIBLE_ADULT_PIGLINS`, `NEARBY_ADULT_PIGLINS`, `NEAREST_REPELLENT`, `VISIBLE_ADULT_PIGLIN_COUNT`, `VISIBLE_ADULT_HOGLIN_COUNT`, `NEAREST_VISIBLE_ZOMBIFIED` | `PIGLIN_SPECIFIC_SENSOR` |
| `PiglinBruteSpecificSensor` | `Sensor` | default | `NEAREST_VISIBLE_LIVING_ENTITIES`, `NEAREST_VISIBLE_NEMESIS`, `NEARBY_ADULT_PIGLINS` | `PIGLIN_BRUTE_SPECIFIC_SENSOR` |
| `HoglinSpecificSensor` | `Sensor<Hoglin>` | default | `NEAREST_VISIBLE_LIVING_ENTITIES`, `NEAREST_REPELLENT`, `NEAREST_VISIBLE_ADULT_PIGLIN`, `NEAREST_VISIBLE_ADULT_HOGLINS`, `VISIBLE_ADULT_PIGLIN_COUNT`, `VISIBLE_ADULT_HOGLIN_COUNT` | `HOGLIN_SPECIFIC_SENSOR` |
| `AxolotlAttackablesSensor` | `NearestVisibleLivingEntitySensor` | default | inherited, `HAS_HUNTING_COOLDOWN` | `AXOLOTL_ATTACKABLES` |
| `FrogAttackablesSensor` | `NearestVisibleLivingEntitySensor` | default | inherited, `UNREACHABLE_TONGUE_TARGETS` | `FROG_ATTACKABLES` |
| `WardenEntitySensor` | `NearestLivingEntitySensor<Warden>` | default | inherited, `NEAREST_ATTACKABLE` | `WARDEN_ENTITY_SENSOR` |
| `BreezeAttackEntitySensor` | `NearestLivingEntitySensor<Breeze>` | default | inherited, `NEAREST_ATTACKABLE` | `BREEZE_ATTACK_ENTITY_SENSOR` |
| `DummySensor` | `Sensor` | default | none | `DUMMY` |

`Sensing` and `SensorType` are not sensors: `Sensing` is the per-tick line-of-sight cache and `SensorType` is the registry entry with a factory.

## 6. What Each Kind Means For EntityAI

- Sensors are perception sources. A sensor has a scan rate, a range tied to follow range, line-of-sight checks, and a fixed set of memories that it names in `requires()`. In EntityAI each perception channel carries these values as cost and limit parameters, and a sensor result is short-term perception that reaches mid-term memory only after decision screening and orchestrator confirmation.
- Goals are behavior schemes with a control channel. `Goal.Flag` shows the four channels that vanilla locks: movement, look, jump, and target. EntityAI does not register a vanilla Goal as a capability tool: the movement, attack, and block operation inside it are candidates for core tools, and the conditions and the target choice belong to gameplay goals and the decision step.
- Behaviors are memory-driven behavior schemes. The entry condition map, the exit-erased memory set, and the minimum and maximum duration are the parts to keep: a behavior starts from memory state and ends by time or by a failed `canStillUse` check. This matches the EntityAI rule that a memory change triggers a new decision and that an unchanged goal keeps the current plan.
- `VillagerGoalPackages` groups behaviors into priority packages per activity. EntityAI keeps this grouping at the gameplay-mod level, where a mod defines goal packages and the decision step selects among them.
- No class in the three packages arbitrates between goals. `GoalSelector` resolves conflicts by priority and flag replacement only. EntityAI keeps arbitration out of core and applies the preemption matrix through decision and sandbox rules, as the project rule requires.
