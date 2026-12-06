package app.vela.ui.settings.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vela.R
import app.vela.ui.Units
import app.vela.ui.map.MapViewModel
import app.vela.ui.settings.GroupDivider
import app.vela.ui.settings.Hint
import app.vela.ui.settings.SelectableRow
import app.vela.ui.settings.SettingsGroup
import app.vela.ui.settings.SettingsScaffold
import app.vela.ui.settings.SubHead
import app.vela.ui.settings.ToggleRow
import app.vela.ui.dpadHighlight // D-pad-only operation (docs/dpad.md)
import app.vela.ui.dpadRowSibling
import app.vela.ui.theme.AppTheme
import app.vela.ui.theme.ThemeMode

/** Appearance sub-screen: theme, interface size, map colors, Material You, units, language. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun AppearanceSettingsScreen(vm: MapViewModel, onBack: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    SettingsScaffold(stringResource(R.string.settings_appearance), onBack) { topRow ->
        Spacer(Modifier.height(4.dp))

        // E Ink screens: one ink on white, the E-ink map look, no glides.
        Spacer(Modifier.height(8.dp))
        SettingsGroup {
            ToggleRow(
                label = stringResource(R.string.settings_eink_mode),
                checked = app.vela.ui.EinkMode.on.value,
                onCheckedChange = { app.vela.ui.EinkMode.set(context, it) },
                hint = stringResource(R.string.settings_eink_mode_hint),
                // The top focusable row: Back routes its DOWN here, UP from here goes back to Back.
                switchModifier = topRow,
            )
        }

        Spacer(Modifier.height(8.dp))
        // Interface size: scales every control and sheet (not the map) - for car/tablet
        // screens where buttons run small (user 2026-07-11). Numeric labels, no i18n needed.
        SettingsGroup(title = stringResource(R.string.settings_ui_scale)) {
            androidx.compose.foundation.layout.Column(Modifier.padding(horizontal = 16.dp)) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val scaleFocus = remember { List(4) { FocusRequester() } }
                    listOf(0.9f, 1.0f, 1.15f, 1.3f).forEachIndexed { i, f ->
                        FilterChip(
                            selected = kotlin.math.abs(app.vela.ui.UiScale.factor.value - f) < 0.01f,
                            onClick = { app.vela.ui.UiScale.set(context, f) },
                            label = { Text("${(f * 100).toInt()}%") },
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier
                                .dpadHighlight(androidx.compose.foundation.shape.CircleShape)
                                .dpadRowSibling(scaleFocus, i),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        SettingsGroup(title = stringResource(R.string.settings_units)) {
            SelectableRow(
                label = stringResource(R.string.settings_units_imperial),
                selected = Units.imperial.value,
                onClick = { Units.set(context, true) },
            )
            GroupDivider()
            SelectableRow(
                label = stringResource(R.string.settings_units_metric),
                selected = !Units.imperial.value,
                onClick = { Units.set(context, false) },
            )
        }

        Spacer(Modifier.height(8.dp))
        // The clock: the device setting unless overridden here (discussion #637). Transit times
        // already on screen keep their format until the next fetch.
        SettingsGroup(title = stringResource(R.string.settings_clock)) {
            listOf("system" to R.string.settings_clock_system, "12" to R.string.settings_clock_12, "24" to R.string.settings_clock_24).forEachIndexed { i, (key, label) ->
                if (i > 0) GroupDivider()
                SelectableRow(
                    label = stringResource(label),
                    selected = app.vela.ui.Clock24.mode.value == key,
                    onClick = { app.vela.ui.Clock24.set(context, key) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        // Most people want the system language, so lead with a single toggle and only reveal the
        // full picker when they turn it off (keeps the list out of the common case).
        SettingsGroup(title = stringResource(R.string.settings_language)) {
            val followSystemLang = app.vela.ui.AppLocale.language.value.isBlank()
            ToggleRow(
                label = stringResource(R.string.settings_follow_system_language),
                checked = followSystemLang,
                onCheckedChange = { on ->
                    // Off -> seed with the language closest to the device locale so the picker opens
                    // on a real current choice, not blank; on -> clear the override back to system.
                    app.vela.ui.AppLocale.set(context, if (on) "" else app.vela.ui.AppLocale.deviceDefaultSupported())
                },
            )
            if (!followSystemLang) {
                app.vela.ui.AppLocale.SUPPORTED.forEach { code ->
                    GroupDivider()
                    SelectableRow(
                        label = app.vela.ui.AppLocale.endonym(code),
                        selected = app.vela.ui.AppLocale.language.value == code,
                        onClick = { app.vela.ui.AppLocale.set(context, code) },
                    )
                }
            }
        }
        Hint(stringResource(R.string.settings_language_hint))

        Spacer(Modifier.height(8.dp))
        // Directions can be in another language than the menus (issue 701). Same shape as the
        // app language: one toggle in the common case, the picker only when it is off.
        SettingsGroup(title = stringResource(R.string.settings_directions_language)) {
            val sameAsApp = app.vela.ui.AppLocale.directions.value.isBlank()
            ToggleRow(
                label = stringResource(R.string.settings_directions_same_as_app),
                checked = sameAsApp,
                onCheckedChange = { on ->
                    // Off -> start the picker on the language directions are in now.
                    val current = app.vela.ui.AppLocale.language.value.ifBlank { app.vela.ui.AppLocale.deviceDefaultSupported() }
                    app.vela.ui.AppLocale.setDirections(context, if (on) "" else current)
                },
            )
            if (!sameAsApp) {
                app.vela.ui.AppLocale.SUPPORTED.forEach { code ->
                    GroupDivider()
                    SelectableRow(
                        label = app.vela.ui.AppLocale.endonym(code),
                        selected = app.vela.ui.AppLocale.directions.value == code,
                        onClick = { app.vela.ui.AppLocale.setDirections(context, code) },
                    )
                }
            }
        }
        Hint(stringResource(R.string.settings_directions_language_hint))

        Spacer(Modifier.height(8.dp))
        SettingsGroup {
            ToggleRow(
                label = stringResource(R.string.settings_page_transitions),
                checked = app.vela.ui.PageTransitions.enabled.value,
                onCheckedChange = { app.vela.ui.PageTransitions.set(context, it) },
                hint = stringResource(R.string.settings_page_transitions_hint),
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}


/** The human file name behind a document [uri], for the settings row. */
private fun queryDisplayName(context: android.content.Context, uri: android.net.Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
}.getOrNull()
