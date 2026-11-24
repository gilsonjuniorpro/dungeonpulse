# Dungeon Pulse — 2D Atlas Plan

All runtime art ships as power-of-two (POT) PNG sprite sheets decoded off the GL thread via `LoadQueue` in `PulseDungeonActivity.onAssets()`.

## Sheet Inventory

| Asset Path | Dimensions | Grid / Cell | Contents |
|---|---|---|---|
| `gfx/heroes.png` | `512 x 256` | `64 x 64` (8x4) | Vanguard, Shadow, Arcane: idle, walk (4), attack (2), hurt |
| `gfx/enemies.png` | `512 x 512` | `64 x 64` (8x8) | Bruiser, Cultist, Runner, Golem, Warden + Boss frames |
| `gfx/tiles_crypt.png` | `512 x 512` | `48 x 48` (padded) | Hero biome floors, bevel walls, doors, pits, rune tiles, exit portal |
| `gfx/tiles_biomes.png` | `512 x 512` | `48 x 48` (padded) | Palette-shifted sets for Fungal, Forge, Ice Catacombs, Void Vault |
| `gfx/props.png` | `256 x 256` | `48 x 48` | Wooden/bronze/runed chests, torches, crates, braziers, shrines, keys |
| `gfx/fx.png` | `256 x 256` | `32 x 32` | Slash arcs, rune bolts, impact sparks, room-clear ring, dust puffs |
| `gfx/hud.png` | `256 x 256` | mixed | Joystick ring/knob, attack/dash/special glyphs, pause icon, heart/shield |

## Tile GID Convention (TMX)

| GID | TileKind | Walkable | Notes |
|---:|---|:---:|---|
| 0 | Empty | No | Outside room footprint |
| 1 | Floor | Yes | Base damp stone tile |
| 2 | Wall | No | Solid masonry with top bevel |
| 3 | Pit | No | Chasm revealing biome parallax backdrop |
| 4 | Door | Conditional | Walkable when `DoorState.Open` |
| 5 | Torch | No | Wall sconce spawning a `PointLight` |
| 6 | Pillar | No | Interior cover blocking projectiles and A* |
| 7 | Exit | Yes | Boss room exit portal tile |
| 8 | Hazard | Yes | Biome floor hazard (spores, embers, frost) |

## Fallback Guarantee

When GPU sheets are absent (early milestones and JVM unit tests), `TileMap` and custom Pulse nodes render color-coded gothic-tech primitives via `DrawContext` so gameplay and tests never block on raster assets.
