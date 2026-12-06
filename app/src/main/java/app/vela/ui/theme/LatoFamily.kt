package app.vela.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import app.vela.R

/**
 * Lato, the typeface of Mudita's own apps and of its MMD design system for E Ink
 * (github.com/mudita/MMD, Apache-2.0). The font files are MMD's; Lato itself is under the SIL Open
 * Font License. Used for all UI text so Maps reads like the Kompakt's other apps.
 */
val LatoFamily = FontFamily(
    Font(R.font.lato_regular),
    Font(R.font.lato_italic, style = FontStyle.Italic),
    Font(R.font.lato_light, weight = FontWeight.Light),
    Font(R.font.lato_bold, weight = FontWeight.Bold),
    Font(R.font.lato_bold_italic, weight = FontWeight.Bold, style = FontStyle.Italic),
)
