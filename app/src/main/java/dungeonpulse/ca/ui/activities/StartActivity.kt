package dungeonpulse.ca.ui.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dungeonpulse.ca.R
import dungeonpulse.ca.match.PulseDungeonActivity
import dungeonpulse.ca.ui.theme.DungeonColors
import dungeonpulse.ca.ui.theme.DungeonTheme

/**
 * Main menu host activity built with Jetpack Compose in landscape orientation.
 */
class StartActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DungeonTheme {
                StartShellContent(
                    onEnterVault = {
                        startActivity(PulseDungeonActivity.createIntent(this))
                    },
                )
            }
        }
    }
}

@Composable
internal fun StartShellContent(onEnterVault: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        DungeonColors.CarvedBasalt,
                        DungeonColors.ObsidianVault,
                    ),
                ),
            )
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = DungeonColors.DampSlate.copy(alpha = 0.92f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, DungeonColors.AgedBronze),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 48.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.start_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = DungeonColors.ParchmentInk,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.start_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DungeonColors.MutedStone,
                )
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = onEnterVault,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DungeonColors.RuneCyan,
                        contentColor = DungeonColors.ObsidianVault,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_enter_vault),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
