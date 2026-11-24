package dungeonpulse.ca.match

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AttackInputControllerTest {
    @Test
    fun quickTapBuffersBrieflyAndHoldFiresContinuously() {
        val input = AttackInputController(bufferWindowSeconds = 0.12f)
        input.onPress()
        input.onRelease()
        input.update(0.05f)
        assertTrue("Buffered tap should still fire within window", input.shouldFireAndConsumeBuffer())
        assertFalse("Consumed tap should not fire twice", input.shouldFireAndConsumeBuffer())

        input.onPress()
        assertTrue(input.shouldFireAndConsumeBuffer())
        assertTrue(input.shouldFireAndConsumeBuffer())
        input.onRelease()
        assertFalse(input.shouldFireAndConsumeBuffer())
    }
}
