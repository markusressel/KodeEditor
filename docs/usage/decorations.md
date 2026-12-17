# Line decorations and overlay

Line decorations show something on whole lines: a background behind the text, text behind the end of the line, or
both. The overlay draws anything on top of the text.

## Line decorations

```kotlin
class ErrorLines(private val errors: SnapshotStateMap<Int, String>) : KodeEditorLineDecoration {
    override fun DrawScope.drawBackground(line: DecoratedLine) {
        if (line.line in errors) drawRect(Color.Red.copy(alpha = 0.15f), size = Size(line.width, line.height))
    }

    override fun trailingText(line: Int) = errors[line]?.let { AnnotatedString("  $it", SpanStyle(Color.Red)) }

    override fun onTrailingTextTap(line: Int): Boolean {
        // show the whole error of this line
        return line in errors
    }
}

val errors = remember { mutableStateMapOf<Int, String>() }
val errorLines = remember(errors) { ErrorLines(errors) }

KodeEditor(
    // ...
    lineDecorations = listOf(errorLines),
)
```

`ErrorLines` gives each line with an error a light red background, and shows the error in red behind the end of the
line. This fits a highlight of the current line, lines with errors, changed lines, or notes next to the code.

A `KodeEditorLineDecoration` has three functions, all optional:

| Function | What it does |
|---|---|
| `DrawScope.drawBackground(line)` | draws behind the selection and the text of a line. Use a color that is not opaque, so decorations below stay visible |
| `trailingText(line)` | text that is shown behind the end of a line, `null` for none. It is not part of the text, so the cursor can't get into it. With line wrapping, it is cut off at the end of the row |
| `onTrailingTextTap(line)` | the user tapped the trailing text of a line. Return `true` if the decoration did something with the tap |

`DecoratedLine` is the area of one line, which covers all of its rows: its `line`, `width` and `height`, and
`textStart`, where the text of the line starts in the area. The `width` reaches beyond the edges of the editor.

The editor asks decorations only about lines that are visible, so they stay cheap with a long text. Reading Compose
state in them, like `errors` above, shows the decoration again when that state changes. Several decorations are drawn
from bottom to top in the order of the list.

Like the [columns of the bar](gutter.md#markers-that-move-with-the-text), decorations work with line numbers, so what
belongs to a line has to move when an edit moves that line.

## Overlay

To mark a part of a line or to draw on top of the text, use `overlay`. Its content moves with the zoom and the scroll,
and gets the `KodeEditorLayout` of the text:

```kotlin
KodeEditor(
    // ...
    overlay = { layout ->
        val cursorRect = layout.getCursorRect(markerPosition)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawLine(Color.Red, cursorRect.topCenter, cursorRect.bottomCenter, strokeWidth = 2.dp.toPx())
        }
    },
)
```

This draws a red line at `markerPosition`, a position in the text.

- The content is placed in the coordinates of the text: draw at the places the layout returns.
- Its box has the size of the editor, not of the whole text. The content is not clipped to that box, so draw anywhere in
  the text.
- The content should not consume touches, or the editor won't get them.

The cursors and names of other users have their own parameters, see [Others in the editor](others.md).

## The layout of the text

`KodeEditorLayout` tells where the text is. The overlay gets it, and `onTextLayout` is called with it when the text
changed.

| Member | What it is |
|---|---|
| `text`, `lineCount`, `lineHeight`, `contentSize` | the text, its number of lines, the height of a row, and the size of the whole text |
| `getLineForOffset(offset)`, `getLineStart(line)`, `getLineEnd(line)` | between positions in the text and lines |
| `getLineTop(line)`, `getLineBottom(line)`, `getLineBaseline(line)`, `getLineForVerticalPosition(y)` | between lines and heights |
| `getCursorRect(offset)`, `getPathForRange(start, end)` | where a cursor or a range is drawn |
| `getOffsetForPosition(position)`, `getWordBoundary(offset)` | the position at a point, and the word around a position |
| `isLineHidden(line)`, `collapsedRangeAt(offset)` | whether a line is in a fold, and the folded range at a position |
