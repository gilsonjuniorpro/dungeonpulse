/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.android

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.KeyEvent
import android.view.MotionEvent
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import spacewar.ca.pulse.Pulse
import spacewar.ca.pulse.gfx.OpenGlDrawContext
import spacewar.ca.pulse.input.Pointer

/**
 * GL surface that drives a [Pulse] runtime on the render thread.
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
     * Converts a surface pixel into world space and forwards it to Pulse.
     *
     * @param id pointer id
     * @param x surface X
     * @param y surface Y
     * @param kind event kind
     */
    private fun dispatchPointer(id: Int, x: Float, y: Float, kind: Pointer.Kind): Boolean {
        if (pulse.handleScreenTouch(x, y, id, kind)) return true
        val world = pulse.camera.surfaceToWorld(x, y)
        return pulse.handlePointer(Pointer(id, world.x, world.y, kind))
    }

    /** GLSurfaceView renderer that advances and draws Pulse each frame. Created by [PulseView]; not used directly. */
    private inner class FrameRenderer : Renderer {
        override fun onSurfaceCreated(gl: GL10, config: EGLConfig?) {
            gl.glDisable(GL10.GL_DEPTH_TEST)
            gl.glEnable(GL10.GL_BLEND)
            gl.glBlendFunc(GL10.GL_SRC_ALPHA, GL10.GL_ONE_MINUS_SRC_ALPHA)
            gl.glShadeModel(GL10.GL_FLAT)
            pulse.textures.forgetGpu()
        }

        override fun onSurfaceChanged(gl: GL10, width: Int, height: Int) {
            pulse.resize(width, height)
            applyViewport(gl, width, height)
        }

        override fun onDrawFrame(gl: GL10) {
            val camera = pulse.camera
            gl.glViewport(0, 0, pulse.surfaceWidth, pulse.surfaceHeight)
            gl.glClearColor(0f, 0f, 0f, 1f)
            gl.glClear(GL10.GL_COLOR_BUFFER_BIT)
            applyViewport(gl, pulse.surfaceWidth, pulse.surfaceHeight)
            gl.glMatrixMode(GL10.GL_PROJECTION)
            gl.glLoadIdentity()
            gl.glOrthof(camera.minX, camera.maxX, camera.maxY, camera.minY, -1f, 1f)
            gl.glMatrixMode(GL10.GL_MODELVIEW)
            gl.glLoadIdentity()
            drawContext.gl = gl
            pulse.textures.upload(gl)
            pulse.advance(System.nanoTime())
            pulse.render(drawContext)
        }

        /**
         * Sets the GL viewport to the letterboxed camera rectangle.
         *
         * @param gl GL interface
         * @param surfaceWidth full surface width
         * @param surfaceHeight full surface height
         */
        private fun applyViewport(gl: GL10, surfaceWidth: Int, surfaceHeight: Int) {
            val camera = pulse.camera
            val bottom = surfaceHeight - camera.surfaceY - camera.surfaceHeight
            gl.glViewport(camera.surfaceX, bottom, camera.surfaceWidth, camera.surfaceHeight)
        }
    }
}
