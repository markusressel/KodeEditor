# Public API

The public types of KodeEditor by package, each with the page that describes it. All packages start with
`de.markusressel.kodeeditor.library.compose`. Each type has a KDoc in the
[source code](https://github.com/markusressel/KodeEditor/tree/master/library/src/main/java/de/markusressel/kodeeditor/library/compose)
with every detail.

## `compose`

| Type | What it is | Page |
|---|---|---|
| `KodeEditor` | the editor | [Usage](../usage/index.md) |
| `KodeEditorColors`, `KodeEditorDefaults` | the colors of the editor, and its default colors and keys | [Colors](../usage/colors.md), [Keyboard](../usage/keyboard.md) |

## `compose.state`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorState`, `rememberKodeEditorState` | the text, its selection and its changes | [The text](../usage/text.md) |
| `KodeEditorListener` | learns about the changes of the text and the selection | [The text](../usage/text.md#changes-of-the-user) |
| `TextSplice` | one change of the text | [The text](../usage/text.md#changes-of-the-user) |

## `compose.view`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorViewState`, `rememberKodeEditorViewState` | scrolls, zooms and folds from the app | [Zoom and scrolling](../usage/view.md#scrolling-from-the-app) |
| `LinePosition` | a line and a place in it | [Zoom and scrolling](../usage/view.md#scrolling-from-the-app) |
| `KodeEditorScrollbarStyle` | how the scrollbars look and when they show | [Zoom and scrolling](../usage/view.md#scrollbars) |
| `ZoomLayout` | pans and zooms its content with touch gestures, which the editor uses | |

## `compose.layout`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorLayout` | where the text is drawn | [Line decorations and overlay](../usage/decorations.md#the-layout-of-the-text) |

## `compose.gutter`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorGutterColumn`, `GutterCell` | a column of the bar next to the text, and the cell of one line | [The bar next to the text](../usage/gutter.md) |
| `rememberLineNumberColumn` | the column of the line numbers | [The bar next to the text](../usage/gutter.md#line-numbers) |
| `KodeEditorLineDecoration`, `DecoratedLine` | something on whole lines, and the area of one line | [Line decorations](../usage/decorations.md) |

## `compose.fold` and `compose.fold.providers`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorFoldProvider`, `FoldRegion`, `InlineFold` | finds what can be folded | [Folding](../usage/folding.md#writing-a-provider) |
| `KodeEditorFoldProviders` | the built-in providers by language | [Folding](../usage/folding.md#built-in-providers) |
| `CFoldProvider` … `YamlFoldProvider` | a provider for each language of KodeHighlighter | [Folding](../usage/folding.md#built-in-providers) |
| `BraceFoldProvider`, `BraceStringSyntax`, `IndentFoldProvider` | providers for other languages | [Folding](../usage/folding.md#providers-for-other-languages) |

## `compose.search`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorSearch`, `rememberKodeEditorSearch` | finds and replaces text | [Search](../usage/search.md) |
| `KodeEditorSearchQuery` | what to find | [Search](../usage/search.md#what-to-find) |

## `compose.input`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorKeyBinding`, `KodeEditorKeyAction` | a key combination and what it does | [Keyboard](../usage/keyboard.md#changing-the-keys) |

## `compose.animation`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorAnimations` | what the editor animates | [Animations](../usage/animations.md) |
| `KodeEditorAppearance`, `KodeEditorLocalAnimations` | how changes of others and big changes of the user appear | [Animations](../usage/animations.md#changes-of-others-and-big-changes) |

## `compose.reveal`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorReveal`, `rememberKodeEditorReveal` | reveals text that arrives in chunks | [Others in the editor](../usage/others.md#text-that-an-agent-writes) |

## `compose.cursor`

| Type | What it is | Page |
|---|---|---|
| `KodeEditorRemoteCursor`, `KodeEditorLabelVisibility` | the cursors of another user | [Others in the editor](../usage/others.md#cursors-of-others) |
| `KodeEditorCursorGlide` | how those cursors move | [Animations](../usage/animations.md#changes-of-others-and-big-changes) |
| `KodeEditorRemoteLabel`, `KodeEditorRemoteLabelState`, `KodeEditorLabels` | the label at the cursor of another user | [Others in the editor](../usage/others.md#names-of-others) |
| `KodeEditorSettleRule`, `KodeEditorLabelTiming` | when a label settles | [Others in the editor](../usage/others.md#names-of-others) |
