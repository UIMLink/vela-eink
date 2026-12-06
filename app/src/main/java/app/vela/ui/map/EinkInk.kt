package app.vela.ui.map

import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer

/**
 * One ink for Vela's own map layers on E Ink: the route, its dots, the pins' labels and the dots
 * on the map. They are colored for a color screen (a blue stripe, red pins, category-tinted
 * labels), and on a 16-gray panel those colors become mid-grays that smear into the road
 * outlines. Black lines and black text on a white halo read at any zoom.
 *
 * Runs once after the layers are created; the route's per-state colors (the gray driven part)
 * are set later by their own code and stay as they are.
 */
internal fun applyEinkInk(style: StyleLayers) {
    for (layer in style.layers) {
        // Vela's own layers, and the basemap's POI icons (a template tinted by icon-color).
        if (!layer.id.startsWith("vela-") && !layer.id.startsWith("poi")) continue
        when (layer) {
            is LineLayer -> {
                // Traffic stretches are colored green, amber and red: there is no such thing in black.
                if (layer.id.contains("traffic")) layer.setProperties(PropertyFactory.visibility(Property.NONE))
                else layer.setProperties(PropertyFactory.lineColor("#000000"))
            }
            is CircleLayer -> layer.setProperties(
                PropertyFactory.circleColor("#000000"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
            )
            is SymbolLayer -> layer.setProperties(
                PropertyFactory.textColor("#000000"),
                PropertyFactory.textHaloColor("#FFFFFF"),
                PropertyFactory.textHaloWidth(2f),
                PropertyFactory.iconColor("#000000"),
            )
            else -> Unit
        }
    }
}
