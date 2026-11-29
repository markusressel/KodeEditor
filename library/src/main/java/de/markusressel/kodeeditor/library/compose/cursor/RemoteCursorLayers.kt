package de.markusressel.kodeeditor.library.compose.cursor

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import de.markusressel.kodeeditor.library.compose.layout.EditorLineLayout
import de.markusressel.kodeeditor.library.compose.layout.placedAt
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Draws the selections of other users in a layer of its own, below the text. While a selection glides, its ends are
 * where they are drawn on their way, and the rows between them are covered like by a selection.
 */
@Composable
internal fun RemoteSelectionLayer(
    layout: EditorLineLayout,
    cursors: State<List<KodeEditorRemoteCursor>>,
    glides: RemoteCursorGlides,
    window: State<IntRect>,
) {
    Box(
        modifier = Modifier
            .placedAt { window.value }
            .graphicsLayer {}
            .drawBehind {
                val all = glides.drawn(cursors.value)
                if (all.isEmpty()) return@drawBehind
                val area = window.value
                translate(-area.left.toFloat(), -area.top.toFloat()) {
                    all.forEach { (cursor, alpha) ->
                        val color = cursor.selectionColor.let { it.copy(alpha = it.alpha * alpha) }
                        cursor.selections.forEachIndexed { index, selection ->
                            val ends = glides.glidingEnds(cursor, index)
                            if (ends != null) {
                                drawGlidingSelection(layout, ends.first, ends.second, color)
                            } else if (!selection.collapsed) {
                                val length = layout.text.length
                                val min = selection.min.coerceIn(0, length)
                                val max = selection.max.coerceIn(0, length)
                                if (min < max) drawPath(layout.shownPathForRange(min, max), color)
                            }
                        }
                    }
                }
            },
    )
}

/**
 * Draws a selection between two places on their way, given as the top left of their cursor rects: the rows of both
 * ends from and to these places, and the rows between them like a selection.
 */
private fun DrawScope.drawGlidingSelection(layout: EditorLineLayout, one: Offset, other: Offset, color: Color) {
    val height = layout.lineHeight
    if (abs(one.x - other.x) < 0.5f && abs(one.y - other.y) < 0.5f) return
    val oneRow = layout.rowAt(one.y + height / 2)
    val otherRow = layout.rowAt(other.y + height / 2)
    val ordered = oneRow < otherRow || (oneRow == otherRow && one.x <= other.x)
    val (first, last) = if (ordered) one to other else other to one
    val (top, bottom) = if (ordered) oneRow to otherRow else otherRow to oneRow
    if (top == bottom) {
        drawRect(color, Offset(first.x, first.y), Size(last.x - first.x, height))
        return
    }
    // an end on its way between two rows is drawn up to the row next to it, so no part is covered twice
    val topEnd = layout.shownCursorRect(layout.endOfRow(top)).left
    val topHeight = min(first.y + height, layout.shownCursorRect(layout.startOfRow(top + 1)).top) - first.y
    if (topEnd > first.x && topHeight > 0f) {
        drawRect(color, Offset(first.x, first.y), Size(topEnd - first.x, topHeight))
    }
    if (bottom - top > 1) {
        val start = layout.startOfRow(top + 1)
        val end = layout.endOfRow(bottom - 1)
        if (end > start) drawPath(layout.shownPathForRange(start, end), color)
    }
    val above = layout.shownCursorRect(layout.endOfRow(bottom - 1)).bottom
    val bottomTop = maxOf(last.y, first.y + height, above)
    val bottomHeight = last.y + height - bottomTop
    val bottomStart = layout.shownCursorRect(layout.startOfRow(bottom)).left
    if (last.x > bottomStart && bottomHeight > 0f) {
        drawRect(color, Offset(bottomStart, bottomTop), Size(last.x - bottomStart, bottomHeight))
    }
}

/** Draws the cursors of other users in a layer of its own, on top of the text */
@Composable
internal fun RemoteCaretLayer(
    cursors: State<List<KodeEditorRemoteCursor>>,
    glides: RemoteCursorGlides,
    window: State<IntRect>,
) {
    Box(
        modifier = Modifier
            .placedAt { window.value }
            .graphicsLayer {}
            .drawBehind {
                val all = glides.drawn(cursors.value)
                if (all.isEmpty()) return@drawBehind
                val area = window.value
                val width = REMOTE_CARET_WIDTH.toPx()
                translate(-area.left.toFloat(), -area.top.toFloat()) {
                    all.forEach { (cursor, alpha) ->
                        cursor.selections.indices.forEach { index ->
                            val rect = glides.caretRect(cursor, index)
                            drawRect(
                                color = cursor.caretColor.let { it.copy(alpha = it.alpha * alpha) },
                                topLeft = Offset(rect.center.x - width / 2, rect.top),
                                size = Size(width, rect.height),
                            )
                        }
                    }
                }
            },
    )
}

/**
 * The labels of other users at their first cursor, above it, or below it on the first row and at the start of a row
 * that continues a wrapped line, where the label would cover the text just written in the row above. A label stays
 * inside the right edge of the visible text while its cursor is visible. While somebody writes fast, their label keeps
 * its side and fades down, see [RemoteLabelMotion]. Only placing them follows a glide or a scroll, and only drawing
 * them a fade, they are not composed again for it. What a label draws is up to [label], see [KodeEditorRemoteLabel]: it
 * is composed again only when its [KodeEditorRemoteLabelState] changes.
 *
 * @param visible the visible part of the text
 * @param localCaret where the cursor of the user is drawn, null without one
 * @param label what the labels draw
 */
@Composable
internal fun RemoteCursorLabels(
    cursors: List<KodeEditorRemoteCursor>,
    glides: RemoteCursorGlides,
    visible: () -> Rect,
    localCaret: () -> Rect?,
    label: KodeEditorRemoteLabel,
) {
    // a user who comes back is in both until the glides know it
    val leaving = glides.leaving.map { it.cursor }.filter { gone -> cursors.none { it.id == gone.id } }
    (cursors + leaving).forEach { cursor ->
        if (cursor.selections.isEmpty()) return@forEach
        key(cursor.id) {
            // read while placing, a new place of the cursor only places the label again
            val current = rememberUpdatedState(cursor)
            val labelState = remember { KodeEditorRemoteLabelState(current) }
            // before the label reads them, it is composed again only for a change
            labelState.update(cursor)
            val rule = label.settleRule
            LaunchedEffect(labelState, rule) { settle(labelState, glides.labels, rule) }
            Box(
                modifier = Modifier
                    .layout { measurable, _ ->
                        val width = visible().width.toInt()
                        val placeable = measurable.measure(if (width > 0) Constraints(maxWidth = width) else Constraints())
                        layout(placeable.width, placeable.height) {
                            val rect = glides.caretRect(current.value, 0)
                            // above the cursor, except where that would cover what was just written in the row above
                            val below = rect.top < placeable.height || glides.atWrappedRowStart(current.value)
                            val view = visible()
                            val right = view.right
                            // the cursor stays under the label, a label of a cursor out of sight stays with it
                            val x = if (rect.left > right) {
                                rect.left
                            } else {
                                rect.left
                                    .coerceAtMost(right - placeable.width)
                                    .coerceAtLeast(rect.left - placeable.width)
                            }
                            val y = glides.labels.place(
                                id = current.value.id,
                                caret = rect,
                                width = placeable.width.toFloat(),
                                height = placeable.height.toFloat(),
                                x = x,
                                below = below,
                                // a cursor at the end or the start of a row can be a bit beside the text, it is still seen
                                inView = Rect(view.left - rect.height, view.top, view.right + rect.height, view.bottom)
                                    .overlaps(rect),
                                localCaret = localCaret(),
                                visibility = current.value.labelVisibility,
                                signal = current.value.labelSignal,
                            )
                            // told to the label after it was placed, a change composes it again for the next frame
                            val id = current.value.id
                            labelState.hovered = glides.labels.isHovered(id)
                            labelState.below = glides.labels.isBelow(id)
                            labelState.animates = glides.labels.animates()
                            // the layer at the place of the label, a layer that only moves its content would cut it
                            // away when it is drawn apart for an alpha below 1
                            placeable.placeWithLayer(x.roundToInt(), y.roundToInt()) {
                                alpha = glides.alphaOf(id) * glides.labels.alphaOf(id)
                            }
                        }
                    },
            ) {
                label.content(labelState)
            }
        }
    }
}

/**
 * Keeps [label] settled by [rule]: asks it when something happens to the label, and once more at the time it
 * returned. Only the moves, not the places are watched, a glide does not compose the label again.
 */
private suspend fun settle(label: KodeEditorRemoteLabelState, motion: RemoteLabelMotion, rule: KodeEditorSettleRule) {
    var moves = -1
    var shows = -1
    var hovered = false
    var movedAt = 0L
    var shownAt = 0L
    snapshotFlow { Triple(motion.movesOf(label.id), motion.showsOf(label.id), label.hovered) }
        .collectLatest { (newMoves, newShows, newHovered) ->
            val now = withFrameMillis { it }
            if (moves < 0) {
                // the user came
                movedAt = now
                shownAt = now
            } else {
                if (newMoves != moves) movedAt = now
                // a mouse shows it in full while it is there, so the time counts from when it left
                if (newShows != shows || newHovered != hovered) shownAt = now
            }
            moves = newMoves
            shows = newShows
            hovered = newHovered
            label.movedAtMs = movedAt
            label.shownAtMs = shownAt
            var at = now
            while (true) {
                val wait = rule.settlesInMs(KodeEditorLabelTiming(at - movedAt, at - shownAt, newHovered))
                label.settled = wait != null && wait <= 0
                if (wait == null || wait <= 0) break
                delay(wait)
                at = withFrameMillis { it }
            }
        }
}

private val REMOTE_CARET_WIDTH = 2.dp
