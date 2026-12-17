# Following a preview or a cursor

This guide moves the view of the editor from your app: first along with the cursor of another user, then in step with
a preview of the text next to the editor. Both use the [view state](../usage/view.md#scrolling-from-the-app).

## Following the cursor of another user

The editor follows the cursor of another user, and pauses while the user moves the view themselves, like the
navigation in a map:

```kotlin
val viewState = rememberKodeEditorViewState()
var paused by remember { mutableStateOf(false) }

LaunchedEffect(remoteCursor, paused) {
    if (!paused) viewState.scrollToPosition(remoteCursor)
}
LaunchedEffect(paused, viewState.isUserMovingView) {
    if (paused && !viewState.isUserMovingView) {
        delay(5000)
        paused = false
    }
}

KodeEditor(
    state = state,
    languageRuleBook = ruleBook,
    colorScheme = colorScheme,
    viewState = viewState,
    onUserMovedView = { paused = true },
    keepCursorVisible = paused,
)
```

The parts:

- `remoteCursor` is the position of the other user's cursor in the text. Each time it changes, `scrollToPosition`
  shows it. If it is visible already, the view stays.
- `onUserMovedView` is called when the user starts to pan or zoom. Then the editor stops following.
- 5 seconds after the user let go of the view, it follows again. `isUserMovingView` stays `true` until the gesture and
  its fling have ended.
- `keepCursorVisible = paused`: while the editor follows the other user, changes of the text in front of the user's own
  cursor would otherwise scroll back to that cursor.

## In step with a preview

An editor next to a preview of the text, like the rendered Markdown, can keep the same part of the text in view. When
the preview scrolls, pass the line at a height of the preview on every change, and the same height as
`viewportFraction`:

```kotlin
LaunchedEffect(viewState) {
    snapshotFlow { previewReadingLine }
        .collect { (line, fraction, height) -> viewState.scrollToLine(line, fraction, viewportFraction = height) }
}
```

`previewReadingLine` is your app's state of the preview: the line of the text at a height of the preview, the place in
that line from 0 (its top) to 1 (its bottom), and that height, from 0 (the top of the preview) to 1 (its bottom).
`scrollToLine` puts that place of the line at the same height of the editor. It jumps by default, so calling it for each
change follows the preview smoothly.

The other way, while the user scrolls the editor, the view state tells where the editor is:

```kotlin
val progress = viewState.verticalScrollOffset!! / viewState.maxVerticalScrollOffset!!.coerceAtLeast(1f)
val place = viewState.lineAt(progress) // a LinePosition(line, fraction)
```

`progress` is how far the editor is scrolled through the text, from 0 to 1, and `place` is the line at the same height
of the editor. `scrollToLine` with what `lineAt` returns for the same height doesn't move the view, so the two stay in
step. Both properties are `null` before the first layout, so read them only after the editor shows the text.

To keep the two from scrolling each other back and forth, scroll the preview only while the user moves the editor:
while `isUserMovingView` is `true`, or after `onUserMovedView`. The scrolls of the view state never set either, so
following the preview doesn't scroll the preview back.
