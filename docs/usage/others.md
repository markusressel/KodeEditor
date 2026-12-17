# Others in the editor

KodeEditor can show what others write while the user types: the changes of other users, text that an agent sends in
chunks, and the cursors and names of others. This page describes each part.
[Users, typists and agents](../guides/collaboration.md) shows how they work together in one screen.

## Changes of others

`applyRemote` applies changes that don't come from the user of this editor, for example from a server that syncs the
text with other users:

```kotlin
// a change of another user: at position 10, remove nothing and insert "Hello"
state.applyRemote(listOf(TextSplice(start = 10, removedLength = 0, inserted = "Hello")))
```

The cursor, the selection and the text the keyboard is composing move with the text, so the user can keep typing.
Each splice of the list refers to the text after the one before it. The changes are not reported to `onLocalEdit` of
the [listener](text.md#changes-of-the-user), and undo doesn't take them back. The user's own changes that can be
undone move with the text; those that overlap a change of others can't be undone anymore, and neither can the ones
before them. A change of others also clears what the user could redo.

Changes of the user go out through the listener and changes of others come in through `applyRemote`, both on the main
thread. So they can't overtake each other, and nothing the user typed gets lost.

### Text that appears

`applyRemote(splices, appear = true, appearTag = userId)` lets the inserted text fade in, and the text behind it slide
to its new place, as set by the [appearance](animations.md#changes-of-others-and-big-changes). `appearTag` tells the
appearing text of one writer apart from that of others.

| Function of the state | What it does |
|---|---|
| `appear(start, end, tag)` | lets a range of the text appear, like text that `applyRemote` inserted with `appear = true` |
| `finishAppearing(tag)` | shows the appearing text with this tag at once, `null` for all of it, e.g. when the app stops following somebody |

## Text that an agent writes

`KodeEditorReveal` shows text that arrives in chunks, like the answer of an agent, as if it was typed. Each chunk is in
the text at once, but hidden until the reveal gets to it, a few characters in each frame. So the text below doesn't
move while it is typed.

```kotlin
val reveal = rememberKodeEditorReveal(state, tag = "agent")

// for each chunk the agent sends
reveal.insert(position, chunk)

KodeEditor(
    state = state,
    languageRuleBook = ruleBook,
    colorScheme = colorScheme,
    // shows a folded part as a whole
    onTextLayout = { reveal.layout = it },
)
```

It reveals 60 characters per second, faster when more text waits, and shows each chunk within 4 seconds. A change of
the user, or their cursor in text that is still hidden, shows all of it at once.

| Member of `KodeEditorReveal` | What it is |
|---|---|
| `insert(position, text)` | inserts a chunk, hidden, with `applyRemote` |
| `head` | where the text is revealed now, `null` when nothing is hidden. The cursor of the agent belongs here |
| `end` | where the text revealed last ends, for the cursor of the agent between chunks |
| `isRevealing`, `hiddenLength` | whether text is hidden, and how many characters |
| `stop()` | shows all hidden text at once. Call it when the editor goes away |
| `layout` | set it from `onTextLayout`, so a folded part is shown as a whole |

`rememberKodeEditorReveal(state, tag, minCharsPerSecond, catchUpMs)` creates the reveal and runs it while it is in the
composition. `tag` tells its text apart from that of other writers, so give each writer its own reveal. To keep the
reveal somewhere else, like in a view model, create it with `KodeEditorReveal(state, tag)` and run its
`keepRevealing()` in a coroutine of the composition.

[Revealing text in chunks](../reveal.md) has all rules and numbers.

## Cursors of others

`remoteCursors` draws the cursors and selections of other users on top of the text:

```kotlin
KodeEditor(
    // ...
    remoteCursors = listOf(
        KodeEditorRemoteCursor(
            id = "jane",
            selections = listOf(TextRange(janeCursor)),
            caretColor = janeColor,
            selectionColor = janeColor.copy(alpha = 0.3f),
            name = "Jane Doe",
        ),
    ),
)
```

| Parameter of `KodeEditorRemoteCursor` | What it is | Default |
|---|---|---|
| `id` | tells the users apart | required |
| `selections` | the selections of the user. The end of each is where its cursor is, a collapsed one is only a cursor | required |
| `caretColor` | the color of the cursors | required |
| `selectionColor` | the color behind the selected text, should not be opaque | required |
| `labelVisibility` | `Auto`: the label follows the rules below, `Shown`: always, `Hidden`: never | `Auto` |
| `labelSignal` | change it, like count it up, to show the label in full for a moment | `0` |
| `name` | the name of the user, which the labels show | `id` |
| `payload` | anything the label needs, like the address of an avatar. Keep it immutable and comparable | `null` |

A cursor glides to its new place when its user moved it a little, and jumps for other moves. A user who comes fades in,
and one who leaves fades out. `cursorGlide` of the [appearance](animations.md#changes-of-others-and-big-changes)
decides how.

## Names of others

`remoteCursorLabel` draws a label at the first cursor of each user, like their name. The editor places, moves and fades
it, and stays out of the user's way: the label goes below the cursor where it would cover what was just written, and
fades while somebody writes steadily or while it covers the user's cursor.

```kotlin
KodeEditor(
    // ...
    remoteCursors = cursors,
    remoteCursorLabel = remember { KodeEditorLabels.calm() },
)
```

What a label draws is up to your app. `KodeEditorLabels` has the common ones:

| Label | What it shows |
|---|---|
| `KodeEditorLabels.name()` | the name on a chip in the color of the user |
| `KodeEditorLabels.initials()` | the initials in a circle |
| `KodeEditorLabels.calm(settleRule, avatar = …)` | the name, which morphs into a circle with the avatar or the initials once the label settles |

A `KodeEditorSettleRule` decides when a label settles:

| Rule | Settles |
|---|---|
| `KodeEditorSettleRule.afterShown(ms)` | `ms` after the label was last shown in full, also while the user writes on. The default, 3 seconds |
| `KodeEditorSettleRule.afterRest(ms)` | `ms` after the cursor last moved |
| `KodeEditorSettleRule.Never`, `Always` | never, or at once |
| `earliest(…)`, `latest(…)` | as soon as one of the rules does, or once all of them do |
| `KodeEditorSettleRule { timing -> … }` | your own: return in how many milliseconds it settles, or `null` for not yet |

A label of your own is a `KodeEditorRemoteLabel` with a settle rule and a composable. The composable gets the state of
the label: the user's `name`, `color` and `payload`, whether it is `settled`, `hovered` by a mouse, or `below` the
cursor.

```kotlin
val label = remember {
    KodeEditorRemoteLabel(KodeEditorSettleRule.afterShown(3000)) { user ->
        if (user.settled && !user.hovered) {
            KodeEditorLabels.Circle(state = user) { AsyncImage(model = user.payload, contentDescription = null) }
        } else {
            KodeEditorLabels.NameChip(state = user)
        }
    }
}
```

`AsyncImage` is the image of an image library like Coil, it isn't part of KodeEditor. Keep a label and a settle rule in
a `remember` or a `val`: a new one composes all labels again.

## The view of the user

When others insert or remove text above what the user sees, the view moves with it, so the user's cursor, or the first
visible line while the cursor isn't in view, stays where it is on the screen. `keepViewOnRemoteChanges = false` turns
that off.
