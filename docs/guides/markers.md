# Warnings and bookmarks

This guide adds two columns to [the bar next to the text](../usage/gutter.md): warnings that a check finds in the text,
and bookmarks that the user sets with a tap. The demo app has both, in
[`DemoGutterColumns.kt`](https://github.com/markusressel/KodeEditor/blob/master/app/src/main/java/de/markusressel/kodeeditor/demo/DemoGutterColumns.kt).

The difference between the two: warnings come from the text, so they are found again after each change. Bookmarks are
the user's, so your app keeps them, and moves each one with the text of its line.

## Warnings

A check finds the warnings in the text, for example a line with a `TODO`:

```kotlin
fun findWarnings(text: String): Map<Int, String> = buildMap {
    text.lineSequence().forEachIndexed { line, content ->
        if ("TODO" in content) put(line, "This line has a TODO")
    }
}
```

The column draws a marker on each line with a warning, and the same class gives those lines a background as a
[line decoration](../usage/decorations.md):

```kotlin
class WarningColumn(private val width: Int, private val color: Color) :
    KodeEditorGutterColumn, KodeEditorLineDecoration {

    // an equal map changes nothing, so typing within a line doesn't draw the bar again
    var warnings by mutableStateOf(emptyMap<Int, String>())

    override fun width(lineCount: Int) = width

    override fun DrawScope.drawCell(cell: GutterCell) {
        if (cell.line in warnings) drawCircle(color, cell.width / 3, Offset(cell.width / 2, cell.height / 2))
    }

    override fun DrawScope.drawBackground(line: DecoratedLine) {
        if (line.line in warnings) drawRect(color.copy(alpha = 0.12f), size = Size(line.width, line.height))
    }
}
```

The screen runs the check after each change, on another thread, and hands the result to the column:

```kotlin
val state = rememberKodeEditorState(initialText = text)
val textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onSurface)
val colors = KodeEditorDefaults.editorColors()
val width = with(LocalDensity.current) { 20.dp.roundToPx() }
val warnings = remember(width) { WarningColumn(width, Color(0xFFFFC107)) }

val current = state.text
LaunchedEffect(current) {
    warnings.warnings = withContext(Dispatchers.Default) { findWarnings(current) }
}

KodeEditor(
    state = state,
    languageRuleBook = ruleBook,
    colorScheme = colorScheme,
    gutterColumns = listOf(warnings, rememberLineNumberColumn(textStyle, colors)),
    lineDecorations = listOf(warnings),
    textStyle = textStyle,
    colors = colors,
)
```

`state.text` is Compose state, so the `LaunchedEffect` runs again for each new text. `warnings` is a `mutableStateOf`,
so the bar draws again when it changes.

## Bookmarks

A tap on the column sets a bookmark on that line, or removes it:

```kotlin
class BookmarkColumn(private val width: Int, private val color: Color) : KodeEditorGutterColumn {
    val lines = mutableStateListOf<Int>()

    override fun width(lineCount: Int) = width

    override fun DrawScope.drawCell(cell: GutterCell) {
        if (cell.line in lines) drawCircle(color, cell.width / 3, Offset(cell.width / 2, cell.height / 2))
    }

    override fun onTap(line: Int): Boolean {
        if (!lines.remove(line)) lines += line
        return true
    }
}
```

`onTap` returns `true`, so the tap only sets the bookmark and doesn't move the cursor.

When the user inserts a line above a bookmark, the text of the bookmarked line moves down one line, and the bookmark has
to move with it. A listener sees each change of the text, of the user and of others, in `onStateChanged`:

```kotlin
val bookmarks = remember(width) { BookmarkColumn(width, Color(0xFF03DAC5)) }

DisposableEffect(state, bookmarks) {
    var lastText = state.text
    val listener = object : KodeEditorListener {
        override fun onStateChanged() {
            if (state.text == lastText) return
            val edit = LineEdit(lastText, state.text)
            val moved = bookmarks.lines.mapNotNull(edit::lineAfterEdit).distinct()
            bookmarks.lines.clear()
            bookmarks.lines += moved
            lastText = state.text
        }
    }
    state.addListener(listener)
    onDispose { state.removeListener(listener) }
}
```

`LineEdit` compares the text before and after a change, and tells where the text of each old line is now, or `null` if
the line was removed. It is not part of the library: copy it from the demo app,
[`LineEdit.kt`](https://github.com/markusressel/KodeEditor/blob/master/app/src/main/java/de/markusressel/kodeeditor/demo/LineEdit.kt).

`onStateChanged` is also called when only the selection changes, so the listener first checks whether the text changed.

## Both together

The columns go into the bar from left to right:

```kotlin
gutterColumns = listOf(bookmarks, warnings, rememberLineNumberColumn(textStyle, colors)),
```

A [fold provider](../usage/folding.md) adds its arrows behind them, at the end of the bar.
