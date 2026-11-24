/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

import kotlin.math.cos
import kotlin.math.sin

/**
 * Affine 2×3 matrix for 2D transforms.
 *
 * Layout:
 * ```
 * | xx  yx  translateX |
 * | xy  yy  translateY |
 * ```
 *
 * Applied as:
 * `x' = xx * x + yx * y + translateX`
 * `y' = xy * x + yy * y + translateY`
 *
 * [dungeonpulse.ca.pulse.world.Node] builds these internally. Use [translation], [rotation], and
 * [transformPoint] when you need a one-off mapping (projectiles, debug gizmos).
 *
 * Typical use:
 * ```
 * val world = AffineMatrix.translation(10f, 0f).rotate(45f)
 * val tip = world.transformPoint(32f, 0f)
 * ```
 */
class AffineMatrix(
    /** X contribution of the local X axis. */
    var xx: Float = 1f,
    /** Y contribution of the local X axis. */
    var xy: Float = 0f,
    /** X contribution of the local Y axis. */
    var yx: Float = 0f,
    /** Y contribution of the local Y axis. */
    var yy: Float = 1f,
    /** Horizontal translation. */
    var translateX: Float = 0f,
    /** Vertical translation. */
    var translateY: Float = 0f,
) {
    /** Resets this matrix to identity (no rotation, scale 1, no translation). */
    fun identity(): AffineMatrix {
        xx = 1f
        xy = 0f
        yx = 0f
        yy = 1f
        translateX = 0f
        translateY = 0f
        return this
    }

    /**
     * Overwrites every component.
     *
     * @param xx X of the local X axis
     * @param xy Y of the local X axis
     * @param yx X of the local Y axis
     * @param yy Y of the local Y axis
     * @param translateX horizontal translation
     * @param translateY vertical translation
     */
    fun set(
        xx: Float,
        xy: Float,
        yx: Float,
        yy: Float,
        translateX: Float,
        translateY: Float,
    ): AffineMatrix {
        this.xx = xx
        this.xy = xy
        this.yx = yx
        this.yy = yy
        this.translateX = translateX
        this.translateY = translateY
        return this
    }

    /**
     * Copies every component from [other].
     *
     * @param other source matrix
     */
    fun set(other: AffineMatrix): AffineMatrix =
        set(other.xx, other.xy, other.yx, other.yy, other.translateX, other.translateY)

    /**
     * Applies a translation in this matrix's local space.
     *
     * @param x local X offset
     * @param y local Y offset
     */
    fun translate(x: Float, y: Float): AffineMatrix {
        translateX += xx * x + yx * y
        translateY += xy * x + yy * y
        return this
    }

    /**
     * Rotates this matrix by [degrees] around the origin of its local space.
     *
     * @param degrees clockwise rotation when Y is down
     */
    fun rotate(degrees: Float): AffineMatrix {
        if (degrees == 0f) return this
        val radians = Math.toRadians(degrees.toDouble())
        val cosine = cos(radians).toFloat()
        val sine = sin(radians).toFloat()
        val newXx = xx * cosine + yx * sine
        val newXy = xy * cosine + yy * sine
        val newYx = yx * cosine - xx * sine
        val newYy = yy * cosine - xy * sine
        xx = newXx
        xy = newXy
        yx = newYx
        yy = newYy
        return this
    }

    /**
     * Scales this matrix in local space.
     *
     * @param scaleX horizontal scale
     * @param scaleY vertical scale; defaults to [scaleX]
     */
    fun scale(scaleX: Float, scaleY: Float = scaleX): AffineMatrix {
        xx *= scaleX
        xy *= scaleX
        yx *= scaleY
        yy *= scaleY
        return this
    }

    /**
     * Multiplies `this * local`, applying [local] in this matrix's local space.
     *
     * @param local transform to apply after the current one
     */
    fun multiplyByLocal(local: AffineMatrix): AffineMatrix {
        val newXx = xx * local.xx + yx * local.xy
        val newXy = xy * local.xx + yy * local.xy
        val newYx = xx * local.yx + yx * local.yy
        val newYy = xy * local.yx + yy * local.yy
        val newTranslateX = xx * local.translateX + yx * local.translateY + translateX
        val newTranslateY = xy * local.translateX + yy * local.translateY + translateY
        return set(newXx, newXy, newYx, newYy, newTranslateX, newTranslateY)
    }

    /**
     * Multiplies `parent * this`, applying [parent] in world space.
     *
     * @param parent transform to apply before the current one
     */
    fun multiplyByParent(parent: AffineMatrix): AffineMatrix {
        val newXx = parent.xx * xx + parent.yx * xy
        val newXy = parent.xy * xx + parent.yy * xy
        val newYx = parent.xx * yx + parent.yx * yy
        val newYy = parent.xy * yx + parent.yy * yy
        val newTranslateX = parent.xx * translateX + parent.yx * translateY + parent.translateX
        val newTranslateY = parent.xy * translateX + parent.yy * translateY + parent.translateY
        return set(newXx, newXy, newYx, newYy, newTranslateX, newTranslateY)
    }

    /**
     * Transforms the point ([x], [y]) and writes the result into [out].
     *
     * @param x local X
     * @param y local Y
     * @param out destination vector, reused to avoid allocations
     */
    fun transformPoint(x: Float, y: Float, out: Vector2 = Vector2()): Vector2 {
        out.x = xx * x + yx * y + translateX
        out.y = xy * x + yy * y + translateY
        return out
    }

    /**
     * Writes the inverse of this matrix into [out].
     *
     * @param out destination matrix
     * @throws IllegalArgumentException if the matrix is not invertible
     */
    fun invert(out: AffineMatrix = AffineMatrix()): AffineMatrix {
        val determinant = xx * yy - xy * yx
        require(determinant != 0f) { "Matrix is not invertible" }
        val inverse = 1f / determinant
        val newXx = yy * inverse
        val newXy = -xy * inverse
        val newYx = -yx * inverse
        val newYy = xx * inverse
        val newTranslateX = -(newXx * translateX + newYx * translateY)
        val newTranslateY = -(newXy * translateX + newYy * translateY)
        return out.set(newXx, newXy, newYx, newYy, newTranslateX, newTranslateY)
    }

    /** Returns a new matrix with the same components. */
    fun copy(): AffineMatrix = AffineMatrix(xx, xy, yx, yy, translateX, translateY)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AffineMatrix) return false
        return xx == other.xx && xy == other.xy && yx == other.yx &&
            yy == other.yy && translateX == other.translateX && translateY == other.translateY
    }

    override fun hashCode(): Int {
        var result = xx.hashCode()
        result = 31 * result + xy.hashCode()
        result = 31 * result + yx.hashCode()
        result = 31 * result + yy.hashCode()
        result = 31 * result + translateX.hashCode()
        result = 31 * result + translateY.hashCode()
        return result
    }

    companion object {
        /**
         * Identity matrix translated by ([x], [y]).
         *
         * @param x horizontal translation
         * @param y vertical translation
         */
        fun translation(x: Float, y: Float): AffineMatrix = AffineMatrix().translate(x, y)

        /**
         * Identity matrix rotated by [degrees].
         *
         * @param degrees rotation in degrees
         */
        fun rotation(degrees: Float): AffineMatrix = AffineMatrix().rotate(degrees)

        /**
         * Identity matrix scaled by [scaleX] and [scaleY].
         *
         * @param scaleX horizontal scale
         * @param scaleY vertical scale; defaults to [scaleX]
         */
        fun scaling(scaleX: Float, scaleY: Float = scaleX): AffineMatrix = AffineMatrix().scale(scaleX, scaleY)
    }
}
