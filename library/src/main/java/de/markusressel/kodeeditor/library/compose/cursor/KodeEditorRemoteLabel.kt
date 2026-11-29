package de.markusressel.kodeeditor.library.compose.cursor

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.util.lerp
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
 * @param settleRule decides when the label is [settled][KodeEditorRemoteLabelState.settled], e.g. to show it smaller.
 * By default 3 seconds after it was last shown in full, like in the web client
 * @param content draws the label. It gets at most the width of the visible text, and is drawn at the left edge of the
 * cursor, or further left at the right edge of the text
 */
@Immutable
class KodeEditorRemoteLabel(
    val settleRule: KodeEditorSettleRule = KodeEditorSettleRule.afterShown(),
    val content: @Composable (KodeEditorRemoteLabelState) -> Unit,
) {
    /**
     * @param settleMs how long a user does not move their cursor before their label is settled
     * @param content draws the label
     */
    @Deprecated(
        "a rule decides when a label settles",
        ReplaceWith("KodeEditorRemoteLabel(KodeEditorSettleRule.afterRest(settleMs), content)"),
    )
    constructor(settleMs: Long, content: @Composable (KodeEditorRemoteLabelState) -> Unit) :
        this(KodeEditorSettleRule.afterRest(settleMs), content)
}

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
     * whether the label is settled by its [KodeEditorRemoteLabel.settleRule], e.g. 3 seconds after it was last shown
     * in full
     */
    var settled: Boolean by mutableStateOf(false)
        internal set

    /**
     * the time of the frame when the first cursor of the user last got a new place, or when they came, see
     * [KodeEditorLabelTiming.sinceMoveMs]. The clock is that of `withFrameMillis`
     */
    var movedAtMs: Long by mutableLongStateOf(0L)
        internal set

    /**
     * the time of the frame when the label was last shown in full for a reason, see
     * [KodeEditorLabelTiming.sinceShownMs]. The clock is that of `withFrameMillis`
     */
    var shownAtMs: Long by mutableLongStateOf(0L)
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
    /** how long the rules of [KodeEditorSettleRule] wait by default before a label settles, as in the web client */
    const val SETTLE_MS = 3000L

    /** how long the calm label takes to morph between the name and the circle */
    const val MORPH_MS = 300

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
     * The name, which morphs into a circle once [settleRule] settles it, by default 3 seconds after it was last shown
     * in full, like in the web client. A mouse over it shows the name again.
     *
     * @param settleRule decides when the label shrinks
     * @param textStyle the style of the name
     * @param initialsStyle the style of the initials
     * @param avatar draws the picture of a user with a [payload][KodeEditorRemoteLabelState.payload] in the circle,
     * and in front of the name, e.g. the image the payload points to. Users without a payload, and all users if it is
     * null, get their initials in the circle and the name alone
     */
    fun calm(
        settleRule: KodeEditorSettleRule = KodeEditorSettleRule.afterShown(),
        textStyle: TextStyle = TextStyle,
        initialsStyle: TextStyle = InitialsStyle,
        avatar: (@Composable (KodeEditorRemoteLabelState) -> Unit)? = null,
    ) = KodeEditorRemoteLabel(settleRule) { state ->
        val picture = avatar.takeIf { state.payload != null }
        Calm(
            state = state,
            full = { NameContent(state = it, textStyle = textStyle, avatar = picture) },
            compact = {
                CircleContent {
                    if (picture != null) picture(it) else Initials(state = it, textStyle = initialsStyle)
                }
            },
        )
    }

    /**
     * @param settleMs how long the user rests before the label shrinks
     * @param textStyle the style of the name
     * @param initialsStyle the style of the initials
     * @param avatar draws the picture of a user with a payload
     */
    @Deprecated(
        "a rule decides when a label settles",
        ReplaceWith("calm(KodeEditorSettleRule.afterRest(settleMs), textStyle, initialsStyle, avatar)"),
    )
    fun calm(
        settleMs: Long,
        textStyle: TextStyle = TextStyle,
        initialsStyle: TextStyle = InitialsStyle,
        avatar: (@Composable (KodeEditorRemoteLabelState) -> Unit)? = null,
    ) = calm(KodeEditorSettleRule.afterRest(settleMs), textStyle, initialsStyle, avatar)

    /**
     * Shows [full] while the user moves their cursor or a mouse points at it, and [compact] once they rest, both on a
     * background of [color]. One morphs into the other in [MORPH_MS]: the background takes the size of the other, its
     * corners round to a circle or back, and the content fades out in the first half and the other one in in the
     * second, cut to the background. Without [KodeEditorRemoteLabelState.animates] it changes at once. A label of the
     * app can use it with contents of its own, or build its own morph from [KodeEditorRemoteLabelState.settled].
     *
     * @param modifier the modifier of the label
     * @param state the state of the label
     * @param full what is shown while the user writes, without a background, e.g. [NameContent]
     * @param compact what is shown while the user rests, without a background, e.g. [CircleContent]. As wide as high,
     * it is a circle
     * @param color the color of the background
     * @param cornerRadius the corners of the background around [full]
     * @param animationSpec how the morph goes from 0, [full], to 1, [compact], and back
     */
    @Composable
    fun Calm(
        modifier: Modifier = Modifier,
        state: KodeEditorRemoteLabelState,
        full: @Composable (KodeEditorRemoteLabelState) -> Unit,
        compact: @Composable (KodeEditorRemoteLabelState) -> Unit,
        color: Color = state.color,
        cornerRadius: Dp = ChipCorner,
        animationSpec: FiniteAnimationSpec<Float> = tween(MORPH_MS, easing = FastOutSlowInEasing),
    ) {
        val target = if (state.settled && !state.hovered) 1f else 0f
        // read only while placing and drawing, the morph does not compose the label again
        val morph = animateFloatAsState(
            targetValue = target,
            animationSpec = if (state.animates) animationSpec else snap(),
            label = "calm label",
        )
        val corner = with(LocalDensity.current) { cornerRadius.toPx() }
        Layout(
            modifier = modifier
                .graphicsLayer {
                    shape = RoundedCornerShape(lerp(corner, size.minDimension / 2, morph.value))
                    clip = true
                }
                .drawBehind { drawRect(color) },
            content = {
                full(state)
                compact(state)
            },
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val long = measurables[0].measure(loose)
            val short = measurables[1].measure(loose)
            val t = morph.value
            val width = lerp(long.width, short.width, t)
            val height = lerp(long.height, short.height, t)
            layout(width, height) {
                long.placeWithLayer(0, (height - long.height) / 2) { alpha = (1f - 2f * t).coerceIn(0f, 1f) }
                short.placeWithLayer(0, (height - short.height) / 2) { alpha = (2f * t - 1f).coerceIn(0f, 1f) }
            }
        }
    }

    /**
     * The name of the user, with their avatar in front of it, without a background, see [NameChip].
     *
     * @param modifier the modifier of the content
     * @param state the state of the label
     * @param textStyle the style of the name
     * @param textColor the color of the name, black or white by the color of the user if unspecified
     * @param padding the space around the name
     * @param avatar drawn in front of the name, as high as a line of the name, null draws none
     */
    @Composable
    fun NameContent(
        modifier: Modifier = Modifier,
        state: KodeEditorRemoteLabelState,
        textStyle: TextStyle = TextStyle,
        textColor: Color = Color.Unspecified,
        padding: PaddingValues = PaddingValues(horizontal = 3.dp),
        avatar: (@Composable (KodeEditorRemoteLabelState) -> Unit)? = null,
    ) {
        Row(modifier = modifier.padding(padding), verticalAlignment = Alignment.CenterVertically) {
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
     * What a circle shows, centered in a square as high as a line of the labels, without a background, see [Circle].
     *
     * @param modifier the modifier of the content
     * @param size the side of the square
     * @param content drawn in the middle, cut to the circle
     */
    @Composable
    fun CircleContent(
        modifier: Modifier = Modifier,
        size: Dp = lineSize(TextStyle),
        content: @Composable () -> Unit,
    ) {
        Box(modifier = modifier.size(size).clip(CircleShape), contentAlignment = Alignment.Center) {
            content()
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
        shape: Shape = RoundedCornerShape(ChipCorner),
        padding: PaddingValues = PaddingValues(horizontal = 3.dp),
        avatar: (@Composable (KodeEditorRemoteLabelState) -> Unit)? = null,
    ) {
        NameContent(
            modifier = modifier.background(state.color, shape),
            state = state,
            textStyle = textStyle,
            textColor = textColor,
            padding = padding,
            avatar = avatar,
        )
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
        CircleContent(modifier = modifier.background(state.color, CircleShape), size = size) {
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

    /** the corners of the chip of a name */
    private val ChipCorner = 3.dp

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
