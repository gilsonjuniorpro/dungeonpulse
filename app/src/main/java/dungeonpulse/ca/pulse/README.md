# Pulse

Original 2D runtime for Android. Kotlin, OpenGL ES 2.0, one GL thread.

Gilson Junior wrote Pulse in 2026 for Spacewar combat, and as a reusable engine for later 2D games. It is **not** a fork of AndEngine or libGDX. The public API is libGDX-shaped (`Stage`, `Node`, `SpriteBatch`, `Viewport`, `GameScreen`, `Pool`) so a shooter feels familiar without pulling those engines in.

| | |
|---|---|
| License | Original work. See `NOTICE` at the repository root |
| Language | Kotlin |
| Graphics | OpenGL ES 2.0 sprite batcher |
| Host | `PulseActivity` → `PulseView` → `Pulse` |
| Tests | JVM, `RecordingDrawContext` (no EGL) |
| Size | 71 `.kt` files, ~10k source lines |

This file is the engine README (how to use, benefits, strengths, weaknesses). The repository also has a short index at `docs/PULSE.md`. Spacewar gameplay lives in `spacewar.ca.match`, not here.

## Contents

1. [What it is](#what-it-is)
2. [Benefits](#benefits)
3. [Strengths](#strengths)
4. [Weaknesses](#weaknesses)
5. [How to use](#how-to-use)
6. [Coordinate spaces](#coordinate-spaces)
7. [Package map](#package-map)
8. [What Spacewar uses](#what-spacewar-uses)
9. [Testing](#testing)

## What it is

Pulse owns the pieces a 2D game needs every frame:

- clock and stepper (`FixedStep`, `VariableStep`, `LimitStep`)
- camera, letterbox, follow-cam, visual-only shake
- scene graph (`Node` / `Stage` / `Overlay`) or full-screen `GameScreen`s
- GLES 2 textured quads (`SpriteBatch`, `TextureAtlas`, `GpuTexture`)
- pointers, virtual stick, buttons, keys
- mixer (`SoundPool` samples, `MediaPlayer` songs)
- optional tiles, A*, arcade physics, lights, bitmap fonts, menus, sensors

A game subclasses `PulseActivity`, builds a `Pulse` from `PulseSettings`, loads art in `onAssets` **before** the GL surface exists, then attaches a `Stage` or a `GameScreen`.

## Benefits

- **You own the live renderer.** Combat does not depend on AndEngine, libGDX, or a native engine jar.
- **Small enough to read.** About 10k lines versus the retired AndEngine port (~28k). One package tree, KDoc with typical-use snippets.
- **Same language as the game.** Kotlin throughout. Compose menus and Room saves sit beside Pulse; they are not forced into the GL thread.
- **Predictable combat clock.** `FixedStep(60)` plus a clamped `FrameClock` keeps shots and the 50s timer stable across hitchy frames.
- **Letterbox-safe HUD.** Overlay sticks and buttons live in camera world units. `surfaceToWorld` absorbs cutouts and black bars.
- **Decode off the first frame.** `LoadQueue` / `onAssets` decode PNG and WAV on the UI thread before `PulseView` exists.
- **Test without a device.** JVM tests record draws. Pointer routing, shake, bounce, and tiles are covered without EGL.
- **Ready for the next 2D game.** TMX, A*, `ArcadeWorld`, `MenuList`, and `PointLight` ship in-tree even when Spacewar does not call them.

## Strengths

| Area | Why it holds up |
|---|---|
| GLES 2 batcher | CPU transforms, GPU quads, rotation/scale on the sprite stack. Works on minSdk 30. |
| Single GL thread | Simpler than AndEngine’s update/draw monitor pair. One place ticks, one place draws. |
| Camera | Letterbox / Fit / Fill / Extend, follow-cam, zoom. Shake offsets **projection only**, so HUD hits and follow-cams do not drift. |
| Overlay HUD | Drawn with the world camera; hit-tested after `surfaceToWorld`. |
| Input | Overlay (world) → `GameScreen` (surface) → `Stage` (world). Joystick, `TouchButton`, `DigitalPad`, keys, scroll. |
| Audio | Mixer bus (`master * sound/music * local`). Engine loops wait until SoundPool load-complete. |
| Physics (optional) | `ArcadeWorld` bounce only while bodies are still closing — no jitter. `CollisionWorld` Enter/Stay/Exit. |
| Tiles (optional) | `TileMap` still fills a solid rectangle when no GPU atlas is uploaded. |
| Host | Four hooks: `onBoot`, `onAssets`, `onStage` / `onScreen`, optional `wrapContent` for Android HUD widgets. |
| Proven | Spacewar combat runs on it: 15 levels, three hulls, overlay chrome, `CameraShake` on hits. |

## Weaknesses

Pulse is a 2D Android shooter runtime, not a general game engine. Use something else if you need the rows below.

| Limit | What that means |
|---|---|
| Android only | No iOS, desktop, or web backend. Tests use `RecordingDrawContext`, not a window. |
| GLES 2 only | No GLES 3, no custom shader graph, no compute. Sprites and solid fills. |
| 2D sprites | No 3D, skeletal animation, or tilemap editor. `TmxLoader` reads TMX; it does not author maps. |
| No Box2D | Arcade AABB/circle bounce and overlap. No joints, ropes, or constraint solver. |
| No networking | Nothing for multiplayer or rollback. |
| Not a library module | Lives inside `app/`. Copy the `pulse/` tree (and tests) into the next game; there is no Maven artifact. |
| Text in GL is thin | `TextNode` / `BitmapFont` / `MenuList` exist and have JVM tests. Localized HUD in Spacewar stays Android `TextView` because Compose/Android i18n is free. |
| Compressed textures optional | `GpuTexture.setCompressed` accepts ETC2. Spacewar still ships PNG padded to power-of-two. |
| Interpolation unused by the match | `interpolationAlpha` is there for `FixedStep`. Spacewar draws on the tick. |
| Three pointer spaces | Easy to place HUD in surface pixels by mistake. Overlay must use camera world units. |
| Unused APIs to maintain | Tiles, A*, arcade world, lights, sensors, packer, screenshot ship for the next game. Spacewar combat does not call most of them. |
| No instrumented GL tests | Unit tests never create an EGL context. GPU bugs show up on device. |
| Closed source | Original work, all rights reserved with the game. Not an Apache/MIT engine you can vendor freely. |

**Not bugs:** unused modules, Android pause/HUD copy, PNG+POT art, and no Box2D are product choices.

## How to use

### 1. Host

```kotlin
class MiniGameActivity : PulseActivity() {
    override fun onBoot() = Pulse(
        PulseSettings(
            camera = Camera(0f, 0f, 800f, 480f),
            resolutionFit = ResolutionFit.Letterbox(800f, 480f),
            stepper = FixedStep(60),
        ),
    )

    override fun onAssets() {
        val textures = AndroidTextures(this, pulse.textures)
        pulse.assets.put("ship", textures.image("gfx/ship.png"))
        val boom = AndroidAudio(this, pulse.mixer).sampleFromAsset("mfx/boom.wav")
        pulse.mixer.own(boom)
    }

    override fun onStage(): Stage {
        val atlas = pulse.assets.get<TextureAtlas>("ship")
        val ship = Sprite(atlas, atlas.region(0, 0, 32, 32)).also { it.setPosition(400f, 240f) }
        return Stage().also { it += ship }
    }
}
```

| Hook | When | Thread |
|---|---|---|
| `onBoot()` | Builds `Pulse` | UI |
| `onAssets()` | After boot, **before** `PulseView` | UI |
| `onStage()` / `onScreen()` | After the view exists | UI |
| `PulseView` renderer | `resize`, `advance`, `render` | GL |
| `onPause` / `onResume` | Stops / starts the clock | UI |
| `onDestroy` | `Pulse.dispose()` | UI |

Override `wrapContent(surface)` to stack Android views on the GL surface (score, pause label). Spacewar does this for localized HUD copy.

### 2. Frame loop

Every frame `PulseView` calls `pulse.advance(System.nanoTime())` then `pulse.render(drawContext)`.

1. `FrameClock` turns nanos into a clamped delta (first frame is 0; stall ceiling 0.25s).
2. `PulseSettings.stepper` turns that into one or more simulation ticks.
3. Each tick: `input` → systems → camera → `GameScreen` **or** `Stage`.
4. Draw that screen/stage, then `camera.overlay`.

| Stepper | Use when |
|---|---|
| `VariableStep` | Default. One update per display frame. |
| `FixedStep(n)` | Deterministic physics / combat. Leftover carried; max 8 catch-up ticks. |
| `LimitStep(n)` | Cap updates; drop surplus time instead of catching up. |

`Pulse.interpolationAlpha` is 0..1 between `FixedStep` ticks (1 for the other steppers). Draw interpolated positions with it if you want; Spacewar does not.

Register extra simulation with `pulse.addSystem(myUpdatable)` (Spacewar: `MatchLoop`, `CameraShake`).

### 3. Scene graph

```kotlin
val stage = Stage()
stage.background = ColorBackground(RgbaColor.black())

val ship = Node()
ship.setPosition(120f, 200f)
ship += Sprite(atlas, region)
ship.startMotion(MoveBy(0.4f, 80f, 0f, Ease.QuadOut))
stage += ship

val hud = Overlay()
hud.addHotspot(Joystick(80f, 400f, 56f, onMove = { ax, ay -> /* steer */ }))
pulse.camera.overlay = hud
pulse.stage = stage
```

- `Node` — transform, children (`+=`), motions, extra `Updatable`s, `zIndex`
- `Stage` — world root, background, hotspots, optional modal child
- `Overlay` — HUD `Stage` on `camera.overlay`, drawn last
- `GameScreen` / `ScreenAdapter` — replaces **stage** update and render while set; overlay still draws and still gets pointers first

### 4. Drawing

Decode on the UI thread (`AndroidTextures`). `PulseView` uploads through `TextureBank` on the GL thread.

```kotlin
val textures = AndroidTextures(this, pulse.textures)
val (atlas, frames) = textures.sheet("gfx/falcon.png", columns = 4, rows = 2)
val sprite = AnimatedSprite(atlas, frames, frameTime = 0.08f)
```

`DrawContext` is the backend. Production uses `OpenGlDrawContext`. Tests use `RecordingDrawContext`. `SpriteBatch` collects quads (`begin` / `draw` / `end`).

For large sheets, queue decode:

```kotlin
val queue = LoadQueue()
queue.submit("ships") { AndroidTextures(this, pulse.textures).image("gfx/ships.png") }
queue.decodeAll()
queue.pump { key, atlas -> pulse.assets.put(key, atlas as TextureAtlas) }
```

### 5. Input

`PulseView` order:

1. `handleScreenTouch` → `Pulse.input` (surface pixels). If consumed, stop.
2. `handlePointer` → overlay (world) → screen (surface) → stage (world).

Place sticks and combat buttons on `camera.overlay` in **playfield / camera units**, not raw display pixels.

### 6. Audio

```kotlin
val audio = AndroidAudio(this, pulse.mixer)
pulse.mixer.master = 0.8f
pulse.mixer.music = 0.5f
val theme = audio.songFromAsset("mfx/theme.ogg")
pulse.mixer.own(theme).play(loop = true)
```

Keep asset file descriptors open until SoundPool reports load-complete before starting a loop. Volume is `mixer.sampleLevel(volume)` / `mixer.songLevel(volume)`.

### 7. Optional modules

```kotlin
// Arcade bounce (only while still closing)
val world = ArcadeWorld()
world.add(ArcadeBody(ship, 32f, 24f).also { it.bounce = 0.4f })
pulse.addSystem(world)

// A*
val grid = BooleanGrid.open(columns = 16, rows = 10)
val path = AStar(grid).find(GridCell(0, 0), GridCell(15, 9))

// Tiles
val tmx = TmxLoader.parse(assets.open("maps/arena.tmx"))
val map = tmx.toTileMap(tileset)
```

## Coordinate spaces

Touches from `PulseView` are **surface pixels**. Y is down.

| Target | Space |
|---|---|
| `Pulse.input` | Surface pixels |
| `Camera.overlay` | Camera world (visible rectangle) |
| `GameScreen.handlePointer` | Surface pixels |
| `Pulse.stage` | Camera world |

`Camera.shakeX` / `shakeY` move the GL projection only. `surfaceToWorld` and follow-cams use the unshaken rectangle.

## Package map

| Package | Role |
|---|---|
| `pulse` | `Pulse` runtime, `Updatable`, `Disposable` |
| `pulse.android` | `PulseActivity`, `PulseView`, textures, audio, sensors |
| `pulse.config` | `PulseSettings`, `ResolutionFit`, `Layout` |
| `pulse.loop` | `FrameClock`, steppers |
| `pulse.view` | `Camera`, `BoundCamera`, `SmoothCamera`, `CameraShake`, `Viewport`, `SplitView` |
| `pulse.world` | `Node`, `Stage`, `Overlay`, shapes, backgrounds |
| `pulse.gfx` | `DrawContext`, `SpriteBatch`, atlases, fonts, sprites |
| `pulse.input` | Pointers, hotspots, joystick, gestures, keys |
| `pulse.audio` | `Mixer`, `Sample`, `Song` |
| `pulse.asset` | `AssetStore`, `LoadQueue` |
| `pulse.collide` | Overlaps, spatial hash, `CollisionWorld` |
| `pulse.phys` | `Velocity`, `ArcadeWorld` |
| `pulse.tile` | TMX + `TileMap` |
| `pulse.path` | A* |
| `pulse.motion` | Tweens and easing |
| `pulse.fx` | Particle `Emitter` |
| `pulse.ui` | Bitmap-font `MenuList` |
| `pulse.light` | `PointLight` |
| `pulse.screen` | `GameScreen` |
| `pulse.math` | Vectors, boxes, matrices, color |

## What Spacewar uses

`PulseGameActivity` letterboxes `MatchPlayfield`, loads art through `LoadQueue`, and attaches `MatchLoop` plus `CameraShake` as systems. `MatchChrome` puts stick, fire / bomb / special, vitals, pause, and the bomb charge ring on `camera.overlay`.

Combat rules (ships, loot, Room) stay in `spacewar.ca.match` / `gameplay`. Pulse does not know about them.

**Shipped, unused by the match:** `TileMap`, `AStar`, `ArcadeWorld`, `GameScreen` (engine-ready), sensors, `interpolationAlpha`, `PointLight`, `MenuList`, `SkylinePacker`, `Screenshot`. Fine to call from the next 2D game.

## Testing

```bash
./gradlew testDebugUnitTest
```

Tests live in `app/src/test/java/dungeonpulse/ca/pulse`. They never create an EGL context. Draw assertions go through `RecordingDrawContext`. Covered: pointers, camera, shake, overlay letterbox, arcade bounce, tile fallbacks, TextNode, ETC2 payloads.
