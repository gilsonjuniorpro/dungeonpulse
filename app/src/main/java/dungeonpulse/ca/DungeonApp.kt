package dungeonpulse.ca

import android.app.Application

/**
 * Application entry point for Dungeon Pulse.
 *
 * Keeps startup lightweight so `SplashActivity` and `PulseDungeonActivity` boot without hitching.
 */
class DungeonApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        /** Active application instance once [onCreate] has completed. */
        lateinit var instance: DungeonApp
            private set

        /** Canonical application ID and package root. */
        const val APP_ID: String = "dungeonpulse.ca"
    }
}
