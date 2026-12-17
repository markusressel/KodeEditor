# Animations

The editor animates what changes on the screen without the user's typing: the bar next to the text grows to a new
width, the numbers of new and removed lines fade, and with line wrapping the text moves to its new place when the lines
wrap differently. Each animation can be turned off:

```kotlin
KodeEditor(
    // ...
    animations = KodeEditorAnimations(reflow = false),
)
```

`KodeEditorAnimations.None` turns off all of them, and so does the system setting that turns off animations.

| Parameter of `KodeEditorAnimations` | What it animates | Default |
|---|---|---|
| `gutterWidth` | the bar next to the text grows or shrinks to a new width | `true` |
| `lineNumbers` | the numbers of new lines fade in, those of removed lines fade out | `true` |
| `reflow` | with line wrapping, the text, the bar, the selection, the cursor and the overlay move to their new place when lines wrap differently | `true` |
| `folding` | what is below a fold moves to its new place, and the lines of the fold fade | `true` |
| `scrolling` | the view moves to where the [view state](view.md#scrolling-from-the-app) scrolls or zooms to, instead of jumping | `true` |
| `appearance` | the changes of others and big changes of the user, see below. `null` shows all of it at once | `KodeEditorAppearance()` |

## Changes of others and big changes

`appearance` (a `KodeEditorAppearance`) is about text that the user didn't type:

- Text from `applyRemote(appear = true)`, `appear()` and `KodeEditorReveal` fades in (see
  [Others in the editor](others.md)). Text that comes slowly, like typing, appears fast; a lot of text at once appears
  slower.
- The text behind what others insert or remove slides to its new place, and their cursors glide.
- Paste, undo, redo and replacing with the [search](search.md) slide the text behind the change, and fade in the
  inserted text. This part is `local`.

The user's own typing never animates: the cursor and the text at it are where they belong at once.

| Parameter of `KodeEditorAppearance` | What it is | Default |
|---|---|---|
| `durationMs` | how long text takes to appear that comes slowly | `320` |
| `maxDurationMs` | how long text takes to appear that comes fast | `1000` |
| `slowCharsPerSecond` | up to this rate of a writer, their text appears in `durationMs` | `10f` |
| `fastCharsPerSecond` | from this rate of a writer on, their text appears in `maxDurationMs` | `120f` |
| `maxRanges` | how many ranges can be appearing at once | `256` |
| `slide` | how far below its place text starts to appear, `0.dp` only fades | `0.dp` |
| `cursorGlide` | how the cursors of others move to a new place, `null` makes them jump | `KodeEditorCursorGlide()` |
| `local` | how big changes of the user move and appear, `null` for not at all | `KodeEditorLocalAnimations()` |

Between the slow and the fast rate, the duration grows in a straight line. The rate of a writer is averaged over about a
second.

`KodeEditorLocalAnimations` has two parameters: `bigChanges` (`true`) turns the animation of paste, undo, redo and
replace on or off, and `appearMs` (`400`) is how long their inserted text takes to appear.

The system setting that scales the duration of animations scales these too, and a scale of 0 turns them off.

[Revealing text in chunks](../reveal.md) has the exact rules and numbers of the appearing text and the cursor glide.
