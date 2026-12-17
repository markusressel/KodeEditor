# Search

A `KodeEditorSearch` finds a text in the editor and replaces it. The editor highlights all matches and the current one.
There is no search bar: your app shows its own, and tells the search what to find.

```kotlin
val state = rememberKodeEditorState(initialText = text)
val search = rememberKodeEditorSearch(state)
val viewState = rememberKodeEditorViewState()
val scope = rememberCoroutineScope()
var find by remember { mutableStateOf("") }

LaunchedEffect(find) { search.query = KodeEditorSearchQuery(find) }

Column {
    Row {
        TextField(value = find, onValueChange = { find = it })
        Text("${(search.currentIndex ?: -1) + 1}/${search.matches.size}")
        TextButton(onClick = { search.next()?.let { scope.launch { viewState.scrollToRange(it.min, it.max) } } }) {
            Text("Next")
        }
    }
    KodeEditor(
        state = state,
        languageRuleBook = ruleBook,
        colorScheme = colorScheme,
        viewState = viewState,
        search = search,
    )
}
```

The search bar has a field for the text to find, shows which match of how many is the current one, and goes to the
next match with a button. `search = search` makes the editor highlight the matches.

`rememberKodeEditorSearch(state)` creates the search and keeps it updated while it is in the composition: it searches
the text on another thread whenever the text or the query changes.

## What to find

`query` is what the search looks for, a `KodeEditorSearchQuery`. `null` finds nothing and highlights nothing.

| Parameter of `KodeEditorSearchQuery` | What it is | Default |
|---|---|---|
| `text` | the text to find, or a regular expression with `regex`. Empty finds nothing | required |
| `ignoreCase` | whether upper and lower case letters match each other | `true` |
| `wholeWord` | whether a match must not have a letter, digit or `_` right before or after it | `false` |
| `regex` | whether `text` is a regular expression | `false` |

## The matches

| Property | What it is |
|---|---|
| `matches` | all matches as `TextRange`s, in the order of the text, without those in text that a range style hides (see below). Matches in folded text are included |
| `current` | the current match: the one `next()` or `previous()` went to. `null` before that, after the query changed, and while there are no matches |
| `currentIndex` | the place of `current` in `matches`, from 0 |
| `isSearching` | whether the text is being searched. Until it is done, `matches` are those of the last search, moved with the changes of the text |
| `isLimited` | whether the search stopped at 10,000 matches, so there are more |
| `error` | why the query finds nothing, like an invalid regular expression or one that takes too long, `null` otherwise |

All of them are Compose state, so a search bar that shows them updates on its own.

## Going through the matches

`next()` and `previous()` make the next or the previous match the current one, and return it. After the last match,
`next()` starts again at the first one. Without a current match, they start at the cursor.

They don't move the cursor and don't scroll, so they also work in a read-only editor. To show the match, scroll to it
with the [view state](view.md#scrolling-from-the-app), as in the example. To select it, call
`state.setSelection(match)`. A match in a folded part unfolds it when it becomes the current match.

## Replacing

| Function | What it does |
|---|---|
| `replaceCurrent(replacement)` | replaces the current match. The cursor goes behind the replacement, and the next match becomes the current one. Returns `false` without a current match |
| `replaceAll(replacement)` | replaces all matches in one change. Returns how many it replaced |

Both are changes of the user: undo takes them back, and they are reported to `onLocalEdit` of the
[listener](text.md#changes-of-the-user). They also work in a read-only editor. With `regex`, `$1` or `${name}` in the
replacement insert groups of the match, and `\$` inserts a dollar sign.

The colors of the matches are `searchMatchBackgroundColor` and `currentSearchMatchBackgroundColor` of the
[colors](colors.md). Text that a range style hides with a fully transparent color, like text an agent hasn't typed yet,
is not searched until it is shown.
