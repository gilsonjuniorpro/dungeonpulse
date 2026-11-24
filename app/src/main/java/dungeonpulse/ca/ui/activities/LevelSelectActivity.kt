package dungeonpulse.ca.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dungeonpulse.ca.R
import dungeonpulse.ca.match.PulseDungeonActivity
import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.ui.composables.GothicBackdrop
import dungeonpulse.ca.ui.composables.GothicTopBar
import dungeonpulse.ca.ui.composables.TelemetryPill
import dungeonpulse.ca.ui.composables.biomeDisplayName
import dungeonpulse.ca.ui.theme.DungeonColors
import dungeonpulse.ca.ui.theme.DungeonTheme
import dungeonpulse.ca.viewmodel.LevelNodeUi
import dungeonpulse.ca.viewmodel.LevelSelectStateController
import kotlinx.coroutines.launch

/**
 * Landscape Compose campaign map exposing all 15 vaults across 5 biomes with star totals and
 * Normal / Hard / Insane difficulty selector.
 */
class LevelSelectActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = DungeonRepository(DungeonDatabase.getInstance(this).dungeonDao())
        setContent {
            DungeonTheme {
                LevelSelectScreen(
                    repository = repository,
                    onBack = { finish() },
                    onLaunchVault = { node, heroWireId, difficultyWireId ->
                        startActivity(
                            PulseDungeonActivity.createIntent(
                                context = this,
                                levelId = node.spec.id,
                                heroId = heroWireId,
                                seed = node.spec.seed,
                                difficultyId = difficultyWireId,
                            ),
                        )
                    },
                )
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, LevelSelectActivity::class.java)
    }
}

@Composable
internal fun LevelSelectScreen(
    repository: DungeonRepository,
    onBack: () -> Unit,
    onLaunchVault: (LevelNodeUi, String, String) -> Unit,
) {
    val controller = remember { LevelSelectStateController(repository) }
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { controller.load() }

    Box(modifier = Modifier.fillMaxSize()) {
        GothicBackdrop(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            GothicTopBar(
                title = stringResource(R.string.level_select_title),
                onBack = onBack,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TelemetryPill(stringResource(R.string.armory_stars_fmt, state.totalStars, state.maxStars), DungeonColors.TorchAmber)
                        TelemetryPill(stringResource(R.string.armory_credits_fmt, state.credits), DungeonColors.AgedBronze)
                    }
                },
            )

            // Biome tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (biome in BiomeKind.entries) {
                    val selected = biome == state.selectedBiome
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { controller.selectBiome(biome) },
                        color = if (selected) DungeonColors.CarvedBasalt else DungeonColors.DampSlate.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) DungeonColors.RuneCyan else DungeonColors.WeatheredAsh),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = biomeDisplayName(biome),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) DungeonColors.RuneCyan else DungeonColors.ParchmentInk,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3 level cards for active biome
            val biomeLevels = state.levels.filter { it.spec.biome == state.selectedBiome }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (node in biomeLevels) {
                    VaultLevelCard(
                        node = node,
                        modifier = Modifier.weight(1f),
                        onPlay = {
                            if (node.unlocked) {
                                onLaunchVault(node, state.selectedHero.wireId, state.selectedDifficulty.wireId)
                            }
                        },
                    )
                }
            }

            // Difficulty selector bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (mode in DifficultyMode.entries) {
                        val unlocked = mode.isUnlocked(state.hardInsaneUnlocked)
                        val active = state.selectedDifficulty == mode
                        Surface(
                            modifier = Modifier.clickable(enabled = unlocked) {
                                scope.launch { controller.selectDifficulty(mode) }
                            },
                            color = if (active) DungeonColors.RuneCyan else DungeonColors.DampSlate,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (unlocked) DungeonColors.AgedBronze else DungeonColors.WeatheredAsh),
                        ) {
                            val label = when (mode) {
                                DifficultyMode.Normal -> stringResource(R.string.difficulty_normal)
                                DifficultyMode.Hard -> stringResource(R.string.difficulty_hard)
                                DifficultyMode.Insane -> stringResource(R.string.difficulty_insane)
                            }
                            Text(
                                text = if (unlocked) label else "$label · LOCKED",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = when {
                                    active -> DungeonColors.ObsidianVault
                                    unlocked -> DungeonColors.ParchmentInk
                                    else -> DungeonColors.MutedStone
                                },
                            )
                        }
                    }
                }
                if (!state.hardInsaneUnlocked) {
                    Text(
                        text = stringResource(R.string.difficulty_unlock_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DungeonColors.MutedStone,
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultLevelCard(
    node: LevelNodeUi,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit,
) {
    Surface(
        modifier = modifier,
        color = if (node.unlocked) DungeonColors.DampSlate else DungeonColors.ObsidianVault.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (node.unlocked) DungeonColors.AgedBronze else DungeonColors.WeatheredAsh),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.level_vault_fmt, node.spec.id),
                style = MaterialTheme.typography.titleMedium,
                color = if (node.unlocked) DungeonColors.RuneCyan else DungeonColors.MutedStone,
            )
            Text(
                text = stringResource(R.string.level_stage_fmt, node.spec.stageInBiome),
                style = MaterialTheme.typography.bodyMedium,
                color = DungeonColors.ParchmentInk,
            )
            Text(
                text = "★".repeat(node.bestStars) + "☆".repeat((3 - node.bestStars).coerceAtLeast(0)),
                style = MaterialTheme.typography.titleMedium,
                color = DungeonColors.TorchAmber,
            )
            Text(
                text = stringResource(R.string.level_best_score_fmt, node.bestScore),
                style = MaterialTheme.typography.bodyMedium,
                color = DungeonColors.MutedStone,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onPlay,
                enabled = node.unlocked,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DungeonColors.RuneCyan,
                    contentColor = DungeonColors.ObsidianVault,
                ),
            ) {
                Text(
                    text = if (node.unlocked) stringResource(R.string.action_enter_vault) else stringResource(R.string.level_locked),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}
