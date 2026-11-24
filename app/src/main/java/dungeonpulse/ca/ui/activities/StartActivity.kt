package dungeonpulse.ca.ui.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dungeonpulse.ca.R
import dungeonpulse.ca.gameplay.HeroCatalog
import dungeonpulse.ca.match.PulseDungeonActivity
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.ui.composables.TelemetryPill
import dungeonpulse.ca.ui.theme.DungeonColors
import dungeonpulse.ca.ui.theme.DungeonTheme
import kotlinx.coroutines.launch

/**
 * Brand-first gothic-tech landscape main menu connecting Quick Play, 15-level Campaign, Armory,
 * Daily Challenge, Achievements, Settings, Hero Selector, and How to Play guide.
 */
class StartActivity : ComponentActivity() {
    private var refreshTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = DungeonRepository(DungeonDatabase.getInstance(this).dungeonDao())
        setContent {
            DungeonTheme {
                StartVaultScreen(
                    repository = repository,
                    refreshTick = refreshTick,
                    onEnterVault = { heroId ->
                        startActivity(
                            PulseDungeonActivity.createIntent(
                                context = this,
                                levelId = 1,
                                heroId = heroId.wireId,
                                seed = 2026L,
                            ),
                        )
                    },
                    onOpenCampaign = { startActivity(LevelSelectActivity.createIntent(this)) },
                    onOpenArmory = { startActivity(ArmoryActivity.createIntent(this)) },
                    onOpenDaily = { startActivity(DailyChallengeActivity.createIntent(this)) },
                    onOpenAchievements = { startActivity(AchievementsActivity.createIntent(this)) },
                    onOpenSettings = { startActivity(SettingsActivity.createIntent(this)) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshTick++
    }
}

@Composable
internal fun StartVaultScreen(
    repository: DungeonRepository? = null,
    refreshTick: Int = 0,
    onEnterVault: (HeroId) -> Unit,
    onOpenCampaign: () -> Unit = {},
    onOpenArmory: () -> Unit = {},
    onOpenDaily: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    var selectedHero by remember { mutableStateOf(HeroId.Vanguard) }
    var showHowToPlay by remember { mutableStateOf(false) }
    var credits by remember { mutableIntStateOf(0) }
    var totalStars by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(repository, refreshTick) {
        if (repository != null) {
            val profile = repository.getProfile()
            selectedHero = HeroId.fromWireId(profile.selectedHeroId)
            credits = profile.credits
            totalStars = repository.totalStars()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        VaultCathedralBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Brand crest + live stars/credits telemetry
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DungeonPulseCrest(modifier = Modifier.size(46.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.start_title),
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp),
                            color = DungeonColors.ParchmentInk,
                        )
                        Text(
                            text = stringResource(R.string.start_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DungeonColors.RuneCyan.copy(alpha = 0.85f),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryPill(stringResource(R.string.armory_stars_fmt, totalStars, 45), DungeonColors.TorchAmber)
                    TelemetryPill(stringResource(R.string.armory_credits_fmt, credits), DungeonColors.AgedBronze)
                }
            }

            // Middle: Hero details + CTAs on left, 3-Hero roster on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val spec = HeroCatalog.spec(selectedHero)
                    Surface(
                        color = DungeonColors.DampSlate.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DungeonColors.WeatheredAsh),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = heroName(selectedHero) + " — " + heroRole(selectedHero),
                                style = MaterialTheme.typography.titleMedium,
                                color = DungeonColors.AgedBronze,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = heroDesc(selectedHero),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DungeonColors.ParchmentInk.copy(alpha = 0.90f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatBarMini(stringResource(R.string.stat_hp), spec.maxHp / 140f, DungeonColors.CrimsonThreat, Modifier.weight(1f))
                                StatBarMini(stringResource(R.string.stat_shield), spec.maxShield / 60f, DungeonColors.RuneCyan, Modifier.weight(1f))
                                StatBarMini(stringResource(R.string.stat_speed), spec.moveSpeed / 260f, DungeonColors.TorchAmber, Modifier.weight(1f))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { onEnterVault(selectedHero) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DungeonColors.RuneCyan,
                                contentColor = DungeonColors.ObsidianVault,
                            ),
                        ) {
                            Text(stringResource(R.string.action_enter_vault), style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenCampaign,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, DungeonColors.AgedBronze),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DungeonColors.ParchmentInk,
                                containerColor = DungeonColors.DampSlate.copy(alpha = 0.82f),
                            ),
                        ) {
                            Text(stringResource(R.string.nav_campaign), style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.hero_select_header),
                        style = MaterialTheme.typography.labelLarge,
                        color = DungeonColors.MutedStone,
                    )
                    for (heroId in HeroId.entries) {
                        HeroRosterCard(
                            heroId = heroId,
                            selected = heroId == selectedHero,
                            onSelect = {
                                selectedHero = heroId
                                if (repository != null) {
                                    scope.launch { repository.selectHero(heroId) }
                                }
                            },
                        )
                    }
                }
            }

            // Bottom meta navigation strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetaNavButton(stringResource(R.string.nav_armory), Modifier.weight(1f), onOpenArmory)
                MetaNavButton(stringResource(R.string.nav_daily), Modifier.weight(1f), onOpenDaily)
                MetaNavButton(stringResource(R.string.nav_achievements), Modifier.weight(1f), onOpenAchievements)
                MetaNavButton(stringResource(R.string.nav_settings), Modifier.weight(1f), onOpenSettings)
                MetaNavButton(stringResource(R.string.action_how_to_play), Modifier.weight(1.1f)) { showHowToPlay = true }
            }
        }

        if (showHowToPlay) {
            HowToPlayOverlay(onDismiss = { showHowToPlay = false })
        }
    }
}

@Composable
private fun MetaNavButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = DungeonColors.DampSlate.copy(alpha = 0.84f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, DungeonColors.WeatheredAsh),
    ) {
        Box(modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                color = DungeonColors.ParchmentInk,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HeroRosterCard(
    heroId: HeroId,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val borderColor = if (selected) DungeonColors.RuneCyan else DungeonColors.WeatheredAsh
    val bgColor = if (selected) {
        DungeonColors.CarvedBasalt.copy(alpha = 0.94f)
    } else {
        DungeonColors.DampSlate.copy(alpha = 0.80f)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroPortraitBadge(heroId = heroId, modifier = Modifier.size(42.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = heroName(heroId),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) DungeonColors.RuneCyan else DungeonColors.ParchmentInk,
                )
                Text(
                    text = heroRole(heroId),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = DungeonColors.MutedStone,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun HowToPlayOverlay(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD806090E))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f),
            color = DungeonColors.DampSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, DungeonColors.AgedBronze),
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.how_to_play_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DungeonColors.RuneCyan,
                    )
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DungeonColors.RuneCyan,
                            contentColor = DungeonColors.ObsidianVault,
                        ),
                    ) {
                        Text(stringResource(R.string.action_got_it), style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GuideCard(stringResource(R.string.htp_controls_title), stringResource(R.string.htp_controls_body), DungeonColors.RuneCyan, Modifier.weight(1f))
                    GuideCard(stringResource(R.string.htp_goal_title), stringResource(R.string.htp_goal_body), DungeonColors.AgedBronze, Modifier.weight(1f))
                    GuideCard(stringResource(R.string.htp_heroes_title), stringResource(R.string.htp_heroes_body), DungeonColors.TorchAmber, Modifier.weight(1f))
                    GuideCard(stringResource(R.string.htp_tips_title), stringResource(R.string.htp_tips_body), DungeonColors.CrimsonThreat, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GuideCard(
    title: String,
    body: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = 196.dp),
        color = DungeonColors.CarvedBasalt,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = accent, maxLines = 1)
            Spacer(modifier = Modifier.height(5.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, lineHeight = 15.sp), color = DungeonColors.ParchmentInk)
        }
    }
}

@Composable
private fun StatBarMini(
    label: String,
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DungeonColors.MutedStone)
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(DungeonColors.ObsidianVault, RoundedCornerShape(3.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.08f, 1f))
                    .fillMaxHeight()
                    .background(color, RoundedCornerShape(3.dp)),
            )
        }
    }
}

@Composable
private fun DungeonPulseCrest(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.46f
        val outer = Path().apply {
            moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close()
        }
        drawPath(outer, DungeonColors.DampSlate)
        drawPath(outer, DungeonColors.AgedBronze, style = Stroke(width = 4f))
        val inner = Path().apply {
            moveTo(cx, cy - r * 0.62f); lineTo(cx + r * 0.62f, cy); lineTo(cx, cy + r * 0.62f); lineTo(cx - r * 0.62f, cy); close()
        }
        drawPath(inner, DungeonColors.RuneCyan.copy(alpha = 0.28f))
        drawPath(inner, DungeonColors.RuneCyan, style = Stroke(width = 3f))
        drawCircle(DungeonColors.RuneCyan, radius = r * 0.16f, center = Offset(cx, cy))
    }
}

@Composable
private fun HeroPortraitBadge(heroId: HeroId, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(color = DungeonColors.ObsidianVault, cornerRadius = CornerRadius(10f, 10f))
        val accent = when (heroId) {
            HeroId.Vanguard -> DungeonColors.AgedBronze
            HeroId.Shadow -> Color(0xFF48F0B4)
            HeroId.Arcane -> DungeonColors.RuneCyan
        }
        drawRoundRect(color = accent.copy(alpha = 0.65f), cornerRadius = CornerRadius(10f, 10f), style = Stroke(width = 2.5f))
        when (heroId) {
            HeroId.Vanguard -> {
                drawRoundRect(DungeonColors.CarvedBasalt, Offset(w * 0.22f, h * 0.22f), Size(w * 0.36f, h * 0.56f), CornerRadius(6f, 6f))
                drawLine(DungeonColors.ParchmentInk, Offset(w * 0.68f, h * 0.78f), Offset(w * 0.80f, h * 0.20f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawCircle(DungeonColors.RuneCyan, radius = w * 0.08f, center = Offset(w * 0.40f, h * 0.48f))
            }
            HeroId.Shadow -> {
                drawLine(accent, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.76f, h * 0.24f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(DungeonColors.ParchmentInk, Offset(w * 0.76f, h * 0.76f), Offset(w * 0.24f, h * 0.24f), strokeWidth = 5f, cap = StrokeCap.Round)
            }
            HeroId.Arcane -> {
                val crystal = Path().apply {
                    moveTo(w * 0.5f, h * 0.16f); lineTo(w * 0.76f, h * 0.5f); lineTo(w * 0.5f, h * 0.84f); lineTo(w * 0.24f, h * 0.5f); close()
                }
                drawPath(crystal, DungeonColors.RuneCyan.copy(alpha = 0.35f))
                drawPath(crystal, DungeonColors.RuneCyan, style = Stroke(width = 3.5f))
                drawCircle(Color.White, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.5f))
            }
        }
    }
}

@Composable
private fun VaultCathedralBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1D2A38), Color(0xFF111822), Color(0xFF0A0E14)),
                center = Offset(w * 0.52f, h * 0.42f),
                radius = w * 0.75f,
            ),
        )
        val archColor = Color(0xFF243242)
        for (i in 1..4) {
            val insetX = w * (0.06f * i)
            val insetY = h * (0.07f * i)
            drawRoundRect(
                color = archColor.copy(alpha = 0.45f - i * 0.07f),
                topLeft = Offset(insetX, insetY),
                size = Size(w - insetX * 2f, h - insetY * 1.4f),
                cornerRadius = CornerRadius(32f, 32f),
                style = Stroke(width = 6f - i),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x55F2A65A), Color.Transparent), Offset(w * 0.12f, h * 0.28f), h * 0.42f),
            radius = h * 0.42f,
            center = Offset(w * 0.12f, h * 0.28f),
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x55F2A65A), Color.Transparent), Offset(w * 0.88f, h * 0.28f), h * 0.42f),
            radius = h * 0.42f,
            center = Offset(w * 0.88f, h * 0.28f),
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x4438E8D6), Color.Transparent), Offset(w * 0.50f, h * 0.86f), w * 0.34f),
            radius = w * 0.34f,
            center = Offset(w * 0.50f, h * 0.86f),
        )
    }
}

@Composable
private fun heroName(id: HeroId): String = when (id) {
    HeroId.Vanguard -> stringResource(R.string.hero_vanguard_name)
    HeroId.Shadow -> stringResource(R.string.hero_shadow_name)
    HeroId.Arcane -> stringResource(R.string.hero_arcane_name)
}

@Composable
private fun heroRole(id: HeroId): String = when (id) {
    HeroId.Vanguard -> stringResource(R.string.hero_vanguard_role)
    HeroId.Shadow -> stringResource(R.string.hero_shadow_role)
    HeroId.Arcane -> stringResource(R.string.hero_arcane_role)
}

@Composable
private fun heroDesc(id: HeroId): String = when (id) {
    HeroId.Vanguard -> stringResource(R.string.hero_vanguard_desc)
    HeroId.Shadow -> stringResource(R.string.hero_shadow_desc)
    HeroId.Arcane -> stringResource(R.string.hero_arcane_desc)
}
