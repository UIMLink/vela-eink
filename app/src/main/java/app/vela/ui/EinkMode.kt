package app.vela.ui

import android.content.Context
import android.os.Build
import androidx.compose.runtime.mutableStateOf
import app.vela.core.data.tiles.MapStyle

/**
 * E-ink display mode: a black-on-white app for a 16-gray E Ink panel (the Mudita Kompakt).
 *
 * On, the app draws in one ink on white (no teal, no gray surfaces, no ripples), the map loads the
 * bundled [MapStyle.EINK] look, and camera moves land in one step instead of gliding (a glide on
 * E Ink is a smear of ghost frames). Off by default; on by default on a Mudita device.
 */
object EinkMode {
    val on = mutableStateOf(false)

    fun init(context: Context) {
        val prefs = prefs(context)
        if (prefs.contains(KEY)) {
            on.value = prefs.getBoolean(KEY, false)
            if (on.value) PageTransitions.enabled.value = false
            applyTurnArrowLength()
            return
        }
        // First run: a Mudita phone is an E Ink phone, so start in the mode and the E-ink look.
        val mudita = "${Build.MANUFACTURER} ${Build.BRAND}".contains("mudita", ignoreCase = true)
        on.value = mudita
        prefs.edit().putBoolean(KEY, mudita).apply()
        if (mudita) PageTransitions.enabled.value = false
        applyTurnArrowLength()
        if (mudita) MapLook.set(context, MapStyle.EINK)
    }

    /** Turns the mode on or off. The map look follows: E-ink on, and back to the Vela look off. */
    fun set(context: Context, value: Boolean) {
        on.value = value
        prefs(context).edit().putBoolean(KEY, value).apply()
        applyTurnArrowLength()
        // No page or sheet transitions on E Ink (not saved: turning the mode off restores the setting).
        if (value) PageTransitions.enabled.value = false else PageTransitions.init(context)
        if (value) MapLook.set(context, MapStyle.EINK)
        else if (MapLook.style.value == MapStyle.EINK) MapLook.set(context, MapStyle.DEFAULT)
    }

    /** An arrow of the turn's path is 30 m each side of the corner; on E Ink, with slim roads, that reads as
     *  a long tail. Shorter arrows (12 m) point at the turn without drawing down the road. */
    private fun applyTurnArrowLength() {
        val len = if (on.value) 12.0 else 30.0
        app.vela.core.nav.TurnArrowGeometry.BEFORE_M = len
        app.vela.core.nav.TurnArrowGeometry.AFTER_M = len
    }

    private fun prefs(c: Context) = c.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)
    private const val KEY = "eink_mode"
}
