<h1 align="center">
  <img src="docs/images/logo.svg" width="96" height="96" alt="The icon of KodeEditor: the brackets of code in orange and a slash in teal">
  <br>
  KodeEditor
  <br>
</h1>

<h4 align="center">A fast code editor for Jetpack Compose, with syntax highlighting, line wrapping and pinch to zoom.</h4>

<div align="center">

[![JitPack](https://jitpack.io/v/markusressel/KodeEditor.svg)](https://jitpack.io/#markusressel/KodeEditor)
[![Build](https://github.com/markusressel/KodeEditor/actions/workflows/build.yml/badge.svg)](https://github.com/markusressel/KodeEditor/actions/workflows/build.yml)
[![Documentation](https://img.shields.io/badge/docs-online-6200ee)](https://markusressel.github.io/KodeEditor/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

</div>

<p align="center">
  <a href="https://markusressel.github.io/KodeEditor/"><b>Documentation</b></a> ·
  <a href="https://markusressel.github.io/KodeEditor/getting-started/install/"><b>Install</b></a> ·
  <a href="https://markusressel.github.io/KodeEditor/reference/demo-app/"><b>Demo app</b></a> ·
  <a href="https://github.com/markusressel/KodeEditor/releases"><b>Releases</b></a>
</p>

<p align="center"><img src="docs/images/KodeEditor.webp" width="320" alt="KodeEditor with Markdown: a person and an agent write at the same time, sections fold, and the view zooms while the lines wrap again"></p>

KodeEditor is a code editor for Jetpack Compose. It stays fast with large documents, because it measures and draws only
the lines you see. The text lives in one place, which the keyboard changes directly, so an app can also apply the
changes of other users while the user types.

## Features

- Syntax highlighting for many languages with [KodeHighlighter](https://github.com/markusressel/KodeHighlighter), or
  your own rules
- Pinch to zoom and fling, with scrollbars to drag through long documents
- Line wrapping
- Folding of whole sections and of parts of lines, built in for all languages of KodeHighlighter
- A bar next to the text with line numbers and your own columns, like warnings or bookmarks
- Search and replace, with the matches highlighted
- Hardware keyboard support, selection handles and a text menu
- Built for collaborative editing: changes of other users, text that an agent writes, and the cursors and names of
  others
- Animations for all of this, which can be turned off

## Installation

The editor needs `minSdk` 24, `compileSdk` 37.1 with the Android Gradle plugin 9.1 or newer, and core library
desugaring ([Install](https://markusressel.github.io/KodeEditor/getting-started/install/) shows the setup). It is
published through JitPack:

```kotlin
repositories {
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.github.markusressel:KodeEditor:11.0.1")
}
```

It brings KodeHighlighter with all its languages.

## Usage

```kotlin
val state = rememberKodeEditorState(initialText = "fun main() = println(\"Hello\")")

KodeEditor(
    modifier = Modifier.fillMaxSize(),
    state = state,
    languageRuleBook = remember { KotlinRuleBook() },
    colorScheme = remember { DarkBackgroundColorSchemeWithSpanStyle() },
    textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onSurface),
    lineWrapping = true,
)
```

`state` holds the text, `languageRuleBook` is the language and `colorScheme` how it looks.
[Your first editor](https://markusressel.github.io/KodeEditor/getting-started/first-editor/) explains each part.

## Documentation

The [documentation](https://markusressel.github.io/KodeEditor/) has a version for each release:

- [Getting started](https://markusressel.github.io/KodeEditor/getting-started/install/): add the dependency and put
  an editor on the screen
- [Usage](https://markusressel.github.io/KodeEditor/usage/): every parameter of the editor, the text, highlighting,
  colors, zoom and scrolling, the bar next to the text, folding, search, the keyboard, animations, and others in the
  editor
- [Guides](https://markusressel.github.io/KodeEditor/guides/collaboration/): an editor that several people and agents
  write in, following a preview or a cursor, warnings and bookmarks, a language of your own
- [Demo app](https://markusressel.github.io/KodeEditor/reference/demo-app/): install it with Obtainium, or build it
- [Development](https://markusressel.github.io/KodeEditor/development/): how parts of the editor work and why

The View based editor (`CodeEditorLayout`, `CodeEditorView`) was removed in 8.0.0, the
[README of 7.0.0](https://github.com/markusressel/KodeEditor/blob/7.0.0/README.md#add-to-your-layout) describes it.

## Related projects

- [sora-editor](https://github.com/Rosemoe/sora-editor): a View based code editor library for Android, with TextMate
  and tree-sitter highlighting, auto-completion and an LSP module (LGPL-2.1)
- [SweetEditor](https://github.com/FinalScave/SweetEditor): an editor core in C++17 with native rendering on Android
  (View), Apple platforms, Windows, Swing, Flutter and more, with folding, inlay hints, ghost text and snippets (MIT).
  Its Compose Multiplatform layer is in progress

## Contributing

GitHub is for social coding: if you want to write code, I encourage contributions through pull requests from forks
of this repository. Create GitHub tickets for bugs and new features and comment on the ones that you are interested in.

## License

```
MIT License

Copyright (c) 2018 Markus Ressel

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
