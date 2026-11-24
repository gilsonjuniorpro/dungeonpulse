# Dungeon Pulse — Technical Architecture

## 1. Runtime & Threading Model

Dungeon Pulse cleanly separates **Jetpack Compose meta screens** (UI thread) from the **60 Hz OpenGL ES 2.0 dungeon simulation** (Pulse GL thread):

- **Meta UI (`ui/activities/`, `viewmodel/`):**
  - `SplashActivity` → `StartActivity` → `LevelSelectActivity`, `ArmoryActivity`, `DailyChallengeActivity`, `AchievementsActivity`, `SettingsActivity`.
  - Backed by coroutine-safe `DungeonRepository` (Room) and `SettingsStore` (`SharedPreferences`).
- **Playfield Runtime (`match/PulseDungeonActivity.kt`):**
  - Subclasses `PulseActivity`, hosting `PulseView` inside `wrapContent` beneath the lightweight localized `DungeonHudOverlay`.
  - Runs `DungeonLoop` under `FixedStep(60)` with `ResolutionFit.Letterbox(960f, 540f)`.
  - UI reads immutable `DungeonHudState` snapshots at 10 Hz (`100 ms`), avoiding shared mutable locks on the render thread.

## 2. Pulse Engine Module Usage

| Pulse Package | Dungeon Pulse Subsystem |
|---|---|
| `pulse/tile` (`TileMap`, `TmxLoader`) | `TmxRoomAdapter`, bundled `.tmx` fixtures (`crypt_fixture`, `fungal_fixture`, `forge_fixture`) |
| `pulse/path` (`AStar`, `BooleanGrid`) | `PathNavigator`, `RoomBlueprint.toBooleanGrid`, `RoomVisibilityMap` |
| `pulse/collide` (`SpatialHash`, `CollisionWorld`) | `DungeonSpatialIndex`, `DungeonContactWorld` |
| `pulse/phys` (`ArcadeWorld`) | `KnockbackPhysics` knockback & dash momentum |
| `pulse/light` (`PointLight`) | `TorchLightRig` biome sconces, `ExitPortalLight`, Warden elite telegraphs |
| `pulse/view` (`SmoothCamera`, `CameraShake`, `Overlay`) | `DungeonCameraRig`, `CombatCameraShake`, `DungeonChrome.syncToCamera` |
| `pulse/pool` (`Pool`, `Poolable`) | `ProjectilePool`, `EnemyPool`, `LootPool` |
| `pulse/fx` (`Emitter`, `ParticlePlan`) | `CombatFxSystem` hit sparks, chest bursts, room-clear pulses |
| `pulse/audio` (`Mixer`, `Song`) | `DungeonAudioBank`, `ProceduralWavSynth`, `BiomeAmbientTrack` |
| `pulse/asset` (`LoadQueue`) | `VaultAssetLoader` |
| `pulse/motion` (`Ease.BackOut`) | `LootPopMotion` parabolic chest drops |
| `pulse/gfx` (`TextureAtlas`, `RecordingDrawContext`) | `DungeonAtlasFactory` (1024×512 procedural gothic-tech sheet) & JVM render tests |

## 3. Persistence Schema (Room)

`DungeonDatabase` (`repository/DungeonDatabase.kt`) stores 7 normalized tables:
1. `profile` — wallet credits, active hero/difficulty, equipped skins, Hard/Insane unlock flag.
2. `level_progress` — unlock state, best stars (`0..3`), best score, and fastest clear time for Vaults 1–15.
3. `hero_upgrades` — permanent Armory rank (`0..5`) per `(heroId, upgradeId)`.
4. `unlocked_skins` — owned skin IDs across all 9 gothic-tech skins.
5. `run_records` — historical run leaderboard.
6. `achievements` — unlocked achievement timestamps across all 15 trophies.
7. `daily_attempts` — per-date Daily Challenge completion and high score records.
