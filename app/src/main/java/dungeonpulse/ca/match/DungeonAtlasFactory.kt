package dungeonpulse.ca.match

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import dungeonpulse.ca.pulse.gfx.GpuTexture
import dungeonpulse.ca.pulse.gfx.TextureAtlas
import dungeonpulse.ca.pulse.gfx.TextureBank
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates crisp anti-aliased gothic-tech 2D sprites and tiles (`1024x512` POT sheet)
 * on the UI thread inside `PulseActivity.onAssets`, uploading to GPU via [TextureBank].
 */
object DungeonAtlasFactory {
    /** Builds the complete gothic-tech [DungeonArtSheet] and registers its [GpuTexture] in [bank]. */
    fun build(bank: TextureBank): DungeonArtSheet {
        val w = DungeonArtSheet.ATLAS_WIDTH
        val h = DungeonArtSheet.ATLAS_HEIGHT
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Row 0: Masonry & doorways
        drawCell(canvas, DungeonArtSheet.SLOT_FLOOR_A) { c -> drawFloor(c, variant = 0) }
        drawCell(canvas, DungeonArtSheet.SLOT_FLOOR_B) { c -> drawFloor(c, variant = 1) }
        drawCell(canvas, DungeonArtSheet.SLOT_FLOOR_RUNE) { c -> drawFloor(c, variant = 2) }
        drawCell(canvas, DungeonArtSheet.SLOT_WALL) { c -> drawWall(c, withTorch = false) }
        drawCell(canvas, DungeonArtSheet.SLOT_TORCH_WALL) { c -> drawWall(c, withTorch = true) }
        drawCell(canvas, DungeonArtSheet.SLOT_PILLAR) { c -> drawPillar(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_DOOR_OPEN) { c -> drawDoorOpen(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_DOOR_LOCKED_COMBAT) { c -> drawDoorLockedCombat(c) }

        // Row 1: Locked key door, exit portal, hazard, pit, pickups, FX
        drawCell(canvas, DungeonArtSheet.SLOT_DOOR_LOCKED_KEY) { c -> drawDoorLockedKey(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_EXIT_PORTAL) { c -> drawExitPortal(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_HAZARD) { c -> drawHazard(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_PIT) { c -> drawPit(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_KEY_ICON) { c -> drawKeyIcon(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_PROJ_HERO) { c -> drawProjectile(c, isHero = true) }
        drawCell(canvas, DungeonArtSheet.SLOT_PROJ_ENEMY) { c -> drawProjectile(c, isHero = false) }
        drawCell(canvas, DungeonArtSheet.SLOT_SLASH_ARC) { c -> drawSlashArc(c) }

        // Row 2: 3 Heroes + 5 Enemies
        drawCell(canvas, DungeonArtSheet.SLOT_HERO_VANGUARD) { c -> drawHeroVanguard(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_HERO_SHADOW) { c -> drawHeroShadow(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_HERO_ARCANE) { c -> drawHeroArcane(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ENEMY_BRUISER) { c -> drawEnemyBruiser(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ENEMY_CULTIST) { c -> drawEnemyCultist(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ENEMY_RUNNER) { c -> drawEnemyRunner(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ENEMY_GOLEM) { c -> drawEnemyGolem(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ENEMY_WARDEN) { c -> drawEnemyWarden(c) }

        // Row 3: Boss + HUD control glyphs & joystick
        drawCell(canvas, DungeonArtSheet.SLOT_ENEMY_BOSS) { c -> drawEnemyBoss(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ICON_ATTACK) { c -> drawIconAttack(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ICON_DASH) { c -> drawIconDash(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ICON_SPECIAL) { c -> drawIconSpecial(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ICON_PAUSE) { c -> drawIconPause(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_ICON_HELP) { c -> drawIconHelp(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_JOYSTICK_BASE) { c -> drawJoystickBase(c) }
        drawCell(canvas, DungeonArtSheet.SLOT_JOYSTICK_KNOB) { c -> drawJoystickKnob(c) }

        val rgba = packRgba(bitmap)
        bitmap.recycle()

        val gpu = bank.track(
            GpuTexture(
                width = w,
                height = h,
                contentWidth = w,
                contentHeight = h,
                rgba = rgba,
            ),
        )
        val atlas = TextureAtlas(w, h, key = "dungeon_gothic_atlas", contentWidth = w, contentHeight = h)
        atlas.gpu = gpu
        val regions = atlas.tiles(
            DungeonArtSheet.CELL_PX,
            DungeonArtSheet.CELL_PX,
            DungeonArtSheet.COLUMNS,
            DungeonArtSheet.ROWS,
        )
        return DungeonArtSheet(atlas, regions)
    }

    private inline fun drawCell(canvas: Canvas, slot: Int, draw: (Canvas) -> Unit) {
        val col = slot % DungeonArtSheet.COLUMNS
        val row = slot / DungeonArtSheet.COLUMNS
        val ox = col * DungeonArtSheet.CELL_PX.toFloat()
        val oy = row * DungeonArtSheet.CELL_PX.toFloat()
        canvas.save()
        canvas.translate(ox, oy)
        canvas.clipRect(0f, 0f, 128f, 128f)
        draw(canvas)
        canvas.restore()
    }

    private fun paint(color: Int, style: Paint.Style = Paint.Style.FILL, stroke: Float = 0f): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.style = style
            this.strokeWidth = stroke
            this.strokeCap = Paint.Cap.ROUND
            this.strokeJoin = Paint.Join.ROUND
        }

    private fun drawFloor(c: Canvas, variant: Int) {
        // Deep mortar base
        c.drawColor(Color.rgb(16, 22, 30))

        // Carved damp slate flagstones with subtle gradient
        val topShade = if (variant == 1) Color.rgb(34, 46, 60) else Color.rgb(30, 41, 54)
        val botShade = if (variant == 1) Color.rgb(22, 31, 42) else Color.rgb(20, 28, 38)
        val slabPaint = paint(topShade).apply {
            shader = LinearGradient(0f, 0f, 128f, 128f, topShade, botShade, Shader.TileMode.CLAMP)
        }
        val bevelLight = paint(Color.argb(46, 145, 175, 200), Paint.Style.STROKE, 2f)
        val bevelDark = paint(Color.argb(90, 8, 12, 18), Paint.Style.STROKE, 2f)

        val rects = if (variant == 1) {
            listOf(
                RectF(3f, 3f, 76f, 62f),
                RectF(80f, 3f, 125f, 62f),
                RectF(3f, 66f, 48f, 125f),
                RectF(52f, 66f, 125f, 125f),
            )
        } else {
            listOf(
                RectF(3f, 3f, 62f, 58f),
                RectF(66f, 3f, 125f, 58f),
                RectF(3f, 62f, 84f, 125f),
                RectF(88f, 62f, 125f, 125f),
            )
        }
        for (r in rects) {
            c.drawRoundRect(r, 5f, 5f, slabPaint)
            c.drawLine(r.left + 3f, r.top + 2f, r.right - 3f, r.top + 2f, bevelLight)
            c.drawLine(r.left + 2f, r.bottom - 1f, r.right - 2f, r.bottom - 1f, bevelDark)
        }

        // Subtle stone cracks on variant 1
        if (variant == 1) {
            val crack = paint(Color.argb(95, 10, 14, 20), Paint.Style.STROKE, 2.2f)
            c.drawLine(18f, 20f, 38f, 36f, crack)
            c.drawLine(38f, 36f, 48f, 30f, crack)
            c.drawLine(90f, 86f, 108f, 102f, crack)
        }

        // Recessed cyan rune glyph on variant 2
        if (variant == 2) {
            val glow = paint(Color.argb(38, 56, 232, 214))
            c.drawCircle(64f, 64f, 36f, glow)
            val rune = paint(Color.argb(140, 56, 232, 214), Paint.Style.STROKE, 3f)
            c.drawCircle(64f, 64f, 24f, rune)
            val diamond = Path().apply {
                moveTo(64f, 38f); lineTo(90f, 64f); lineTo(64f, 90f); lineTo(38f, 64f); close()
            }
            c.drawPath(diamond, rune)
            c.drawCircle(64f, 64f, 5f, paint(Color.argb(180, 56, 232, 214)))
        }
    }

    private fun drawWall(c: Canvas, withTorch: Boolean) {
        // Upper masonry cap (darker recessed stone)
        val capPaint = paint(Color.rgb(42, 54, 70)).apply {
            shader = LinearGradient(0f, 0f, 0f, 62f, Color.rgb(54, 68, 86), Color.rgb(34, 45, 58), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, 128f, 62f, capPaint)

        // Highlight trim separating top cap and vertical brick wall face
        c.drawRect(0f, 58f, 128f, 64f, paint(Color.rgb(92, 112, 134)))

        // Vertical carved basalt face
        val facePaint = paint(Color.rgb(28, 37, 49)).apply {
            shader = LinearGradient(0f, 64f, 0f, 128f, Color.rgb(38, 50, 66), Color.rgb(18, 24, 33), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 64f, 128f, 128f, facePaint)

        // Mortar lines & brick joints
        val mortar = paint(Color.rgb(12, 17, 24), Paint.Style.STROKE, 3f)
        c.drawLine(0f, 92f, 128f, 92f, mortar)
        c.drawLine(42f, 64f, 42f, 92f, mortar)
        c.drawLine(98f, 64f, 98f, 92f, mortar)
        c.drawLine(22f, 92f, 22f, 122f, mortar)
        c.drawLine(76f, 92f, 76f, 122f, mortar)
        // Bottom ambient occlusion lip
        c.drawRect(0f, 120f, 128f, 128f, paint(Color.argb(170, 6, 9, 14)))

        // Bronze stud accents on top cap
        c.drawRect(4f, 4f, 124f, 54f, paint(Color.argb(60, 12, 16, 22), Paint.Style.STROKE, 3f))

        if (withTorch) {
            // Warm glow halo on wall bricks
            val halo = paint(Color.WHITE).apply {
                shader = RadialGradient(
                    64f, 74f, 56f,
                    intArrayOf(Color.argb(165, 245, 166, 90), Color.argb(45, 242, 130, 50), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            c.drawCircle(64f, 74f, 56f, halo)

            // Aged bronze wall sconce bracket
            c.drawRoundRect(RectF(56f, 78f, 72f, 112f), 4f, 4f, paint(Color.rgb(138, 102, 54)))
            c.drawRoundRect(RectF(48f, 72f, 80f, 84f), 4f, 4f, paint(Color.rgb(185, 139, 76)))

            // Layered living flame
            val outerFlame = Path().apply {
                moveTo(64f, 28f)
                quadTo(88f, 56f, 76f, 74f)
                lineTo(52f, 74f)
                quadTo(40f, 56f, 64f, 28f)
                close()
            }
            c.drawPath(outerFlame, paint(Color.rgb(235, 112, 42)))
            val midFlame = Path().apply {
                moveTo(64f, 40f)
                quadTo(78f, 58f, 71f, 72f)
                lineTo(57f, 72f)
                quadTo(50f, 58f, 64f, 40f)
                close()
            }
            c.drawPath(midFlame, paint(Color.rgb(250, 195, 86)))
            c.drawCircle(64f, 63f, 6f, paint(Color.rgb(255, 248, 225)))
        }
    }

    private fun drawPillar(c: Canvas) {
        drawFloor(c, variant = 0)
        // Contact shadow
        c.drawCircle(66f, 74f, 44f, paint(Color.argb(130, 5, 8, 12)))
        // Pedestal bronze base
        c.drawRoundRect(RectF(18f, 22f, 110f, 112f), 14f, 14f, paint(Color.rgb(122, 90, 48)))
        // Carved stone column body
        val bodyPaint = paint(Color.rgb(52, 66, 84)).apply {
            shader = LinearGradient(22f, 16f, 106f, 102f, Color.rgb(74, 92, 114), Color.rgb(34, 45, 59), Shader.TileMode.CLAMP)
        }
        c.drawRoundRect(RectF(24f, 16f, 104f, 96f), 12f, 12f, bodyPaint)
        c.drawRoundRect(RectF(24f, 16f, 104f, 96f), 12f, 12f, paint(Color.rgb(185, 139, 76), Paint.Style.STROKE, 4f))
        // Glowing cyan inlay on pillar crown
        c.drawCircle(64f, 56f, 18f, paint(Color.argb(65, 56, 232, 214)))
        c.drawCircle(64f, 56f, 11f, paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 3.5f))
        c.drawCircle(64f, 56f, 4f, paint(Color.rgb(190, 255, 248)))
    }

    private fun drawDoorOpen(c: Canvas) {
        drawFloor(c, variant = 0)
        // Bronze archway jambs & glowing threshold invitation
        c.drawRect(0f, 0f, 14f, 128f, paint(Color.rgb(142, 106, 56)))
        c.drawRect(114f, 0f, 128f, 128f, paint(Color.rgb(142, 106, 56)))
        val glow = paint(Color.WHITE).apply {
            shader = RadialGradient(
                64f, 64f, 54f,
                intArrayOf(Color.argb(120, 56, 232, 214), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        c.drawCircle(64f, 64f, 54f, glow)
        val chev = paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 4f)
        c.drawLine(46f, 56f, 64f, 40f, chev)
        c.drawLine(64f, 40f, 82f, 56f, chev)
        c.drawLine(46f, 78f, 64f, 62f, chev)
        c.drawLine(64f, 62f, 82f, 78f, chev)
    }

    private fun drawDoorLockedCombat(c: Canvas) {
        drawFloor(c, variant = 0)
        c.drawRect(0f, 0f, 128f, 128f, paint(Color.argb(150, 40, 12, 18)))
        // Iron & crimson energy bars
        val bar = paint(Color.rgb(80, 94, 112))
        val glow = paint(Color.rgb(224, 79, 95), Paint.Style.STROKE, 4f)
        for (x in listOf(22f, 50f, 78f, 106f)) {
            c.drawRect(x - 5f, 4f, x + 5f, 124f, bar)
            c.drawLine(x, 8f, x, 120f, glow)
        }
        c.drawRect(4f, 54f, 124f, 74f, paint(Color.rgb(44, 54, 68)))
        c.drawCircle(64f, 64f, 10f, paint(Color.rgb(224, 79, 95)))
    }

    private fun drawDoorLockedKey(c: Canvas) {
        // Massive bronze vault gate with glowing keyhole
        val gate = paint(Color.rgb(122, 90, 48)).apply {
            shader = LinearGradient(0f, 0f, 128f, 128f, Color.rgb(168, 124, 66), Color.rgb(88, 62, 30), Shader.TileMode.CLAMP)
        }
        c.drawRect(4f, 4f, 124f, 124f, gate)
        c.drawRect(4f, 4f, 124f, 124f, paint(Color.rgb(218, 174, 104), Paint.Style.STROKE, 6f))
        c.drawLine(64f, 6f, 64f, 122f, paint(Color.rgb(52, 36, 18), Paint.Style.STROKE, 4f))
        // Glowing keyhole emblem
        c.drawCircle(64f, 60f, 22f, paint(Color.rgb(24, 32, 42)))
        c.drawCircle(64f, 60f, 22f, paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 4f))
        c.drawCircle(64f, 55f, 7f, paint(Color.rgb(56, 232, 214)))
        c.drawRect(60f, 58f, 68f, 73f, paint(Color.rgb(56, 232, 214)))
    }

    private fun drawExitPortal(c: Canvas) {
        drawFloor(c, variant = 0)
        val vortex = paint(Color.WHITE).apply {
            shader = RadialGradient(
                64f, 64f, 58f,
                intArrayOf(Color.rgb(225, 255, 252), Color.rgb(56, 232, 214), Color.argb(120, 22, 94, 99), Color.TRANSPARENT),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawCircle(64f, 64f, 58f, vortex)
        val ring = paint(Color.rgb(185, 139, 76), Paint.Style.STROKE, 5f)
        c.drawCircle(64f, 64f, 48f, ring)
        c.drawCircle(64f, 64f, 34f, paint(Color.rgb(225, 255, 252), Paint.Style.STROKE, 3f))
    }

    private fun drawHazard(c: Canvas) {
        c.drawColor(Color.rgb(26, 16, 20))
        val ember = paint(Color.WHITE).apply {
            shader = RadialGradient(
                64f, 64f, 56f,
                intArrayOf(Color.rgb(255, 122, 56), Color.rgb(176, 42, 56), Color.rgb(34, 14, 18)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(8f, 8f, 120f, 120f, ember)
        val grate = paint(Color.rgb(32, 40, 50), Paint.Style.STROKE, 7f)
        for (p in listOf(28f, 64f, 100f)) {
            c.drawLine(p, 4f, p, 124f, grate)
            c.drawLine(4f, p, 124f, p, grate)
        }
        c.drawRect(4f, 4f, 124f, 124f, paint(Color.rgb(60, 74, 90), Paint.Style.STROKE, 6f))
    }

    private fun drawPit(c: Canvas) {
        c.drawColor(Color.rgb(8, 11, 16))
        c.drawRect(2f, 2f, 126f, 126f, paint(Color.rgb(28, 38, 50), Paint.Style.STROKE, 5f))
    }

    private fun drawKeyIcon(c: Canvas) {
        val glow = paint(Color.WHITE).apply {
            shader = RadialGradient(64f, 64f, 54f, Color.argb(140, 242, 185, 80), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        }
        c.drawCircle(64f, 64f, 54f, glow)
        val bronze = paint(Color.rgb(228, 178, 92), Paint.Style.STROKE, 11f)
        c.drawCircle(42f, 64f, 18f, bronze)
        c.drawLine(60f, 64f, 104f, 64f, bronze)
        c.drawLine(86f, 64f, 86f, 82f, bronze)
        c.drawLine(100f, 64f, 100f, 78f, bronze)
        c.drawCircle(42f, 64f, 6f, paint(Color.rgb(56, 232, 214)))
    }

    private fun drawProjectile(c: Canvas, isHero: Boolean) {
        val core = if (isHero) Color.rgb(220, 255, 252) else Color.rgb(255, 224, 224)
        val mid = if (isHero) Color.rgb(56, 232, 214) else Color.rgb(232, 68, 86)
        val outer = if (isHero) Color.argb(0, 56, 232, 214) else Color.argb(0, 232, 68, 86)
        val orb = paint(Color.WHITE).apply {
            shader = RadialGradient(64f, 64f, 52f, intArrayOf(core, mid, outer), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        }
        c.drawCircle(64f, 64f, 52f, orb)
    }

    private fun drawSlashArc(c: Canvas) {
        val p = paint(Color.argb(210, 56, 232, 214), Paint.Style.STROKE, 16f)
        c.drawArc(RectF(16f, 16f, 112f, 112f), -55f, 110f, false, p)
        val inner = paint(Color.argb(230, 235, 255, 252), Paint.Style.STROKE, 6f)
        c.drawArc(RectF(22f, 22f, 106f, 106f), -48f, 96f, false, inner)
    }

    private fun drawHeroVanguard(c: Canvas) {
        // Ground contact shadow
        c.drawOval(RectF(24f, 88f, 104f, 118f), paint(Color.argb(135, 5, 8, 12)))
        // Dark teal cape
        val cape = Path().apply {
            moveTo(34f, 54f); lineTo(94f, 54f); lineTo(100f, 102f); lineTo(28f, 102f); close()
        }
        c.drawPath(cape, paint(Color.rgb(22, 76, 86)))
        // Armored torso & bronze pauldrons
        c.drawRoundRect(RectF(36f, 44f, 92f, 92f), 16f, 16f, paint(Color.rgb(48, 64, 82)))
        c.drawCircle(36f, 54f, 16f, paint(Color.rgb(185, 139, 76)))
        c.drawCircle(92f, 54f, 16f, paint(Color.rgb(185, 139, 76)))
        // Knight helm with cyan rune visor
        c.drawCircle(64f, 40f, 22f, paint(Color.rgb(66, 84, 106)))
        c.drawCircle(64f, 40f, 22f, paint(Color.rgb(185, 139, 76), Paint.Style.STROKE, 4f))
        c.drawRoundRect(RectF(50f, 36f, 78f, 44f), 4f, 4f, paint(Color.rgb(56, 232, 214)))
        // Tower shield (left) with cyan crest
        c.drawRoundRect(RectF(14f, 50f, 40f, 96f), 8f, 8f, paint(Color.rgb(34, 46, 60)))
        c.drawRoundRect(RectF(14f, 50f, 40f, 96f), 8f, 8f, paint(Color.rgb(185, 139, 76), Paint.Style.STROKE, 4f))
        c.drawLine(27f, 60f, 27f, 86f, paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 4f))
        // Broadsword (right)
        c.drawLine(98f, 82f, 114f, 22f, paint(Color.rgb(224, 238, 246), Paint.Style.STROKE, 9f))
        c.drawLine(90f, 68f, 110f, 72f, paint(Color.rgb(185, 139, 76), Paint.Style.STROKE, 6f))
    }

    private fun drawHeroShadow(c: Canvas) {
        c.drawOval(RectF(28f, 90f, 100f, 116f), paint(Color.argb(135, 5, 8, 12)))
        // Flowing emerald-cyan scarf
        val scarf = Path().apply {
            moveTo(50f, 52f); lineTo(24f, 96f); lineTo(42f, 102f); lineTo(68f, 60f); close()
        }
        c.drawPath(scarf, paint(Color.rgb(42, 168, 140)))
        // Agile dark leather cloak
        c.drawRoundRect(RectF(40f, 48f, 88f, 94f), 16f, 16f, paint(Color.rgb(28, 36, 48)))
        // Pointed assassin hood
        val hood = Path().apply {
            moveTo(64f, 14f); lineTo(88f, 46f); lineTo(76f, 62f); lineTo(52f, 62f); lineTo(40f, 46f); close()
        }
        c.drawPath(hood, paint(Color.rgb(36, 48, 62)))
        c.drawPath(hood, paint(Color.rgb(72, 224, 180), Paint.Style.STROKE, 3f))
        // Glowing eyes
        c.drawCircle(56f, 44f, 3.5f, paint(Color.rgb(72, 240, 196)))
        c.drawCircle(72f, 44f, 3.5f, paint(Color.rgb(72, 240, 196)))
        // Twin curved daggers
        val blade = paint(Color.rgb(210, 248, 240), Paint.Style.STROKE, 7f)
        c.drawLine(34f, 74f, 14f, 44f, blade)
        c.drawLine(94f, 74f, 114f, 44f, blade)
    }

    private fun drawHeroArcane(c: Canvas) {
        c.drawOval(RectF(26f, 90f, 102f, 118f), paint(Color.argb(135, 5, 8, 12)))
        // Gothic mage robe with bronze trim
        val robe = Path().apply {
            moveTo(42f, 46f); lineTo(86f, 46f); lineTo(98f, 104f); lineTo(30f, 104f); close()
        }
        c.drawPath(robe, paint(Color.rgb(28, 44, 62)))
        c.drawPath(robe, paint(Color.rgb(185, 139, 76), Paint.Style.STROKE, 4f))
        // Rune hood & glowing brow sigil
        c.drawCircle(64f, 40f, 21f, paint(Color.rgb(24, 36, 52)))
        c.drawCircle(64f, 40f, 21f, paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 3.5f))
        c.drawCircle(64f, 38f, 5f, paint(Color.rgb(56, 232, 214)))
        // Arcane staff with radiant cyan crystal
        c.drawLine(96f, 104f, 106f, 28f, paint(Color.rgb(168, 124, 66), Paint.Style.STROKE, 7f))
        val glow = paint(Color.WHITE).apply {
            shader = RadialGradient(106f, 26f, 26f, Color.argb(210, 56, 232, 214), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        }
        c.drawCircle(106f, 26f, 26f, glow)
        c.drawCircle(106f, 26f, 9f, paint(Color.rgb(220, 255, 252)))
    }

    private fun drawEnemyBruiser(c: Canvas) {
        c.drawOval(RectF(26f, 88f, 102f, 116f), paint(Color.argb(130, 5, 8, 12)))
        // Rusted armor torso
        c.drawRoundRect(RectF(36f, 46f, 92f, 94f), 14f, 14f, paint(Color.rgb(92, 46, 44)))
        // Skull / iron helm
        c.drawCircle(64f, 40f, 20f, paint(Color.rgb(186, 178, 162)))
        c.drawCircle(56f, 40f, 4.5f, paint(Color.rgb(242, 166, 90)))
        c.drawCircle(72f, 40f, 4.5f, paint(Color.rgb(242, 166, 90)))
        // Heavy battle axe
        c.drawLine(96f, 94f, 108f, 26f, paint(Color.rgb(112, 82, 50), Paint.Style.STROKE, 7f))
        c.drawArc(RectF(82f, 16f, 124f, 58f), -65f, 140f, true, paint(Color.rgb(168, 178, 190)))
    }

    private fun drawEnemyCultist(c: Canvas) {
        c.drawOval(RectF(30f, 90f, 98f, 114f), paint(Color.argb(130, 5, 8, 12)))
        val cloak = Path().apply {
            moveTo(64f, 18f); lineTo(96f, 98f); lineTo(32f, 98f); close()
        }
        c.drawPath(cloak, paint(Color.rgb(58, 36, 78)))
        c.drawPath(cloak, paint(Color.rgb(162, 72, 96), Paint.Style.STROKE, 3.5f))
        c.drawCircle(58f, 48f, 3.5f, paint(Color.rgb(242, 82, 98)))
        c.drawCircle(70f, 48f, 3.5f, paint(Color.rgb(242, 82, 98)))
        // Floating crimson orb
        c.drawCircle(102f, 58f, 14f, paint(Color.argb(95, 224, 79, 95)))
        c.drawCircle(102f, 58f, 7f, paint(Color.rgb(255, 190, 196)))
    }

    private fun drawEnemyRunner(c: Canvas) {
        c.drawOval(RectF(32f, 90f, 96f, 112f), paint(Color.argb(120, 5, 8, 12)))
        val body = Path().apply {
            moveTo(64f, 22f); lineTo(94f, 64f); lineTo(76f, 98f); lineTo(52f, 98f); lineTo(34f, 64f); close()
        }
        c.drawPath(body, paint(Color.rgb(148, 72, 34)))
        c.drawPath(body, paint(Color.rgb(245, 166, 90), Paint.Style.STROKE, 3.5f))
        c.drawCircle(56f, 48f, 4f, paint(Color.rgb(255, 228, 130)))
        c.drawCircle(72f, 48f, 4f, paint(Color.rgb(255, 228, 130)))
        // Glowing claws
        val claw = paint(Color.rgb(255, 196, 96), Paint.Style.STROKE, 5f)
        c.drawLine(32f, 66f, 16f, 84f, claw)
        c.drawLine(96f, 66f, 112f, 84f, claw)
    }

    private fun drawEnemyGolem(c: Canvas) {
        c.drawOval(RectF(14f, 90f, 114f, 120f), paint(Color.argb(150, 4, 6, 10)))
        // Massive carved stone torso
        c.drawRoundRect(RectF(22f, 24f, 106f, 102f), 16f, 16f, paint(Color.rgb(72, 84, 98)))
        c.drawRoundRect(RectF(22f, 24f, 106f, 102f), 16f, 16f, paint(Color.rgb(168, 124, 66), Paint.Style.STROKE, 5f))
        // Heavy fists
        c.drawRoundRect(RectF(6f, 52f, 28f, 90f), 8f, 8f, paint(Color.rgb(54, 64, 76)))
        c.drawRoundRect(RectF(100f, 52f, 122f, 90f), 8f, 8f, paint(Color.rgb(54, 64, 76)))
        // Molten furnace core
        c.drawCircle(64f, 62f, 20f, paint(Color.argb(95, 245, 130, 56)))
        c.drawCircle(64f, 62f, 11f, paint(Color.rgb(255, 188, 92)))
    }

    private fun drawEnemyWarden(c: Canvas) {
        c.drawOval(RectF(20f, 90f, 108f, 118f), paint(Color.argb(145, 4, 6, 10)))
        // Hexagonal cyan elite shield ring
        val hex = Path()
        for (i in 0 until 6) {
            val a = Math.toRadians((i * 60 - 30).toDouble())
            val px = 64f + cos(a).toFloat() * 54f
            val py = 62f + sin(a).toFloat() * 54f
            if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
        }
        hex.close()
        c.drawPath(hex, paint(Color.argb(40, 56, 232, 214)))
        c.drawPath(hex, paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 4f))

        c.drawRoundRect(RectF(36f, 40f, 92f, 94f), 14f, 14f, paint(Color.rgb(34, 48, 64)))
        c.drawCircle(64f, 36f, 19f, paint(Color.rgb(185, 139, 76)))
        c.drawRect(52f, 32f, 76f, 39f, paint(Color.rgb(224, 79, 95)))
    }

    private fun drawEnemyBoss(c: Canvas) {
        c.drawOval(RectF(10f, 92f, 118f, 122f), paint(Color.argb(165, 4, 6, 10)))
        // Boss aura
        c.drawCircle(64f, 64f, 56f, paint(Color.argb(55, 224, 79, 95)))
        // Armored Lord body
        c.drawRoundRect(RectF(24f, 38f, 104f, 104f), 18f, 18f, paint(Color.rgb(44, 22, 34)))
        c.drawRoundRect(RectF(24f, 38f, 104f, 104f), 18f, 18f, paint(Color.rgb(212, 158, 84), Paint.Style.STROKE, 5f))
        // Horned bronze crown
        val horns = Path().apply {
            moveTo(32f, 42f); lineTo(18f, 12f); lineTo(46f, 30f)
            lineTo(64f, 16f); lineTo(82f, 30f); lineTo(110f, 12f); lineTo(96f, 42f); close()
        }
        c.drawPath(horns, paint(Color.rgb(212, 158, 84)))
        c.drawCircle(52f, 54f, 6f, paint(Color.rgb(56, 232, 214)))
        c.drawCircle(76f, 54f, 6f, paint(Color.rgb(56, 232, 214)))
        c.drawCircle(64f, 78f, 12f, paint(Color.rgb(224, 79, 95)))
    }

    private fun drawIconAttack(c: Canvas) {
        // Crisp crossed sword icon
        val blade = paint(Color.rgb(236, 244, 248), Paint.Style.STROKE, 11f)
        val hilt = paint(Color.rgb(218, 174, 104), Paint.Style.STROKE, 9f)
        c.drawLine(34f, 94f, 96f, 32f, blade)
        c.drawLine(28f, 70f, 58f, 100f, hilt)
        c.drawLine(24f, 104f, 40f, 88f, hilt)
    }

    private fun drawIconDash(c: Canvas) {
        // Double forward chevrons + speed lines
        val p = paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 10f)
        c.drawLine(34f, 34f, 66f, 64f, p)
        c.drawLine(66f, 64f, 34f, 94f, p)
        c.drawLine(66f, 34f, 98f, 64f, p)
        c.drawLine(98f, 64f, 66f, 94f, p)
    }

    private fun drawIconSpecial(c: Canvas) {
        // Radiant 4-point rune star
        val star = Path().apply {
            moveTo(64f, 16f); lineTo(78f, 50f); lineTo(112f, 64f); lineTo(78f, 78f)
            lineTo(64f, 112f); lineTo(50f, 78f); lineTo(16f, 64f); lineTo(50f, 50f); close()
        }
        c.drawPath(star, paint(Color.rgb(230, 255, 252)))
        c.drawPath(star, paint(Color.rgb(56, 232, 214), Paint.Style.STROKE, 4f))
    }

    private fun drawIconPause(c: Canvas) {
        val bar = paint(Color.rgb(230, 238, 242))
        c.drawRoundRect(RectF(36f, 28f, 54f, 100f), 6f, 6f, bar)
        c.drawRoundRect(RectF(74f, 28f, 92f, 100f), 6f, 6f, bar)
    }

    private fun drawIconHelp(c: Canvas) {
        val p = paint(Color.rgb(230, 238, 242), Paint.Style.STROKE, 9f)
        c.drawArc(RectF(42f, 26f, 86f, 68f), 190f, 245f, false, p)
        c.drawLine(64f, 68f, 64f, 80f, p)
        c.drawCircle(64f, 98f, 6f, paint(Color.rgb(56, 232, 214)))
    }

    private fun drawJoystickBase(c: Canvas) {
        c.drawCircle(64f, 64f, 58f, paint(Color.argb(135, 16, 23, 32)))
        c.drawCircle(64f, 64f, 58f, paint(Color.argb(215, 185, 139, 76), Paint.Style.STROKE, 5f))
        c.drawCircle(64f, 64f, 40f, paint(Color.argb(80, 56, 232, 214), Paint.Style.STROKE, 2.5f))
        // Cardinal directional arrows
        val arrow = paint(Color.argb(165, 230, 238, 242))
        val dirs = listOf(0f to -46f, 0f to 46f, -46f to 0f, 46f to 0f)
        for ((dx, dy) in dirs) {
            c.drawCircle(64f + dx, 64f + dy, 4f, arrow)
        }
    }

    private fun drawJoystickKnob(c: Canvas) {
        val fill = paint(Color.WHITE).apply {
            shader = RadialGradient(
                54f, 52f, 44f,
                intArrayOf(Color.rgb(120, 248, 236), Color.rgb(42, 166, 162), Color.rgb(20, 62, 72)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawCircle(64f, 64f, 44f, fill)
        c.drawCircle(64f, 64f, 44f, paint(Color.rgb(218, 174, 104), Paint.Style.STROKE, 5f))
    }

    private fun packRgba(bitmap: Bitmap): ByteBuffer {
        val w = bitmap.width
        val h = bitmap.height
        val argb = IntArray(w * h)
        bitmap.getPixels(argb, 0, w, 0, 0, w, h)
        val buffer = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder())
        for (px in argb) {
            buffer.put(((px ushr 16) and 0xFF).toByte())
            buffer.put(((px ushr 8) and 0xFF).toByte())
            buffer.put((px and 0xFF).toByte())
            buffer.put(((px ushr 24) and 0xFF).toByte())
        }
        buffer.position(0)
        return buffer
    }
}
