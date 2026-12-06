package app.vela.ui.settings.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import app.vela.ui.ew.FilledTonalButton
import app.vela.ui.ew.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vela.R
import app.vela.core.voice.VoiceEngine
import app.vela.ui.map.MapViewModel
import app.vela.ui.settings.CollapsibleSectionTitle
import app.vela.ui.settings.GroupDivider
import app.vela.ui.settings.Hint
import app.vela.ui.settings.SelectableRow
import app.vela.ui.settings.SettingsGroup
import app.vela.ui.settings.SettingsScaffold
import app.vela.ui.settings.ToggleRow
import app.vela.ui.settings.settingsAnchor
import app.vela.ui.dpadFieldEscape // D-pad-only operation (docs/dpad.md)
import app.vela.ui.dpadHighlight
import app.vela.ui.dpadRowSibling
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Voice sub-screen: one voice and no options. Guidance speaks with the phone's own voice until the
 *  Vela voice is downloaded, then with that. Turning the voice on or off is the speaker button in
 *  navigation. */
@Composable
internal fun VoiceSettingsScreen(vm: MapViewModel, onBack: () -> Unit, @Suppress("UNUSED_PARAMETER") openLibrary: Boolean = false) {
    val state by vm.state.collectAsStateWithLifecycle()
    SettingsScaffold(stringResource(R.string.settings_voice), onBack) { _ ->
        Spacer(Modifier.height(4.dp))
        Hint("Spoken turn-by-turn directions. Until you download the Vela voice, Vellum uses your phone's own voice. The speaker button in navigation turns the voice on or off.")
        Spacer(Modifier.height(12.dp))
        val velaId = vm.defaultVoiceId()
        val vela = vm.voiceCatalog().firstOrNull { it.id == velaId }
        val downloadingId = state.voiceDownloadingId
        if (downloadingId != null) {
            val pct = state.voiceDownloadPct ?: 0f
            if (state.voiceInstalling) {
                Text(stringResource(R.string.settings_voice_search_installing), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                app.vela.ui.VelaProgressBar(null)
            } else {
                Text(
                    stringResource(R.string.settings_voice_downloading, vela?.displayName ?: stringResource(R.string.settings_voice_fallback_name), (pct * 100).toInt()),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(6.dp))
                app.vela.ui.VelaProgressBar(pct)
                androidx.compose.material3.TextButton(
                    onClick = { vm.cancelVoiceDownload() },
                    modifier = Modifier.dpadHighlight(androidx.compose.foundation.shape.CircleShape),
                ) { Text(stringResource(R.string.settings_cancel)) }
            }
        } else if (velaId in state.installedVoiceIds) {
            Text("The Vela voice is installed and in use.", style = MaterialTheme.typography.bodyLarge)
        } else if (vela != null) {
            app.vela.ui.ew.Button(
                onClick = { vm.downloadVoice(velaId) },
                modifier = Modifier.fillMaxWidth().dpadHighlight(androidx.compose.foundation.shape.RoundedCornerShape(24.dp)),
            ) { Text(stringResource(R.string.settings_voice_install_vela, vela.sizeMb)) }
            Hint(stringResource(R.string.settings_voice_install_vela_hint))
        }
        Spacer(Modifier.height(24.dp))
    }
}
