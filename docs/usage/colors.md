# Colors and text style

The [color scheme](highlighting.md) colors the highlighted parts of the text. Everything else has the colors of
`colors` and the style of `textStyle`:

```kotlin
KodeEditor(
    state = state,
    languageRuleBook = ruleBook,
    colorScheme = colorScheme,
    colors = KodeEditorDefaults.editorColors(
        textFieldBackgroundColor = Color(0xFF1E1E1E),
        lineNumberBackgroundColor = Color(0xFF252526),
        lineNumberTextColor = Color(0xFF858585),
    ),
    textStyle = LocalTextStyle.current.copy(color = Color(0xFFD4D4D4), fontFamily = FontFamily.Monospace),
)
```

Here the text is on a dark gray, the bar with the line numbers on a slightly lighter gray, and the numbers are a
muted gray.

## Colors

`KodeEditorDefaults.editorColors()` takes these colors. Each has a default, so pass only the ones you want to change:

| Parameter | What it colors | Default |
|---|---|---|
| `textFieldBackgroundColor` | the background behind the text | `surface` of the `MaterialTheme` |
| `textFieldColors` | the text and the cursor, see below | `KodeTextFieldDefaults.textFieldColors()` |
| `lineNumberBackgroundColor` | the background of the bar next to the text | `surface` of the `MaterialTheme` |
| `lineNumberTextColor` | the line numbers and the fold arrows | `onSurface` of the `MaterialTheme` |
| `foldedLineBackgroundColor` | the background of a folded line, should not be opaque | a part of the selection color |
| `foldPlaceholderColor` | the `⋯` behind a folded line | a part of the line number color |
| `inlineFoldBackgroundColor` | the box of a folded part of a line | a part of the selection color |
| `inlineFoldTextColor` | the text in that box | the line number color |
| `searchMatchBackgroundColor` | the background of the matches of a [search](search.md), should not be opaque | a light amber |
| `currentSearchMatchBackgroundColor` | the background of the current match | a stronger amber |
| `scrollbarColor` | the thumbs of the [scrollbars](view.md#scrollbars) | a part of the line number color |

`textFieldColors` comes from KodeHighlighter: `KodeTextFieldDefaults.textFieldColors(textColor, disabledTextColor,
cursorColor)`. Its `cursorColor` is the color of the cursor. Its text color is only used when `textStyle` has no
color. Its defaults come from Material 2, not from your Material 3 theme: the cursor is Material 2's default primary
color. To give the cursor the color of your theme, pass it:

```kotlin
colors = KodeEditorDefaults.editorColors(
    textFieldColors = KodeTextFieldDefaults.textFieldColors(cursorColor = MaterialTheme.colorScheme.primary),
)
```

The selection and the selection handles take their colors from `LocalTextSelectionColors`, like a text field of
Compose:

```kotlin
CompositionLocalProvider(
    LocalTextSelectionColors provides TextSelectionColors(
        handleColor = Color.Cyan,
        backgroundColor = Color(0x5500FFFF),
    ),
) {
    KodeEditor(state = state, languageRuleBook = ruleBook, colorScheme = colorScheme)
}
```

`KodeEditorColors` is an interface, like the colors of Material components: an app can also implement it, for example
to change the colors while the user picks them.

## Text style

`textStyle` is the style of the text: its font, size and color. By default it is `LocalTextStyle.current`.

- Give it a color. Without one, the text gets the text color of `textFieldColors`, which comes from Material 2 and is
  black in a Material 3 app.
- A monospaced font makes [line wrapping](view.md#line-wrapping) cheap for long documents. With other fonts, the
  editor has to measure each long line.
- All lines have the same height. A color scheme whose style has a larger font size, like for a heading, doesn't make
  its line taller.

The line numbers of the default bar use the same style, in `lineNumberTextColor`.
