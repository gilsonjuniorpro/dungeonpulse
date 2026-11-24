# Dungeon Pulse — Testing Guide

## 1. JVM Unit & Simulation Tests

Run the full JVM + Robolectric test suite (Pulse engine tests + dungeon simulation + Room persistence + i18n parity):

```bash
./gradlew testDebugUnitTest
```

### Coverage Highlights
- **Pulse Engine Suite:** preserves the upstream Pulse unit suite (`AStar`, `SpatialHash`, `FixedStep`, `SmoothCamera`, `TmxLoader`, `Pool`, `Emitter`, `Mixer`, `LoadQueue`, etc.).
- **Procedural Generation & Campaign Solvability:** validates all 15 campaign floors (`CampaignSolvabilityTest`) build connected, solvable room graphs with Start, Key, and Boss reachability.
- **Combat, Bosses, AI & Pools:** covers all 3 heroes, 5 enemy archetypes, all 5 multi-phase biome bosses, hazard dash immunity, magnetic loot, 1,000-tick zero-churn pool audits, and 60 Hz frame budget benchmarks.
- **Persistence & ViewModels (Robolectric SDK 34):** verifies in-memory Room seeding, non-regression of best stars/scores/times, Armory upgrades/skins, Hard/Insane unlock on Vault 15, Daily Challenge history, and `SettingsStore`.
- **Localization Parity (`I18nStringsSyncTest`):** enforces identical string keys across `en`, `pt-BR`, `es`, and `fr`.

## 2. Instrumented Tests (`androidTest`)

Run the connected device suite (Compose UI, real Android SQLite Room, GLES 2.0 `PulseDungeonActivity` boot/pause/resume, and multi-locale resource resolution):

```bash
./gradlew connectedDebugAndroidTest
```

## 3. Release Build Verification

Verify R8 minification, resource shrinking, and ProGuard rules:

```bash
./gradlew assembleRelease
```
