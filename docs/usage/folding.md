# Folding

Folding hides a part of the text behind one line, like the body of a function. The editor shows an arrow at the end
of the bar next to each line that starts such a part. The user taps the arrow to fold it, and the arrow or the `⋯`
behind the folded line to unfold it.

By default, the editor folds the language of its `languageRuleBook`: a `KotlinRuleBook` folds Kotlin without any setup.
`foldProvider` decides what can be folded. Pass `null` to turn folding off:

```kotlin
KodeEditor(
    // ...
    foldProvider = null,
)
```

A fold provider only finds the parts that can be folded. The editor does everything else: the arrows, hiding and
showing the lines, and the animation.

## Built-in providers

Every language of KodeHighlighter has a fold provider: `CFoldProvider`, `CppFoldProvider`, `CSharpFoldProvider`,
`CssFoldProvider`, `DartFoldProvider`, `DiffFoldProvider`, `GoFoldProvider`, `JavaFoldProvider`,
`JavaScriptFoldProvider`, `JsonFoldProvider`, `KotlinFoldProvider`, `MarkdownFoldProvider`, `OCamlFoldProvider`,
`PropertiesFoldProvider`, `PythonFoldProvider`, `RustFoldProvider`, `SwiftFoldProvider`, `TomlFoldProvider`,
`XmlFoldProvider` (also for HTML) and `YamlFoldProvider`.

They fold blocks, brackets over several lines, comments, runs of imports, and what else belongs to the language, like
the headings of Markdown, the elements of XML or the hunks of a diff. Each one reads the text once.

`KodeEditorFoldProviders` finds the provider of a language:

```kotlin
val provider = KodeEditorFoldProviders.forLanguage(KotlinLanguage)  // by the language of KodeHighlighter
val same = KodeEditorFoldProviders.forLanguageId("kotlin")           // by its id
```

Both return `null` for a language without a provider. A rule book of your own has no provider, unless its `language`
has the id of one above.

## Providers for other languages

Two providers fold many other languages, with settings for comments, strings and imports:

- `BraceFoldProvider` folds languages with curly brackets, like Scala or PHP.
- `IndentFoldProvider` folds languages with indented blocks, like Python.

```kotlin
val scala = BraceFoldProvider(nestedBlockComments = true, importPrefixes = listOf("import "))
val nim = IndentFoldProvider(lineCommentPrefixes = listOf("#"))
```

| Parameter of `BraceFoldProvider` | What it is | Default |
|---|---|---|
| `lineComments` | what starts a comment until the end of the line | `listOf("//")` |
| `blockCommentStart`, `blockCommentEnd` | what starts and ends a comment over several lines, `null` start for none | `"/*"`, `"*/"` |
| `nestedBlockComments` | whether such comments can contain more of them, like in Kotlin or Rust | `false` |
| `strings` | the kinds of strings, longer ones first | `"…"` |
| `charLiterals` | whether `'` starts a character like `'a'` | `true` |
| `foldedBrackets` | the pairs of brackets that fold, out of `{}`, `[]` and `()` | `"{}[]()"` |
| `importPrefixes` | what lines start with that fold as a group, like `import ` | none |
| `preprocessorFolds` | whether `#if … #endif` and `#region … #endregion` fold | `false` |

| Parameter of `IndentFoldProvider` | What it is | Default |
|---|---|---|
| `tabWidth` | the columns between tab stops | 4 |
| `lineCommentPrefixes` | what lines with only a comment start with | `listOf("#")` |

[A language of your own](../guides/language.md) also shows how to write a provider.

## Writing a provider

A `KodeEditorFoldProvider` returns the regions that can be folded:

```kotlin
val custom = KodeEditorFoldProvider { text -> listOf(FoldRegion(startLine = 0, endLine = 3)) }
```

`FoldRegion(startLine, endLine)` is one part: `startLine` stays visible and gets the arrow, the lines after it up to
`endLine` are hidden. Lines count from 0. Regions can be nested, and their order doesn't matter.

`foldRegions` runs on the main thread after each change of the text. So look at each line only once, and return the
same regions for lines that didn't change.

## Folded lines

A folded line gets a background and a `⋯` placeholder. Their colors are `foldedLineBackgroundColor` and
`foldPlaceholderColor` of the [colors](colors.md).

- The line numbers stay the same: the numbers of the hidden lines are skipped.
- The arrow keys skip folded text.
- A cursor that ends up in folded text unfolds it, and so does a change across its edge.
- The folds are not saved with the text.

## Within a line

A provider can also show a part of a line as something shorter, in a box. The text itself stays what it is, so
copying a selection returns all of it. `MarkdownFoldProvider` does this for the targets of links and images, long
addresses, comments and character references.

```kotlin
val addresses = object : KodeEditorFoldProvider {
    override fun foldRegions(text: String) = emptyList<FoldRegion>()

    // runs on another thread
    override fun inlineFolds(text: String) = listOf(InlineFold(start = 10, end = 60, placeholder = "example.com/…"))
}
```

`InlineFold(start, end, placeholder)` shows the text from `start` to `end`, which has to be in one line, as
`placeholder`. Of folds that overlap, the first and longest one is used.

- Tapping the box, or Ctrl + Plus, shows the text. It folds again when the cursor leaves, or with Ctrl + Minus.
- The arrow keys move over a box.
- A fold that the provider finds with another range, like while the user types a link or next to one, stays open until
  the cursor leaves the line, so the text doesn't jump around. Other changes leave a box closed.
- Backspace behind a box, or Delete in front of one, only opens it. The next press removes text you can see.

The colors are `inlineFoldBackgroundColor` and `inlineFoldTextColor` of the [colors](colors.md).

## Folding from the app

The [view state](view.md#scrolling-from-the-app) folds and unfolds lines like a tap on their arrow:

```kotlin
if (viewState.canFold(line)) viewState.setFolded(line, folded = true)
```

| Function | What it does |
|---|---|
| `canFold(line)` | whether the line starts a part that can be folded |
| `isFolded(line)` | whether the line is folded |
| `setFolded(line, folded)` | folds or unfolds the line, animated. A cursor that would end up hidden moves to the end of the line. Returns `false` if the line can't be folded |

They don't move the view. Reading `canFold` and `isFolded` in a composition updates it when the folds change.
