package dungeonpulse.ca.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import dungeonpulse.ca.R
import dungeonpulse.ca.ui.composables.GothicBackdrop
import dungeonpulse.ca.ui.composables.GothicTopBar
import dungeonpulse.ca.ui.theme.DungeonColors
import dungeonpulse.ca.ui.theme.DungeonTheme
import dungeonpulse.ca.util.SettingsStore
import dungeonpulse.ca.viewmodel.SettingsStateController

/** Landscape Compose Settings screen for audio buses, haptics, minimap, and app locale. */
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SettingsStore(this)
        setContent {
            DungeonTheme {
                SettingsScreen(
                    store = store,
                    onBack = { finish() },
                    onApplyLocale = { tag ->
                        val list = if (tag == "system") {
                            LocaleListCompat.getEmptyLocaleList()
                        } else {
                            LocaleListCompat.forLanguageTags(tag)
                        }
                        AppCompatDelegate.setApplicationLocales(list)
                    },
                )
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, SettingsActivity::class.java)
    }
}

@Composable
internal fun SettingsScreen(
    store: SettingsStore,
    onBack: () -> Unit,
    onApplyLocale: (String) -> Unit,
) {
    val controller = remember { SettingsStateController(store) }
    val state by controller.state.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        GothicBackdrop(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            GothicTopBar(title = stringResource(R.string.settings_title), onBack = onBack)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Left: Audio Volume Sliders
                Surface(
                    modifier = Modifier.weight(1f),
                    color = DungeonColors.DampSlate,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DungeonColors.AgedBronze),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VolumeSliderRow(
                            label = stringResource(R.string.settings_master_vol),
                            value = state.masterVolume,
                            onChange = { v -> controller.update { it.copy(masterVolume = v) } },
                        )
                        VolumeSliderRow(
                            label = stringResource(R.string.settings_sfx_vol),
                            value = state.sfxVolume,
                            onChange = { v -> controller.update { it.copy(sfxVolume = v) } },
                        )
                        VolumeSliderRow(
                            label = stringResource(R.string.settings_music_vol),
                            value = state.musicVolume,
                            onChange = { v -> controller.update { it.copy(musicVolume = v) } },
                        )
                    }
                }

                // Right: Toggles + Language Picker
                Surface(
                    modifier = Modifier.weight(1f),
                    color = DungeonColors.DampSlate,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DungeonColors.WeatheredAsh),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ToggleRow(
                            label = stringResource(R.string.settings_haptics),
                            checked = state.hapticsEnabled,
                            onCheckedChange = { c -> controller.update { it.copy(hapticsEnabled = c) } },
                        )
                        ToggleRow(
                            label = stringResource(R.string.settings_minimap),
                            checked = state.showMinimap,
                            onCheckedChange = { c -> controller.update { it.copy(showMinimap = c) } },
                        )

                        Text(
                            text = stringResource(R.string.settings_language),
                            style = MaterialTheme.typography.titleMedium,
                            color = DungeonColors.ParchmentInk,
                        )
                        val locales = listOf("system" to "AUTO", "en" to "EN", "pt-BR" to "PT-BR", "es" to "ES", "fr" to "FR")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for ((tag, label) in locales) {
                                val selected = state.localeTag == tag
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            controller.update { it.copy(localeTag = tag) }
                                            onApplyLocale(tag)
                                        },
                                    color = if (selected) DungeonColors.RuneCyan else DungeonColors.CarvedBasalt,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selected) DungeonColors.RuneCyan else DungeonColors.AgedBronze),
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) DungeonColors.ObsidianVault else DungeonColors.ParchmentInk,
                                            maxLines = 1,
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

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = DungeonColors.ParchmentInk)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = DungeonColors.RuneCyan)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = DungeonColors.RuneCyan,
                activeTrackColor = DungeonColors.RuneCyan,
                inactiveTrackColor = DungeonColors.ObsidianVault,
            ),
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = DungeonColors.ParchmentInk)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DungeonColors.ObsidianVault,
                checkedTrackColor = DungeonColors.RuneCyan,
            ),
        )
    }
}
