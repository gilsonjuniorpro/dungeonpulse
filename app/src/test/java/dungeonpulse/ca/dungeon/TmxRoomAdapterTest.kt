package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.TileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class TmxRoomAdapterTest {
    @Test
    fun parsesCsvTmxIntoRoomBlueprintAndTileMap() {
        val xml = """
            <map version="1.10" orientation="orthogonal" width="5" height="4" tilewidth="48" tileheight="48">
              <tileset firstgid="1" name="crypt" tilewidth="48" tileheight="48" tilecount="8" columns="8"/>
              <layer id="1" name="ground" width="5" height="4">
                <data encoding="csv">
                  2,5,2,5,2,
                  2,1,1,1,4,
                  2,1,6,1,2,
                  2,2,2,7,2
                </data>
              </layer>
            </map>
        """.trimIndent()

        val blueprint = TmxRoomAdapter.fromXml(xml)
        assertEquals(5, blueprint.columns)
        assertEquals(4, blueprint.rows)
        assertEquals(TileKind.Torch, blueprint.tileAt(1, 0))
        assertEquals(TileKind.Door, blueprint.tileAt(4, 1))
        assertEquals(TileKind.Pillar, blueprint.tileAt(2, 2))
        assertEquals(TileKind.Exit, blueprint.tileAt(3, 3))

        val tileMap = TmxRoomAdapter.toTileMap(blueprint)
        assertEquals(240f, tileMap.pixelWidth, 0.001f)
        assertEquals(192f, tileMap.pixelHeight, 0.001f)
    }
}
