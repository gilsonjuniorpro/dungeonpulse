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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dungeonpulse.ca.R
import dungeonpulse.ca.gameplay.UpgradeCatalog
import dungeonpulse.ca.gameplay.UpgradeKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.ui.composables.GothicBackdrop
import dungeonpulse.ca.ui.composables.GothicTopBar
import dungeonpulse.ca.ui.composables.TelemetryPill
import dungeonpulse.ca.ui.theme.DungeonColors
import dungeonpulse.ca.ui.theme.DungeonTheme
import dungeonpulse.ca.viewmodel.ArmoryStateController
import kotlinx.coroutines.launch

/**
 * Landscape Compose Armory for upgrading hero stats with Vault Credits and equipping skins.
 */
class ArmoryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = DungeonRepository(DungeonDatabase.getInstance(this).dungeonDao())
        setContent {
            DungeonTheme {
                ArmoryScreen(repository = repository, onBack = { finish() })
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, ArmoryActivity::class.java)
    }
}

@Composable
internal fun ArmoryScreen(
    repository: DungeonRepository,
    onBack: () -> Unit,
) {
    val controller = remember { ArmoryStateController(repository) }
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { controller.load() }

    Box(modifier = Modifier.fillMaxSize()) {
        GothicBackdrop(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            GothicTopBar(
                title = stringResource(R.string.armory_title),
                onBack = onBack,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TelemetryPill(stringResource(R.string.armory_stars_fmt, state.totalStars, 45), DungeonColors.TorchAmber)
                        TelemetryPill(stringResource(R.string.armory_credits_fmt, state.credits), DungeonColors.AgedBronze)
                    }
                },
            )

            // Hero tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (hero in HeroId.entries) {
                    val selected = hero == state.selectedHero
                    val name = when (hero) {
                        HeroId.Vanguard -> stringResource(R.string.hero_vanguard_name)
                        HeroId.Shadow -> stringResource(R.string.hero_shadow_name)
                        HeroId.Arcane -> stringResource(R.string.hero_arcane_name)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { scope.launch { controller.selectHero(hero) } },
                        color = if (selected) DungeonColors.CarvedBasalt else DungeonColors.DampSlate,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) DungeonColors.RuneCyan else DungeonColors.WeatheredAsh),
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) DungeonColors.RuneCyan else DungeonColors.ParchmentInk,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Left column: 5 permanent upgrades
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.armory_upgrades_header),
                        style = MaterialTheme.typography.labelLarge,
                        color = DungeonColors.MutedStone,
                    )
                    for (kind in UpgradeKind.entries) {
                        val rank = state.upgradeRanks[kind] ?: 0
                        val cost = UpgradeCatalog.nextCost(kind, rank)
                        val label = when (kind) {
                            UpgradeKind.Vitality -> stringResource(R.string.upgrade_vitality)
                            UpgradeKind.Power -> stringResource(R.string.upgrade_power)
                            UpgradeKind.Swiftness -> stringResource(R.string.upgrade_swiftness)
                            UpgradeKind.Haste -> stringResource(R.string.upgrade_haste)
                            UpgradeKind.Shield -> stringResource(R.string.upgrade_shield)
                        }
                        Surface(
                            color = DungeonColors.DampSlate,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DungeonColors.WeatheredAsh),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(label, style = MaterialTheme.typography.titleMedium, color = DungeonColors.ParchmentInk)
                                    Text(
                                        stringResource(R.string.armory_rank_fmt, rank, UpgradeCatalog.MAX_RANK),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DungeonColors.RuneCyan,
                                    )
                                }
                                Button(
                                    onClick = { scope.launch { controller.buyUpgrade(kind) } },
                                    enabled = cost != null && state.credits >= cost,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DungeonColors.RuneCyan,
                                        contentColor = DungeonColors.ObsidianVault,
                                    ),
                                ) {
                                    Text(
                                        text = if (cost != null) stringResource(R.string.armory_buy_fmt, cost) else stringResource(R.string.armory_maxed),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }

                // Right column: 3 hero skins
                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.armory_skins_header),
                        style = MaterialTheme.typography.labelLarge,
                        color = DungeonColors.MutedStone,
                    )
                    for (skin in state.skins) {
                        val owned = skin.id in state.unlockedSkinIds
                        val equipped = skin.id == state.equippedSkinId
                        val canUnlock = owned || (state.credits >= skin.creditCost && state.totalStars >= skin.requiredTotalStars)
                        Surface(
                            color = if (equipped) DungeonColors.CarvedBasalt else DungeonColors.DampSlate,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) DungeonColors.RuneCyan else DungeonColors.AgedBronze),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(skin.displayName, style = MaterialTheme.typography.titleMedium, color = DungeonColors.ParchmentInk)
                                Button(
                                    onClick = { scope.launch { controller.buyOrEquipSkin(skin.id) } },
                                    enabled = !equipped && canUnlock,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (equipped) DungeonColors.AgedBronze else DungeonColors.RuneCyan,
                                        contentColor = DungeonColors.ObsidianVault,
                                    ),
                                ) {
                                    val btnText = when {
                                        equipped -> stringResource(R.string.armory_equipped)
                                        owned -> stringResource(R.string.armory_equip)
                                        skin.requiredTotalStars > 0 -> stringResource(R.string.armory_need_stars_fmt, skin.requiredTotalStars)
                                        else -> stringResource(R.string.armory_buy_fmt, skin.creditCost)
                                    }
                                    Text(btnText, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
