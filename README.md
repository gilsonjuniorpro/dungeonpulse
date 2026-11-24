# Dungeon Pulse

Top-down 2D dungeon crawler for Android built in Kotlin on top of the **Pulse** OpenGL ES 2.0 2D runtime.

## Screenshots

*Captured on Pixel 10 Pro (landscape, OpenGL ES 2.0 + Jetpack Compose).*

| Start & Hero Selection | How to Play Guide |
|---|---|
| ![Dungeon Pulse Start Screen](docs/screenshots/start_screen.png) | ![Dungeon Pulse How to Play](docs/screenshots/how_to_play.png) |

| Vault Exploration & Onboarding HUD | Live Combat Room (Sealed Doors & A* Enemies) |
|---|---|
| ![Dungeon Pulse Crypt Exploration](docs/screenshots/gameplay_explore.png) | ![Dungeon Pulse Live Combat](docs/screenshots/gameplay_combat.png) |

## How to Play

### Controls
- **MOVE (Left Stick):** Drag the virtual joystick on the bottom-left (or use `WASD` / D-pad) to move and aim your hero.
- **ATTACK (Sword button / `Space` / `Gamepad A`):** Strike with your hero's primary weapon. Hold to repeat automatically.
- **DASH (Double-arrow button / `Shift` / `Gamepad B`):** Burst dodge in your movement direction with brief invulnerability frames (i-frames) to evade heavy hits and projectiles.
- **SPECIAL (Star button / `E` / `Gamepad X`):** Cast your hero's signature skill once the cyan gauge fills (recharges faster with every enemy defeated).
- **PAUSE (`||` / `Esc`) & QUICK HELP (`?`):** Freeze the run while preserving HP, shield, and keys, or open the in-game controls reference at any time.

### Vault Goal & Flow
1. Choose one of the three heroes on the Start screen and tap **ENTER VAULT**.
2. Walk through open **cyan-lit doorways** to explore connected rooms tracked on the top-right **minimap** (`cyan` = current room, `gold` = vault key room, `red` = Boss room).
3. Entering a hostile room seals its doorways with **crimson combat bars** until every enemy is defeated.
4. Collect the **Bronze Vault Key** to unlock the golden Boss gate, then defeat the **Crypt Lord** to conquer the vault.
5. Watch your **teal shield** (absorbs damage before HP) and dash out of expanding **red ground telegraphs** before Golems and Wardens strike.

### Playable Heroes
| Hero | Primary Attack | Special Ability | Playstyle |
|---|---|---|---|
| **Vanguard** | Wide 110° greatsword cleave | **Aegis Slam** — 360° shockwave + shield restore | High HP melee brawler |
| **Shadow** | Rapid twin-dagger fan | **Phantom Blink** — phase-dash slashing crossed foes | Highest speed & burst mobility |
| **Arcane** | Piercing homing rune bolt | **Rune Nova** — 8-bolt radial cyan burst + light aura | High shield ranged crowd control |

## Highlights

- **Engine:** Pulse (`dungeonpulse.ca.pulse`), imported with its original git history preserved (`git log --follow -- app/src/main/java/dungeonpulse/ca/pulse/Pulse.kt`). See [NOTICE](NOTICE) and [docs/PULSE.md](docs/PULSE.md).
- **Simulation:** Single GL-thread fixed-step simulation (`FixedStep(60)`) driving tile maps (`TileMap` / `TmxLoader`), enemy pathfinding (`AStar` / `BooleanGrid`), spatial collision (`SpatialHash` / `CollisionWorld`), arcade knockback (`ArcadeWorld`), additive lighting (`PointLight`), smooth follow camera (`SmoothCamera`), and object pools (`Pool`).
- **Visuals & UI:** Gothic-tech 2D sprite & tileset atlas (`1024×512` POT sheet), Jetpack Compose + Material 3 landscape menus, localized Android HUD strip (`en`, `pt-BR`, `es`, `fr`), and Room local persistence stack.

## Build & Test

Requires JDK 21 and Android SDK (`minSdk 30`, `compileSdk 37`).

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
  match/        # PulseDungeonActivity, PlayableVaultSession, DungeonAtlasFactory, HUD overlay
  gameplay/     # Pure Kotlin hero, enemy A* AI, combat, knockback, pools, spawn tables
  dungeon/      # Room graphs, tile blueprints, TMX adapters, collision, lights, visibility/minimap
  model/        # Shared domain models (HeroId, EnemyKind, RoomKind, TileKind)
  repository/   # Room database entities, DAOs, and progress repository
  viewmodel/    # Compose screen state holders
  ui/           # Material 3 gothic-tech theme, activities, composables
  util/         # Deterministic seeds, diagnostics
```

## Documentation

- [docs/PULSE.md](docs/PULSE.md) — Pulse runtime guide and package map
- [docs/DESIGN.md](docs/DESIGN.md) — Visual direction, gothic-tech palette, and motion rules
- [docs/ATLAS_PLAN.md](docs/ATLAS_PLAN.md) — 2D sprite sheet and tileset packing layout
- [docs/ROADMAP.md](docs/ROADMAP.md) — 215-PR v1.0 delivery roadmap
