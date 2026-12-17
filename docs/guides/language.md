# A language of your own

KodeHighlighter knows many languages, but not all. This guide gives the editor a language it doesn't know, Scala:
rules that find its keywords, strings and comments, colors for them, and folding.

## The rules

A rule finds one kind of text, like the keywords. Its `tokenType` says what kind of text it is, so a theme for all
languages can color it:

```kotlin
import de.markusressel.kodehighlighter.core.rule.LanguageRule
import de.markusressel.kodehighlighter.core.rule.RuleHelper
import de.markusressel.kodehighlighter.core.rule.TokenType

class ScalaKeywordRule : LanguageRule {
    override val tokenType = TokenType.KEYWORD
    override fun findMatches(text: CharSequence) = RuleHelper.findRegexMatches(text, KEYWORDS)

    private companion object {
        val KEYWORDS = Regex("\\b(class|object|trait|def|val|var|if|else|match|case|import|package)\\b")
    }
}

class ScalaStringRule : LanguageRule {
    override val tokenType = TokenType.STRING
    override fun findMatches(text: CharSequence) = RuleHelper.findRegexMatches(text, STRING)

    private companion object {
        val STRING = Regex("\"(?:[^\"\\\\\\n]|\\\\.)*\"")
    }
}

class ScalaCommentRule : LanguageRule {
    override val tokenType = TokenType.COMMENT
    override fun findMatches(text: CharSequence) = RuleHelper.findRegexMatches(text, COMMENT)

    private companion object {
        val COMMENT = Regex("//.*")
    }
}
```

`findMatches` returns the ranges of the text that the rule matches. `RuleHelper.findRegexMatches` finds them with a
regular expression.

## The rule book

The rule book collects the rules of a language, and says which language it is:

```kotlin
import de.markusressel.kodehighlighter.core.LanguageRuleBook
import de.markusressel.kodehighlighter.core.language.Language

object ScalaLanguage : Language(id = "scala", displayName = "Scala", fileExtensions = setOf("scala", "sc"))

class ScalaRuleBook : LanguageRuleBook {
    override val language = ScalaLanguage
    override fun getRules() = listOf(ScalaKeywordRule(), ScalaStringRule(), ScalaCommentRule())
}
```

## Colors and folding

The rules have token types, so `GitHubDarkTheme` and `GitHubLightTheme` of KodeHighlighter color them without a color
scheme of your own. KodeEditor has no fold provider for Scala, so the editor gets one for languages with curly brackets:

```kotlin
@Composable
fun ScalaEditor(code: String) {
    val state = rememberKodeEditorState(initialText = code)

    KodeEditor(
        modifier = Modifier.fillMaxSize(),
        state = state,
        languageRuleBook = remember { ScalaRuleBook() },
        colorScheme = GitHubDarkTheme.spanStyleColorScheme,
        colors = KodeEditorDefaults.editorColors(
            textFieldBackgroundColor = Color(GitHubDarkTheme.background),
            lineNumberBackgroundColor = Color(GitHubDarkTheme.background),
        ),
        textStyle = LocalTextStyle.current.copy(
            color = Color(GitHubDarkTheme.foreground),
            fontFamily = FontFamily.Monospace,
        ),
        foldProvider = remember { BraceFoldProvider(nestedBlockComments = true, importPrefixes = listOf("import ")) },
    )
}
```

- `colorScheme` colors the keywords, strings and comments by their token type.
- `colors` and `textStyle` give the editor the background and the text color of the theme
  (see [Highlighting](../usage/highlighting.md#color-schemes-for-all-languages)).
- `BraceFoldProvider` folds the blocks in curly brackets, the comments over several lines, which can be nested in Scala,
  and runs of `import` lines. [Folding](../usage/folding.md#providers-for-other-languages) lists its other settings.

A rule without a token type is not colored by these themes. For colors of your own, write a `ColorScheme<SpanStyle>`
that returns the styles of each rule, as the color schemes of the languages in
[KodeHighlighter](https://github.com/markusressel/KodeHighlighter) do, like `DarkBackgroundColorSchemeWithSpanStyle` of
Kotlin.
