package de.markusressel.kodeeditor.library.compose.cursor

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.markusressel.kodeeditor.library.compose.KodeEditor

/**
 * The label of another user at their first cursor, which a [KodeEditor] places, moves and fades by the calm label
 * rules (R9 of docs/reveal.md). What it draws is up to the app: [content] gets the [KodeEditorRemoteLabelState] of
 * the user, and is composed again only when that changes, not for a glide, a move or a frame. Its size does not change
 * how the cursor glides. [KodeEditorLabels] has labels for the common cases, built the same way.
 *
 * Keep it in a `val` or `remember` it, a new one composes all labels again.
 *
 * @param settleMs how long a user does not move their cursor before their label is
 * [settled][KodeEditorRemoteLabelState.settled], e.g. to show it smaller
 * @param content draws the label. It gets at most the width of the visible text, and is drawn at the left edge of the
 * cursor, or further left at the right edge of the text
 */
@Immutable
class KodeEditorRemoteLabel(
    val settleMs: Long = KodeEditorLabels.SETTLE_MS,
    val content: @Composable (KodeEditorRemoteLabelState) -> Unit,
)

/**
 * What the label of a user knows, see [KodeEditorRemoteLabel]. Each value is snapshot state: reading one composes the
 * label again when it changes, and only then.
 */
@Stable
class KodeEditorRemoteLabelState internal constructor(private val current: State<KodeEditorRemoteCursor>) {
    /**
     * the user, as the app gave it. Reading it composes the label again with each new place of the cursor, read
     * [name], [color] and [payload] instead where they are enough
     */
    val cursor: KodeEditorRemoteCursor get() = current.value

    /** the id of the user, it stays the same for a label */
    val id: String = current.value.id

    /** the name of the user, see [KodeEditorRemoteCursor.name] */
    var name: String by mutableStateOf(current.value.name)
        private set

    /** the color of the user, that of their cursors */
    var color: Color by mutableStateOf(current.value.caretColor)
        private set

    /** what the app attached to the user, see [KodeEditorRemoteCursor.payload] */
    var payload: Any? by mutableStateOf(current.value.payload)
        private set

    /**
     * whether the user did not move their cursor for [KodeEditorRemoteLabel.settleMs], since they came or since their
     * last move. A new place makes it false at once
     */
    var settled: Boolean by mutableStateOf(false)
        internal set

    /** whether a mouse points at the label or its cursor, touch has no hover */
    var hovered: Boolean by mutableStateOf(false)
        internal set

    /** whether the label is below its cursor, otherwise it is above */
    var below: Boolean by mutableStateOf(false)
        internal set

    /**
     * whether the label may animate a change of what it shows. False without an appearance and when the system turns
     * animations off, then a change shows at once
     */
    var animates: Boolean by mutableStateOf(true)
        internal set

    /** takes the values of a new [cursor], each one only composes the label again if it is not equal to the last */
    internal fun update(cursor: KodeEditorRemoteCursor) {
        name = cursor.name
        color = cursor.caretColor
        payload = cursor.payload
    }
}

/**
 * Labels for the cursors of other users, see [KodeEditorRemoteLabel]. Each is built from the composables here, so an
 * app can copy one and change it.
 */
object KodeEditorLabels {
    /** how long a user does not move their cursor before their label settles, the same as in the web client */
    const val SETTLE_MS = 3000L

    /** how long a label takes to grow or shrink */
    const val RESIZE_MS = 200

    /** the text style of the labels */
    val TextStyle = TextStyle(fontSize = 10.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)

    /** the text style of the initials, smaller than the name so two letters fit in the circle */
    val InitialsStyle = TextStyle.copy(fontSize = 7.sp, lineHeight = 14.sp)

    /** the name of the user on a chip of their color, always */
    fun name(textStyle: TextStyle = TextStyle) = KodeEditorRemoteLabel { NameChip(state = it, textStyle = textStyle) }

    /** the initials of the user in a circle of their color, always */
    fun initials(textStyle: TextStyle = InitialsStyle) =
        KodeEditorRemoteLabel { Circle(state = it) { Initials(state = it, textStyle = textStyle) } }

    /**
     * The name while the user moves their cursor, shrunk to a circle once they rest for [settleMs], like in the web
     * client. A mouse over it shows the name again.
     *
     * @param settleMs how long the user rests before the label shrinks
     * @param textStyle the style of the name
     * @param initialsStyle the style of the initials
     * @param avatar draws the picture of a user with a [payload][KodeEditorRemoteLabelState.payload] in the circle,
     * and in front of the name, e.g. the image the payload points to. Users without a payload, and all users if it is
     * null, get their initials in the circle and the name alone
     */
    fun calm(
        settleMs: Long = SETTLE_MS,
        textStyle: TextStyle = TextStyle,
        initialsStyle: TextStyle = InitialsStyle,
        avatar: (@Composable (KodeEditorRemoteLabelState) -> Unit)? = null,
    ) = KodeEditorRemoteLabel(settleMs) { state ->
        val picture = avatar.takeIf { state.payload != null }
        Calm(
            state = state,
            full = { NameChip(state = it, textStyle = textStyle, avatar = picture) },
            compact = {
                Circle(state = it) {
                    if (picture != null) picture(it) else Initials(state = it, textStyle = initialsStyle)
                }
            },
        )
    }

    /**
     * Shows [full] while the user moves their cursor or a mouse points at it, and [compact] once they rest. The size
     * changes in [RESIZE_MS], or at once when [KodeEditorRemoteLabelState.animates] is false.
     *
     * @param modifier the modifier of the label
     * @param state the state of the label
     * @param full what is shown while the user writes
     * @param compact what is shown while the user rests
     */
    @Composable
    fun Calm(
        modifier: Modifier = Modifier,
        state: KodeEditorRemoteLabelState,
        full: @Composable (KodeEditorRemoteLabelState) -> Unit,
        compact: @Composable (KodeEditorRemoteLabelState) -> Unit,
    ) {
        val resize = if (state.animates) Modifier.animateContentSize(tween(RESIZE_MS)) else Modifier
        Box(modifier = modifier.then(resize)) {
            if (state.settled && !state.hovered) compact(state) else full(state)
        }
    }

    /**
     * The name of the user on a chip of their color.
     *
     * @param modifier the modifier of the chip
     * @param state the state of the label
     * @param textStyle the style of the name
     * @param textColor the color of the name, black or white by the color of the user if unspecified
     * @param shape the shape of the chip
     * @param padding the space around the name
     * @param avatar drawn in front of the name, as high as a line of the name, null draws none
     */
    @Composable
    fun NameChip(
        modifier: Modifier = Modifier,
        state: KodeEditorRemoteLabelState,
        textStyle: TextStyle = TextStyle,
        textColor: Color = Color.Unspecified,
        shape: Shape = ChipShape,
        padding: PaddingValues = PaddingValues(horizontal = 3.dp),
        avatar: (@Composable (KodeEditorRemoteLabelState) -> Unit)? = null,
    ) {
        Row(
            modifier = modifier.background(state.color, shape).padding(padding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (avatar != null) {
                Box(modifier = Modifier.padding(vertical = 1.dp).size(lineSize(textStyle) - 2.dp).clip(CircleShape)) {
                    avatar(state)
                }
                Spacer(modifier = Modifier.width(2.dp))
            }
            BasicText(
                text = state.name,
                style = textStyle.copy(color = textColor.takeIf { it.isSpecified } ?: contentColorOf(state.color)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    /**
     * A circle of the color of the user, as high as a line of the labels.
     *
     * @param modifier the modifier of the circle
     * @param state the state of the label
     * @param size the diameter of the circle
     * @param content drawn in the circle, cut to it
     */
    @Composable
    fun Circle(
        modifier: Modifier = Modifier,
        state: KodeEditorRemoteLabelState,
        size: Dp = lineSize(TextStyle),
        content: @Composable () -> Unit,
    ) {
        Box(
            modifier = modifier.size(size).clip(CircleShape).background(state.color),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }

    /**
     * The initials of the user, black or white by their color.
     *
     * @param modifier the modifier of the text
     * @param state the state of the label
     * @param textStyle the style of the initials
     */
    @Composable
    fun Initials(
        modifier: Modifier = Modifier,
        state: KodeEditorRemoteLabelState,
        textStyle: TextStyle = InitialsStyle,
    ) {
        BasicText(
            modifier = modifier,
            text = initialsOf(state.name),
            style = textStyle.copy(color = contentColorOf(state.color), textAlign = TextAlign.Center),
            maxLines = 1,
        )
    }

    /**
     * @return the first letters of the first two words of [name], e.g. "JD" for "Jane Doe", the first letter of a
     * single word, and nothing without letters or digits
     */
    fun initialsOf(name: String): String = name.split(' ', '-', '_', '.', '@')
        .mapNotNull { word -> word.firstOrNull { it.isLetterOrDigit() } }
        .take(2)
        .joinToString("") { it.uppercase() }

    /** @return black or white, whichever is easier to read on [background] */
    fun contentColorOf(background: Color): Color = if (background.luminance() > 0.4f) Color.Black else Color.White

    private val ChipShape = RoundedCornerShape(3.dp)

    /** the height of a line of [textStyle] */
    @Composable
    private fun lineSize(textStyle: TextStyle): Dp = with(LocalDensity.current) {
        if (textStyle.lineHeight.isSp) textStyle.lineHeight.toDp() else (textStyle.fontSize * 1.4f).toDp()
    }
}

@Preview
@Composable
private fun KodeEditorLabelsPreview() {
    val jane = remember {
        mutableStateOf(
            KodeEditorRemoteCursor("jane", emptyList(), Color(0xFF80CBC4), Color.Transparent, name = "Jane Doe"),
        )
    }
    val settled = remember { KodeEditorRemoteLabelState(jane).apply { settled = true } }
    Row(modifier = Modifier.background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        KodeEditorLabels.name().content(KodeEditorRemoteLabelState(jane))
        Spacer(modifier = Modifier.width(8.dp))
        KodeEditorLabels.initials().content(KodeEditorRemoteLabelState(jane))
        Spacer(modifier = Modifier.width(8.dp))
        KodeEditorLabels.calm().content(settled)
    }
}
