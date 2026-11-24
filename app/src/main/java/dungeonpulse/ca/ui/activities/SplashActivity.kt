package dungeonpulse.ca.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * Landscape entry activity that forwards directly into [StartActivity].
 */
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(this, StartActivity::class.java))
        finish()
    }
}
