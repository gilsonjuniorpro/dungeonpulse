/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.motion

import dungeonpulse.ca.pulse.world.Node

/**
 * Time-based change applied to a [Node], such as a move, fade, or scale.
 *
 * Start one with [Node.startMotion]. Built-ins include [MoveTo], [MoveBy], [RotateTo], [ScaleTo],
 * [FadeTo], [Delay], [Sequence], [Parallel], and [Repeat]. Implement this for a custom tween.
 *
 * Typical use:
 * ```
 * node.startMotion(Sequence(Delay(0.2f), fadeIn(0.3f), MoveBy(0.5f, 40f, 0f)))
 * ```
 */
interface Motion {
    /** True when this motion has reached its end and can be discarded. */
    val isFinished: Boolean

    /**
     * Advances the motion and writes the current value onto [node].
     *
     * @param node target node
     * @param deltaSeconds elapsed simulation seconds
     */
    fun update(node: Node, deltaSeconds: Float)

    /** Restarts the motion from the beginning. */
    fun rewind()
}

/**
 * Motion that interpolates a value across a fixed [duration].
 *
 * Subclass this when you have a single 0..1 [Ease] curve. [apply] receives the eased fraction.
 *
 * @param duration length in seconds
 * @param ease curve applied to the 0..1 fraction
 */
abstract class SpanMotion(
    val duration: Float,
    val ease: Ease = Ease.Linear,
) : Motion {
    /** Seconds elapsed since the motion started. */
    var elapsed: Float = 0f
        protected set

    override val isFinished: Boolean
        get() = elapsed >= duration && duration >= 0f

    override fun update(node: Node, deltaSeconds: Float) {
        if (isFinished) return
        elapsed = (elapsed + deltaSeconds).coerceAtMost(duration.coerceAtLeast(0f))
        val fraction = if (duration <= 0f) 1f else ease.interpolate(elapsed / duration)
        apply(node, fraction)
    }

    override fun rewind() {
        elapsed = 0f
    }

    /**
     * Writes the interpolated state onto [node].
     *
     * @param node target
     * @param fraction eased progress from 0 to 1
     */
    protected abstract fun apply(node: Node, fraction: Float)
}

/**
 * Motion that waits [duration] seconds and changes nothing.
 *
 * Typical use: `Sequence(Delay(1f), fadeIn(0.2f))`.
 *
 * @param duration delay in seconds
 */
class Delay(
    duration: Float,
) : SpanMotion(duration) {
    override fun apply(node: Node, fraction: Float) = Unit
}

/**
 * Moves a node from one point to another in local space.
 *
 * Typical use: `node.startMotion(MoveTo(0.4f, node.x, node.y, 200f, 120f, Ease.QuadOut))`.
 *
 * @param duration length in seconds
 * @param fromX start X
 * @param fromY start Y
 * @param toX end X
 * @param toY end Y
 * @param ease interpolation curve
 */
class MoveTo(
    duration: Float,
    private val fromX: Float,
    private val fromY: Float,
    private val toX: Float,
    private val toY: Float,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    override fun apply(node: Node, fraction: Float) {
        node.setPosition(
            fromX + (toX - fromX) * fraction,
            fromY + (toY - fromY) * fraction,
        )
    }
}

/**
 * Moves a node by a delta relative to its position when the motion first runs.
 *
 * Typical use: `node.startMotion(MoveBy(0.25f, 0f, -40f))` for a hop.
 *
 * @param duration length in seconds
 * @param deltaX horizontal offset
 * @param deltaY vertical offset
 * @param ease interpolation curve
 */
class MoveBy(
    duration: Float,
    private val deltaX: Float,
    private val deltaY: Float,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    private var startX = Float.NaN
    private var startY = Float.NaN

    override fun apply(node: Node, fraction: Float) {
        if (startX.isNaN()) {
            startX = node.x
            startY = node.y
        }
        node.setPosition(startX + deltaX * fraction, startY + deltaY * fraction)
    }

    override fun rewind() {
        super.rewind()
        startX = Float.NaN
        startY = Float.NaN
    }
}

/**
 * Rotates a node from [fromDegrees] to [toDegrees].
 *
 * Typical use: `node.startMotion(RotateTo(0.3f, 0f, 180f, Ease.QuadInOut))`.
 *
 * @param duration length in seconds
 * @param fromDegrees start angle
 * @param toDegrees end angle
 * @param ease interpolation curve
 */
class RotateTo(
    duration: Float,
    private val fromDegrees: Float,
    private val toDegrees: Float,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    override fun apply(node: Node, fraction: Float) {
        node.rotation = fromDegrees + (toDegrees - fromDegrees) * fraction
    }
}

/**
 * Scales a node from one size to another.
 *
 * Typical use: `node.startMotion(ScaleTo(0.2f, 1f, 1.2f, Ease.BackOut))`.
 *
 * @param duration length in seconds
 * @param fromX start scale X
 * @param fromY start scale Y
 * @param toX end scale X
 * @param toY end scale Y
 * @param ease interpolation curve
 */
class ScaleTo(
    duration: Float,
    private val fromX: Float,
    private val fromY: Float,
    private val toX: Float,
    private val toY: Float,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    /**
     * Uniform scale on both axes.
     *
     * @param duration length in seconds
     * @param from start scale
     * @param to end scale
     * @param ease interpolation curve
     */
    constructor(duration: Float, from: Float, to: Float, ease: Ease = Ease.Linear) :
        this(duration, from, from, to, to, ease)

    override fun apply(node: Node, fraction: Float) {
        node.scaleX = fromX + (toX - fromX) * fraction
        node.scaleY = fromY + (toY - fromY) * fraction
    }
}

/**
 * Interpolates a node's alpha from [fromAlpha] to [toAlpha].
 *
 * Prefer [fadeIn] / [fadeOut] for the common 0↔1 cases.
 *
 * @param duration length in seconds
 * @param fromAlpha start opacity
 * @param toAlpha end opacity
 * @param ease interpolation curve
 */
class FadeTo(
    duration: Float,
    private val fromAlpha: Float,
    private val toAlpha: Float,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    override fun apply(node: Node, fraction: Float) {
        node.color.alpha = fromAlpha + (toAlpha - fromAlpha) * fraction
    }
}

/**
 * Fades a node from transparent to opaque.
 *
 * Typical use: `node.startMotion(fadeIn(0.3f))`.
 *
 * @param duration length in seconds
 * @param ease interpolation curve
 */
fun fadeIn(duration: Float, ease: Ease = Ease.Linear): FadeTo = FadeTo(duration, 0f, 1f, ease)

/**
 * Fades a node from opaque to transparent.
 *
 * Typical use: `node.startMotion(fadeOut(0.2f, Ease.QuadIn))`.
 *
 * @param duration length in seconds
 * @param ease interpolation curve
 */
fun fadeOut(duration: Float, ease: Ease = Ease.Linear): FadeTo = FadeTo(duration, 1f, 0f, ease)

/**
 * Runs motions one after another.
 *
 * Typical use: `Sequence(Delay(0.5f), MoveTo(0.5f, 0f, 0f, 4f, 0f))`.
 *
 * @param steps motions in order
 */
class Sequence(
    private val steps: List<Motion>,
) : Motion {
    private var index = 0

    /** Convenience constructor for a fixed list of motions. */
    constructor(vararg steps: Motion) : this(steps.toList())

    override val isFinished: Boolean
        get() = index >= steps.size

    override fun update(node: Node, deltaSeconds: Float) {
        if (isFinished || steps.isEmpty()) return
        steps[index].update(node, deltaSeconds)
        if (steps[index].isFinished) index++
    }

    override fun rewind() {
        index = 0
        for (step in steps) step.rewind()
    }
}

/**
 * Runs motions at the same time. Finished when every part is finished.
 *
 * Typical use: `Parallel(MoveBy(0.4f, 20f, 0f), FadeTo(0.4f, 1f, 0.3f))`.
 *
 * @param parts motions to run together
 */
class Parallel(
    private val parts: List<Motion>,
) : Motion {
    /** Convenience constructor for a fixed list of motions. */
    constructor(vararg parts: Motion) : this(parts.toList())

    override val isFinished: Boolean
        get() = parts.all { it.isFinished }

    override fun update(node: Node, deltaSeconds: Float) {
        for (part in parts) {
            if (!part.isFinished) part.update(node, deltaSeconds)
        }
    }

    override fun rewind() {
        for (part in parts) part.rewind()
    }
}

/**
 * Replays [inner] a number of times, or forever when [times] is [FOREVER].
 *
 * Typical use: `Repeat(MoveBy(0.2f, 0f, 4f), times = 3)` or `Repeat(inner, Repeat.FOREVER)`.
 *
 * @param inner motion to repeat
 * @param times how many completions before this motion finishes
 */
class Repeat(
    private val inner: Motion,
    private val times: Int = FOREVER,
) : Motion {
    private var completedCount = 0

    override val isFinished: Boolean
        get() = times != FOREVER && completedCount >= times

    override fun update(node: Node, deltaSeconds: Float) {
        if (isFinished) return
        inner.update(node, deltaSeconds)
        if (inner.isFinished) {
            completedCount++
            if (!isFinished) inner.rewind()
        }
    }

    override fun rewind() {
        completedCount = 0
        inner.rewind()
    }

    companion object {
        /** Pass as [times] to loop without ending. */
        const val FOREVER = -1
    }
}

/**
 * Follows a polyline of waypoints.
 *
 * @param duration total time
 * @param points x,y pairs
 * @param ease curve along the whole path
 */
class PathFollow(
    duration: Float,
    private val points: List<Pair<Float, Float>>,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    override fun apply(node: Node, fraction: Float) {
        if (points.isEmpty()) return
        if (points.size == 1) {
            node.setPosition(points[0].first, points[0].second)
            return
        }
        val scaled = fraction * (points.size - 1)
        val index = scaled.toInt().coerceIn(0, points.size - 2)
        val local = scaled - index
        val from = points[index]
        val to = points[index + 1]
        node.setPosition(
            from.first + (to.first - from.first) * local,
            from.second + (to.second - from.second) * local,
        )
    }
}

/**
 * Cubic Bezier move.
 *
 * @param duration length
 * @param startX start X
 * @param startY start Y
 * @param control1X first control X
 * @param control1Y first control Y
 * @param control2X second control X
 * @param control2Y second control Y
 * @param endX end X
 * @param endY end Y
 */
class CubicBezier(
    duration: Float,
    private val startX: Float,
    private val startY: Float,
    private val control1X: Float,
    private val control1Y: Float,
    private val control2X: Float,
    private val control2Y: Float,
    private val endX: Float,
    private val endY: Float,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    override fun apply(node: Node, fraction: Float) {
        val t = fraction
        val u = 1f - t
        val x = u * u * u * startX + 3f * u * u * t * control1X + 3f * u * t * t * control2X + t * t * t * endX
        val y = u * u * u * startY + 3f * u * u * t * control1Y + 3f * u * t * t * control2Y + t * t * t * endY
        node.setPosition(x, y)
    }
}

/**
 * Tweens [Node.color] RGB (alpha stays unless [includeAlpha]).
 */
class ColorTo(
    duration: Float,
    private val from: dungeonpulse.ca.pulse.math.RgbaColor,
    private val to: dungeonpulse.ca.pulse.math.RgbaColor,
    private val includeAlpha: Boolean = false,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    override fun apply(node: Node, fraction: Float) {
        from.mix(to, fraction, node.color)
        if (!includeAlpha) node.color.alpha = from.alpha
    }
}

/**
 * Rotates by a delta from the angle captured on first tick.
 */
class RotateBy(
    duration: Float,
    private val deltaDegrees: Float,
    ease: Ease = Ease.Linear,
) : SpanMotion(duration, ease) {
    private var start = Float.NaN

    override fun apply(node: Node, fraction: Float) {
        if (start.isNaN()) start = node.rotation
        node.rotation = start + deltaDegrees * fraction
    }

    override fun rewind() {
        super.rewind()
        start = Float.NaN
    }
}
