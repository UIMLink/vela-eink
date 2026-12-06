package app.vela.ui

import android.content.Context
import android.os.Build
import androidx.compose.runtime.mutableStateOf
import app.vela.core.data.tiles.MapStyle

/**
 * E-ink mode: this app is for one device, the Mudita Kompakt's 16-gray E Ink screen, so the mode is
 * not a setting. It is always on: black ink on white (no teal, no gray surfaces, no ripples), the
 * bundled [MapStyle.EINK] map look, camera moves that land in one step, no page transitions, and
 * shorter turn arrows. The holder stays a state so the code that reads it needs no change.
 */
object EinkMode {
    val on = mutableStateOf(true)

    fun init(context: Context) {
        on.value = true
        PageTransitions.enabled.value = false
        MapLook.set(context, MapStyle.EINK)
        applyTurnArrowLength()
    }

    /** An arrow of the turn's path is 30 m each side of the corner; on E Ink, with slim roads, that reads as
     *  a long tail. Shorter arrows (12 m) point at the turn without drawing down the road. */
    private fun applyTurnArrowLength() {
        val len = 12.0
        app.vela.core.nav.TurnArrowGeometry.BEFORE_M = len
        app.vela.core.nav.TurnArrowGeometry.AFTER_M = len
    }
}
