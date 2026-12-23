# Keyboard

The editor works with the soft keyboard of the phone and with hardware keyboards.

## The soft keyboard

The soft keyboard opens when the user taps the text of an editor that is not
[read-only](text.md#read-only-and-disabled).
`autoCorrect` decides whether the keyboard may correct words on its own. It is `false` by default, because that is
rarely right for code and markup. The keyboard can still offer suggestions without it.

### The undo of the keyboard

Some keyboards, like Gboard, have an undo of their own next to the undo of the editor. They can also use it for
Ctrl + Z of a hardware keyboard. Each `KodeEditorState` is a text of its own for the keyboard, and `setText` starts a
new one if the text differs from the current one. So the undo of the keyboard doesn't bring the text of one document
into another.

!!! warning "Changes of others"
    The keyboard doesn't know which changes came from [others](others.md#changes-of-others). After such a change its
    undo can remove text of others or the wrong characters. `undo()` of the state only takes back changes of the user.

## Hardware keyboards

| Keys | What they do |
|---|---|
| Arrow keys | move the cursor |
| Ctrl or Alt + Left, Right | move by word |
| Ctrl or Alt + Up, Down | move by paragraph |
| Page Up, Page Down | move by the visible height |
| Home, End | move to the start or the end of the line, with Ctrl of the text |
| Enter | start a new line |
| Shift + Enter | start a new line below the current one, without splitting it |
| Backspace, Delete | remove the character before or after the cursor, with Ctrl the word |
| Tab | insert a tab. In a read-only editor it moves the focus |
| Shift + Tab | move the focus out of the editor |
| Ctrl + A, C, X, V | select all, copy, cut, paste |
| Ctrl + Z | undo |
| Ctrl + Y, Ctrl + Shift + Z | redo |
| Ctrl + Plus, Minus | show or fold what is at the cursor, without a fold there zoom in or out |
| Ctrl + 0 | reset the zoom |
| Shift + a key that moves the cursor | extend the selection |

The D-pad of a TV remote or a gamepad still moves the focus between the elements of the screen.

## Changing the keys

`KodeEditorDefaults.keyBindings` holds the keys of the table as a list of `KodeEditorKeyBinding`s, to show them to the
user or to change them with `keyBindings`:

```kotlin
KodeEditor(
    state = state,
    languageRuleBook = ruleBook,
    colorScheme = colorScheme,
    keyBindings = listOf(
        KodeEditorKeyBinding(Key.D, KodeEditorKeyAction.DeleteWord, ctrl = true),
    ) + KodeEditorDefaults.keyBindings.filter { it.action != KodeEditorKeyAction.ExpandOrZoomIn },
)
```

This adds Ctrl + D to delete the word after the cursor, and removes Ctrl + Plus.

`KodeEditorKeyBinding(key, action, ctrl, alt, shift)` is one combination: the `key`, what it does, and whether Ctrl and
Alt have to be pressed (`false` by default). `shift` is `true` or `false` if Shift has to be pressed or not, and
`null`, the default, for both. With Shift, moving the cursor extends the selection. Combinations with the Meta key are
never used.

The first binding that fits a key press counts. A key without a binding is left to the rest of your app.

`KodeEditorKeyAction` has these actions:

| Actions | What they do |
|---|---|
| `MoveCharacterLeft`, `MoveCharacterRight`, `MoveWordLeft`, `MoveWordRight` | move the cursor in the line |
| `MoveLineUp`, `MoveLineDown`, `MoveParagraphUp`, `MoveParagraphDown`, `MovePageUp`, `MovePageDown` | move the cursor up or down |
| `MoveLineStart`, `MoveLineEnd`, `MoveTextStart`, `MoveTextEnd` | move the cursor to an end of the line or of the text |
| `InsertTab` | insert a tab. In a read-only editor the key is left to the focus system |
| `InsertLine` | start a new line at the cursor |
| `StartNewLine` | start a new line below the current one, without splitting it |
| `Backspace`, `Delete`, `BackspaceWord`, `DeleteWord` | remove a character or a word before or after the cursor |
| `Copy`, `Cut`, `Paste`, `SelectAll`, `Undo`, `Redo` | as their names say |
| `ExpandOrZoomIn` | show what is folded at the cursor, without a fold there zoom in |
| `CollapseOrZoomOut` | fold what is at the cursor, without anything to fold there zoom out |
| `ZoomReset` | reset the zoom |
