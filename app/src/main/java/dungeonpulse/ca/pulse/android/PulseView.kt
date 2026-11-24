/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.android

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.view.KeyEvent
import android.view.MotionEvent
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import dungeonpulse.ca.pulse.Pulse
import dungeonpulse.ca.pulse.gfx.OpenGlDrawContext
import dungeonpulse.ca.pulse.input.Pointer

/**
 * GL surface that drives a [Pulse] runtime on the render thread (OpenGL ES 2.0).
 *
 * [PulseActivity] creates this for you. Touches go to [Pulse.handleScreenTouch] first, then
 * world-space [Pulse.handlePointer]. Hardware keys and mouse-wheel scroll hit [Pulse.input].
 *
 * @param context Android context
 * @param pulse runtime to tick and draw
 */
class PulseView(
    context: Context,
    val pulse: Pulse,
) : GLSurfaceView(context) {
    private val drawContext = OpenGlDrawContext()

    init {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(8, 8, 8, 8, 0, 0)
        setRenderer(FrameRenderer())
        renderMode = RENDERMODE_CONTINUOUSLY
        isFocusable = true
        isFocusableInTouchMode = true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val kind = when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> Pointer.Kind.Down
            MotionEvent.ACTION_MOVE -> Pointer.Kind.Move
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> Pointer.Kind.Up
            else -> Pointer.Kind.Cancel
        }
        var handled = false
        if (kind == Pointer.Kind.Move) {
            for (index in 0 until event.pointerCount) {
                handled = dispatchPointer(event.getPointerId(index), event.getX(index), event.getY(index), kind) || handled
            }
        } else {
            val index = event.actionIndex
            handled = dispatchPointer(event.getPointerId(index), event.getX(index), event.getY(index), kind)
        }
        return handled || super.onTouchEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val typed = event.unicodeChar.toChar()
        if (pulse.handleKey(keyCode, true, typed)) return true
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (pulse.handleKey(keyCode, false)) return true
        return super.onKeyUp(keyCode, event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_SCROLL) {
            val amountX = event.getAxisValue(MotionEvent.AXIS_HSCROLL)
            val amountY = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
            if (pulse.handleScroll(amountX, -amountY)) return true
        }
        return super.onGenericMotionEvent(event)
    }

    /**
     * Forwards a surface-pixel touch to Pulse.
     *
     * [Pulse.handleScreenTouch] and [dungeonpulse.ca.pulse.screen.GameScreen] keep surface pixels.
     * Overlay and [Pulse.stage] are hit-tested in camera world units.
     *
     * @param id pointer id
     * @param x surface X
     * @param y surface Y
     * @param kind event kind
     */
    private fun dispatchPointer(id: Int, x: Float, y: Float, kind: Pointer.Kind): Boolean {
        if (pulse.handleScreenTouch(x, y, id, kind)) return true
        return pulse.handlePointer(Pointer(id, x, y, kind))
    }

    /** GLSurfaceView renderer that advances and draws Pulse each frame. */
    private inner class FrameRenderer : Renderer {
        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            GLES20.glDisable(GLES20.GL_DEPTH_TEST)
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            pulse.textures.forgetGpu()
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            pulse.resize(width, height)
            applyViewport()
        }

        override fun onDrawFrame(gl: GL10?) {
            applyViewport()
            GLES20.glClearColor(0f, 0f, 0f, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            pulse.textures.upload()
            pulse.advance(System.nanoTime())
            drawContext.beginFrame(pulse.camera)
            pulse.render(drawContext)
            drawContext.endFrame()
        }

        private fun applyViewport() {
            val camera = pulse.camera
            val bottom = pulse.surfaceHeight - camera.surfaceY - camera.surfaceHeight
            GLES20.glViewport(camera.surfaceX, bottom.coerceAtLeast(0), camera.surfaceWidth, camera.surfaceHeight)
        }
    }
}
