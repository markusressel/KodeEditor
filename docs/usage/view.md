# Zoom and scrolling

The user moves the view with one finger, flings it, and zooms with two. Your app can do the same with a
`KodeEditorViewState`, without touching the cursor, the selection or the focus.

## Zoom

`minZoom` and `maxZoom` limit how far the user can zoom out and in, `0.25f` and `10f` by default. A zoom of 1 shows the
text in the size of `textStyle`. The editor starts at 1, or at the limit nearest to it.

```kotlin
KodeEditor(
    // ...
    minZoom = 0.5f,
    maxZoom = 3f,
)
```

With a hardware keyboard, Ctrl + Plus and Ctrl + Minus zoom in and out, and Ctrl + 0 resets the zoom (see
[Keyboard](keyboard.md)).

## Line wrapping

`lineWrapping = true` continues a line that is longer than the editor is wide in the next row, instead of scrolling
sideways. A wrapped line keeps one line number. When the zoom changes, the lines wrap again, and the text moves to its
new place (see [Animations](animations.md)).

A monospaced font makes this cheap for long documents. With other fonts, the editor has to measure each long line.

## Scrollbars

While the view moves, scrollbars show up at the right and the bottom edge. The user can drag their thumbs to move
through a long document. `scrollbars = false` turns them off, and `scrollbarStyle` changes how they look and when they
show:

```kotlin
KodeEditor(
    // ...
    scrollbarStyle = KodeEditorScrollbarStyle(thickness = 6.dp, hideDelayMillis = 2000L),
)
```

| Parameter of `KodeEditorScrollbarStyle` | What it is | Default |
|---|---|---|
| `thickness` | the thickness of a thumb | `4.dp` |
| `margin` | the space between a thumb and the edge of the editor | `2.dp` |
| `touchSize` | the size of the area across a thumb that can be touched to drag it | `24.dp` |
| `minThumbLength` | the shortest a thumb gets in a long text, so it can still be hit | `32.dp` |
| `hideDelayMillis` | how long the bars stay after the view stopped and the user let go | `1000L` |
| `fadeInMillis` | how long the bars take to fade in, 0 shows them at once | `150` |
| `fadeOutMillis` | how long the bars take to fade out, 0 hides them at once | `250` |

Their color is `scrollbarColor` of the [colors](colors.md).

## Following the cursor

While the editor has the focus, it scrolls so the cursor stays visible: when the cursor moves, and when the editor gets
smaller, like when the soft keyboard opens and your app shrinks the editor by the keyboard's insets.
`keepCursorVisible = false` turns that off, for example while your app [follows something
else](../guides/following.md).

## Scrolling from the app

A `KodeEditorViewState` scrolls and zooms from your app. Pass it to the editor:

```kotlin
val viewState = rememberKodeEditorViewState()
val scope = rememberCoroutineScope()

KodeEditor(
    // ...
    viewState = viewState,
)

Button(onClick = { scope.launch { viewState.scrollToPosition(state.text.indexOf("TODO")) } }) {
    Text("Go to the TODO")
}
```

Its scrolls are suspend functions. Each returns `true` when the view got there, and `false` when something ended it
early: a finger or a mouse that goes down on the editor, something else that moves the view, or a newer scroll. They
wait for the first layout if the editor has none yet, and they work in a read-only editor too, because they don't open
the keyboard.

| Function | What it does |
|---|---|
| `scrollToPosition(position, animate)` | shows a position of the text. If it is visible already, the view stays. Otherwise the position moves to the upper third of the editor |
| `scrollToRange(start, end, animate)` | moves the middle of a range to the vertical center of the editor. If the middle is near the center already, the view stays |
| `scrollToLine(line, fraction, viewportFraction, animate)` | puts a place in a line exactly at a height of the editor, the top by default, also for tiny steps. See [Following a preview or a cursor](../guides/following.md) |
| `zoomTo(zoom, animate)` | zooms around the middle of the editor, within `minZoom` and `maxZoom` |

`animate = false` jumps instead of moving there. `scrolling = false` of the [animations](animations.md) makes all of
them jump.

To open a text at a position, call `scrollToPosition(position, animate = false)` after the text is in the editor. The
editor then shows nothing until it is at that position, instead of the top of the text first.

These properties tell what is on the screen. Reading them in a composition or a draw updates it when the view moves:

| Property or function | What it is |
|---|---|
| `visibleRange` | the text from the top visible row to the bottom visible row, `null` before the first layout |
| `isPositionVisible(position)` | whether the whole row of a position is on the screen |
| `lineAt(viewportFraction)` | the line and the place in it at a height of the editor, as a `LinePosition(line, fraction)` |
| `verticalScrollOffset`, `maxVerticalScrollOffset` | how far the view is scrolled down, and how far it can be, in pixels on the screen |
| `zoom` | the current zoom, `null` before the first layout |
| `isUserMovingView` | whether the user moves the view right now, see below |

The view state also folds and unfolds lines from the app, see [Folding](folding.md#folding-from-the-app).

## When the user moves the view

`onUserMovedView` is called once per gesture, when the user starts to pan or zoom. A zoom with the keyboard, a
dragged scrollbar and a dragged selection handle that scrolls the view count too.

`isUserMovingView` of the view state is `true` from the first movement of a gesture until the gesture and its fling
have ended, and while the user drags a scrollbar.

Neither reacts to what moves the view on its own: the scrolls of the view state, following the cursor, or lines that
wrap differently. [Following a preview or a cursor](../guides/following.md) uses this to pause while the user moves
the view.
