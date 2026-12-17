# Usage

`KodeEditor` is one composable. Three parameters are required, all others have defaults:

```kotlin
KodeEditor(
    state = state,                       // the text, see The text
    languageRuleBook = ruleBook,         // the language, see Highlighting
    colorScheme = colorScheme,           // how the language looks, see Highlighting
    modifier = Modifier.fillMaxSize(),
    lineWrapping = true,                 // one of the optional parameters below
)
```

## All parameters

| Parameter | What it does | Default | Page |
|---|---|---|---|
| `state` | the text, its selection and its changes | required | [The text](text.md) |
| `languageRuleBook` | the language of the text | required | [Highlighting](highlighting.md) |
| `colorScheme` | how the language looks | required | [Highlighting](highlighting.md) |
| `modifier` | modifiers of the editor, its size included | `Modifier` | |
| `colors` | the colors of the editor itself: background, text, cursor, bar, folds, search and scrollbars | `KodeEditorDefaults.editorColors()` | [Colors](colors.md) |
| `textStyle` | the font and color of the text | `LocalTextStyle.current` | [Colors](colors.md#text-style) |
| `enabled` | whether the user can interact with the editor | `true` | [The text](text.md#read-only-and-disabled) |
| `readOnly` | whether the text can be selected but not changed | `!enabled` | [The text](text.md#read-only-and-disabled) |
| `lineWrapping` | whether long lines continue in the next row instead of scrolling sideways | `false` | [Zoom and scrolling](view.md#line-wrapping) |
| `minZoom`, `maxZoom` | the limits of the zoom | `0.25f`, `10f` | [Zoom and scrolling](view.md#zoom) |
| `keepCursorVisible` | whether the view follows the cursor while the editor has the focus | `true` | [Zoom and scrolling](view.md#following-the-cursor) |
| `keepViewOnRemoteChanges` | whether the view moves with the text that others insert or remove above what the user sees | `true` | [Others in the editor](others.md#the-view-of-the-user) |
| `viewState` | scrolls and zooms from the app, and tells what is visible | `rememberKodeEditorViewState()` | [Zoom and scrolling](view.md#scrolling-from-the-app) |
| `onUserMovedView` | called once per gesture of the user that moves the view | nothing | [Zoom and scrolling](view.md#when-the-user-moves-the-view) |
| `scrollbars` | whether scrollbars show up while the view moves | `true` | [Zoom and scrolling](view.md#scrollbars) |
| `scrollbarStyle` | the size of the scrollbars, and when they show and hide | `KodeEditorScrollbarStyle()` | [Zoom and scrolling](view.md#scrollbars) |
| `autoCorrect` | whether the keyboard may correct words on its own | `false` | [Keyboard](keyboard.md#the-soft-keyboard) |
| `keyBindings` | what the keys of a hardware keyboard do | `KodeEditorDefaults.keyBindings` | [Keyboard](keyboard.md) |
| `gutterColumns` | what the bar next to the text shows | the line numbers | [The bar next to the text](gutter.md) |
| `lineDecorations` | what the editor shows on whole lines | nothing | [Line decorations](decorations.md) |
| `overlay` | content on top of the text | nothing | [Overlay](decorations.md#overlay) |
| `onTextLayout` | called with the `KodeEditorLayout` when the text changed | nothing | [Overlay](decorations.md#the-layout-of-the-text) |
| `foldProvider` | what can be folded | the provider of the language of `languageRuleBook` | [Folding](folding.md) |
| `search` | highlights the matches of a search | `null` | [Search](search.md) |
| `animations` | what the editor animates | everything | [Animations](animations.md) |
| `remoteCursors` | the cursors and selections of other users | none | [Others in the editor](others.md#cursors-of-others) |
| `remoteCursorLabel` | draws a label at the cursor of each other user | `null`, no labels | [Others in the editor](others.md#names-of-others) |
