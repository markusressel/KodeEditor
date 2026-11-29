package de.markusressel.kodeeditor.library.compose.cursor

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

/**
 * Decides when the label of a user is [settled][KodeEditorRemoteLabelState.settled], e.g. when the calm label shrinks
 * to a circle. The editor asks it when something happens to the label (the user came, moved, jumped, came into view,
 * a mouse came or went, the app signaled), and once more at the time it returned, never in each frame. So a rule only
 * says how long it is until the label settles, and the editor keeps the timer.
 *
 * Write one like those of the companion, e.g. `KodeEditorSettleRule { if (it.sinceMoveMs > 500) 0 else null }`.
 * Keep it in a `val` or `remember` it, a new one starts the timers of all labels again.
 */
@Stable
fun interface KodeEditorSettleRule {
    /**
     * @param timing what happened to the label, and how long ago
     * @return in how many milliseconds the label settles, 0 or less if it is settled now, null if it does not settle
     * until something happens to it
     */
    fun settlesInMs(timing: KodeEditorLabelTiming): Long?

    companion object {
        /** settles [ms] after the last move of the cursor, or after the user came */
        fun afterRest(ms: Long = KodeEditorLabels.SETTLE_MS) = KodeEditorSettleRule { ms - it.sinceMoveMs }

        /**
         * settles [ms] after the label was last shown in full, also while the user writes on: when the user came,
         * jumped, came into view, a mouse pointed at it, or the app signaled. The rule of the web client
         */
        fun afterShown(ms: Long = KodeEditorLabels.SETTLE_MS) = KodeEditorSettleRule { ms - it.sinceShownMs }

        /** never settles */
        val Never = KodeEditorSettleRule { null }

        /** is always settled */
        val Always = KodeEditorSettleRule { 0 }

        /** settles as soon as one of [rules] does */
        fun earliest(vararg rules: KodeEditorSettleRule) = KodeEditorSettleRule { timing ->
            rules.mapNotNull { it.settlesInMs(timing) }.minOrNull()
        }

        /** settles once all of [rules] do */
        fun latest(vararg rules: KodeEditorSettleRule) = KodeEditorSettleRule { timing ->
            val all = rules.map { it.settlesInMs(timing) }
            if (all.any { it == null }) null else all.maxOfOrNull { it!! } ?: 0
        }
    }
}

/**
 * What happened to the label of a user, and how long ago, for a [KodeEditorSettleRule]. The times are those of the
 * frames, they stand still while the app does not draw.
 *
 * @param sinceMoveMs since the last new place of the first cursor of the user, or since they came
 * @param sinceShownMs since the label was last shown in full: when the user came, jumped, came into view, a mouse
 * pointed at it or left it, or the app signaled with `labelSignal`. Not for a move that glides, without animations not
 * for a move at all
 * @param hovered whether a mouse points at the label or its cursor now
 */
@Immutable
class KodeEditorLabelTiming(
    val sinceMoveMs: Long,
    val sinceShownMs: Long,
    val hovered: Boolean,
) {
    override fun toString() = "KodeEditorLabelTiming(sinceMoveMs=$sinceMoveMs, sinceShownMs=$sinceShownMs, " +
        "hovered=$hovered)"
}
