package de.markusressel.kodeeditor.library.compose

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.markusressel.kodeeditor.library.compose.animation.KodeEditorAnimations
import de.markusressel.kodeeditor.library.compose.animation.KodeEditorAppearance
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorLabels
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorRemoteCursor
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorRemoteLabel
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorRemoteLabelState
import de.markusressel.kodeeditor.library.compose.state.KodeEditorState
import de.markusressel.kodehighlighter.core.LanguageRuleBook
import de.markusressel.kodehighlighter.core.StyleFactory
import de.markusressel.kodehighlighter.core.colorscheme.ColorScheme
import de.markusressel.kodehighlighter.core.rule.LanguageRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** what an app attaches to a user, e.g. their avatar */
private data class Avatar(val url: String)

/** shows an editor with the cursor of Jane and a label of the app, and tells what the label got */
private class LabelScene(private val rule: ComposeContentTestRule) {
    companion object {
        const val LABEL = "label"
    }

    private val noRules = object : LanguageRuleBook {
        override fun getRules() = emptyList<LanguageRule>()
    }

    private val noColors = object : ColorScheme<SpanStyle> {
        override fun getStyles(type: LanguageRule) = emptySet<StyleFactory<SpanStyle>>()
    }

    val state = KodeEditorState((0 until 20).joinToString("\n") { "line number $it with some text" })
    val avatar = Avatar("https://example.com/jane.png")
    val cursor: MutableState<KodeEditorRemoteCursor> = mutableStateOf(janeAt(40))

    /** the state the label got */
    var seen: KodeEditorRemoteLabelState? = null
    var compositions = 0

    /** a label that only reads the name, color and payload */
    val recording = KodeEditorRemoteLabel {
        seen = it
        SideEffect { compositions++ }
        it.name
        it.payload
        Box(Modifier.size(10.dp).background(it.color).testTag(LABEL))
    }

    fun janeAt(offset: Int, payload: Any? = avatar) = KodeEditorRemoteCursor(
        id = "jane",
        selections = listOf(TextRange(offset)),
        caretColor = Color.Red,
        selectionColor = Color.Green.copy(alpha = 0.5f),
        name = "Jane Doe",
        payload = payload,
    )

    fun show(animations: KodeEditorAnimations, label: KodeEditorRemoteLabel = recording) {
        rule.setContent {
            KodeEditor(
                modifier = Modifier.size(400.dp).testTag("editor"),
                state = state,
                languageRuleBook = noRules,
                colorScheme = noColors,
                animations = animations,
                gutterColumns = emptyList(),
                remoteCursors = listOf(cursor.value),
                remoteCursorLabel = label,
            )
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
    }

    /** lets one frame pass, and tells the flows about the changes of the state like the frame clock of an app */
    fun frame() {
        Snapshot.sendApplyNotifications()
        rule.mainClock.advanceTimeByFrame()
    }

    fun pass(ms: Long) {
        frame()
        rule.mainClock.advanceTimeBy(ms)
        frame()
    }

    fun moveTo(offset: Int) {
        rule.runOnIdle { cursor.value = janeAt(offset, cursor.value.payload) }
        frame()
    }

    /** where the label is in the editor, and how big */
    fun labelBounds(): Pair<Offset, Float> {
        val editor = rule.onNodeWithTag("editor").fetchSemanticsNode()
        val label = rule.onNodeWithTag(LABEL, useUnmergedTree = true).fetchSemanticsNode()
        val center = label.positionInRoot - editor.positionInRoot +
            Offset(label.size.width / 2f, label.size.height / 2f)
        return center to label.size.width.toFloat()
    }

    fun labelWidth(): Float = labelBounds().second

    /** moves the mouse to [position] in the editor, the input is only handled while the clock runs */
    fun pointAt(position: Offset) {
        rule.mainClock.autoAdvance = true
        rule.onNodeWithTag("editor").performMouseInput { moveTo(position) }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
        repeat(3) { frame() }
    }

    /** a [label] that the tests can find */
    fun tagged(label: KodeEditorRemoteLabel) = KodeEditorRemoteLabel(label.settleMs) {
        seen = it
        Box(Modifier.testTag(LABEL)) { label.content(it) }
    }
}

@OptIn(ExperimentalTestApi::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, sdk = [36], qualifiers = "w411dp-h891dp")
class RemoteCursorLabelTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val scene = LabelScene(composeRule)

    private val glide = KodeEditorAnimations(appearance = KodeEditorAppearance())

    @Test
    fun `the label gets the name, the color and the payload of the user`() {
        scene.show(glide)
        val first = scene.seen!!

        assertEquals("jane", first.id)
        assertEquals("Jane Doe", first.name)
        assertEquals(Color.Red, first.color)
        assertSame(scene.avatar, first.payload)

        val other = Avatar("https://example.com/other.png")
        composeRule.runOnIdle { scene.cursor.value = scene.janeAt(40, other) }
        scene.frame()

        assertSame("a new payload is passed on", other, scene.seen!!.payload)
    }

    @Test
    fun `the label settles after its user rested, and not before`() {
        scene.show(glide)
        val label = scene.seen!!
        val start = label.settled
        scene.pass(KodeEditorLabels.SETTLE_MS - 200)
        val early = label.settled
        scene.pass(400)
        val rested = label.settled
        scene.moveTo(42)
        scene.frame()
        val moved = label.settled
        scene.pass(KodeEditorLabels.SETTLE_MS - 200)
        val writing = label.settled
        scene.pass(400)

        assertFalse("not at the start", start)
        assertFalse("not before the time", early)
        assertTrue("after the time", rested)
        assertFalse("a move ends it at once", moved)
        assertFalse("not before the time after the move", writing)
        assertTrue("again after the time", label.settled)
    }

    @Test
    fun `the app decides how long a user rests before the label settles`() {
        scene.show(glide, scene.tagged(KodeEditorRemoteLabel(settleMs = 500) {}))
        scene.pass(400)
        val early = scene.seen!!.settled
        scene.pass(200)

        assertFalse(early)
        assertTrue(scene.seen!!.settled)
    }

    @Test
    fun `moves of the cursor do not compose a label again that only shows the user`() {
        scene.show(glide)
        val before = scene.compositions
        repeat(10) {
            scene.moveTo(41 + it)
            scene.frame()
        }

        assertEquals(before, scene.compositions)
    }

    @Test
    fun `the label knows when a mouse points at it`() {
        scene.show(glide)
        val (center) = scene.labelBounds()
        scene.pointAt(center)
        val over = scene.seen!!.hovered
        scene.pointAt(Offset(390f, 390f))

        assertTrue("over it", over)
        assertFalse("away from it", scene.seen!!.hovered)
    }

    @Test
    fun `the label is above its cursor, and knows it`() {
        scene.show(glide)

        assertFalse(scene.seen!!.below)
        assertTrue(scene.seen!!.animates)
    }

    @Test
    fun `the calm label shrinks to a circle once its user rests, and shows the name again for a mouse`() {
        scene.show(glide, scene.tagged(KodeEditorLabels.calm()))
        val writing = scene.labelWidth()
        scene.pass(KodeEditorLabels.SETTLE_MS + 100)
        // it shrinks in a few frames
        repeat(20) { scene.frame() }
        val (center, resting) = scene.labelBounds()
        scene.pointAt(center)
        repeat(20) { scene.frame() }
        val hovered = scene.labelWidth()

        assertTrue("smaller: $writing, $resting", resting < writing / 2)
        assertEquals("the name again", writing, hovered, 0.5f)
    }

    @Test
    fun `the calm label shrinks in a few frames, not at once`() {
        scene.show(glide, scene.tagged(KodeEditorLabels.calm()))
        val writing = scene.labelWidth()
        scene.pass(KodeEditorLabels.SETTLE_MS + 100)
        scene.frame()
        val between = scene.labelWidth()

        assertTrue("on its way: $writing, $between", between < writing && between > writing / 3)
    }

    @Test
    fun `the calm label morphs without being composed again for each frame`() {
        var compositions = 0
        val calm = KodeEditorRemoteLabel { state ->
            SideEffect { compositions++ }
            KodeEditorLabels.Calm(
                state = state,
                full = { KodeEditorLabels.NameContent(state = it) },
                compact = { KodeEditorLabels.CircleContent { KodeEditorLabels.Initials(state = it) } },
            )
        }
        scene.show(glide, scene.tagged(calm))
        val writing = scene.labelWidth()
        scene.pass(KodeEditorLabels.SETTLE_MS + 100)
        val settled = compositions
        val widths = (0 until 20).map {
            scene.frame()
            scene.labelWidth()
        }

        assertEquals("composed once for the settle only", settled, compositions)
        assertTrue("narrower frame by frame: $writing $widths", widths.zipWithNext().all { (a, b) -> b <= a })
        assertTrue("several steps on its way: $widths", widths.distinct().size > 5)
    }

    @Test
    fun `without an appearance the label settles too, at once`() {
        scene.show(KodeEditorAnimations(appearance = null), scene.tagged(KodeEditorLabels.calm()))
        val writing = scene.labelWidth()
        val animates = scene.seen!!.animates
        scene.pass(KodeEditorLabels.SETTLE_MS + 100)
        scene.frame()

        assertFalse(animates)
        assertTrue(scene.seen!!.settled)
        assertTrue("shrunk at once", scene.labelWidth() < writing / 2)
    }
}

@OptIn(ExperimentalTestApi::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, sdk = [36], qualifiers = "w411dp-h891dp")
class RemoteCursorLabelWithoutAnimationsTest {

    @get:Rule
    val composeRule = createComposeRule(
        effectContext = object : MotionDurationScale {
            override val scaleFactor = 0f
        },
    )

    private val scene = LabelScene(composeRule)

    @Test
    fun `the label settles and shrinks at once when the system turns animations off`() {
        scene.show(KodeEditorAnimations(appearance = KodeEditorAppearance()), scene.tagged(KodeEditorLabels.calm()))
        val writing = scene.labelWidth()
        scene.pass(KodeEditorLabels.SETTLE_MS + 100)
        scene.frame()

        assertFalse(scene.seen!!.animates)
        assertTrue(scene.seen!!.settled)
        assertTrue("shrunk at once", scene.labelWidth() < writing / 2)
    }
}

/** draws the labels of [KodeEditorLabels] on their own, and looks at their pixels */
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, sdk = [36], qualifiers = "w411dp-h891dp")
class KodeEditorLabelsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val jane = KodeEditorRemoteCursor(
        id = "jane",
        selections = emptyList(),
        caretColor = Color(0xFF2962FF),
        selectionColor = Color.Transparent,
        name = "Jane Doe",
    )

    private fun draw(label: KodeEditorRemoteLabel, settled: Boolean = false) {
        val state = KodeEditorRemoteLabelState(mutableStateOf(jane)).apply { this.settled = settled }
        composeRule.setContent {
            Box(Modifier.background(Color.White)) {
                Box(Modifier.testTag("label")) { label.content(state) }
            }
        }
    }

    private fun pixels() = composeRule.onNodeWithTag("label").captureToImage().toPixelMap()

    @Test
    fun `the name is white on a chip of the color of the user`() {
        draw(KodeEditorLabels.name())
        val image = pixels()
        val colors = (0 until image.width).flatMap { x -> (0 until image.height).map { image[x, it] } }

        assertTrue("wide: ${image.width}x${image.height}", image.width > image.height * 2)
        assertTrue("of the color of the user", colors.count { it == jane.caretColor } > colors.size / 3)
        assertTrue("with a white name", colors.any { it.red > 0.9f && it.green > 0.9f && it.blue > 0.9f })
    }

    @Test
    fun `the initials are in a circle of the color of the user`() {
        draw(KodeEditorLabels.initials())
        val image = pixels()
        val colors = (0 until image.width).flatMap { x -> (0 until image.height).map { image[x, it] } }

        assertEquals("round", image.width, image.height)
        // inside the edge, which is smoothed
        assertEquals("of the color of the user", jane.caretColor, image[image.width / 2, 3])
        assertTrue("cut to the circle", image[0, 0] != jane.caretColor)
        assertTrue("with white initials", colors.any { it.red > 0.9f && it.green > 0.9f && it.blue > 0.9f })
    }

    @Test
    fun `the calm label of a user who writes is the name`() {
        draw(KodeEditorLabels.calm())
        val image = pixels()

        assertTrue(image.width > image.height * 2)
    }

    @Test
    fun `the calm label of a user who rests is the circle`() {
        draw(KodeEditorLabels.calm(), settled = true)
        val image = pixels()

        assertEquals(image.width, image.height)
    }

    @Test
    fun `the initials are the first letters of the first two words`() {
        assertEquals("JD", KodeEditorLabels.initialsOf("Jane Doe"))
        assertEquals("JD", KodeEditorLabels.initialsOf("jane.doe@example.com"))
        assertEquals("A", KodeEditorLabels.initialsOf("agent"))
        assertEquals("MR", KodeEditorLabels.initialsOf("  Markus  Ressel  Jr"))
        assertEquals("", KodeEditorLabels.initialsOf(" - "))
    }

    @Test
    fun `the text is black on a light color and white on a dark one`() {
        assertEquals(Color.Black, KodeEditorLabels.contentColorOf(Color(0xFF80CBC4)))
        assertEquals(Color.White, KodeEditorLabels.contentColorOf(Color(0xFF2962FF)))
    }
}
