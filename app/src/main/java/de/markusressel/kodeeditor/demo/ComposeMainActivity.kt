package de.markusressel.kodeeditor.demo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RawRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import de.markusressel.kodeeditor.demo.ui.theme.KodeEditorTheme
import de.markusressel.kodeeditor.demo.ui.theme.Teal200
import de.markusressel.kodeeditor.library.compose.KodeEditor
import de.markusressel.kodeeditor.library.compose.KodeEditorDefaults
import de.markusressel.kodeeditor.library.compose.animation.KodeEditorAnimations
import de.markusressel.kodeeditor.library.compose.animation.KodeEditorAppearance
import de.markusressel.kodeeditor.library.compose.animation.KodeEditorLocalAnimations
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorLabels
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorRemoteCursor
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorRemoteLabel
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorRemoteLabelState
import de.markusressel.kodeeditor.library.compose.cursor.KodeEditorSettleRule
import de.markusressel.kodeeditor.library.compose.gutter.rememberLineNumberColumn
import de.markusressel.kodeeditor.library.compose.reveal.rememberKodeEditorReveal
import de.markusressel.kodeeditor.library.compose.search.KodeEditorSearch
import de.markusressel.kodeeditor.library.compose.search.KodeEditorSearchQuery
import de.markusressel.kodeeditor.library.compose.search.rememberKodeEditorSearch
import de.markusressel.kodeeditor.library.compose.state.KodeEditorListener
import de.markusressel.kodeeditor.library.compose.state.KodeEditorState
import de.markusressel.kodeeditor.library.compose.state.TextSplice
import de.markusressel.kodeeditor.library.compose.view.rememberKodeEditorViewState
import de.markusressel.kodehighlighter.language.markdown.MarkdownRuleBook
import de.markusressel.kodehighlighter.language.markdown.colorscheme.DarkBackgroundColorSchemeWithSpanStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ComposeMainActivity : ComponentActivity() {

    /** whether the scenario of the showcase mode plays, see [EXTRA_SHOWCASE_PLAY] */
    private var playShowcase by mutableStateOf(false)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_SHOWCASE_PLAY, false)) playShowcase = true
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // plays the scenario of the README animation, without the controls of the demo
        val showcase = intent.getBooleanExtra(EXTRA_SHOWCASE, false)
        if (showcase) {
            WindowCompat.getInsetsController(window, window.decorView).hide(WindowInsetsCompat.Type.systemBars())
        }
        setContent {
            KodeEditorTheme {
                val ruleBook = remember { MarkdownRuleBook() }
                val colorScheme = remember { DarkBackgroundColorSchemeWithSpanStyle() }

                Column(
                    modifier = Modifier.background(MaterialTheme.colorScheme.background),
                ) {
                    // not saveable, a large document does not fit into the saved instance state
                    val state = remember { KodeEditorState(readResourceFileAsText(R.raw.short_sample)) }
                    val agent = rememberKodeEditorReveal(state, "agent")
                    var readOnly by remember { mutableStateOf(showcase) }
                    val viewState = rememberKodeEditorViewState()
                    val search = rememberKodeEditorSearch(state)
                    var showSearch by remember { mutableStateOf(false) }

                    val columnWidth = with(LocalDensity.current) { 20.dp.roundToPx() }
                    val warnings = remember(columnWidth) { WarningColumn(columnWidth, Color(0xFFFFC107)) }
                    val bookmarks = remember(columnWidth) { BookmarkColumn(columnWidth, Teal200) }

                    DisposableEffect(state, warnings, bookmarks) {
                        var lastText = state.text
                        val lines = object : KodeEditorListener {
                            // remote changes of the agent move the lines too, so this does not use onLocalEdit
                            override fun onStateChanged() {
                                if (state.text == lastText) return
                                val edit = LineEdit(lastText, state.text)
                                bookmarks.onEdit(edit)
                                warnings.onEdit(edit)
                                lastText = state.text
                            }
                        }
                        state.addListener(lines)
                        onDispose {
                            state.removeListener(lines)
                        }
                    }

                    val text = state.text
                    LaunchedEffect(text) {
                        warnings.warnings = withContext(Dispatchers.Default) { findWarnings(text) }
                    }

                    var appearOn by remember { mutableStateOf(true) }
                    var bigChangesOn by remember { mutableStateOf(true) }
                    var appearMs by remember { mutableIntStateOf(if (showcase) SHOWCASE_APPEAR_MS else 320) }
                    var appearMaxMs by remember { mutableIntStateOf(if (showcase) SHOWCASE_APPEAR_MS else 1000) }
                    var appearSlide by remember { mutableIntStateOf(if (showcase) SHOWCASE_SLIDE_DP else 0) }
                    var showOptions by remember { mutableStateOf(false) }
                    // when a label shrinks: 3 s after it was shown in full like the web client, or after a rest
                    var labelsAfterRest by remember { mutableStateOf(false) }
                    val remoteLabel = remember(labelsAfterRest) {
                        demoLabel(
                            if (labelsAfterRest) KodeEditorSettleRule.afterRest() else KodeEditorSettleRule.afterShown(),
                        )
                    }
                    val scope = rememberCoroutineScope()
                    var janeTyping by remember { mutableStateOf<Job?>(null) }
                    // how much Jane typed behind her phrase, null while she only has it selected
                    var janeTyped by remember { mutableStateOf<Int?>(null) }

                    var agentWriting by remember { mutableStateOf<Job?>(null) }
                    // counted up to show the labels of the others for a moment
                    var labelSignal by remember { mutableIntStateOf(0) }
                    // not the head itself, that would compose all of this again for each step of the typing
                    val agentTyping by remember(agent) { derivedStateOf { agent.isRevealing } }
                    val agentBusy = agentTyping || agentWriting != null

                    /** the agent writes [text] in chunks at the start of the line of the cursor */
                    fun agentWrites(text: String) {
                        val cursor = state.selection.min
                        val position = state.text.lastIndexOf('\n', cursor - 1) + 1
                        agentWriting = scope.launch {
                            agentWrites(agent, position, text, chunked = true)
                            agentWriting = null
                        }
                    }

                    if (showcase) {
                        LaunchedEffect(Unit) {
                            snapshotFlow { playShowcase }.first { it }
                            playShowcase(state, viewState, agent) { janeTypes(state, human = false) { janeTyped = it } }
                        }
                    }

                    // scrolls sideways when it does not fit, e.g. on a narrow phone or with a large font
                    if (!showcase) Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (agentBusy) {
                            TextButton(
                                onClick = {
                                    agentWriting?.cancel()
                                    agentWriting = null
                                    agent.stop()
                                },
                            ) {
                                Text("Stop agent")
                            }
                        } else {
                            TextButton(onClick = { agentWrites(AGENT_TEXT) }) {
                                Text("Agent types")
                            }
                            TextButton(onClick = { agentWrites(AGENT_LONG_TEXT) }) {
                                Text("Agent chunks")
                            }
                        }
                        TextButton(onClick = { labelSignal++ }) {
                            Text("Show names")
                        }
                        TextButton(
                            enabled = janeTyping == null,
                            onClick = {
                                janeTyping = scope.launch {
                                    janeTypes(state, human = true) { janeTyped = it }
                                    janeTyping = null
                                }
                            },
                        ) {
                            Text("Jane types")
                        }
                        TextButton(onClick = { showOptions = !showOptions }) {
                            Text(if (showOptions) "Hide options" else "Options")
                        }
                        TextButton(
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch) search.query = null
                            },
                        ) {
                            Text("Search")
                        }
                        Text("Read only", color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Switch(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            checked = readOnly,
                            onCheckedChange = { readOnly = it },
                        )
                    }

                    warnings.selectedMessage?.let { message ->
                        Text(
                            modifier = Modifier.padding(4.dp),
                            text = message,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }

                    val editorTextStyle = LocalTextStyle.current.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        lineHeight = 14.sp,
                    )

                    if (showSearch) {
                        SearchBar(search) { match ->
                            scope.launch { viewState.scrollToRange(match.min, match.max) }
                        }
                    }

                    if (showOptions) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Appear animation", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            Switch(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                checked = appearOn,
                                onCheckedChange = { appearOn = it },
                            )
                            Text("Animate paste and undo", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            Switch(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                checked = bigChangesOn,
                                onCheckedChange = { bigChangesOn = it },
                            )
                            Text("Names shrink after a rest", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            Switch(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                checked = labelsAfterRest,
                                onCheckedChange = { labelsAfterRest = it },
                            )
                        }
                        OptionSlider("Fade of slow text (ms)", appearMs, 0..1000) { appearMs = it }
                        OptionSlider("Fade of fast text (ms)", appearMaxMs, 0..2000) { appearMaxMs = it }
                        OptionSlider("Slide (dp)", appearSlide, 0..20) { appearSlide = it }
                    }

                    KodeEditor(
                        onTextLayout = { agent.layout = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary)),
                        languageRuleBook = ruleBook,
                        colorScheme = colorScheme,
                        state = state,
                        readOnly = readOnly,
                        viewState = viewState,
                        search = search,
                        // only what the agent and Jane write appears animated, typed text is there at once
                        animations = KodeEditorAnimations(
                            appearance = if (appearOn) {
                                KodeEditorAppearance(
                                    durationMs = appearMs,
                                    maxDurationMs = appearMaxMs,
                                    slide = appearSlide.dp,
                                    local = KodeEditorLocalAnimations().takeIf { bigChangesOn },
                                )
                            } else {
                                null
                            },
                        ),
                        textStyle = editorTextStyle,
                        colors = KodeEditorDefaults.editorColors(),
                        lineWrapping = true,
                        lineDecorations = listOf(warnings),
                        gutterColumns = listOf(
                            bookmarks,
                            warnings,
                            rememberLineNumberColumn(editorTextStyle, KodeEditorDefaults.editorColors()),
                        ),
                        // the cursors of Jane and the agent, they glide with the appearance animation
                        remoteCursors = buildList {
                            val selectionStart = text.indexOf(JANE_PHRASE)
                            // the text can be edited, so the phrase may be gone
                            if (selectionStart >= 0) {
                                val phraseEnd = selectionStart + JANE_PHRASE.length
                                val typed = janeTyped
                                // her cursor follows what she types
                                val selection = if (typed == null) {
                                    TextRange(selectionStart, phraseEnd)
                                } else {
                                    TextRange(phraseEnd + typed)
                                }
                                add(remoteCursor("Jane", Teal200, selection, labelSignal, name = "Jane Doe"))
                            }
                            // between its chunks, the cursor of the agent stays behind what it wrote
                            val agentCursor = agent.head ?: agent.end?.takeIf { agentWriting != null }
                            agentCursor?.let { add(remoteCursor("Agent", AGENT_COLOR, TextRange(it), labelSignal, emoji = "🤖")) }
                        },
                        remoteCursorLabel = remoteLabel,
                    )
                }
            }
        }
    }

    /**
     * A simple search bar, an app styles its own
     *
     * @param search what it controls
     * @param onGoTo called with the match that next or previous went to
     */
    @Composable
    private fun SearchBar(search: KodeEditorSearch, onGoTo: (TextRange) -> Unit) {
        var find by remember { mutableStateOf("") }
        var replacement by remember { mutableStateOf("") }
        var regex by remember { mutableStateOf(false) }
        LaunchedEffect(find, regex) { search.query = KodeEditorSearchQuery(find, regex = regex) }
        val small = LocalTextStyle.current.copy(fontSize = 12.sp)
        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = find,
                onValueChange = { find = it },
                textStyle = small,
                singleLine = true,
                placeholder = { Text("Find", style = small) },
            )
            val position = search.currentIndex?.plus(1) ?: 0
            val count = "${search.matches.size}" + if (search.isLimited) "+" else ""
            Text(
                modifier = Modifier.padding(horizontal = 4.dp),
                text = search.error ?: "$position/$count",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
            )
            TextButton(onClick = { search.previous()?.let(onGoTo) }) { Text("↑") }
            TextButton(onClick = { search.next()?.let(onGoTo) }) { Text("↓") }
            Text(".*", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
            Switch(checked = regex, onCheckedChange = { regex = it })
        }
        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = replacement,
                onValueChange = { replacement = it },
                textStyle = small,
                singleLine = true,
                placeholder = { Text("Replace", style = small) },
            )
            TextButton(onClick = { if (search.replaceCurrent(replacement)) search.current?.let(onGoTo) }) {
                Text("Replace")
            }
            TextButton(onClick = { search.replaceAll(replacement) }) { Text("All") }
        }
    }

    @Composable
    private fun OptionSlider(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier.width(200.dp),
                text = "$label: $value",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
            )
            Slider(
                modifier = Modifier.weight(1f),
                value = value.toFloat(),
                valueRange = range.first.toFloat()..range.last.toFloat(),
                onValueChange = { onChange(it.toInt()) },
            )
        }
    }

    /**
     * another person, who types a line behind the phrase "Jane" selected, as remote changes that appear animated
     *
     * @param human whether she types like a person, see [TypingPace], or one key each [JANE_INTERVAL_MS] like in the
     * showcase
     * @param onTyped told how many characters Jane typed so far
     */
    private suspend fun janeTypes(state: KodeEditorState, human: Boolean, onTyped: (Int) -> Unit) {
        val keys = if (human) {
            humanKeystrokes(JANE_TEXT)
        } else {
            JANE_TEXT.map { TimedKeystroke(JANE_INTERVAL_MS, Keystroke.Type(it)) }
        }
        var typed = 0
        keys.forEach { (delayMs, key) ->
            delay(delayMs)
            // found again each time, the user may have changed the text in front of it meanwhile
            val anchor = state.text.indexOf(JANE_PHRASE).takeIf { it >= 0 } ?: return
            val cursor = anchor + JANE_PHRASE.length + typed
            when (key) {
                is Keystroke.Type -> {
                    val splice = TextSplice(cursor, 0, key.char.toString())
                    state.applyRemote(listOf(splice), appear = true, appearTag = "jane")
                    typed++
                }

                Keystroke.Backspace -> if (typed > 0) {
                    state.applyRemote(listOf(TextSplice(cursor - 1, 1, "")))
                    typed--
                }
            }
            onTyped(typed)
        }
    }

    private fun readResourceFileAsText(@RawRes resourceId: Int) =
        resources.openRawResource(resourceId).bufferedReader().readText()

}


private val AGENT_COLOR = Color(0xFFFF4081)

/**
 * the cursor of another user, a new [labelSignal] shows its label for a moment
 *
 * @param emoji shown by [demoLabel] instead of the initials, it is the payload of the cursor
 */
private fun remoteCursor(
    id: String,
    color: Color,
    selection: TextRange,
    labelSignal: Int,
    name: String = id,
    emoji: String? = null,
) = KodeEditorRemoteCursor(
    id = id,
    selections = listOf(selection),
    caretColor = color,
    selectionColor = color.copy(alpha = 0.3f),
    labelSignal = labelSignal,
    name = name,
    payload = emoji,
)

/**
 * A label of the app, built from the parts of [KodeEditorLabels]: the name on a chip, and once [settleRule] settles it
 * a circle with the initials, or with the emoji the app attached to the user
 */
private fun demoLabel(settleRule: KodeEditorSettleRule) = KodeEditorRemoteLabel(settleRule) { state ->
    val emoji = state.payload as? String
    val avatar: (@Composable (KodeEditorRemoteLabelState) -> Unit)? = emoji?.let { shown -> { Emoji(shown) } }
    KodeEditorLabels.Calm(
        state = state,
        full = { KodeEditorLabels.NameContent(state = it, avatar = avatar) },
        compact = {
            KodeEditorLabels.CircleContent {
                if (emoji != null) Emoji(emoji) else KodeEditorLabels.Initials(state = it)
            }
        },
    )
}

@Composable
private fun Emoji(emoji: String) {
    Text(text = emoji, fontSize = 8.sp, lineHeight = 10.sp)
}

/** what Jane has selected, and types behind */
private const val JANE_PHRASE = "syntax highlighting"
internal const val JANE_TEXT = " (Jane: this line appears as I type it)"
private const val JANE_INTERVAL_MS = 90L

/** how far the text of the agent and Jane rises into its place in the showcase */
private const val SHOWCASE_SLIDE_DP = 4

/**
 * the appear duration the README animation was recorded with, for slow and fast text, see
 * docs/development/showcase.md
 */
private const val SHOWCASE_APPEAR_MS = 250

@Preview(showBackground = true)
@Composable
private fun DefaultPreview() {
    KodeEditorTheme {
        val state = remember {
            val initialText = """
                # Heading
                    
                Heading Test
                    
                ## Subheading
                    
                Subheading Text
                """.trimIndent()
            KodeEditorState(initialText)
        }

        KodeEditor(
            languageRuleBook = MarkdownRuleBook(),
            colorScheme = DarkBackgroundColorSchemeWithSpanStyle(),
            state = state,
        )
    }
}