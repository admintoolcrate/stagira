package com.stagirite.ledger.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stagirite.ledger.data.*
import java.time.LocalDate
import kotlinx.coroutines.launch

/** Run length is elapsed time. Each stroke represents a scheduled kept date, including today. */
internal class LedgerWindow(goal: Goal, end: LocalDate, today: LocalDate, length: Int) {
    val run = goal.daysKept(end)
    val dates = List(length) { goal.dayState(end.minusDays((length - 1 - it).toLong()), today) }
    val kept = dates.count { it == DayState.Kept }
    val slips = dates.count { it == DayState.Slip }
    val rest = dates.count { it == DayState.Rest }
    val summary = "Last $length days: $kept kept, ${plural(slips.toLong(), "slip")}, ${plural(rest.toLong(), "rest day")}"
    val crossesToday = dates.takeLast(5).all { it == DayState.Kept }
}

@Composable
internal fun RunNumber(days: Long, large: Boolean) {
    BoxWithConstraints {
        val width = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toSp().value }
        val size = minOf(if (large) 132f else 30f, width / (days.toString().length * .7f))
        Text(days.toString(), style = LedgerType.count.copy(fontSize = size.sp, lineHeight = (size * 1.12f).sp))
    }
}

@Composable
internal fun LedgerHeading(title: String, days: Long) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val available = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toSp().value }
        if (available < 165 + days.toString().length * 21) {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                RunNumber(days, false)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.widthIn(max = this@BoxWithConstraints.maxWidth * .55f), style = MaterialTheme.typography.titleMedium)
                val color = MaterialTheme.colorScheme.onSurfaceVariant
                Canvas(Modifier.weight(1f).padding(horizontal = 8.dp).height(2.dp)) {
                    for (i in 0 until (size.width / 5.dp.toPx()).toInt()) {
                        drawCircle(color, .8.dp.toPx(), Offset((i * 5 + 2).dp.toPx(), center.y))
                    }
                }
                RunNumber(days, false)
            }
        }
    }
}

@Composable
internal fun Tallies(window: LedgerWindow, replay: Boolean = false) {
    val ink = MaterialTheme.colorScheme.onSurface
    val faint = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary
    val stroke = remember(window) { Animatable(1f) }
    val scope = rememberCoroutineScope()
    // The pointer handler outlives recomposition when only Vibration changes.
    val buzz by rememberUpdatedState(rememberBuzz())
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val groups = window.dates.size / 5
        val columns = (maxWidth / 32.dp).toInt().coerceIn(1, groups)
        val rows = (groups + columns - 1) / columns
        val unit = minOf(maxWidth / columns / 28, if (groups <= 5) 1.6.dp else 1.15.dp)
        Canvas(Modifier.fillMaxWidth().height(unit * (rows * 19))) {
            val u = unit.toPx()
            window.dates.forEachIndexed { index, state ->
                val group = index / 5
                val slot = index % 5
                val x = (group % columns + .5f) * size.width / columns - 11 * u
                val y = (group / columns * 19 + 2) * u
                val complete = slot == 4 && (index - 4..index).all { window.dates[it] == DayState.Kept }
                val start = if (complete) Offset(x, y + 11*u) else Offset(x + (3 + slot*5)*u, y + u)
                val end = if (complete) Offset(x + 22*u, y + 3*u) else start + Offset(0f, 12*u)
                when (state) {
                    DayState.Kept -> {
                        val fraction = if (index == window.dates.lastIndex) stroke.value else 1f
                        drawLine(if (complete) accent else ink, start, start + (end - start) * fraction, 1.8f*u)
                    }
                    DayState.Rest -> drawCircle(ink, u, start + Offset(0f, 6*u))
                    DayState.Untracked -> if (slot < 4) drawLine(faint, start, end, u)
                    else -> Unit // A slip leaves a gap.
                }
            }
        }
    }
    if (!replay || window.dates.last() != DayState.Kept) return

    // A replay has no write callback. TalkBack can activate it without holding.
    val fill = remember(window) { Animatable(0f) }
    val raised = MaterialTheme.colorScheme.surfaceVariant
    fun strike() {
        if (window.crossesToday) buzz()
        scope.launch {
            stroke.snapTo(0f)
            stroke.animateTo(1f, tween(350))
        }
    }
    Box(
        Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick("Replay today’s tally") { strike(); true }
            }
            .pointerInput(window) {
                detectTapGestures(
                    onPress = {
                        val job = scope.launch { fill.animateTo(1f, tween(viewConfiguration.longPressTimeoutMillis.toInt())) }
                        try { tryAwaitRelease() } finally {
                            job.cancel()
                            scope.launch { fill.snapTo(0f) }
                        }
                    },
                    onLongPress = { strike() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(raised, size = size.copy(width = size.width * fill.value))
            drawRect(ink, style = Stroke(1.dp.toPx()))
        }
        Text("Hold to replay today’s tally", Modifier.padding(12.dp), style = MaterialTheme.typography.labelLarge)
    }
}
