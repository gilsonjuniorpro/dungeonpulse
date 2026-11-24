package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.AStar
import dungeonpulse.ca.pulse.path.GridCell
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CryptFixtureTmxTest {
    private fun fixtureFile(): File {
        val direct = File("src/main/assets/maps/crypt_fixture.tmx")
        return if (direct.exists()) direct else File("app/src/main/assets/maps/crypt_fixture.tmx")
    }

    @Test
    fun loadsCryptFixtureTmxBuildsWalkableGridAndSpawnsTorches() {
        val file = fixtureFile()
        assertTrue("Missing crypt_fixture.tmx at ${file.absolutePath}", file.exists())

        val blueprint = file.inputStream().use { TmxRoomAdapter.fromStream(it) }
        assertEquals(15, blueprint.columns)
        assertEquals(9, blueprint.rows)
        assertEquals(4, blueprint.findTiles(TileKind.Torch).size)
        assertEquals(4, blueprint.findTiles(TileKind.Pillar).size)
        assertEquals(2, blueprint.findTiles(TileKind.Door).size)
        assertEquals(1, blueprint.findTiles(TileKind.Exit).size)

        val path = AStar(blueprint.toBooleanGrid(doorsOpen = true)).find(
            GridCell(1, 1),
            GridCell(14, 4),
        )
        assertTrue("A* must route from corner to east doorway around pillars", path.isNotEmpty())

        val rig = TorchLightRig(blueprint)
        assertEquals(4, rig.lightCount)
    }
}
