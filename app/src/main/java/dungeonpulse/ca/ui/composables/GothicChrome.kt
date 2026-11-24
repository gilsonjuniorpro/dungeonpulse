package dungeonpulse.ca.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dungeonpulse.ca.R
import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.ui.theme.DungeonColors

/** Subtle dark obsidian-to-slate radial vault backdrop shared by secondary meta screens. */
@Composable
fun GothicBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1A2533), Color(0xFF101620), Color(0xFF0A0E14)),
                center = Offset(size.width * 0.5f, size.height * 0.35f),
                radius = size.maxDimension * 0.72f,
            ),
        )
    }
}

/** Consistent top header with Back button, gothic title, and optional right-side badges. */
@Composable
fun GothicTopBar(
    title: String,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, DungeonColors.AgedBronze),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DungeonColors.ParchmentInk,
                    containerColor = DungeonColors.DampSlate.copy(alpha = 0.85f),
                ),
            ) {
                Text(stringResource(R.string.action_back), style = MaterialTheme.typography.labelLarge)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DungeonColors.ParchmentInk,
            )
        }
        trailing()
    }
}

/** Compact gothic pill displaying credits or star totals. */
@Composable
fun TelemetryPill(text: String, accent: Color = DungeonColors.AgedBronze) {
    Surface(
        color = DungeonColors.DampSlate,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = accent,
        )
    }
}

/** Returns localized display name for [biome]. */
@Composable
fun biomeDisplayName(biome: BiomeKind): String = when (biome) {
    BiomeKind.Crypt -> stringResource(R.string.biome_crypt)
    BiomeKind.Fungal -> stringResource(R.string.biome_fungal)
    BiomeKind.Forge -> stringResource(R.string.biome_forge)
    BiomeKind.IceCatacombs -> stringResource(R.string.biome_ice)
    BiomeKind.VoidVault -> stringResource(R.string.biome_void)
}
