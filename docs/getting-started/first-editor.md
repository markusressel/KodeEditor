# Your first editor

This page puts an editor for Kotlin code on the screen, in the colors of your app's dark Material theme.

## The editor

```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import de.markusressel.kodeeditor.library.compose.KodeEditor
import de.markusressel.kodeeditor.library.compose.state.rememberKodeEditorState
import de.markusressel.kodehighlighter.language.kotlin.KotlinRuleBook
import de.markusressel.kodehighlighter.language.kotlin.colorscheme.DarkBackgroundColorSchemeWithSpanStyle

@Composable
fun CodeScreen(code: String) {
    val state = rememberKodeEditorState(initialText = code)

    KodeEditor(
        modifier = Modifier.fillMaxSize(),
        state = state,
        languageRuleBook = remember { KotlinRuleBook() },
        colorScheme = remember { DarkBackgroundColorSchemeWithSpanStyle() },
        textStyle = LocalTextStyle.current.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily.Monospace,
        ),
    )
}
```

Call `CodeScreen` inside your `MaterialTheme`, like any other composable. The parts:

- `state` holds the text. [`rememberKodeEditorState`](../usage/text.md) keeps it across recompositions, and
  `initialText` is the text the editor starts with. The user changes it by typing, and your app reads it from
  `state.text`.
- `languageRuleBook` says which language the text is: `KotlinRuleBook` finds the keywords, strings and comments of
  Kotlin. `remember` it, so the text isn't highlighted again on each recomposition.
- `colorScheme` says how each of them looks: `DarkBackgroundColorSchemeWithSpanStyle` of Kotlin is made for a dark
  background. Some languages of KodeHighlighter have color schemes of their own, all of them work with the GitHub
  themes, see [Highlighting](../usage/highlighting.md).
- `textStyle` is the font of the text. A monospaced font makes [line wrapping](../usage/view.md#line-wrapping) cheap,
  and `onSurface` makes the text readable on the background.
- `modifier` gives the editor its size: here all the space it gets.

The background of the editor and of the line numbers is the `surface` color of your `MaterialTheme`, so a dark theme
gives a dark editor. [Colors and text style](../usage/colors.md) changes them.

!!! note "Set a color in the text style"

    Without a color in `textStyle`, the text falls back to a color of KodeHighlighter that is black in a Material 3
    app, also on a dark background. Give `textStyle` a color, like `onSurface` above.

## What you get

The editor already does a lot without more parameters:

- line numbers in [a bar next to the text](../usage/gutter.md),
- arrows to [fold](../usage/folding.md) the blocks, comments and imports of Kotlin,
- pinch to zoom, fling and [scrollbars](../usage/view.md#scrollbars),
- selection handles and a text menu,
- [keys of a hardware keyboard](../usage/keyboard.md), with undo and redo.

## Read the text

The text is always `state.text`. To react to each change of the user, add a listener:

```kotlin
DisposableEffect(state) {
    val listener = object : KodeEditorListener {
        override fun onLocalEdit(splice: TextSplice) {
            // the user changed the text, state.text is the new text
        }
    }
    state.addListener(listener)
    onDispose { state.removeListener(listener) }
}
```

[The text](../usage/text.md) has more about the state, how your app changes the text, and undo.

## Next

- [Usage](../usage/index.md) lists every parameter of the editor.
- The demo app, the module `app` in the repository, shows most features in one screen.
  [Demo app](../reference/demo-app.md) tells how to install it.
