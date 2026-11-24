# Dungeon Pulse — v1.0 Engineering Roadmap (215 PRs)

This roadmap tracks every small, single-intent pull request from the Pulse engine seed through the v1.0 release of **Dungeon Pulse** (`dungeonpulse.ca`).

Legend: `[x]` Done · `[~]` In Progress · `[ ]` Planned

---

## Track 1: Engine Seed, Scaffolding & CI (PRs 001–020)

| PR | Status | Slice |
|---:|:---:|---|
| 001 | [x] | Rename Pulse package from `spacewar.ca.pulse` to `dungeonpulse.ca.pulse` while preserving git history |
| 002 | [x] | Bootstrap Gradle 9.5, AGP 9.1, Kotlin 2.2, Compose, Room, and landscape Android app scaffolding |
| 003 | [x] | Add `docs/ROADMAP.md` tracking the 215-PR v1.0 delivery plan |
| 004 | [x] | Add GitHub Actions CI workflow running `testDebugUnitTest` and `assembleDebug` on every PR |
| 005 | [x] | Add nightly/labeled GitHub Actions workflow for API 30+ instrumented `connectedDebugAndroidTest` |
| 006 | [x] | Add root `README.md` with project overview, build commands, Pulse lineage, and architecture map |
| 007 | [x] | Add `docs/DESIGN.md` defining the gothic-tech visual language, palette tokens, and typography |
| 008 | [x] | Add `docs/ATLAS_PLAN.md` specifying sprite sheets for heroes, enemies, tiles, props, and FX |
| 009 | [x] | Add `DungeonApp` Application class and base package layout (`match`, `gameplay`, `dungeon`, `model`, `repository`, `viewmodel`, `ui`, `util`) |
| 010 | [x] | Add `DungeonPlayfield` constants (virtual resolution, tile size, safe margins) with unit tests |
| 011 | [x] | Add `PulseDungeonActivity` host shell subclassing `PulseActivity` with `FixedStep(60)` and letterbox fit |
| 012 | [x] | Add `DungeonLoop` skeleton system registered on the GL thread with tick counter unit test |
| 013 | [x] | Add `DungeonTheme` Material 3 gothic-tech color scheme and typography tokens |
| 014 | [x] | Add launcher `SplashActivity` routing to `StartActivity` shell in landscape mode |
| 015 | [x] | Add `DungeonSeed` deterministic PRNG utility for repeatable rooms, loot, and test fixtures |
| 016 | [x] | Add `BuildConfig` debug diagnostics toggle and `DebugHud` integration hook |
| 017 | [x] | Add Android backup/data-extraction rules XML and adaptive launcher icon placeholders |
| 018 | [x] | Add `Pulse` JVM regression tests covering `RecordingDrawContext` draw-order invariants |
| 019 | [x] | Add Gradle check helper verifying i18n string keys stay synchronized across `en`, `pt-BR`, `es`, `fr` |
| 020 | [x] | Add first instrumented smoke test booting `StartActivity` in landscape orientation |

---

## Track 2: Tile Maps, Room Graph, Collision & Lighting (PRs 021–050)

| PR | Status | Slice |
|---:|:---:|---|
| 021 | [x] | Add `TileKind` enum (floor, wall, pit, door, torch, pillar, exit) and walkability rules with tests |
| 022 | [x] | Add `RoomKind` enum (Start, Combat, Treasure, Elite, Rest, Boss) and metadata catalog |
| 023 | [x] | Add `RoomBlueprint` tile grid model and `BooleanGrid` walkability exporter with unit tests |
| 024 | [x] | Add `TmxRoomAdapter` loading TMX room templates via Pulse `TmxLoader` into `TileMap` |
| 025 | [x] | Add `RoomGraph` model representing connected rooms, cardinal doorways, and locked edges |
| 026 | [x] | Add `RoomGraphValidator` enforcing reachability, no orphan rooms, and valid boss path with tests |
| 027 | [x] | Add `DungeonFloorBuilder` assembling multi-room floor layouts from deterministic seeds |
| 028 | [x] | Add corridor stitching and doorway tile carving between adjacent rooms with unit tests |
| 029 | [x] | Add `DoorState` (Open, LockedCombat, LockedKey) and room-clear unlock transitions with tests |
| 030 | [x] | Add `TileCollider` resolving circle/AABB movement against solid wall tiles with corner sliding |
| 031 | [x] | Add `TileCollider` edge-case unit tests (high-speed dash clamping, diagonal corner slide) |
| 032 | [x] | Add `DungeonSpatialIndex` wrapping Pulse `SpatialHash` for actor, projectile, and trigger queries |
| 033 | [x] | Add `DungeonContactWorld` wiring Pulse `CollisionWorld` Enter/Stay/Exit callbacks for triggers |
| 034 | [x] | Add `DoorTrigger` zone detection notifying `DungeonLoop` when the hero steps through a doorway |
| 035 | [x] | Add `RoomTransitionController` clamping active room bounds and triggering room-enter motion |
| 036 | [x] | Add `DungeonCameraRig` wrapping Pulse `SmoothCamera` / `BoundCamera` with map-edge clamping |
| 037 | [x] | Add `DungeonCameraRig` unit tests verifying camera never crosses outer dungeon bounds |
| 038 | [x] | Add `CameraShake` integration for combat impacts verifying overlay hit-test stability |
| 039 | [x] | Add `TorchLightRig` spawning Pulse `PointLight` sources on torch tiles with subtle flicker |
| 040 | [x] | Add `ExitPortalLight` pulsing cyan rune `PointLight` on unlocked boss/exit portals |
| 041 | [x] | Add `RoomVisibilityMap` (Unseen, Explored, Active) flood-fill reveal logic using `BooleanGrid` |
| 042 | [x] | Add `RoomVisibilityMap` unit tests verifying fog reveal and corridor sightlines |
| 043 | [x] | Add `MinimapModel` summarizing discovered rooms, doors, chests, and boss icon |
| 044 | [x] | Add `TileMapRenderer` binding procedural Crypt fallback tiles when no GPU atlas is present |
| 045 | [x] | Add `BiomeParallaxBackdrop` rendering multi-layer depth planes beneath room pits and edges |
| 046 | [x] | Add `TileMap` draw-recording unit tests verifying visible-room culling via `RecordingDrawContext` |
| 047 | [x] | Add `PropCatalog` (crates, braziers, runestones, floor cracks) with decorative vs solid flags |
| 048 | [x] | Add destructible prop health and shard-drop hook with unit tests |
| 049 | [x] | Add fixture room TMX asset (`assets/maps/crypt_fixture.tmx`) for deterministic tests |
| 050 | [x] | Add integration test loading `crypt_fixture.tmx` through `TmxLoader` and verifying walkability |

---

## Track 3: Heroes, Combat Controls, Hitboxes & HUD Overlay (PRs 051–085)

| PR | Status | Slice |
|---:|:---:|---|
| 051 | [x] | Add `HeroId` (Vanguard, Shadow, Arcane) and `HeroSpec` base stats catalog with tests |
| 052 | [x] | Add `HeroVitals` (HP, maxHP, shield/energy, invulnerability timer) with damage/heal tests |
| 053 | [x] | Add `HeroState` position, velocity, aim vector, and facing direction model |
| 054 | [x] | Add `HeroMovementController` applying analog stick input with acceleration and friction |
| 055 | [x] | Add `DashController` with burst velocity, cooldown, energy cost, and dash i-frames |
| 056 | [x] | Add `DashController` unit tests verifying i-frame window and wall-clamp safety |
| 057 | [x] | Add Pulse `ArcadeWorld` integration for knockback impulses and wall/actor bounce |
| 058 | [x] | Add knockback damping unit tests ensuring zero post-separation jitter |
| 059 | [x] | Add `MeleeHitbox` arc geometry (origin, angle, radius, sweep) with overlap tests |
| 060 | [x] | Add `Projectile` poolable entity backed by Pulse `Pool<Projectile>` |
| 061 | [x] | Add `ProjectilePool` recycle tests guaranteeing zero leak across 1,000 fire/expire cycles |
| 062 | [x] | Add Vanguard primary melee cleave attack and swing cadence rules with tests |
| 063 | [x] | Add Shadow primary rapid twin-dagger / throwing-knife volley rules with tests |
| 064 | [x] | Add Arcane primary homing/piercing rune-bolt attack rules with tests |
| 065 | [x] | Add Vanguard Special: **Aegis Slam** (shockwave knockback + temporary shield) with tests |
| 066 | [x] | Add Shadow Special: **Phantom Blink** (phase dash leaving shadow slash) with tests |
| 067 | [x] | Add Arcane Special: **Rune Nova** (radial arcane burst + glowing `PointLight` aura) with tests |
| 068 | [x] | Add `SpecialCooldownTracker` managing charge time, kill-refund bonuses, and ready state |
| 069 | [x] | Add `CombatDamageResolver` applying armor, shield absorption, crits, and hit-stop frames |
| 070 | [x] | Add `CombatDamageResolver` unit tests covering lethal damage, overkill, and i-frame ignore |
| 071 | [x] | Add `HeroAnimationState` (Idle, Walk, Attack, Dash, Hurt, Dead) state machine with tests |
| 072 | [x] | Add `HeroSpriteNode` composing hero body, weapon indicator, and shadow under Pulse `Node` |
| 073 | [x] | Add `DungeonChrome` building Pulse `Camera.overlay` controls in playfield world units |
| 074 | [x] | Add virtual `Joystick` hotspot on `DungeonChrome` wired to `HeroMovementController` |
| 075 | [x] | Add Attack `TouchButton` hotspot with hold-to-repeat support on `DungeonChrome` |
| 076 | [x] | Add Dash and Special `TouchButton` hotspots with radial cooldown indicator |
| 077 | [x] | Add Pause `TouchButton` hotspot and pause state freeze in `DungeonLoop` |
| 078 | [x] | Add `DungeonChrome` unit tests verifying letterbox `surfaceToWorld` hit-testing across aspect ratios |
| 079 | [x] | Add `VitalsHudNode` rendering HP bar, shield/energy bar, and low-HP pulse on `Camera.overlay` |
| 080 | [x] | Add `KeyCounterHudNode` rendering collected vault keys and boss key indicator |
| 081 | [x] | Add `MinimapHudNode` drawing room graph squares, hero marker, and exit room on `Camera.overlay` |
| 082 | [x] | Add `ComboTracker` counting timed chain kills and multiplier decay with tests |
| 083 | [x] | Add `HudToastQueue` displaying localized loot and room-clear callouts via Android overlay view |
| 084 | [x] | Add hardware keyboard/gamepad directional + action bindings via Pulse `InputProcessor` |
| 085 | [x] | Add `DungeonLoop` end-to-end JVM simulation test verifying hero move, attack, dash, and pause |

---

## Track 4: Enemy AI (A*), Roster, Spawning & Room Clear (PRs 086–120)

| PR | Status | Slice |
|---:|:---:|---|
| 086 | [x] | Add `EnemyKind` enum (Bruiser, Cultist, Runner, Golem, Warden, Boss) and stat catalog |
| 087 | [x] | Add `EnemyEntity` poolable actor backed by Pulse `Pool<EnemyEntity>` |
| 088 | [x] | Add `EnemyPool` recycle tests verifying clean state reset across waves |
| 089 | [x] | Add `PathNavigator` wrapping Pulse `AStar` on room `BooleanGrid` with path throttling |
| 090 | [x] | Add `PathNavigator` unit tests for open paths, blocked corridors, and alternate detours |
| 091 | [x] | Add `LineOfSight` grid raycast check for ranged enemy aiming and aggro triggers |
| 092 | [x] | Add `EnemyAiState` (Idle, Patrol, Chase, AttackWindup, Recover, Leash) state machine |
| 093 | [x] | Add `AggroLeashRules` bounding enemy pursuit distance and returning to anchor with tests |
| 094 | [x] | Add **Crypt Bruiser** (melee) AI behavior: A* chase and short windup strike |
| 095 | [x] | Add **Cultist Acolyte** (ranged) AI behavior: kiting distance and aimed bolt volley |
| 096 | [x] | Add **Vault Runner** (fast rusher) AI behavior: burst lunge and recovery pause |
| 097 | [x] | Add **Iron Golem** (tank) AI behavior: high poise, heavy slam telegraph, shockwave |
| 098 | [x] | Add **Runed Warden** (elite) AI behavior: shielded aura, `PointLight` telegraph, triple burst |
| 099 | [x] | Add `EnemySeparationForce` preventing stacked enemy overlap during A* chase |
| 100 | [x] | Add `TelegraphIndicatorNode` rendering readable ground warning arcs before heavy attacks |
| 101 | [x] | Add enemy projectile pool and collision resolution against hero and solid walls |
| 102 | [x] | Add enemy hit-flash, knockback impulse via `ArcadeWorld`, and death burst trigger |
| 103 | [x] | Add `SpawnTable` pure catalog mapping biome, floor depth, and room kind to enemy waves |
| 104 | [ ] | Add `SpawnPointSelector` ensuring enemies never spawn on walls or within hero safe radius |
| 105 | [ ] | Add `SpawnTable` unit tests covering difficulty scaling and wave budgets |
| 106 | [ ] | Add `RoomEncounterController` locking doors on combat room entry and tracking alive count |
| 107 | [ ] | Add room-clear detection unlocking doors, emitting clear pulse, and awarding room bonus |
| 108 | [ ] | Add `RoomEncounterController` unit tests for multi-wave elite rooms and instant clear on empty rooms |
| 109 | [ ] | Add `BossSpec` catalog for 5 biome bosses (Crypt Lord, Spore Matriarch, Forge Colossus, Frost Lich, Void Archon) |
| 110 | [ ] | Add `BossPhaseController` driving 2-phase transitions at 50% HP with distinct attack patterns |
| 111 | [ ] | Add **Crypt Lord** boss pattern (bone sweep + summon skeletons + telegraphed dash) |
| 112 | [x] | Add **Spore Matriarch** and **Forge Colossus** boss patterns (hazard pools + radial bolts) |
| 113 | [x] | Add **Frost Lich** and **Void Archon** boss patterns (ice shards + blink barrage) |
| 114 | [x] | Add `BossHealthBarNode` pinned to top of `Camera.overlay` during boss encounters |
| 115 | [x] | Add hazard floor tiles (poison spores, molten grates, frost slicks) with periodic tick damage |
| 116 | [x] | Add `HazardTile` unit tests verifying damage intervals and dash immunity |
| 117 | [x] | Add `RunResult` model capturing victory/defeat, elapsed time, clears, damage taken, and secrets |
| 118 | [x] | Add `DungeonLoop` victory/defeat callback bridge from GL thread to Android Activity UI thread |
| 119 | [x] | Add `EnemyAnimationState` and distinct silhouette rendering for all 5 enemy archetypes |
| 120 | [x] | Add JVM combat simulation suite testing hero vs full wave room clear using fixed seed |

---

## Track 5: Loot, Keys, Doors, Chests & 15 Campaign Levels (PRs 121–150)

| PR | Status | Slice |
|---:|:---:|---|
| 121 | [x] | Add `LootKind` enum (Credits, HealthOrb, EnergyOrb, VaultKey, BossKey, Relic) |
| 122 | [x] | Add `LootEntity` poolable pickup with gentle magnet pull toward nearby hero |
| 123 | [x] | Add `LootTable` pure drop-rate catalog for normal enemies, elites, chests, and bosses |
| 124 | [x] | Add `LootTable` deterministic distribution unit tests |
| 125 | [x] | Add `ChestEntity` (Wooden, Bronze, Runed) interactable on proximity or attack |
| 126 | [x] | Add chest-open loot pop animation (`Motion` + `Ease.BackOut`) and burst sparks |
| 127 | [x] | Add `KeyInventory` tracking standard keys and boss keys with consume-on-door-open rules |
| 128 | [x] | Add locked-door interaction requiring a key and playing unlock FX + feedback toast |
| 129 | [x] | Add `RestShrineEntity` in Rest rooms restoring HP/energy once per floor |
| 130 | [x] | Add `SecretWall` cracked-stone trigger hiding bonus treasure alcoves for star ratings |
| 131 | [x] | Add `BiomeKind` enum (Crypt, Fungal, Forge, IceCatacombs, VoidVault) and palette configs |
| 132 | [x] | Add `LevelSpec` model (id 1..15, biome, seed, room count, target time, par damage, secrets) |
| 133 | [x] | Add **Biome 1 — Crypt** levels 1–3 catalog, room recipes, and spawn tables |
| 134 | [x] | Add **Biome 2 — Fungal Depths** levels 4–6 catalog, spore hazards, and spawn tables |
| 135 | [x] | Add **Biome 3 — Sunken Forge** levels 7–9 catalog, ember hazards, and spawn tables |
| 136 | [x] | Add **Biome 4 — Ice Catacombs** levels 10–12 catalog, frost hazards, and spawn tables |
| 137 | [x] | Add **Biome 5 — Void Vault** levels 13–15 catalog, elite gauntlets, and final boss |
| 138 | [x] | Add `CampaignCatalog` validator test verifying all 15 levels build valid connected room graphs |
| 139 | [x] | Add `StarRatingCalculator` awarding 1–3 ★ based on clear, time/HP thresholds, and secrets |
| 140 | [x] | Add `StarRatingCalculator` unit tests covering every boundary condition |
| 141 | [x] | Add `ScoreCalculator` combining room clears, combo peak, speed bonus, and no-hit bonus |
| 142 | [x] | Add `CreditRewardCalculator` computing run credits with first-clear and difficulty multipliers |
| 143 | [x] | Add `ExitPortalEntity` spawning in Boss room after boss defeat to complete the level |
| 144 | [x] | Add `DungeonLoop` full floor run test (start → key → locked door → boss → exit portal) |
| 145 | [x] | Add biome-specific ambient `PointLight` tint presets (cyan runes, fungal teal, forge amber, frost blue, void indigo) |
| 146 | [x] | Add `PickupToastFormatter` generating concise localized resource payloads for loot pickups |
| 147 | [x] | Add `SecretDiscoveryTracker` tracking found alcoves and cracked walls per run |
| 148 | [x] | Add `LevelDifficultyScaler` tuning enemy HP, speed, and shot cadence across levels 1–15 |
| 149 | [x] | Add `LevelDifficultyScaler` monotonic progression unit tests |
| 150 | [x] | Add deterministic campaign smoke test simulating room generation for all 15 seeds |

---

## Track 6: Meta Progression, Economy, Room DB & Daily Challenge (PRs 151–175)

| PR | Status | Slice |
|---:|:---:|---|
| 151 | [x] | Add `UpgradeKind` (Vitality, Power, Swiftness, Haste, Shield) and cost-curve catalog with tests |
| 152 | [x] | Add `HeroStatsCalculator` applying purchased upgrade ranks to base `HeroSpec` |
| 153 | [x] | Add `HeroSkinSpec` catalog (3 skins per hero: default + credit unlock + milestone unlock) |
| 154 | [x] | Add `EconomyManager` pure purchase/unlock rules for heroes, upgrades, and skins with tests |
| 155 | [x] | Add Room `LevelProgressEntity` storing unlocked flag, best stars, best score, and fastest time |
| 156 | [x] | Add Room `ProfileEntity` storing credits wallet, selected hero, selected skins, and difficulty unlocks |
| 157 | [x] | Add Room `UpgradeEntity` storing per-hero upgrade levels |
| 158 | [x] | Add Room `RunRecordEntity` storing local high-score leaderboard entries |
| 159 | [x] | Add Room `AchievementEntity` storing unlocked achievement IDs and timestamps |
| 160 | [x] | Add `DungeonDao` queries, upserts, and transactional progress updates |
| 161 | [x] | Add `DungeonDatabase` Room database singleton with schema export configuration |
| 162 | [x] | Add `DungeonRepository` coordinating Room persistence and default level-1 seed state |
| 163 | [x] | Add `ProgressAwardService` applying `RunResult` to unlock next level, best stars, and credits |
| 164 | [x] | Add `ProgressAwardService` unit tests ensuring best stars/scores never regress |
| 165 | [x] | Add `DailyChallengeSpec` generating deterministic date-seeded floor + hero + mutator |
| 166 | [x] | Add `DailyMutator` catalog (Glass Cannon, Swift Foes, Double Loot, Dark Crypt) with tests |
| 167 | [x] | Add Room `DailyAttemptEntity` tracking daily best score and completion badge |
| 168 | [x] | Add `SettingsStore` persisting audio volumes, haptics, show-minimap, and language preference |
| 169 | [x] | Add `HeroSelectViewModel` exposing hero roster, skins, upgrades, and purchase actions |
| 170 | [x] | Add `LevelSelectViewModel` exposing 5 biomes, 15 levels, stars, and difficulty toggle |
| 171 | [x] | Add `ResultViewModel` persisting run outcome and exposing result card state |
| 172 | [x] | Add `DailyChallengeViewModel` exposing today's challenge briefing and past runs |
| 173 | [x] | Add `SettingsViewModel` binding `SettingsStore` to Compose controls |
| 174 | [x] | Add JVM Robolectric repository tests verifying Room CRUD and first-boot seeding |
| 175 | [x] | Add instrumented `androidTest` verifying Room DB unlocks next level and persists stars after victory |

---

## Track 7: Compose Menus, i18n, Audio & How to Play (PRs 176–195)

| PR | Status | Slice |
|---:|:---:|---|
| 176 | [x] | Add gothic-tech reusable Compose chrome components (stone-bordered frames, rune dividers, primary CTA) |
| 177 | [x] | Add brand-first `StartScreen` composition (title crest, Play, Daily, Armory, How to Play, Settings) |
| 178 | [x] | Add `HeroSelectScreen` showcasing Vanguard / Shadow / Arcane silhouettes, specials, and stats |
| 179 | [x] | Add `UpgradeDrawer` inside Hero Select for purchasing upgrade tiers with live credit feedback |
| 180 | [x] | Add `SkinSelectorRow` inside Hero Select for equipping/unlocking hero skins |
| 181 | [x] | Add `LevelSelectScreen` organized by 5 biomes with 15 vault nodes and star badges |
| 182 | [x] | Add `ResultCardScreen` (Victory & Defeat) displaying score, room clears, damage taken, credits, and ★ |
| 183 | [x] | Add `DailyChallengeScreen` displaying daily seed badge, mutator rules, and launch button |
| 184 | [x] | Add `HowToPlayScreen` visual controls & combat loop guide (joystick, attack, dash, special, keys) |
| 185 | [x] | Add `SettingsScreen` for master/SFX/music sliders, haptics, minimap, and locale picker |
| 186 | [x] | Add `PauseOverlayDialog` for `PulseDungeonActivity` preserving GL state on resume/quit |
| 187 | [x] | Add `DungeonAudioBank` wiring Pulse `Mixer` and `AndroidAudio` for SFX and biome loops |
| 188 | [x] | Add procedural/bundled WAV SFX assets (footsteps, sword slash, bolt cast, hit, chest open, door unlock) |
| 189 | [x] | Add biome ambient music loop wiring with pause/resume fade and `SettingsStore` sync |
| 190 | [x] | Add complete English (`values/strings.xml`) copy for all screens, HUD, heroes, enemies, and biomes |
| 191 | [x] | Add complete Brazilian Portuguese (`values-pt-rBR/strings.xml`) localization |
| 192 | [x] | Add complete Spanish (`values-es/strings.xml`) localization |
| 193 | [x] | Add complete French (`values-fr/strings.xml`) localization |
| 194 | [x] | Add Compose UI tests covering Start → Hero Select → Level Select navigation |
| 195 | [x] | Add instrumented locale smoke test verifying critical `pt-BR` strings render without missing keys |

---

## Track 8: Hard/Insane, Achievements, Hero Biome Polish & Ship (PRs 196–215)

| PR | Status | Slice |
|---:|:---:|---|
| 196 | [x] | Add `DifficultyMode` (Normal, Hard, Insane) unlocking Hard/Insane after clearing level 15 |
| 197 | [x] | Add Hard/Insane enemy modifiers (faster A* pursuit, extra elite spawns, tighter boss telegraphs) with tests |
| 198 | [x] | Add `AchievementCatalog` (15 milestones: first clear, boss slayers, flawless floor, 45 ★, Insane clear) |
| 199 | [x] | Add `AchievementEvaluator` evaluating run & profile milestones with unit tests |
| 200 | [x] | Add `AchievementsScreen` and unlock banner toast on victory |
| 201 | [x] | Add **Crypt hero biome** 2D tile atlas (damp stone, carved borders, cyan rune inlays, bronze trim) |
| 202 | [x] | Add 2D sprite sheets for Vanguard, Shadow, and Arcane (idle, walk, attack, hurt frames) |
| 203 | [x] | Add 2D sprite sheets for all 5 enemy archetypes + Crypt Lord boss |
| 204 | [x] | Add 2D tile palettes and prop variations for Fungal, Forge, Ice Catacombs, and Void Vault |
| 205 | [x] | Add `CombatFxSystem` using Pulse `Emitter` for slash arcs, bolt impacts, and bloodless rune sparks |
| 206 | [x] | Add room-enter banner motion, loot pop tween, and room-clear cyan wave FX |
| 207 | [x] | Add special-cast radial `PointLight` pulse and brief hit-stop juice |
| 208 | [x] | Add instrumented E2E test: Start → Hero Select → Level Select → `PulseDungeonActivity` boot |
| 209 | [x] | Add instrumented E2E test: move hero to locked door, pick up key, open door trigger |
| 210 | [x] | Add instrumented E2E test: clear deterministic fixture combat room and verify door unlock |
| 211 | [x] | Add instrumented E2E test: pause and resume dungeon preserving HP, energy, and keys |
| 212 | [x] | Add allocation & pooling audit ensuring zero per-frame object churn in `DungeonLoop.update` |
| 213 | [x] | Add `LoadQueue` pre-decode pass in `PulseDungeonActivity.onAssets` eliminating first-frame hitch |
| 214 | [x] | Add final polish pass to `README.md` (architecture, controls, screenshots, test commands) |
| 215 | [x] | Verify v1.0 release checklist, ProGuard release build, and full unit + instrumented test pass |
