package dungeonpulse.ca.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DebugDiagnosticsTest {
    @Test
    fun gizmoCreationRespectsEnabledAndShowHitboxesFlags() {
        val disabled = DebugDiagnostics(enabled = false, showHitboxes = true)
        assertNull(disabled.createGizmoOrNull(32f, 32f))

        val hidden = DebugDiagnostics(enabled = true, showHitboxes = false)
        assertNull(hidden.createGizmoOrNull(32f, 32f))

        val visible = DebugDiagnostics(enabled = true, showHitboxes = true)
        val gizmo = visible.createGizmoOrNull(32f, 40f)
        assertNotNull(gizmo)
        assertEquals(32f, gizmo!!.width, 0.001f)
        assertEquals(40f, gizmo.height, 0.001f)
    }

    @Test
    fun fpsMeterAndTelemetryFormatReadCurrentMetrics() {
        val diag = DebugDiagnostics(enabled = true)
        var currentFps = 60
        val meter = diag.createFpsMeter { currentFps }
        meter.update(0.016f)
        assertEquals(60, meter.fps)
        assertEquals("FPS:60 ENT:14 ROOM:3", diag.formatTelemetry(meter.fps, 14, 3))
    }
}
