package dungeonpulse.ca.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dungeonpulse.ca.R
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.ui.composables.GothicBackdrop
import dungeonpulse.ca.ui.composables.GothicTopBar
import dungeonpulse.ca.ui.composables.TelemetryPill
import dungeonpulse.ca.ui.theme.DungeonColors
import dungeonpulse.ca.ui.theme.DungeonTheme
import dungeonpulse.ca.viewmodel.AchievementsStateController

/** Landscape Compose gallery of all 15 campaign, combat, and mastery achievements. */
class AchievementsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = DungeonRepository(DungeonDatabase.getInstance(this).dungeonDao())
        setContent {
            DungeonTheme {
                AchievementsScreen(repository = repository, onBack = { finish() })
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, AchievementsActivity::class.java)
    }
}

@Composable
internal fun AchievementsScreen(
    repository: DungeonRepository,
    onBack: () -> Unit,
) {
    val controller = remember { AchievementsStateController(repository) }
    val state by controller.state.collectAsState()

    LaunchedEffect(Unit) { controller.load() }

    Box(modifier = Modifier.fillMaxSize()) {
        GothicBackdrop(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            GothicTopBar(
                title = stringResource(R.string.achievements_title),
                onBack = onBack,
                trailing = {
                    TelemetryPill(
                        text = stringResource(R.string.achievements_progress_fmt, state.unlockedCount, state.totalCount),
                        accent = DungeonColors.RuneCyan,
                    )
                },
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.items, key = { it.spec.id.wireId }) { item ->
                    Surface(
                        color = if (item.unlocked) DungeonColors.CarvedBasalt else DungeonColors.DampSlate.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            if (item.unlocked) 1.5.dp else 1.dp,
                            if (item.unlocked) DungeonColors.RuneCyan else DungeonColors.WeatheredAsh,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = item.spec.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (item.unlocked) DungeonColors.RuneCyan else DungeonColors.ParchmentInk,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "+${item.spec.id.creditReward} CR",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DungeonColors.AgedBronze,
                                )
                            }
                            Text(
                                text = item.spec.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DungeonColors.MutedStone,
                            )
                            Text(
                                text = if (item.unlocked) stringResource(R.string.achievements_unlocked) else stringResource(R.string.achievements_locked),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (item.unlocked) DungeonColors.TorchAmber else DungeonColors.WeatheredAsh,
                            )
                        }
                    }
                }
            }
        }
    }
}
