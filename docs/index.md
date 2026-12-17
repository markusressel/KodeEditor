# KodeEditor

<div class="hero" markdown>

![KodeEditor with Markdown: a person and an agent write at the same time, sections fold, and the view zooms while the lines wrap again](images/KodeEditor.webp)

<div markdown>

KodeEditor is a code editor for Jetpack Compose. You put a `KodeEditor` into your screen like a text field, and it
shows the text with syntax highlighting, line numbers, line wrapping and pinch to zoom.

It stays fast with large documents: it measures and draws only the lines you see. The text lives in one place, a
`KodeEditorState`, which the keyboard changes directly. So your app can also apply the changes of other users while
the user types, and show their cursors and names.

The animation shows the demo app with a Markdown document: Jane, another user, types a line while an agent writes a
section, then two sections fold, and the view zooms in while the lines wrap again.

[Get started](getting-started/install.md){ .md-button .md-button--primary }
[Try the demo app](reference/demo-app.md){ .md-button }

</div>

</div>

## An example

```kotlin
val state = rememberKodeEditorState(initialText = "# Hello KodeEditor")

KodeEditor(
    modifier = Modifier.fillMaxSize(),
    state = state,
    languageRuleBook = remember { MarkdownRuleBook() },
    colorScheme = remember { DarkBackgroundColorSchemeWithSpanStyle() },
    lineWrapping = true,
)
```

`state` holds the text, `languageRuleBook` says which language it is, and `colorScheme` how that language looks. Both
come from [KodeHighlighter](https://github.com/markusressel/KodeHighlighter), which KodeEditor brings along.
[Your first editor](getting-started/first-editor.md) explains each part.

## What it can do

- Stays responsive with large documents, because only the visible lines are measured and drawn.
- Pinch to zoom and fling, with scrollbars to drag through long documents.
- Line wrapping.
- [Folding](usage/folding.md) of whole sections and of parts of a line, built in for all languages of KodeHighlighter,
  and your own rules for others.
- [A bar next to the text](usage/gutter.md) with line numbers and your own columns, like warnings or bookmarks.
- [Syntax highlighting](usage/highlighting.md) for many languages with KodeHighlighter, or your own rules.
- [Search and replace](usage/search.md), with the matches highlighted in the text.
- [Hardware keyboard](usage/keyboard.md) support, selection handles and a text menu.
- Built for [collaborative editing](guides/collaboration.md): changes of other users, text that an agent writes, and
  the cursors and names of others.
- [Animations](usage/animations.md) for all of this, which can be turned off.

## Where to go next

- [Install](getting-started/install.md) adds KodeEditor to your app.
- [Your first editor](getting-started/first-editor.md) puts an editor on the screen and explains its parts.
- [Usage](usage/index.md) lists every parameter of the editor and links to its page.
- [Guides](guides/collaboration.md) each reach one goal, like an editor that several people write in.
