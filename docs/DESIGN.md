# Dungeon Pulse — 2D Visual Design Specification

## Art Direction: Gothic-Tech Vaults

Dungeon Pulse blends **weathered subterranean masonry** with **precision cyan rune-craft** and **aged bronze hardware**. Every frame prioritizes combat readability on mobile screens: high-contrast foreground silhouettes against muted damp-stone floors, clear attack telegraphs, and restrained additive light pools.

### Core Color Tokens

| Token | Hex | Role |
|---|---|---|
| `ObsidianVault` | `#0D1117` | Outer void, letterbox bars, deepest shadow |
| `DampSlate` | `#17202A` | Primary floor tiles, Compose card surface |
| `CarvedBasalt` | `#243140` | Raised walls, stone borders, panel headers |
| `WeatheredAsh` | `#3B4B5E` | Wall bevels, bevel highlights, divider strokes |
| `RuneCyan` | `#38E8D6` | Active runes, Arcane energy, exit portals, primary CTA |
| `DeepTeal` | `#165E63` | Inactive rune inlay, shield fill base |
| `AgedBronze` | `#B98B4C` | Chest trim, key icons, hero frames, secondary accents |
| `TorchAmber` | `#F2A65A` | Brazier / torch `PointLight` tint, warm embers |
| `CrimsonThreat` | `#E04F5F` | Enemy telegraphs, HP danger state, boss bars |
| `ParchmentInk` | `#E6EEF2` | Primary readable UI copy on dark stone |
| `MutedStone` | `#91A4B5` | Secondary captions and metadata |

### Biome Accent Shifts

1. **Crypt (Hero Biome):** Damp Slate + Rune Cyan + Torch Amber
2. **Fungal Depths:** Deep Moss Slate (`#162420`) + Bioluminescent Teal (`#48F0B4`)
3. **Sunken Forge:** Soot Basalt (`#211918`) + Molten Ember (`#FF7A38`)
4. **Ice Catacombs:** Frost Slate (`#152331`) + Glacial Ice (`#7AD7FF`)
5. **Void Vault:** Abyssal Indigo (`#141526`) + Astral Cyan (`#56F0FF`)

## Silhouette & Readability Rules

- **Playfield Scale:** Virtual camera is `960 x 540` (16:9 landscape), `48 px` square tiles (`20 x 11.25` visible tiles).
- **Actor Readability:** Heroes and enemies occupy `48–96 px` screen space with distinct top-down shoulders/weapons so each archetype reads immediately without text labels.
- **Animation States:** Idle, Walk, Attack, Hurt (plus Dash trail for heroes and Windup telegraph for elites/bosses).
- **Lighting:** Additive `PointLight` discs on wall torches, exit portals, and elite/special auras; keep ambient alpha restrained so floor tiles stay legible.

## Intentional Motion Budget

Focus animation craft on three signature moments rather than noisy UI motion:
1. **Room Enter:** Brief camera settle + subtle top strip room-name reveal.
2. **Loot Pop:** Chest lids snap open with `Ease.BackOut` arc drop for coins, orbs, and keys.
3. **Special Cast:** Radial `PointLight` expansion + short 40 ms hit-stop + projection-only `CameraShake`.

## Anti-Patterns to Avoid

- Generic neon-purple glow washes or muddy low-contrast floors.
- Dashboard-style cluttered menus — Start screen is a single brand-first composition.
- Emoji icons in UI chrome, stacked multi-shadows, or pill-badge spam.
- Shifting HUD hitboxes during `CameraShake` (Pulse keeps shake projection-only).
