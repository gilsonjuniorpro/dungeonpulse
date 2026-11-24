package dungeonpulse.ca.match

import dungeonpulse.ca.dungeon.MinimapSnapshot
import dungeonpulse.ca.dungeon.RoomVisibility
import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Compact top-right overlay minimap rendering discovered rooms and current hero room.
 */
class MinimapHudNode(
    private val snapshotProvider: () -> MinimapSnapshot,
) : Node() {
    private val safe = DungeonPlayfield.hudSafeBounds()
    private val panelX = safe.right - 184f
    private val panelY = safe.top + 4f
    private val panelW = 116f
    private val panelH = 76f

    private val panelBg = RgbaColor(0.051f, 0.067f, 0.090f, 0.72f)
    private val activeColor = RgbaColor(0.220f, 0.910f, 0.839f, 1f)
    private val exploredColor = RgbaColor(0.231f, 0.294f, 0.369f, 0.95f)
    private val scoutedColor = RgbaColor(0.141f, 0.192f, 0.251f, 0.70f)
    private val bossColor = RgbaColor(0.878f, 0.310f, 0.373f, 1f)
    private val keyColor = RgbaColor(0.725f, 0.545f, 0.298f, 1f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.setColor(panelBg)
        drawContext.fillRectangle(panelX, panelY, panelW, panelH)

        val snapshot = snapshotProvider()
        val current = snapshot.cells.firstOrNull { it.isCurrent } ?: snapshot.cells.firstOrNull() ?: return
        val centerX = panelX + panelW * 0.5f
        val centerY = panelY + panelH * 0.5f
        val cellW = 14f
        val cellH = 10f
        val gap = 4f

        for (cell in snapshot.cells) {
            val dx = (cell.gridX - current.gridX) * (cellW + gap)
            val dy = (cell.gridY - current.gridY) * (cellH + gap)
            val rx = centerX + dx - cellW * 0.5f
            val ry = centerY + dy - cellH * 0.5f
            if (rx < panelX + 2f || rx + cellW > panelX + panelW - 2f ||
                ry < panelY + 2f || ry + cellH > panelY + panelH - 2f
            ) {
                continue
            }
            val color = when {
                cell.isCurrent -> activeColor
                cell.kind == RoomKind.Boss -> bossColor
                cell.hasVaultKey -> keyColor
                cell.visibility == RoomVisibility.Explored -> exploredColor
                else -> scoutedColor
            }
            drawContext.setColor(color)
            drawContext.fillRectangle(rx, ry, cellW, cellH)
        }
    }
}
