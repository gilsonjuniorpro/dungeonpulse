/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.android

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.view.Window
import android.view.WindowManager
import dungeonpulse.ca.pulse.Pulse
import dungeonpulse.ca.pulse.config.Layout
import dungeonpulse.ca.pulse.screen.GameScreen
import dungeonpulse.ca.pulse.world.Stage

/**
 * Activity host for a Pulse game: window flags, orientation, GL view, and lifecycle.
 *
 * Subclass this, return a runtime from [onBoot], then supply [onStage], [onScreen], or both.
 * Assets load in [onAssets] before the GL surface is created so PNG decode does not
 * hitch the first frames. [onPause] / [onResume] pause the loop; [onDestroy] disposes Pulse.
 * See `app/src/main/java/dungeonpulse/ca/pulse/README.md` for how to use Pulse, benefits,
 * strengths, weaknesses, and the package map.
 *
 * Typical use:
 * ```
 * class SpacewarPulseActivity : PulseActivity() {
 *     override fun onBoot() = Pulse(
 *         PulseSettings(Camera(0f, 0f, 800f, 480f), ResolutionFit.Letterbox(800f, 480f)),
 *     )
 *     override fun onStage() = Stage().also { it += player }
 * }
 * ```
 */
abstract class PulseActivity : Activity() {
    /** Runtime created in [onBoot]. */
    protected lateinit var pulse: Pulse
        private set

    /** GL surface attached as the content view. */
    protected lateinit var view: PulseView
        private set

    /** Builds the runtime (camera, resolution, loop). */
    abstract fun onBoot(): Pulse

    /** Builds the first playable stage, or null when the game is screen-driven. */
    open fun onStage(): Stage? = null

    /** Builds the first [GameScreen], or null when the game is stage-driven. */
    open fun onScreen(): GameScreen? = null

    /** Optional hook to load textures, sounds, and fonts before the GL surface exists. */
    open fun onAssets() {}

    /**
     * Wraps the GL surface in a parent view. Override to overlay Android HUD widgets.
     *
     * @param surface the Pulse GL view
     */
    open fun wrapContent(surface: PulseView): View = surface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        pulse = onBoot()
        if (pulse.settings.isFullscreen) {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        requestedOrientation = when (pulse.settings.layout) {
            Layout.Landscape -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            Layout.Portrait -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        onAssets()
        view = PulseView(this, pulse)
        setContentView(wrapContent(view))
        pulse.stage = onStage()
        onScreen()?.let { pulse.setScreen(it) }
        pulse.start()
    }

    override fun onResume() {
        super.onResume()
        view.onResume()
        pulse.start()
        pulse.screen?.resume()
    }

    override fun onPause() {
        pulse.screen?.pause()
        pulse.pause()
        view.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        pulse.dispose()
        super.onDestroy()
    }
}
