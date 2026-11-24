package dungeonpulse.ca.match

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HudToastQueueTest {
    @Test
    fun displaysToastsInFifoOrderAndClearsWhenEmpty() {
        val queue = HudToastQueue()
        queue.push(HudToast(HudToastKind.KeyFound, amount = 1, durationSeconds = 1.0f))
        queue.push(HudToast(HudToastKind.RoomClear, amount = 150, durationSeconds = 1.5f))

        assertEquals(HudToastKind.KeyFound, queue.active?.kind)
        queue.update(1.05f)
        assertEquals(HudToastKind.RoomClear, queue.active?.kind)
        queue.update(1.6f)
        assertNull(queue.active)
    }
}
