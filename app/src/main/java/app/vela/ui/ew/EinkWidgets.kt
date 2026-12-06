package app.vela.ui.ew

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ChipColors
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * E Ink versions of the Material buttons, chips and cards: a white face, black text and a solid
 * black outline, never a black fill (a filled button is a big dark block on a slow-refresh panel).
 * Same names and parameters as Material's, so a file takes them by swapping its import. A caller
 * that passes its own colors or border still wins.
 */
private val Ink = Color.Black
private val Dim = Color(0xFF777777)
private val Paper = Color.White

private fun rim(enabled: Boolean = true, w: Int = 2) = BorderStroke(w.dp, if (enabled) Ink else Dim)

@Composable
private fun flatButtonColors() = ButtonDefaults.buttonColors(
    containerColor = Paper, contentColor = Ink, disabledContainerColor = Paper, disabledContentColor = Dim,
)

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = flatButtonColors(),
    elevation: androidx.compose.material3.ButtonElevation? = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    border: BorderStroke? = rim(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.Button(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.filledTonalShape,
    colors: ButtonColors = flatButtonColors(),
    elevation: androidx.compose.material3.ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    border: BorderStroke? = rim(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.FilledTonalButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)

@Composable
fun ElevatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.elevatedShape,
    colors: ButtonColors = flatButtonColors(),
    elevation: androidx.compose.material3.ButtonElevation? = ButtonDefaults.elevatedButtonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    border: BorderStroke? = rim(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.ElevatedButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)

/** A chip is outlined, and the chosen one is outlined heavier: ink on paper either way. */
@Composable
fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = FilterChipDefaults.shape,
    colors: androidx.compose.material3.SelectableChipColors = FilterChipDefaults.filterChipColors(
        containerColor = Paper, labelColor = Ink, iconColor = Ink, selectedContainerColor = Paper,
        selectedLabelColor = Ink, selectedLeadingIconColor = Ink, selectedTrailingIconColor = Ink,
        disabledContainerColor = Paper, disabledLabelColor = Dim,
    ),
    border: BorderStroke? = rim(enabled, if (selected) 4 else 1),
    interactionSource: MutableInteractionSource? = null,
) = androidx.compose.material3.FilterChip(
    selected, onClick, label, modifier, enabled, leadingIcon, null.let { trailingIcon }, shape, colors,
    FilterChipDefaults.filterChipElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp), border, interactionSource,
)

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = Paper, contentColor = Ink, disabledContainerColor = Paper, disabledContentColor = Dim,
    ),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = androidx.compose.material3.FilledTonalIconButton(
    onClick, modifier.border(2.dp, if (enabled) Ink else Dim, shape), enabled, shape, colors, interactionSource, content,
)

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(containerColor = Paper, contentColor = Ink),
    elevation: CardElevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    border: BorderStroke? = rim(),
    content: @Composable ColumnScope.() -> Unit,
) = androidx.compose.material3.Card(modifier, shape, colors, elevation, border, content)

@Composable
fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(containerColor = Paper, contentColor = Ink),
    elevation: CardElevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    border: BorderStroke? = rim(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) = androidx.compose.material3.Card(onClick, modifier, enabled, shape, colors, elevation, border, interactionSource, content)

@Composable
fun ElevatedFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = FilterChipDefaults.shape,
    colors: androidx.compose.material3.SelectableChipColors = FilterChipDefaults.filterChipColors(
        containerColor = Paper, labelColor = Ink, iconColor = Ink, selectedContainerColor = Paper,
        selectedLabelColor = Ink, selectedLeadingIconColor = Ink, selectedTrailingIconColor = Ink,
        disabledContainerColor = Paper, disabledLabelColor = Dim,
    ),
    border: BorderStroke? = rim(enabled, if (selected) 4 else 1),
    interactionSource: MutableInteractionSource? = null,
) = androidx.compose.material3.ElevatedFilterChip(
    selected, onClick, label, modifier, enabled, leadingIcon, trailingIcon, shape, colors,
    FilterChipDefaults.filterChipElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp), border, interactionSource,
)

@Composable
fun ElevatedAssistChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = androidx.compose.material3.AssistChipDefaults.shape,
    colors: androidx.compose.material3.ChipColors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
        containerColor = Paper, labelColor = Ink, leadingIconContentColor = Ink, trailingIconContentColor = Ink,
        disabledContainerColor = Paper, disabledLabelColor = Dim,
    ),
    border: BorderStroke? = rim(enabled),
    interactionSource: MutableInteractionSource? = null,
) = androidx.compose.material3.ElevatedAssistChip(
    onClick, label, modifier, enabled, leadingIcon, trailingIcon, shape, colors,
    androidx.compose.material3.AssistChipDefaults.assistChipElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp), border, interactionSource,
)
