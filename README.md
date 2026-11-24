# Dungeon Pulse

Top-down 2D dungeon crawler for Android built in Kotlin on top of the **Pulse** OpenGL ES 2.0 2D runtime.

## Highlights

- **Engine:** Pulse (`dungeonpulse.ca.pulse`), imported with its original git history preserved (`git log --follow -- app/src/main/java/dungeonpulse/ca/pulse/Pulse.kt`). See [NOTICE](NOTICE) and [docs/PULSE.md](docs/PULSE.md).
- **Simulation:** Single GL-thread fixed-step simulation (`FixedStep(60)`) driving tile maps (`TileMap` / `TmxLoader`), enemy pathfinding (`AStar` / `BooleanGrid`), spatial collision (`SpatialHash` / `CollisionWorld`), arcade knockback (`ArcadeWorld`), additive lighting (`PointLight`), and object pools (`Pool`).
- **UI & Persistence:** Landscape Jetpack Compose + Material 3 menus, Room local progression database, and localization across `en`, `pt-BR`, `es`, and `fr`.

## Build & Test

Requires JDK 21 and Android SDK (API 30+ minSdk, compileSdk 37).

```bash
# Run all JVM unit tests (Pulse + dungeon simulation)
./gradlew testDebugUnitTest

# Assemble debug APK
./gradlew assembleDebug

# Run instrumented tests on a connected device or emulator (API 30+)
./gradlew connectedDebugAndroidTest
```

## Architecture

```text
app/src/main/java/dungeonpulse/ca/
  pulse/        # Reusable 2D GLES 2 runtime (git history preserved)
  match/        # PulseDungeonActivity, DungeonLoop, HUD chrome
  gameplay/     # Pure Kotlin hero, enemy, combat, loot, upgrade, and star rules
  dungeon/      # Room graphs, tile blueprints, TMX adapters, visibility/fog
  model/        # Shared domain models (LevelSpec, HeroId, EnemyKind, RoomKind)
  repository/   # Room database entities, DAOs, and progress repository
  viewmodel/    # Compose screen state holders
  ui/           # Material 3 gothic-tech theme, activities, composables
  util/         # Deterministic seeds, settings, diagnostics
```

## Documentation

- [docs/PULSE.md](docs/PULSE.md) — Pulse runtime guide and package map
- [docs/DESIGN.md](docs/DESIGN.md) — Visual direction, gothic-tech palette, and motion rules
- [docs/ATLAS_PLAN.md](docs/ATLAS_PLAN.md) — 2D sprite sheet and tileset packing layout
- [docs/ROADMAP.md](docs/ROADMAP.md) — 215-PR v1.0 delivery roadmap
