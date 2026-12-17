# The text

The text of an editor lives in a `KodeEditorState`, and only there. The keyboard, the keys of a hardware keyboard and
the touch gestures change it directly, so there is no second copy that could get out of date. Your app reads the text
from the state, and changes it with the functions of the state.

```kotlin
val state = rememberKodeEditorState(initialText = "fun main() {}")

KodeEditor(state = state, languageRuleBook = ruleBook, colorScheme = colorScheme)

Button(onClick = { save(state.text) }) { Text("Save") }
```

`rememberKodeEditorState` creates the state and keeps it across recompositions. It takes the text to start with,
`initialText`, and the cursor or selection to start with, `initialSelection` (the start of the text by default). To keep
the state somewhere else, like in a view model, create it with `KodeEditorState(initialText, initialSelection)`.

!!! warning "The main thread"

    Call all functions of the state on the main thread.

## Reading it

| Property | What it is |
|---|---|
| `text` | the current text |
| `selection` | the current selection as a `TextRange`, its end is the cursor |
| `composition` | the range the soft keyboard is composing, usually the word being typed, or `null` |
| `value` | the text, the selection and the composition together, as a `TextFieldValue` |
| `version` | a number that changes with each change of the text |
| `canUndo`, `canRedo` | whether there is a change to undo or redo |

All of them are Compose state: a composable that reads one is composed again when it changes.

## Changes of the user

A `KodeEditorListener` learns about each change as it happens, within the call that made it:

```kotlin
DisposableEffect(state) {
    val listener = object : KodeEditorListener {
        override fun onLocalEdit(splice: TextSplice) {
            // the user changed the text
        }

        override fun onLocalSelection(selection: TextRange) {
            // the user or the app moved the cursor or the selection
        }
    }
    state.addListener(listener)
    onDispose { state.removeListener(listener) }
}
```

`TextSplice(start, removedLength, inserted)` is one change: at `start`, `removedLength` characters were removed and
`inserted` was inserted. Positions in the text are in UTF-16 characters, like the indices of a `String`.

| Function of the listener | Called when |
|---|---|
| `onLocalEdit(splice)` | the user changed the text, by the keyboard or an action of the editor like paste or undo |
| `onLocalSelection(selection)` | the user or the app moved the cursor or the selection, not when a change of the text moves it |
| `onStateChanged()` | the text, the selection or the composition changed |

Changes with `applyRemote` and `setText` are not reported to `onLocalEdit`.

## Changing it from the app

| Function | What it does |
|---|---|
| `setText(text, selection)` | replaces the whole text, like when another file is opened. Only the part that differs changes, and the undo history is cleared. Without a `selection`, the current one moves with the text |
| `edit(text, selection)` | changes the text as if the user did it: it can be undone and is reported to `onLocalEdit` |
| `replaceSelection(text)` | replaces the selection with `text` and puts the cursor behind it |
| `setSelection(selection)` | moves the cursor or the selection |
| `selectAll()` | selects the whole text |
| `undo()`, `redo()` | takes back the last change of the user, or does it again |
| `applyRemote(splices)` | applies changes that come from somewhere else, like another user. See [Others in the editor](others.md) |

While the editor has the focus, it [follows the cursor](view.md#following-the-cursor), so a function that moves the
cursor also scrolls to it. Otherwise they don't move the view: to show a place in the text, use the
[view state](view.md#scrolling-from-the-app).

## Styles on ranges of the text

`setRangeStyles` draws styles over ranges of the text from your app, for example a background behind a part:

```kotlin
state.setRangeStyles(
    listOf(AnnotatedString.Range(SpanStyle(background = Color.Yellow), start = 10, end = 20, tag = "mark")),
)
```

The ranges move with each change of the text: text inserted in front of a range moves it, text inserted inside it
becomes part of it, and removed text shrinks it. These styles win over the highlighting. Use styles that keep the size
of the text, like a color or a background: the positions of the cursor and of touches are measured without them.
`rangeStyles` returns the ranges as they are now.

## Read-only and disabled

| | Select and copy | Change the text | Tap, keys, focus | Zoom and scroll |
|---|---|---|---|---|
| default | yes | yes | yes | yes |
| `readOnly = true` | yes | no | yes | yes |
| `enabled = false` | no | no | no | yes |

`enabled = false` also makes the editor read-only, because `readOnly` is `!enabled` by default. Your app can still
change the text through the state.
