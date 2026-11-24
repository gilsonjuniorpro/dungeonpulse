/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.ui

import dungeonpulse.ca.pulse.gfx.BitmapFont
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.gfx.SpriteBatch
import dungeonpulse.ca.pulse.gfx.TextureRegion
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import dungeonpulse.ca.pulse.world.Stage

/**
 * Bitmap-font label. Menus in Pulse live in the same scene graph as gameplay, unlike AndEngine's
 * separate MenuScene type.
 *
 * @param font glyph atlas
 * @param text string to draw
 */
class Label(
    var font: BitmapFont,
    var text: String,
) : Node() {
    private val batch = SpriteBatch()

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        batch.begin()
        batch.color = color
        font.draw(batch, text, 0f, 0f)
        batch.end(drawContext)
    }
}

/**
 * Textured button with optional label. Hit-testing uses [width] x [height].
 *
 * @param up idle art
 * @param width draw width
 * @param height draw height
 */
class TextButton(
    var up: TextureRegion? = null,
    var width: Float = 160f,
    var height: Float = 48f,
    var down: TextureRegion? = null,
    var label: Label? = null,
) : Node() {
    /** True while a pointer is pressed inside the button. */
    var isPressed: Boolean = false
        private set

    /** Click callback. */
    var onClick: () -> Unit = {}

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val region = if (isPressed) down ?: up else up
        if (region != null) {
            val atlas = region.atlas
            if (atlas != null) {
                drawContext.drawAtlas(atlas, region, 0f, 0f, width, height)
            } else {
                drawContext.setColor(if (isPressed) RgbaColor(0.7f, 0.7f, 0.7f) else color)
                drawContext.fillRectangle(0f, 0f, width, height)
            }
        } else {
            drawContext.setColor(if (isPressed) RgbaColor(0.7f, 0.7f, 0.7f) else color)
            drawContext.fillRectangle(0f, 0f, width, height)
        }
        label?.let { child ->
            if (child.parent !== this) {
                child.setPosition((width - 8f) * 0.1f, (height - child.font.lineHeight) * 0.5f)
            }
        }
    }

    /**
     * Routes a pointer in world space (same coordinates as
     * [dungeonpulse.ca.pulse.Pulse.handlePointer] on a stage).
     *
     * @param pointer event
     * @return true when consumed
     */
    fun handle(pointer: Pointer): Boolean {
        val origin = worldPoint()
        val hit = BoundingBox(origin.x, origin.y, width, height).contains(pointer.x, pointer.y)
        return when (pointer.kind) {
            Pointer.Kind.Down -> {
                isPressed = hit
                hit
            }
            Pointer.Kind.Up, Pointer.Kind.Cancel -> {
                val clicked = isPressed && hit
                isPressed = false
                if (clicked) onClick()
                clicked
            }
            Pointer.Kind.Move -> isPressed
        }
    }
}

/**
 * Vertical stack of [TextButton]s, AndEngine MenuScene equivalent.
 *
 * @param gap pixels between items
 */
class MenuList(
    var gap: Float = 12f,
) : Node() {
    private val items = ArrayList<TextButton>()

    /**
     * Adds [button] and stacks it below the previous item.
     *
     * @param button menu item
     */
    fun addItem(button: TextButton) {
        items += button
        this += button
        layout()
    }

    /** Positions children in a column. */
    fun layout() {
        var cursor = 0f
        for (item in items) {
            item.setPosition(0f, cursor)
            cursor += item.height + gap
        }
    }

    /**
     * Forwards [pointer] to the first button that consumes it.
     *
     * @param pointer event
     */
    fun handle(pointer: Pointer): Boolean {
        for (item in items) {
            if (item.handle(pointer)) return true
        }
        return false
    }
}

/**
 * Wires [menu] into a [Stage] pointer listener.
 *
 * @param stage host
 * @param menu list to feed
 */
fun Stage.attachMenu(menu: MenuList) {
    this += menu
    onStagePointer = { pointer -> menu.handle(pointer) }
}
