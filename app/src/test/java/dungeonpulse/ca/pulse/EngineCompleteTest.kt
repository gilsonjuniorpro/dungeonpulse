/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import dungeonpulse.ca.pulse.asset.LoadQueue
import dungeonpulse.ca.pulse.atlas.SkylinePacker
import dungeonpulse.ca.pulse.collide.Collider
import dungeonpulse.ca.pulse.collide.CollisionWorld
import dungeonpulse.ca.pulse.collide.ContactPhase
import dungeonpulse.ca.pulse.collide.SpatialHash
import dungeonpulse.ca.pulse.fx.Emitter
import dungeonpulse.ca.pulse.fx.ParticlePlan
import dungeonpulse.ca.pulse.gfx.OpenGlDrawContext
import dungeonpulse.ca.pulse.level.LevelLoader
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.motion.ColorTo
import dungeonpulse.ca.pulse.motion.CubicBezier
import dungeonpulse.ca.pulse.motion.PathFollow
import dungeonpulse.ca.pulse.motion.RotateBy
import dungeonpulse.ca.pulse.path.AStar
import dungeonpulse.ca.pulse.path.BooleanGrid
import dungeonpulse.ca.pulse.path.Euclidean
import dungeonpulse.ca.pulse.path.GridCell
import dungeonpulse.ca.pulse.phys.ArcadeBody
import dungeonpulse.ca.pulse.phys.ArcadeWorld
import dungeonpulse.ca.pulse.tile.TmxLoader
import dungeonpulse.ca.pulse.ui.attachMenu
import dungeonpulse.ca.pulse.world.Node
import kotlin.random.Random

class AStarTest {
    @Test
    fun findsDetourAroundWall() {
        val blocked = setOf(GridCell(1, 0))
        val path = AStar(BooleanGrid.open(3, 2, blocked)).find(GridCell(0, 0), GridCell(2, 0))
        assertTrue(path.isNotEmpty())
        assertEquals(GridCell(0, 0), path.first())
        assertEquals(GridCell(2, 0), path.last())
        assertFalse(path.contains(GridCell(1, 0)))
    }

    @Test
    fun diagonalShortensWhenAllowed() {
        val map = BooleanGrid.open(3, 3)
        val manhattan = AStar(map).find(GridCell(0, 0), GridCell(2, 2))
        val euclid = AStar(map, Euclidean, allowDiagonal = true).find(GridCell(0, 0), GridCell(2, 2))
        assertTrue(euclid.size < manhattan.size)
    }

    @Test
    fun emptyWhenGoalIsBlocked() {
        val blocked = setOf(GridCell(2, 0))
        val path = AStar(BooleanGrid.open(3, 1, blocked)).find(GridCell(0, 0), GridCell(2, 0))
        assertTrue(path.isEmpty())
    }

    @Test
    fun sameCellIsASingleStep() {
        val path = AStar(BooleanGrid.open(2, 2)).find(GridCell(1, 1), GridCell(1, 1))
        assertEquals(listOf(GridCell(1, 1)), path)
    }
}

class TmxLoaderTest {
    @Test
    fun parsesCsvLayer() {
        val xml = """
            <map width="2" height="2" tilewidth="16" tileheight="16">
              <layer name="ground" width="2" height="2">
                <data encoding="csv">1,2,3,4</data>
              </layer>
            </map>
        """.trimIndent()
        val map = TmxLoader.parse(xml)
        assertEquals(2, map.columns)
        assertEquals(16, map.tileWidth)
        assertEquals(1, map.layers[0].gid(0, 0))
        assertEquals(4, map.layers[0].gid(1, 1))
    }
}

class SpatialHashTest {
    @Test
    fun queryReturnsNearbyIds() {
        val hash = SpatialHash(32f)
        hash.insert(1, BoundingBox(0f, 0f, 10f, 10f))
        hash.insert(2, BoundingBox(100f, 100f, 10f, 10f))
        val near = hash.neighbors(BoundingBox(0f, 0f, 12f, 12f))
        assertTrue(1 in near)
        assertFalse(2 in near)
    }
}

class CollisionWorldTest {
    @Test
    fun firesEnterThenExit() {
        val world = CollisionWorld()
        val first = Node().also { it.setPosition(0f, 0f) }
        val second = Node().also { it.setPosition(5f, 0f) }
        world.add(Collider(1, first, 10f, 10f))
        world.add(Collider(2, second, 10f, 10f))
        val phases = ArrayList<ContactPhase>()
        world.onContact = { _, _, phase -> phases += phase }
        world.update(0.016f)
        assertEquals(ContactPhase.Enter, phases.last())
        second.setPosition(80f, 0f)
        world.update(0.016f)
        assertEquals(ContactPhase.Exit, phases.last())
    }

    @Test
    fun stayWhileStillOverlapping() {
        val world = CollisionWorld()
        val first = Node().also { it.setPosition(0f, 0f) }
        val second = Node().also { it.setPosition(5f, 0f) }
        world.add(Collider(1, first, 10f, 10f))
        world.add(Collider(2, second, 10f, 10f))
        val phases = ArrayList<ContactPhase>()
        world.onContact = { _, _, phase -> phases += phase }
        world.update(0.016f)
        world.update(0.016f)
        world.update(0.016f)
        assertEquals(listOf(ContactPhase.Enter, ContactPhase.Stay, ContactPhase.Stay), phases)
    }

    @Test
    fun removeFiresExit() {
        val world = CollisionWorld()
        val first = Node().also { it.setPosition(0f, 0f) }
        val second = Node().also { it.setPosition(5f, 0f) }
        world.add(Collider(1, first, 10f, 10f))
        world.add(Collider(2, second, 10f, 10f))
        val phases = ArrayList<ContactPhase>()
        world.onContact = { _, _, phase -> phases += phase }
        world.update(0.016f)
        world.remove(2)
        assertEquals(ContactPhase.Exit, phases.last())
        assertEquals(1, world.size)
    }
}

class ArcadeWorldTest {
    @Test
    fun gravityMovesDynamicBody() {
        val node = Node()
        val body = ArcadeBody(node, 8f, 8f)
        val world = ArcadeWorld(gravityY = 100f)
        world.add(body)
        world.update(0.5f)
        assertTrue(node.y > 0f)
    }

    @Test
    fun bounceDoesNotFlipAlreadySeparatingBody() {
        val moving = Node().also { it.setPosition(0f, 0f) }
        val wall = Node().also { it.setPosition(8f, 0f) }
        val dynamic = ArcadeBody(moving, 10f, 10f).also {
            it.bounce = 1f
            it.velocity.setVelocity(40f, 0f)
        }
        val solid = ArcadeBody(wall, 10f, 10f).also { it.isDynamic = false }
        val world = ArcadeWorld()
        world.add(dynamic)
        world.add(solid)
        world.update(0.016f)
        assertTrue(dynamic.velocity.velocityX < 0f)
        val afterHit = dynamic.velocity.velocityX
        world.update(0.016f)
        assertEquals(afterHit, dynamic.velocity.velocityX, 0.0001f)
    }
}

class PackerTest {
    @Test
    fun packsUntilPageFills() {
        val packer = SkylinePacker(32, 32)
        assertNotNull(packer.pack(16, 16))
        assertNotNull(packer.pack(16, 16))
        assertNotNull(packer.pack(16, 16))
        assertNotNull(packer.pack(16, 16))
        assertEquals(null, packer.pack(16, 16))
    }
}

class MotionExtrasTest {
    @Test
    fun pathFollowReachesEnd() {
        val node = Node()
        val motion = PathFollow(1f, listOf(0f to 0f, 10f to 0f, 10f to 10f))
        node.startMotion(motion)
        node.update(1f)
        assertEquals(10f, node.x, 0.01f)
        assertEquals(10f, node.y, 0.01f)
    }

    @Test
    fun bezierStartsAndEnds() {
        val node = Node()
        node.startMotion(CubicBezier(1f, 0f, 0f, 0f, 10f, 10f, 10f, 20f, 0f))
        node.update(0f)
        node.update(1f)
        assertEquals(20f, node.x, 0.01f)
        assertEquals(0f, node.y, 0.01f)
    }

    @Test
    fun rotateByTurns() {
        val node = Node()
        node.startMotion(RotateBy(0.5f, 90f))
        node.update(0.5f)
        assertEquals(90f, node.rotation, 0.01f)
    }
}

class LoadQueueTest {
    @Test
    fun decodeThenPump() {
        val queue = LoadQueue()
        queue.submit("n") { 7 }
        assertEquals(1, queue.pendingCount)
        queue.decode()
        var value = 0
        queue.pump { _, item -> value = item as Int }
        assertEquals(7, value)
    }

    @Test
    fun decodeAllDrainsTheQueue() {
        val queue = LoadQueue()
        queue.submit("a") { 1 }
        queue.submit("b") { 2 }
        queue.decodeAll()
        assertEquals(0, queue.pendingCount)
        val values = ArrayList<Int>()
        queue.pump { _, item -> values += item as Int }
        assertEquals(listOf(1, 2), values)
    }
}

class LevelLoaderTest {
    @Test
    fun readsObjects() {
        val level = LevelLoader.parse("""<level name="dock"><object type="turret" x="40" y="8" hp="3"/></level>""")
        assertEquals("dock", level.name)
        assertEquals("turret", level.objects[0].kind)
        assertEquals(40f, level.objects[0].x, 0f)
        assertEquals("3", level.objects[0].properties["hp"])
    }
}

class ParticlePlanTest {
    @Test
    fun rectangleSpawnOffsets() {
        val emitter = Emitter(
            origin = dungeonpulse.ca.pulse.math.Vector2(10f, 10f),
            plan = ParticlePlan(life = 1f..1f, speed = 0f..0f, offsetX = 5f..5f, offsetY = -2f..-2f),
            random = Random(1),
        )
        emitter.burst(1)
        emitter.update(0f)
        assertEquals(1, emitter.count)
    }
}

class OrthoMatrixTest {
    @Test
    fun yDownOrthoPlacesTopAtNegativeYClip() {
        val matrix = FloatArray(16)
        OpenGlDrawContext.writeOrtho(0f, 100f, 50f, 0f, matrix)
        assertEquals(0.02f, matrix[0], 0.0001f)
        assertEquals(-0.04f, matrix[5], 0.0001f)
    }
}

class FixedStepAlphaTest {
    @Test
    fun leftoverBecomesAlpha() {
        val step = FixedStep(10)
        var ticks = 0
        step.consume(0.15f) { ticks++ }
        assertEquals(1, ticks)
        assertEquals(0.5f, step.alpha, 0.0001f)
    }
}

class ColorToTest {
    @Test
    fun mixesRgb() {
        val node = Node()
        node.startMotion(
            ColorTo(
                1f,
                dungeonpulse.ca.pulse.math.RgbaColor.black(),
                dungeonpulse.ca.pulse.math.RgbaColor.white(),
                includeAlpha = true,
            ),
        )
        node.update(1f)
        assertEquals(1f, node.color.red, 0.01f)
    }
}

class TileMapDrawTest {
    @Test
    fun emptyGidIsSkippedAndSolidFallbackDraws() {
        val region = dungeonpulse.ca.pulse.gfx.TextureRegion(0, 0, 16, 16, 0f, 0f, 1f, 1f)
        val layer = dungeonpulse.ca.pulse.tile.TileLayer("ground", 2, 1, intArrayOf(1, 0))
        val map = dungeonpulse.ca.pulse.tile.TileMap(16f, 16f, listOf(layer), mapOf(1 to region))
        val draw = dungeonpulse.ca.pulse.gfx.RecordingDrawContext()
        map.render(draw, dungeonpulse.ca.pulse.view.Camera(0f, 0f, 32f, 16f))
        assertTrue(draw.commands.any { it.startsWith("rectangle(0.0,0.0,16.0,16.0)") })
        assertFalse(draw.commands.any { it.startsWith("rectangle(16.0,0.0,16.0,16.0)") })
    }
}

class PointLightTest {
    @Test
    fun intensityFallsOffToZeroAtRadius() {
        val light = dungeonpulse.ca.pulse.light.PointLight(10f)
        assertEquals(1f, light.intensityAt(0f, 0f), 0.001f)
        assertEquals(0f, light.intensityAt(10f, 0f), 0.001f)
        assertTrue(light.intensityAt(5f, 0f) in 0.4f..0.6f)
    }
}

class MenuListTest {
    @Test
    fun clickFiresOnReleaseInsideButton() {
        var clicks = 0
        val button = dungeonpulse.ca.pulse.ui.TextButton(width = 80f, height = 24f).also {
            it.onClick = { clicks++ }
        }
        val menu = dungeonpulse.ca.pulse.ui.MenuList()
        menu.addItem(button)
        menu.setPosition(10f, 20f)
        val stage = dungeonpulse.ca.pulse.world.Stage()
        stage.attachMenu(menu)
        assertTrue(stage.handlePointer(dungeonpulse.ca.pulse.input.Pointer(0, 12f, 22f, dungeonpulse.ca.pulse.input.Pointer.Kind.Down)))
        assertTrue(stage.handlePointer(dungeonpulse.ca.pulse.input.Pointer(0, 12f, 22f, dungeonpulse.ca.pulse.input.Pointer.Kind.Up)))
        assertEquals(1, clicks)
    }
}
