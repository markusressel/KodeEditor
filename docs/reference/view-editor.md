# The View based editor

Before Jetpack Compose, KodeEditor was a `View` for XML layouts: `CodeEditorLayout` and `CodeEditorView`. It was
removed in 8.0.0. Version 7.0.0 is the last one that has it.

Its XML attributes and its API are described in the
[README of 7.0.0](https://github.com/markusressel/KodeEditor/blob/7.0.0/README.md#add-to-your-layout).

To use `KodeEditor` in a screen that is still built from XML layouts, put it into a `ComposeView`:

```kotlin
findViewById<ComposeView>(R.id.editor).setContent {
    MaterialTheme {
        val state = rememberKodeEditorState(initialText = code)
        KodeEditor(
            modifier = Modifier.fillMaxSize(),
            state = state,
            languageRuleBook = remember { KotlinRuleBook() },
            colorScheme = remember { DarkBackgroundColorSchemeWithSpanStyle() },
            textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onSurface),
        )
    }
}
```

[Your first editor](../getting-started/first-editor.md) explains the parts.
