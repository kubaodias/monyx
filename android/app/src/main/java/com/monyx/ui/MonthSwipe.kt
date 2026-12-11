package com.monyx.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Stepping the month by dragging the screen sideways, as well as by the arrows.
 *
 * The arrows in [MonthSwitcher] are at the top of the screen and a phone is
 * held at the bottom of it: on the ledger, which is the one of the three screens
 * you scroll, reaching the switcher means reaching past a month of rows. The
 * gesture does the same thing from wherever the thumb already is.
 *
 * Horizontal, so it does not fight the list. Compose offers a vertical scroll
 * and a horizontal drag to the same pointer and they consume different axes —
 * which is also why this is [draggable] with an orientation rather than
 * `detectHorizontalDragGestures`: the orientation is what makes the two
 * gestures able to coexist, and what makes a child that genuinely scrolls
 * sideways (a chip strip, a chart) win the gesture over the screen behind it.
 *
 * One swipe is one month, however far the finger keeps going: [spent] latches
 * at the threshold and only a new drag clears it. A drag that keeps travelling
 * is one gesture, and reading it as four months is the behaviour that makes a
 * list feel like it is being thrown.
 */
@Composable
fun Modifier.monthSwipe(onShift: (Long) -> Unit): Modifier {
    val threshold = with(LocalDensity.current) { MonthSwipeThreshold.toPx() }
    var travelled by remember { mutableFloatStateOf(0f) }
    var spent by remember { mutableStateOf(false) }
    val state = rememberDraggableState { delta ->
        travelled += delta
        if (!spent) {
            monthSwipeShift(travelled, threshold)?.let {
                spent = true
                onShift(it)
            }
        }
    }
    return draggable(
        state = state,
        orientation = Orientation.Horizontal,
        onDragStarted = {
            travelled = 0f
            spent = false
        },
    )
}

/**
 * Far enough that a sloppy vertical flick does not change the month, close
 * enough that a deliberate swipe does not have to be a sweep.
 */
private val MonthSwipeThreshold: Dp = 56.dp

/**
 * Which way a drag of [travelled] pixels points, or null while it is still
 * short of [threshold].
 *
 * Dragging LEFT moves the month forward, because that is what dragging left
 * does to every page of anything: the content you are pulling into view is the
 * content that comes after. The arrows are the other way round on purpose —
 * they point AT what they fetch, where a swipe carries what it leaves.
 */
internal fun monthSwipeShift(travelled: Float, threshold: Float): Long? = when {
    travelled <= -threshold -> 1L
    travelled >= threshold -> -1L
    else -> null
}
