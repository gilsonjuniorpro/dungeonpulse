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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.match.PulseDungeonActivity
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.ui.composables.GothicBackdrop
import dungeonpulse.ca.ui.composables.GothicTopBar
import dungeonpulse.ca.ui.composables.TelemetryPill
import dungeonpulse.ca.ui.composables.biomeDisplayName
import dungeonpulse.ca.ui.theme.DungeonColors
import dungeonpulse.ca.ui.theme.DungeonTheme
import dungeonpulse.ca.viewmodel.DailyChallengeStateController
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Landscape Compose Daily Challenge hub showing today's deterministic date seed, active mutator,
 * and past daily attempt leaderboard.
 */
class DailyChallengeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = DungeonRepository(DungeonDatabase.getInstance(this).dungeonDao())
        val todayKey = LocalDate.now(ZoneOffset.UTC).toString()
        setContent {
            DungeonTheme {
                DailyChallengeScreen(
                    repository = repository,
                    dateKey = todayKey,
                    onBack = { finish() },
                    onStartDaily = { spec ->
                        val levelId = CampaignCatalog.levelsForBiome(spec.biome).first().id
                        startActivity(
                            PulseDungeonActivity.createIntent(
                                context = this,
                                levelId = levelId,
                                heroId = spec.featuredHero.wireId,
                                seed = spec.seed,
                                difficultyId = "normal",
                                dailyDateKey = spec.dateKey,
                                mutatorId = spec.mutator.wireId,
                            ),
                        )
                    },
                )
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, DailyChallengeActivity::class.java)
    }
}

@Composable
internal fun DailyChallengeScreen(
    repository: DungeonRepository,
    dateKey: String,
    onBack: () -> Unit,
    onStartDaily: (dungeonpulse.ca.gameplay.DailyChallengeSpec) -> Unit,
) {
    val controller = remember(dateKey) { DailyChallengeStateController(repository, dateKey) }
    val state by controller.state.collectAsState()

    LaunchedEffect(dateKey) { controller.load() }

    val spec = state.todaySpec
    val level = CampaignCatalog.levelsForBiome(spec.biome).first()
    val clearedToday = state.todayAttempt?.completed == true

    Box(modifier = Modifier.fillMaxSize()) {
        GothicBackdrop(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            GothicTopBar(
                title = stringResource(R.string.daily_title),
                onBack = onBack,
                trailing = {
                    TelemetryPill(
                        text = if (clearedToday) stringResource(R.string.daily_completed) else stringResource(R.string.daily_not_completed),
                        accent = if (clearedToday) DungeonColors.RuneCyan else DungeonColors.TorchAmber,
                    )
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Left: Today's Daily Seed & Mutator card
                Surface(
                    modifier = Modifier.weight(1.1f),
                    color = DungeonColors.DampSlate,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, DungeonColors.AgedBronze),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.daily_date_fmt, spec.dateKey),
                            style = MaterialTheme.typography.labelLarge,
                            color = DungeonColors.RuneCyan,
                        )
                        Text(
                            text = "${stringResource(R.string.level_vault_fmt, level.id)} · ${biomeDisplayName(level.biome)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DungeonColors.ParchmentInk,
                        )
                        Surface(
                            color = DungeonColors.CarvedBasalt,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, DungeonColors.TorchAmber.copy(alpha = 0.7f)),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${stringResource(R.string.daily_mutator_header)}: ${spec.mutator.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DungeonColors.TorchAmber,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = spec.mutator.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DungeonColors.ParchmentInk,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Button(
                            onClick = { onStartDaily(spec) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DungeonColors.RuneCyan,
                                contentColor = DungeonColors.ObsidianVault,
                            ),
                        ) {
                            Text(stringResource(R.string.daily_launch), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Right: Recent Daily Attempts
                Surface(
                    modifier = Modifier.weight(0.9f),
                    color = DungeonColors.DampSlate,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DungeonColors.WeatheredAsh),
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.daily_history_header),
                            style = MaterialTheme.typography.labelLarge,
                            color = DungeonColors.MutedStone,
                        )
                        if (state.recentAttempts.isEmpty()) {
                            Text(
                                text = stringResource(R.string.daily_history_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DungeonColors.ParchmentInk.copy(alpha = 0.8f),
                            )
                        } else {
                            for (attempt in state.recentAttempts) {
                                Surface(
                                    color = DungeonColors.CarvedBasalt,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(attempt.dateKey, style = MaterialTheme.typography.labelLarge, color = DungeonColors.ParchmentInk)
                                        Text(
                                            text = "${attempt.bestScore} pts",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (attempt.completed) DungeonColors.RuneCyan else DungeonColors.MutedStone,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
