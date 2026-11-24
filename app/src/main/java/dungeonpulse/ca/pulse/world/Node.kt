/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.world

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.gfx.BlendMode
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.gfx.Renderable
import dungeonpulse.ca.pulse.math.AffineMatrix
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.pulse.motion.Motion
import dungeonpulse.ca.pulse.view.Camera

/**
 * A node in the Pulse scene graph: one transform, optional children, motions, and extra updaters.
 *
 * This is the building block for ships, shots, HUD widgets, and emitters. Set [x], [y], [rotation],
 * and [scaleX]/[scaleY], then attach children with `+=` or [attach]. Override [onUpdate] and
 * [onRender] in subclasses, or add a [Motion] with [startMotion].
 *
 * Typical use:
 * ```
 * val ship = Node()
 * ship.setPosition(120f, 200f)
 * ship += Rectangle(32f, 24f)
 * ship.startMotion(MoveBy(0.4f, 80f, 0f, Ease.QuadOut))
 * stage += ship
 * ```
 */
open class Node : Updatable, Renderable {
    /** Optional debug or gameplay name. */
    var tag: String? = null

    /** Local X position relative to the parent. */
    var x: Float = 0f
        set(value) {
            field = value
            markLocalTransformDirty()
        }

    /** Local Y position relative to the parent. */
    var y: Float = 0f
        set(value) {
            field = value
            markLocalTransformDirty()
        }

    /** Rotation in degrees around [pivotX], [pivotY]. */
    var rotation: Float = 0f
        set(value) {
            field = value
            markLocalTransformDirty()
        }

    /** Horizontal scale around the pivot. */
    var scaleX: Float = 1f
        set(value) {
            field = value
            markLocalTransformDirty()
        }

    /** Vertical scale around the pivot. */
    var scaleY: Float = 1f
        set(value) {
            field = value
            markLocalTransformDirty()
        }

    /** Local X of the rotation and scale pivot. */
    var pivotX: Float = 0f
        set(value) {
            field = value
            markLocalTransformDirty()
        }

    /** Local Y of the rotation and scale pivot. */
    var pivotY: Float = 0f
        set(value) {
            field = value
            markLocalTransformDirty()
        }

    /** Draw order among siblings; lower values are drawn first. */
    var zIndex: Int = 0

    /** When false, this node and its children are not drawn. */
    var isVisible: Boolean = true

    /** When false, children are skipped during render. */
    var isChildrenVisible: Boolean = true

    /** When true, this node's motions and [onUpdate] are skipped. */
    var isPaused: Boolean = false

    /** When true, children are not updated. */
    var isChildrenPaused: Boolean = false

    /** How this node composites onto the framebuffer. */
    var blend: BlendMode = BlendMode.Alpha

    /** Multiplicative color applied when drawing this node. */
    val color: RgbaColor = RgbaColor.white()

    /** Parent in the scene graph, or null for a root. */
    var parent: Node? = null
        internal set

    private val childList = mutableListOf<Node>()
    private val motions = mutableListOf<Motion>()
    private val updaters = mutableListOf<Updatable>()
    private val localTransform = AffineMatrix()
    private val worldTransform = AffineMatrix()
    private val inverseWorldTransform = AffineMatrix()
    private val worldPointCache = Vector2()
    private var isLocalTransformDirty = true
    private var isWorldTransformDirty = true

    /** Direct children, in current attach order. */
    val children: List<Node> get() = childList

    /**
     * Sets local position in one call.
     *
     * @param x local X
     * @param y local Y
     */
    fun setPosition(x: Float, y: Float) {
        this.x = x
        this.y = y
    }

    /**
     * Sets uniform scale on both axes.
     *
     * @param scale scale applied to X and Y
     */
    fun setScale(scale: Float) {
        scaleX = scale
        scaleY = scale
    }

    /**
     * Sets the pivot used for rotation and scale.
     *
     * @param x local pivot X
     * @param y local pivot Y
     */
    fun setPivot(x: Float, y: Float) {
        pivotX = x
        pivotY = y
    }

    /**
     * Adds [child] under this node. Detaches it from any previous parent first.
     *
     * @param child node to attach
     */
    fun attach(child: Node) {
        child.parent?.detach(child)
        child.parent = this
        childList.add(child)
        child.markWorldTransformDirty()
    }

    /**
     * Attaches every node in [children].
     *
     * @param children nodes to attach, in order
     */
    fun attach(vararg children: Node) {
        for (child in children) attach(child)
    }

    /**
     * Operator form of [attach], so `parent += child` works.
     *
     * @param child node to attach
     */
    operator fun plusAssign(child: Node) = attach(child)

    /**
     * Removes [child] if it is a direct child of this node.
     *
     * @param child node to remove
     */
    fun detach(child: Node) {
        if (childList.remove(child)) {
            child.parent = null
            child.markWorldTransformDirty()
        }
    }

    /** Detaches this node from its parent, if any. */
    fun detachSelf() {
        parent?.detach(this)
    }

    /** Detaches every child. */
    fun detachAll() {
        while (childList.isNotEmpty()) {
            detach(childList.last())
        }
    }

    /** Sorts children by [zIndex], lowest first. */
    fun sortByZIndex() {
        childList.sortBy { it.zIndex }
    }

    /**
     * Starts a time-based [motion] on this node. Finished motions are removed automatically.
     *
     * @param motion animation to run
     */
    fun startMotion(motion: Motion) {
        motions.add(motion)
    }

    /** Cancels every running motion without finishing them. */
    fun stopMotions() {
        motions.clear()
    }

    /**
     * Registers an extra per-frame system, such as [dungeonpulse.ca.pulse.phys.Velocity].
     *
     * @param updater system to run while this node is not paused
     */
    fun addUpdater(updater: Updatable) {
        updaters.add(updater)
    }

    /**
     * Unregisters a previously added [updater].
     *
     * @param updater system to remove
     */
    fun removeUpdater(updater: Updatable) {
        updaters.remove(updater)
    }

    /**
     * Rebuilds and returns the local transform (parent space).
     *
     * @return this node's local matrix; do not keep the reference across frames
     */
    fun localTransform(): AffineMatrix {
        rebuildLocalTransform()
        return localTransform
    }

    /**
     * Rebuilds and returns the world transform.
     *
     * @return this node's world matrix; do not keep the reference across frames
     */
    fun worldTransform(): AffineMatrix {
        rebuildWorldTransform()
        return worldTransform
    }

    /**
     * Converts a local point to world space.
     *
     * @param localX X in this node's local space
     * @param localY Y in this node's local space
     * @param out destination; defaults to an internal cache
     */
    fun worldPoint(localX: Float = 0f, localY: Float = 0f, out: Vector2 = worldPointCache): Vector2 =
        worldTransform().transformPoint(localX, localY, out)

    /**
     * Converts a world point to this node's local space.
     *
     * @param worldX world X
     * @param worldY world Y
     * @param out destination vector
     */
    fun localPoint(worldX: Float, worldY: Float, out: Vector2 = Vector2()): Vector2 {
        worldTransform().invert(inverseWorldTransform)
        return inverseWorldTransform.transformPoint(worldX, worldY, out)
    }

    override fun update(deltaSeconds: Float) {
        if (!isPaused) {
            if (motions.isNotEmpty()) {
                val iterator = motions.iterator()
                while (iterator.hasNext()) {
                    val motion = iterator.next()
                    motion.update(this, deltaSeconds)
                    if (motion.isFinished) iterator.remove()
                }
            }
            if (updaters.isNotEmpty()) {
                val snapshot = updaters.toTypedArray()
                for (updater in snapshot) {
                    updater.update(deltaSeconds)
                }
            }
            onUpdate(deltaSeconds)
        }
        if (!isChildrenPaused) {
            forEachLiveChild { child -> child.update(deltaSeconds) }
        }
    }

    /**
     * Hook for subclasses that need per-frame logic beyond motions and updaters.
     *
     * Override this on a ship, enemy, or shot class. Prefer [addUpdater] for reusable systems
     * like [dungeonpulse.ca.pulse.phys.Velocity] that you attach to many nodes.
     *
     * @param deltaSeconds elapsed simulation seconds
     */
    protected open fun onUpdate(deltaSeconds: Float) {}

    override fun render(drawContext: DrawContext, camera: Camera) {
        if (!isVisible) return
        drawContext.setBlend(blend)
        drawContext.pushTransform()
        drawContext.applyTransform(localTransform())
        drawContext.setColor(color)
        onRender(drawContext, camera)
        if (isChildrenVisible) {
            forEachLiveChild { child -> child.render(drawContext, camera) }
        }
        drawContext.popTransform()
    }

    /**
     * Hook for subclasses that draw geometry (rectangles, sprites, particles).
     *
     * The node's local transform and [color] are already applied. Draw in local space from (0, 0).
     *
     * @param drawContext destination surface
     * @param camera current view
     */
    protected open fun onRender(drawContext: DrawContext, camera: Camera) {}

    /** Rebuilds [localTransform] when position, rotation, scale, or pivot changed. */
    private fun rebuildLocalTransform() {
        if (!isLocalTransformDirty) return
        localTransform.identity()
        localTransform.translate(x, y)
        if (rotation != 0f || scaleX != 1f || scaleY != 1f) {
            localTransform.translate(pivotX, pivotY)
            if (rotation != 0f) localTransform.rotate(rotation)
            if (scaleX != 1f || scaleY != 1f) localTransform.scale(scaleX, scaleY)
            localTransform.translate(-pivotX, -pivotY)
        }
        isLocalTransformDirty = false
    }

    /** Rebuilds [worldTransform] from the parent chain. */
    private fun rebuildWorldTransform() {
        rebuildLocalTransform()
        if (!isWorldTransformDirty) return
        val parentNode = parent
        if (parentNode == null) {
            worldTransform.set(localTransform)
        } else {
            parentNode.rebuildWorldTransform()
            worldTransform.set(parentNode.worldTransform).multiplyByLocal(localTransform)
        }
        isWorldTransformDirty = false
    }

    /** Marks local and world transforms as needing rebuild. */
    private fun markLocalTransformDirty() {
        isLocalTransformDirty = true
        markWorldTransformDirty()
    }

    /** Marks this node and every descendant's world transform as needing rebuild. */
    private fun markWorldTransformDirty() {
        isWorldTransformDirty = true
        forEachLiveChild { child -> child.markWorldTransformDirty() }
    }

    /**
     * Walks a snapshot of [childList] so [onUpdate] can attach or detach without crashing.
     *
     * Skips children that left this parent after the snapshot was taken.
     *
     * @param action visitor
     */
    private fun forEachLiveChild(action: (Node) -> Unit) {
        if (childList.isEmpty()) return
        val snapshot = childList.toTypedArray()
        for (child in snapshot) {
            if (child.parent === this) action(child)
        }
    }
}
