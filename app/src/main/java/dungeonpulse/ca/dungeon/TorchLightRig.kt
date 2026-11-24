package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.light.PointLight
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.sin

/**
 * Container [Node] spawning warm [PointLight] sconces on every [TileKind.Torch] cell of a blueprint.
 */
class TorchLightRig(
    blueprint: RoomBlueprint,
    tileSize: Float = DungeonPlayfield.TILE_SIZE,
    private val baseRadius: Float = 132f,
    private val flickerAmplitude: Float = 8f,
    private val tint: RgbaColor = RgbaColor(0.95f, 0.65f, 0.35f, 0.52f),
) : Node(), Updatable {
    private val entries = ArrayList<TorchEntry>()
    private var elapsed: Float = 0f

    /** Number of active torch lights managed by this rig. */
    val lightCount: Int get() = entries.size

    init {
        zIndex = 20
        val torchCells = blueprint.findTiles(TileKind.Torch)
        for ((index, cell) in torchCells.withIndex()) {
            val light = PointLight(radius = baseRadius, rings = 5).apply {
                color.set(tint)
                setPosition((cell.column + 0.5f) * tileSize, (cell.row + 0.5f) * tileSize)
            }
            this += light
            entries += TorchEntry(light = light, phaseOffset = index * 1.37f)
        }
    }

    /** Returns the managed [PointLight] instances for inspection or testing. */
    fun lights(): List<PointLight> = entries.map { it.light }

    override fun update(deltaSeconds: Float) {
        super.update(deltaSeconds)
        elapsed += deltaSeconds.coerceAtLeast(0f)
        for (entry in entries) {
            val wave = sin((elapsed * 6.5f + entry.phaseOffset).toDouble()).toFloat()
            entry.light.radius = baseRadius + wave * flickerAmplitude
            entry.light.color.set(
                tint.red,
                tint.green,
                tint.blue,
                (tint.alpha + wave * 0.05f).coerceIn(0.1f, 0.9f),
            )
        }
    }

    private data class TorchEntry(
        val light: PointLight,
        val phaseOffset: Float,
    )
}
