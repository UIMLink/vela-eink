package app.vela.ui.settings.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.vela.BuildConfig
import app.vela.R
import app.vela.ui.dpadHighlight
import app.vela.ui.map.MapViewModel
import app.vela.ui.settings.Hint
import app.vela.ui.settings.PageIntro
import app.vela.ui.settings.SettingsGroup
import app.vela.ui.settings.SettingsScaffold

/**
 * About: the version, what this build is, and where it came from. This fork is a 2D, E-ink-first
 * build: it has no in-app updater (Obtainium or a manual install updates it), no support or
 * donation links, and no release-notes prompt.
 */
@Composable
internal fun AboutSettingsScreen(vm: MapViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    SettingsScaffold(stringResource(R.string.settings_about), onBack) { _ ->
        Spacer(Modifier.height(4.dp))
        PageIntro("Vellum is an approach to a de-googled maps alternative for e-ink devices, and more specifically the Mudita Kompakt.")
        Spacer(Modifier.height(4.dp))
        Hint("A plain 2D map with search and turn-by-turn directions, drawn in black on white for a slow-refresh 4.3 inch panel. It asks for the network and your location, nothing else: no account, no analytics, no update check. Search, place details and routes still come from Google's public web pages, anonymously. The map comes from OpenStreetMap.")
        Spacer(Modifier.height(8.dp))
        SettingsGroup(title = stringResource(R.string.settings_version)) {
            val versionLine = stringResource(R.string.settings_version_line, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
            val versionCopied = stringResource(R.string.settings_version_copied)
            val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
            Text(
                versionLine,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .dpadHighlight()
                    .clickable {
                        clipboard.setText(androidx.compose.ui.text.AnnotatedString(versionLine))
                        android.widget.Toast.makeText(context, versionCopied, android.widget.Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Hint("Updates come from the project's GitHub releases (github.com/UIMLink/vellum), for instance through Obtainium.")
        Spacer(Modifier.height(8.dp))
        SettingsGroup(title = "Source and license") {
            Text(
                "Vellum is a fork of Vela by PimpinPumpkin (github.com/PimpinPumpkin/Vela), released under the GNU General Public License v3. The typeface is Lato (SIL Open Font License), as used in Mudita's MMD design system.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
