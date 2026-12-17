# The bar next to the text

Left of the text, the editor shows a bar with the line numbers. `gutterColumns` decides what the bar shows, from left
to right. A column draws one cell per line and can react to taps, which is enough for warning markers or bookmarks:

```kotlin
class WarningColumn(private val warnings: SnapshotStateList<Int>) : KodeEditorGutterColumn {
    override fun width(lineCount: Int) = 48

    override fun DrawScope.drawCell(cell: GutterCell) {
        if (cell.line in warnings) drawCircle(Color.Yellow, 12f, Offset(cell.width / 2, cell.height / 2))
    }

    override fun onTap(line: Int): Boolean {
        // show the warning of this line
        return line in warnings
    }
}

val warnings = remember { mutableStateListOf<Int>() }
val warningColumn = remember(warnings) { WarningColumn(warnings) }

KodeEditor(
    // ...
    gutterColumns = listOf(warningColumn, rememberLineNumberColumn(textStyle, colors)),
)
```

`WarningColumn` is a column 48 pixels wide that draws a yellow dot on each line in `warnings`. It comes first, so it is
left of the line numbers. Lines count from 0 for the first line, so the line with the number 1 is the line 0.

## A column

A `KodeEditorGutterColumn` has three functions:

| Function | What it does |
|---|---|
| `width(lineCount)` | the width of the column in pixels at zoom 1, for a document with `lineCount` lines |
| `DrawScope.drawCell(cell)` | draws what the column shows for one line, with the top left corner of the cell at the origin |
| `onTap(line)` | the user tapped the column on a line. Return `true` if the column did something with the tap, otherwise it places the cursor like any tap on the bar |

`GutterCell` is the space of one line: its `line`, `width` and `height`, the `baseline` of the text of the line, for
drawing text next to it, and `fullHeight`.

Columns draw instead of composing, so the bar stays cheap with a lot of visible lines. Reading Compose state in
`drawCell`, like `warnings` above, draws the bar again when that state changes. So the markers only have to be kept in
a state.

With [line wrapping](view.md#line-wrapping), a cell is on the first row of its line. A column that marks the whole line,
like who wrote it, can draw down to `cell.fullHeight`, the height of all rows of the line.

## Line numbers

`rememberLineNumberColumn(textStyle, colors, enabled)` is the column of the line numbers, and the default content of
the bar. It is as wide as the highest line number needs. Pass the `textStyle` and the `colors` of the editor, so the
numbers look like the text. When lines are added or removed, their numbers fade in and out (see
[Animations](animations.md)).

`gutterColumns = emptyList()` removes the bar. A [`foldProvider`](folding.md) adds a column with the fold arrows to the
end of the bar.

## Markers that move with the text

Columns work with line numbers. So a marker that belongs to a line has to move when an edit moves that line, for
example when the user inserts a line above it. There are two ways:

- Compute the markers from the text after each change, like warnings of a linter.
- Keep the markers yourself and move them with each change of the text, like bookmarks. `onStateChanged` of a
  [listener](text.md#changes-of-the-user) is called for the changes of the user and of others.

[Warnings and bookmarks](../guides/markers.md) shows both.
