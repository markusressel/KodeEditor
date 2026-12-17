# Highlighting

[KodeHighlighter](https://github.com/markusressel/KodeHighlighter) highlights the text, and KodeEditor brings it
along. Two parameters decide the highlighting:

```kotlin
KodeEditor(
    state = state,
    languageRuleBook = remember { KotlinRuleBook() },
    colorScheme = remember { DarkBackgroundColorSchemeWithSpanStyle() },
)
```

- `languageRuleBook` decides what is highlighted: its rules find the keywords, strings, comments and so on of one
  language. `KotlinRuleBook` finds those of Kotlin.
- `colorScheme` decides how each of them looks. It is a `ColorScheme<SpanStyle>`: a color, a font weight, an
  underline and so on for each rule.

Remember both. A new rule book or color scheme highlights the whole text again.

## Choosing the language

Each language of KodeHighlighter has a rule book, like `KotlinRuleBook`, `MarkdownRuleBook` or `PythonRuleBook`. Only
some have color schemes of their own, in their `colorscheme` package: Java, JSON, Kotlin, Markdown, OCaml and Python.
For the others, use one of the [color schemes for all languages](#color-schemes-for-all-languages). The list of
languages and how to write rules of your own are in the README of
[KodeHighlighter](https://github.com/markusressel/KodeHighlighter).

When the language depends on the file, `KodeHighlighterLanguages.detectRuleBook` finds the rule book by the name of the
file, its content or its MIME type:

```kotlin
val ruleBook = remember(fileName) {
    KodeHighlighterLanguages.detectRuleBook(fileName = fileName, text = text) ?: MarkdownRuleBook()
}
```

It returns `null` when no language fits, so give it a rule book to fall back on.

## Color schemes for all languages

KodeHighlighter has two color schemes that work for every language: `GitHubDarkTheme` and `GitHubLightTheme`. They are
themes with a background and a text color, and their `spanStyleColorScheme` is the color scheme for the editor:

```kotlin
KodeEditor(
    state = state,
    languageRuleBook = ruleBook,
    colorScheme = GitHubDarkTheme.spanStyleColorScheme,
    colors = KodeEditorDefaults.editorColors(
        textFieldBackgroundColor = Color(GitHubDarkTheme.background),
        lineNumberBackgroundColor = Color(GitHubDarkTheme.background),
    ),
    textStyle = LocalTextStyle.current.copy(color = Color(GitHubDarkTheme.foreground)),
)
```

The background and the text color of a theme are not applied on their own, so the example passes them to the
[colors](colors.md) of the editor.

## Code blocks in Markdown

`MarkdownRuleBook()` highlights YAML front matter and fenced code blocks in their language, like
```` ```kotlin ````. `MarkdownRuleBook { null }` keeps code blocks in one color.

The Markdown color schemes only style Markdown. So the editor colors the languages inside code blocks with
`GitHubDarkTheme` or `GitHubLightTheme`, whichever fits the brightness of the background (`textFieldBackgroundColor`
of the [colors](colors.md)). A color scheme that styles a rule itself keeps its style. Code blocks that did not change
are not highlighted again while the user types.
