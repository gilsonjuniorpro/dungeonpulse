# Dungeon Pulse v1.0.0 Release Notes

## Highlights
- **Pulse 2D OpenGL ES 2.0 Engine:** Built on the preserved Pulse engine commit history with `FixedStep(60)` combat, `PointLight` dynamic torches, `AStar` pathfinding, `SpatialHash` queries, `ArcadeWorld` knockback, `Emitter` particles, and `Mixer` procedural audio.
- **15 Campaign Vaults across 5 Biomes:** Sunken Crypt, Fungal Hollow, Obsidian Forge, Ice Catacombs, and Void Vault — each culminating in a distinct two-phase Boss (Crypt Lord, Spore Matriarch, Forge Colossus, Frost Lich, Void Archon).
- **3 Playable Heroes & 9 Live-Tinted Skins:** Vanguard (Heavy Cleave & Aegis Slam), Shadow (Twin Daggers & Phantom Blink), and Arcane (Homing Rune Bolts & Rune Nova), with equipped Armory skin tints applied directly in combat.
- **Procedural Combat Audio & Seamless Biome Ambience:** 12 combat SFX cues (`ProceduralWavSynth` + `SoundPool`) plus 5 seamless looping biome ambient beds (`MediaPlayer` synced to Pulse `Mixer`).
- **Exploration Secrets & Meta Progression:** Cracked-stone secret wall alcoves in live vaults, 7-table Room database tracking 45 total campaign stars, Vault Credits, 5 permanent upgrade tracks per hero, Normal / Hard / Insane modes, deterministic Daily Challenges with rotating mutators, and 15 Achievements.
- **Full 4-Language Localization:** English (`en`), Brazilian Portuguese (`pt-BR`), Spanish (`es`), and French (`fr`).

## Building a Signed Play Store Bundle (.aab)

1. Generate an upload keystore (keep it out of git):
   ```bash
   keytool -genkey -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias dungeonpulse
   ```
2. Copy `keystore.properties.example` to `keystore.properties` and fill in your credentials (or export `DUNGEONPULSE_KEYSTORE_PATH`, `DUNGEONPULSE_STORE_PASSWORD`, `DUNGEONPULSE_KEY_ALIAS`, `DUNGEONPULSE_KEY_PASSWORD`).
3. Build the R8-minified Play Store App Bundle:
   ```bash
   ./gradlew bundleRelease
   ```
   The signed bundle is output to `app/build/outputs/bundle/release/app-release.aab`.
