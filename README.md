# Dungeon Pulse

Top-down 2D gothic-tech dungeon crawler for Android built in Kotlin on top of the **Pulse** OpenGL ES 2.0 2D runtime (`v1.0.0`).

## Screenshots

*Captured on Pixel hardware & Android 36 emulator (landscape, OpenGL ES 2.0 + Jetpack Compose).*

| Start Hub & Hero Selector | Campaign Vaults (5 Biomes · 15 Levels) |
|---|---|
| ![Dungeon Pulse Start Hub](docs/screenshots/start_screen.png) | ![Dungeon Pulse Campaign Vaults](docs/screenshots/level_select.png) |

| Hero Armory (Upgrades & 9 Gothic Skins) | Daily Challenge (Date Seed & Rotating Mutator) |
|---|---|
| ![Dungeon Pulse Hero Armory](docs/screenshots/armory.png) | ![Dungeon Pulse Daily Challenge](docs/screenshots/daily_challenge.png) |

| Vault Exploration & Onboarding HUD | Live Combat Room (Sealed Doors & A* Enemies) |
|---|---|
| ![Dungeon Pulse Crypt Exploration](docs/screenshots/gameplay_explore.png) | ![Dungeon Pulse Live Combat](docs/screenshots/gameplay_combat.png) |

| In-Game How to Play Guide |
|---|
| ![Dungeon Pulse How to Play](docs/screenshots/how_to_play.png) |

## How to Play

### Controls
- **MOVE (Left Stick):** Drag the virtual joystick on the bottom-left (or use `WASD` / D-pad) to move and aim your hero.
- **ATTACK (Sword button / `Space` / `Gamepad A`):** Strike with your hero's primary weapon. Hold to repeat automatically.
- **DASH (Double-arrow button / `Shift` / `Gamepad B`):** Burst dodge with brief invulnerability frames (i-frames) — crosses floor hazards safely.
- **SPECIAL (Star button / `E` / `Gamepad X`):** Cast your hero's signature skill once the cyan gauge fills (recharges faster on every kill).
- **PAUSE (`||` / `Esc`) & QUICK HELP (`?`):** Pause with quick audio mute toggle, or open the controls guide at any time.

### Vault Goal & Flow
1. Pick one of the three heroes on the Start screen, enter **CAMPAIGN** (15 Vaults across 5 biomes) or tap **ENTER VAULT** for quick play.
2. Walk through open **cyan-lit doorways** to explore connected rooms tracked on the top-right **minimap** (`cyan` = current room, `gold` = vault key room, `red` = Boss room).
3. Hostile rooms seal with **crimson combat bars** until every enemy falls. Open Treasure chests, heal at Rest shrines, and watch for secret alcoves.
4. Collect the **Bronze Vault Key** to unlock the golden Boss gate, defeat the biome Boss across both phases, and step into the unlocked cyan **Exit Portal**.
5. Spend earned **Vault Credits** and **Campaign Stars** (`0..45 ★`) in the **Armory** to permanently upgrade hero stats and unlock 9 gothic-tech skins. Clear Vault 15 to unlock **Hard** and **Insane** difficulties.

### Playable Heroes
| Hero | Primary Attack | Special Ability | Playstyle |
|---|---|---|---|
| **Vanguard** | Wide 110° greatsword cleave | **Aegis Slam** — 360° shockwave + shield restore | High HP melee brawler |
| **Shadow** | Rapid twin-dagger fan | **Phantom Blink** — phase-dash slashing crossed foes | Highest speed & burst mobility |
| **Arcane** | Piercing homing rune bolt | **Rune Nova** — 8-bolt radial cyan burst + light aura | High shield ranged crowd control |

### Campaign Biomes & Bosses (15 Vaults)
| Biome | Vaults | Floor Boss | Signature Hazards & Lighting |
|---|---|---|---|
| **Sunken Crypt** | 1–3 | Crypt Lord | Warm amber wall sconces, summon waves |
| **Fungal Hollow** | 4–6 | Spore Matriarch | Bioluminescent emerald lights, toxic spore rings |
| **Obsidian Forge** | 7–9 | Forge Colossus | Molten grates, radial slam shockwaves |
| **Ice Catacombs** | 10–12 | Frost Lich | Glacial blue runes, dense aimed frost fans |
| **Void Vault** | 13–15 | Void Archon | Blinking quadrant teleports, dual spiral rings |

## Highlights

- **Engine:** Pulse (`dungeonpulse.ca.pulse`), imported with its full upstream git history preserved (`git log --follow -- app/src/main/java/dungeonpulse/ca/pulse/Pulse.kt`). See [NOTICE](NOTICE) and [docs/PULSE.md](docs/PULSE.md).
- **Simulation:** Single GL-thread `FixedStep(60)` simulation using `TileMap`/`TmxLoader`, `AStar`/`BooleanGrid`, `SpatialHash`/`CollisionWorld`, `ArcadeWorld`, `PointLight`, `SmoothCamera`/`CameraShake`, `Pool`, `Emitter`, `LoadQueue`, and `Mixer`.
- **Audio & Visuals:** Procedural 16-bit PCM WAV combat SFX (`ProceduralWavSynth` + Pulse `Mixer`), biome ambient tracks, `1024×512` procedural gothic-tech 2D sprite/tileset atlas (`DungeonAtlasFactory`), and Jetpack Compose + Material 3 landscape screens.
- **Meta Progression & i18n:** 7-table Room database (stars, scores, credits, 5 hero upgrade tracks, 9 skins, 15 achievements, Daily Challenges, Normal/Hard/Insane unlocks) with full localization across `en`, `pt-BR`, `es`, and `fr`.

## Build & Test

Requires JDK 21 and Android SDK (`minSdk 30`, `compileSdk 37`).

```bash
# Run all JVM unit & Robolectric tests (313 tests)
./gradlew testDebugUnitTest

# Assemble debug APK
./gradlew assembleDebug

# Assemble R8-minified release APK
./gradlew assembleRelease

# Run all 9 instrumented androidTest suites on a connected device or emulator
./gradlew connectedDebugAndroidTest
```

## Architecture

```text
app/src/main/java/dungeonpulse/ca/
  pulse/        # Reusable 2D GLES 2 runtime (git history preserved)
  audio/        # ProceduralWavSynth, DungeonAudioBank (Pulse Mixer), BiomeAmbientTrack
  match/        # PulseDungeonActivity, PlayableVaultSession, DungeonAtlasFactory, FX, HUD
  gameplay/     # Heroes, enemy A* AI, 5 bosses, loot, chests, shrines, upgrades, daily, achievements
  dungeon/      # Room graphs, tile blueprints, TMX adapters, collision, lights, visibility/minimap
  model/        # Shared domain models (HeroId, EnemyKind, BiomeKind, DifficultyMode, RunResult)
  repository/   # Room database (7 tables), DungeonDao, DungeonRepository, ProgressAwardService
  viewmodel/    # Compose StateFlow controllers (Armory, LevelSelect, Daily, Achievements, Settings)
  ui/           # Material 3 gothic-tech theme, activities, reusable composables
  util/         # Deterministic SplitMix64 seeds, SettingsStore, diagnostics
```

## Documentation

- [docs/PULSE.md](docs/PULSE.md) — Pulse runtime guide and package map
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Threading, Pulse wiring, and Room schema
- [docs/DESIGN.md](docs/DESIGN.md) — Visual direction, gothic-tech palette, and motion rules
- [docs/ATLAS_PLAN.md](docs/ATLAS_PLAN.md) — 2D sprite sheet and tileset packing layout
- [docs/TESTING.md](docs/TESTING.md) — JVM unit, Robolectric, and Android instrumented test suites
- [docs/RELEASE_NOTES.md](docs/RELEASE_NOTES.md) — v1.0.0 release summary
- [docs/ROADMAP.md](docs/ROADMAP.md) — 215-PR delivery roadmap (complete)
