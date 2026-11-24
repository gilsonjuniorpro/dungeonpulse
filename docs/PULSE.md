# Pulse

The full engine README — how to use it, benefits, strengths, and weaknesses — lives next to the source:

**[app/src/main/java/dungeonpulse/ca/pulse/README.md](../app/src/main/java/dungeonpulse/ca/pulse/README.md)**

This page is a short index. Gameplay, menus, and save data live outside `dungeonpulse.ca.pulse`. License: [NOTICE](../NOTICE).

**Source:** `app/src/main/java/dungeonpulse/ca/pulse`  
**Tests:** `app/src/test/java/dungeonpulse/ca/pulse`  
**Host:** `PulseActivity` → `PulseView` → `Pulse`

Pulse is the original 2D Kotlin runtime Spacewar uses for combat (GLES 2, Android-only, (c) 2026 Gilson Junior).

## What it does

Pulse owns the frame clock, camera, scene graph, pointer routing, audio mixer, texture bank, and GLES 2 sprite batcher. Optional modules (tiles, A*, arcade physics, lights, bitmap fonts, menus, sensors) ship in the same tree so a later 2D game can use them without pulling AndEngine back in.

Spacewar combat hosts Pulse from `PulseGameActivity` and ticks `MatchLoop` at 60 Hz. Compose screens stay Android UI.

## Host a game

Subclass `PulseActivity`:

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
        // Decode PNG / WAV here, before the GL surface exists.
    }

    override fun onStage(): Stage =
        Stage().also { it += Rectangle(32f, 32f) }
}
```

Lifecycle:

| Hook | When | Thread |
|---|---|---|
| `onBoot()` | First, builds `Pulse` | UI |
| `onAssets()` | After boot, **before** `PulseView` | UI |
| `onStage()` / `onScreen()` | After the view exists | UI |
| `PulseView` renderer | `resize`, `advance`, `render` | GL |
| `onPause` / `onResume` | Stops / starts the clock | UI |
| `onDestroy` | `Pulse.dispose()` | UI |

Override `wrapContent(surface)` to stack Android views on the GL surface (Spacewar HUD copy does this).

## Frame loop

`PulseView` calls `pulse.advance(System.nanoTime())` then `pulse.render(drawContext)` every frame.

1. `FrameClock` turns wall-clock nanos into a clamped delta.
2. `PulseSettings.stepper` turns that delta into one or more simulation ticks.
3. Each tick runs systems, the camera, then the active `GameScreen` **or** `Stage`.
4. Draw uses the same camera. `Camera.overlay` draws last.

Steppers:

| Stepper | Behavior |
|---|---|
| `VariableStep` | One update per frame (default) |
| `FixedStep(n)` | `n` ticks per second, leftover carried; max 8 catch-up ticks |
| `LimitStep(n)` | At most `n` updates per second; surplus time is dropped |

`Pulse.interpolationAlpha` is the 0..1 blend between the last `FixedStep` tick and the next. Variable and limit steppers report `1`. Spacewar draws on the tick and does not interpolate.

## Coordinate spaces

Touches from `PulseView` are **surface pixels**. `Pulse.handlePointer` remaps them:

| Target | Space | Notes |
|---|---|---|
| `Pulse.input` (`handleScreenTouch`) | Surface pixels | Consumed first; stage is skipped |
| `Camera.overlay` | Camera world | Overlay is **drawn** with the world camera |
| `GameScreen.handlePointer` | Surface pixels | Only while a screen is set |
| `Pulse.stage` | Camera world | After overlay (and only if no screen) |

HUD nodes on `Camera.overlay` must be placed in the visible camera rectangle (the same units as the playfield), not raw display pixels. Letterbox and cutouts are handled by `Camera.surfaceToWorld` / `worldToSurface`.

`Camera.shakeX` / `shakeY` offset the **projection only**. Follow-cams and `surfaceToWorld` keep using the unshaken rectangle, so sticks and buttons do not drift.

Y is down (Android screen convention).

## Scene graph

- `Node` — transform, children, motions, extra `Updatable`s, `zIndex`
- `Stage` — world root: background, hotspots, optional modal child
- `Overlay` — HUD `Stage` on `camera.overlay`, drawn after the world
- `Rectangle`, `Line`, `Sprite`, `AnimatedSprite`, `TiledSprite`, `TextNode`

A screen (`GameScreen` / `ScreenAdapter`) replaces stage **update and render** while it is set. The overlay still draws and still receives pointers first.

## Drawing

`DrawContext` is the backend. `OpenGlDrawContext` batches textured quads on GLES 2. Tests use `RecordingDrawContext` (no GL).

Load bitmaps with `AndroidTextures` on the UI thread, then let `TextureBank.upload()` run on the GL thread (`PulseView` does this each frame until textures are ready). `GpuTexture.setCompressed` accepts an ETC2 payload; Spacewar still ships PNG with power-of-two padding.

`LoadQueue` decodes off the GL thread. Spacewar calls it from `PulseGameActivity.onAssets` so the first match does not hitch.

## Input

`PulseView` order:

1. `handleScreenTouch` → `InputMultiplexer` (surface pixels)
2. `handlePointer` → overlay (world) → screen (surface) → stage (world)

Register sticks and buttons with `Stage.addHotspot`. `Joystick`, `TouchButton`, `DigitalPad`, and `BoundingBoxHotspot` live in `pulse.input`. Hardware keys and mouse-wheel scroll go to `Pulse.input` as well.

## Audio

`Mixer` is the bus. `AndroidAudio` loads `SoundPool` samples and `MediaPlayer` songs. Keep asset file descriptors open until SoundPool reports load-complete before starting a loop. Volume is `mixer.sampleLevel(volume)`.

Spacewar player engines (Falcon / Phantom / Titan) use that load-complete path. Enemy ships only play shot SFX.

## Extra modules

These are first-class in Pulse. Spacewar does not have to call all of them.

| Module | Types | Spacewar |
|---|---|---|
| Tiles | `TmxLoader`, `TileMap` | Unused (sector catalogs) |
| Path | `AStar`, `BooleanGrid` | Unused |
| Physics | `Velocity`, `ArcadeWorld` (bounce only while closing) | Unused (`MatchLoop` motion) |
| Collision | `Collision`, `SpatialHash`, `CollisionWorld` (Enter/Stay/Exit) | AABB overlaps in the match |
| Lights | `PointLight` | Unused |
| Fonts / menus | `BitmapFont`, `TextNode`, `MenuList` | Android `TextView` HUD |
| Sensors | `AndroidSensors` | Stick + touch |
| Packer | `SkylinePacker` | Unused |
| Capture | `Screenshot` | Unused |

## Testing

```bash
./gradlew testDebugUnitTest
```

Pulse tests are JVM-only. They never create an EGL context. Draw assertions go through `RecordingDrawContext`. Pointer, camera, shake, overlay letterbox, arcade bounce, and tile fallbacks are covered there.

## Package map

| Package | Role |
|---|---|
| `pulse` | `Pulse` runtime, `Updatable`, `Disposable` |
| `pulse.android` | `PulseActivity`, `PulseView`, textures, audio, sensors |
| `pulse.config` | `PulseSettings`, `ResolutionFit`, `Layout` |
| `pulse.loop` | `FrameClock`, `FixedStep`, `VariableStep`, `LimitStep` |
| `pulse.view` | `Camera`, `BoundCamera`, `SmoothCamera`, `CameraShake`, `Viewport`, `SplitView` |
| `pulse.world` | `Node`, `Stage`, `Overlay`, shapes, backgrounds |
| `pulse.gfx` | `DrawContext`, `SpriteBatch`, atlases, fonts, sprites |
| `pulse.input` | Pointers, hotspots, joystick, gestures, keys |
| `pulse.audio` | `Mixer`, `Sample`, `Song` |
| `pulse.asset` | `AssetStore`, `LoadQueue` |
| `pulse.collide` | Overlaps, spatial hash, contact world |
| `pulse.phys` | Velocity, arcade world |
| `pulse.tile` | TMX + tile map |
| `pulse.path` | A* |
| `pulse.motion` | Tweens and easing |
| `pulse.fx` | Particle emitter |
| `pulse.ui` | Bitmap-font menus |
| `pulse.light` | Point lights |
| `pulse.screen` | `GameScreen` |
| `pulse.math` | Vectors, boxes, matrices, color |

## Spacewar wiring

`PulseGameActivity` letterboxes `MatchPlayfield` onto the device, loads art through `LoadQueue`, and attaches `MatchLoop` plus `CameraShake` as Pulse systems. `MatchChrome` puts the stick, fire / bomb / special, vitals, pause, and the bomb charge ring on `camera.overlay` in playfield units.

Combat simulation stays in `spacewar.ca.match`. Pulse does not know about ships, loot, or Room.
