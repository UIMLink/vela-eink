package app.vela.ui

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalViewConfiguration
import kotlinx.coroutines.launch
import kotlin.math.abs

/*
 * Scrolling in parts, for E Ink. A finger-tracked scroll and its fling are a run of partial
 * redraws; on an E Ink panel that is a smear. In E-ink mode a list moves by one page per swipe:
 * the drag is held back while the finger is down, and on release the list jumps by about a
 * screen (with a little overlap so the eye keeps its place), in the direction of the swipe.
 * Taps and horizontal swipes pass through untouched. Off E-ink mode this does nothing.
 */

private const val PAGE_FRACTION = 0.85f

/** Page-wise scrolling for any scrollable ([ScrollState], [LazyListState]). Put it BEFORE the scroll modifier. */
fun Modifier.einkPaged(state: ScrollableState): Modifier = composed {
    if (!EinkMode.on.value) return@composed Modifier
    val scope = rememberCoroutineScope()
    var height by remember { mutableIntStateOf(0) }
    val slop = LocalViewConfiguration.current.touchSlop
    Modifier
        .onSizeChanged { height = it.height }
        .pointerInput(state, slop) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                var dx = 0f
                var dy = 0f
                var paging = false
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                    if (!change.pressed) {
                        if (paging && height > 0) {
                            // Finger moved up: the content moves up, so the list goes forward.
                            val step = height * PAGE_FRACTION
                            scope.launch { state.scrollBy(if (dy < 0f) step else -step) }
                        }
                        return@awaitEachGesture
                    }
                    val d = change.positionChange()
                    dx += d.x
                    dy += d.y
                    if (!paging) {
                        // A sideways swipe is not ours (a pager, a carousel).
                        if (abs(dx) > slop && abs(dx) > abs(dy)) return@awaitEachGesture
                        if (abs(dy) > slop) paging = true
                    }
                    if (paging) change.consume()
                }
            }
        }
}

/** [verticalScroll] with its own state, paged on E Ink. */
fun Modifier.einkVerticalScroll(): Modifier = composed {
    val state = rememberScrollState()
    Modifier.einkPaged(state).verticalScroll(state)
}

/** [LazyColumn] that pages on E Ink. */
@Composable
fun PagedLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = modifier.einkPaged(state),
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}
