package app.vela.ui.map

import app.vela.ui.EinkMode
import org.maplibre.android.camera.CameraUpdate
import org.maplibre.android.maps.MapLibreMap

/*
 * Camera moves for E Ink. A glide is a run of intermediate frames, which an E Ink panel draws as a
 * smear of ghost images; in E-ink mode a move lands in one step. Every flight and ease in the app
 * goes through these, so the mode is one check here and not one at each of the call sites.
 * Off E-ink mode they are the plain MapLibre calls. The callbacks still fire, so what waits on a
 * flight to finish (the ambient upload, the follow handoff) is not left waiting.
 */

fun MapLibreMap.animateCameraEink(update: CameraUpdate) {
    if (EinkMode.on.value) moveCamera(update) else animateCamera(update)
}

fun MapLibreMap.animateCameraEink(update: CameraUpdate, callback: MapLibreMap.CancelableCallback?) {
    if (EinkMode.on.value) {
        moveCamera(update)
        callback?.onFinish()
    } else {
        animateCamera(update, callback)
    }
}

fun MapLibreMap.animateCameraEink(update: CameraUpdate, durationMs: Int) {
    if (EinkMode.on.value) moveCamera(update) else animateCamera(update, durationMs)
}

fun MapLibreMap.animateCameraEink(update: CameraUpdate, durationMs: Int, callback: MapLibreMap.CancelableCallback?) {
    if (EinkMode.on.value) {
        moveCamera(update)
        callback?.onFinish()
    } else {
        animateCamera(update, durationMs, callback)
    }
}

fun MapLibreMap.easeCameraEink(update: CameraUpdate, durationMs: Int) {
    if (EinkMode.on.value) moveCamera(update) else easeCamera(update, durationMs)
}
