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
        PageIntro("Maps is a minimal 2D map and turn-by-turn navigation app made for the Mudita Kompakt's 4.3 in E Ink screen. It is an E-ink fork of Vela, a de-googled alternative to Google Maps: search, directions and voice guidance, drawn in black on white with no animations, no themes and no size options, so it stays sharp and calm on a slow-refresh panel.")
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
        SettingsGroup(title = "This device") {
            val dm = context.resources.displayMetrics
            val mem = android.app.ActivityManager.MemoryInfo().also {
                (context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager).getMemoryInfo(it)
            }
            val soc = if (android.os.Build.VERSION.SDK_INT >= 31) "${android.os.Build.SOC_MANUFACTURER} ${android.os.Build.SOC_MODEL}" else "n/a (below Android 12)"
            val info = listOf(
                "Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}",
                "Android: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})",
                "Chip: ${soc}, hardware ${android.os.Build.HARDWARE}",
                "CPU ABIs: ${android.os.Build.SUPPORTED_ABIS.joinToString(", ")}",
                "Cores: ${Runtime.getRuntime().availableProcessors()}, RAM: ${mem.totalMem / (1024 * 1024)} MB",
                "Screen: ${dm.widthPixels} x ${dm.heightPixels} px at ${dm.densityDpi} dpi (${(dm.widthPixels / dm.density).toInt()} x ${(dm.heightPixels / dm.density).toInt()} dp)",
            ).joinToString("\n")
            val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
            Text(
                info,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .clickable {
                        clipboard.setText(androidx.compose.ui.text.AnnotatedString(info))
                        android.widget.Toast.makeText(context, "Copied", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        Hint("Tap to copy. This is what the app sees on this device.")
        Hint("Updates come from the project's GitHub releases (github.com/UIMLink/vela-eink), for instance through Obtainium.")
        Spacer(Modifier.height(8.dp))
        SettingsGroup(title = "Source and license") {
            Text(
                "This is an E-ink fork of Vela, the de-googled maps client by PimpinPumpkin (github.com/PimpinPumpkin/Vela). Vela's code, map data sources and credits carry over unchanged. GNU General Public License v3. The typeface and the E-ink look follow Mudita's MMD design system (Apache-2.0); Lato is under the SIL Open Font License.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
