# AGENTS.md

KodeEditor is an Android code editor library with syntax highlighting (via [KodeHighlighter](https://github.com/markusressel/KodeHighlighter)), line numbers and pinch to zoom. It is published through JitPack as `com.github.markusressel:KodeEditor`, the module `library`. Its own publication must keep the coordinates `com.github.markusressel.KodeEditor:<module>` that JitPack uses too, otherwise apps get every class twice.

## Layout

- `library`: the published library, package `de.markusressel.kodeeditor.library`.
  - `compose`: the Compose editor, `KodeEditor` and its colors (`KodeEditorColors`/`KodeEditorDefaults`). There is no text field: `KodeEditorState` holds the only copy of the text, `EditorInputConnection` connects the keyboard to it, and only visible lines are measured and drawn. Next to `KodeEditor`, the root package holds the glue between the packages: the touch state and gestures (`EditorTouch`), the view (`EditorViewController`, `KeepViewEffects`) and the resolved colors. Its packages, each with its public API and the `internal` code behind it:
    - `state`: `KodeEditorState`, `TextSplice`, the line index, undo and the timing of appearing text.
    - `view`: `KodeEditorViewState`, `ZoomLayout`, scrollbars, geometry, following the cursor.
    - `layout`: `KodeEditorLayout`, `EditorLineLayout`, rows, the drawn layers, typing runs and the scroll anchor of remote changes.
    - `animation`: `KodeEditorAnimations`/`KodeEditorAppearance`, `ReflowTransition` and `TypingMotion` (the typing rules of cursor and text in one place).
    - `reveal`: `KodeEditorReveal`. `cursor`: the local cursor, remote cursors (`KodeEditorRemoteCursor`, `RemoteCursorGlides`, `GlideCurves`), selection handles and the text menu.
    - `fold` and `fold.providers`: folding and the fold providers. `search`, `gutter` (`KodeEditorGutterColumn`, `KodeEditorLineDecoration`), `input` (keyboard, keys and key bindings, touch gestures, accessibility semantics).
- `app`: demo app, package `de.markusressel.kodeeditor.demo`. `ComposeMainActivity` (launcher) shows the editor.
- `build-logic`: Gradle convention plugins (`kodeeditor.android.library`, `...compose`, `...publishing`, ...). Versions live in `gradle/libs.versions.toml`.
- `docs`: the documentation site, see [Documentation](#documentation).

## Build

- CI (`.github/workflows/build.yml`) runs `./gradlew app:assembleDebug` and `./gradlew library:testDebugUnitTest app:testDebugUnitTest` with JDK 21. JitPack also uses JDK 21 (`.jitpack.yml`).
- Its `changes` job skips the Gradle jobs for a change of only the docs (`docs/`, `pages/`, `*.md`, `zensical.toml`, `scripts/check-terms.py`, `.github/workflows/docs.yml`). It skips at the job level, not with `paths-ignore`: a skipped job counts as passed for a required check, a workflow that never runs blocks it. A new file that only the docs use goes into its filter.
- On `master`, the `Publish` job releases the release APK of the demo app, built with R8 and signed with the debug key, as a pre-release `build-<n>` for Obtainium and keeps the newest 5. Library releases stay normal releases with a version tag, so they remain the latest release.
- The version code of the demo app is the CI run number, and 1 for local builds.
- The application ID of the demo app is `de.markusressel.kodeeditor` on CI and `de.markusressel.kodeeditor.local` for local builds, so both can be installed next to each other. Local builds are called `KodeEditor DEV`.
- Compose UI tests of the library run on the JVM with Robolectric.
- `make build`, `make publish` (to Maven local) and `make run` exist for local use.

## Code style

- Kotlin, 4 spaces, max line length 120 (`.editorconfig`). Wildcard imports like `androidx.compose.runtime.*` are common.
- Composables: `modifier: Modifier = Modifier` first, then the required parameters, then optional parameters with defaults, trailing commas. Content slots go last.
- Public composables have a short KDoc with one `@param` line per parameter, in lower case and without a trailing period.
- Colors follow the Material pattern: an interface with `@Composable fun xColor(): State<Color>` and a `...Defaults` object with a factory function.
- Each composable file ends with a private `@Preview` function.
- New parameters of public composables need defaults, so existing consumers keep compiling.

## Shared rules

- [docs/reveal.md](docs/reveal.md) has the rules for text that arrives in chunks and the cursor at its head, with all numbers. The MkDocsEditor Android app and the web client follow them too, so change them only together with those, and keep the doc in step with `KodeEditorReveal`, `RemoteCursorGlides`, `GlideCurves`, `TypingMotion` and `RemoteLabelMotion`. Those projects cite it and `docs/typing-pattern.md` by their paths, so both stay in the root of `docs/`.
- [docs/guides/collaboration.md](docs/guides/collaboration.md) is the guide for apps that show what others write: the text, typists, agents, cursors and names together. Keep it in step with the API of `KodeEditorState`, `KodeEditorReveal` and `KodeEditorRemoteCursor`.

## README animation

- `docs/images/KodeEditor.webp` at the top of the README and of the home page of the site is recorded from a scripted showcase mode of the demo app. [docs/development/showcase.md](docs/development/showcase.md) describes the scenario, the device, the size budget and how to record it again with `scripts/showcase.sh`. Record it again when a change makes it outdated, and only on an emulator.

## Documentation

The [`docs/`](docs/index.md) folder is the documentation site (Zensical, see `zensical.toml`), published to GitHub Pages by `.github/workflows/docs.yml` with mike: `dev` for master, a version per release (`X.Y.Z`, the newest also as `latest`), because apps pin a version of the library. Its sections are folders, as in the navigation:

| Folder | Holds |
|---|---|
| `index.md` | What KodeEditor is, the animation, one example |
| `getting-started/` | Install, the first editor |
| `usage/` | Every parameter and API of the editor, by topic: what it does, its default, an example |
| `guides/` | One goal from start to end (others in the editor, following a preview, markers, a language of your own) |
| `reference/` | The public API by package, the demo app, the removed View based editor |
| `development/`, `reveal.md`, `typing-pattern.md` | Design documents: how parts work and why, the shared rules |

- A new page goes into the folder of its kind and into `nav` of `zensical.toml`.
- When a change affects the public API or the behaviour of the editor, update the matching pages in the same pull request: new or changed parameters, defaults, keys, colors and limitations. A new parameter of `KodeEditor` also gets a row in `usage/index.md`.
- Code examples compile against the current API and match each other across pages: the same names, the same parameters.
- `make docs` builds the site and must pass: a broken link or anchor fails. `make docs-serve` previews it on http://localhost:8001. Links between pages are relative (`../usage/folding.md#within-a-line`); links to files outside `docs/` are absolute GitHub URLs.
- The README links to the site without a version (`https://markusressel.github.io/KodeEditor/usage/folding/`). `pages/404.html` forwards such a link to the version the root shows (`latest`, or `dev` before the first release), so a page must keep its path.
- `docs/javascripts/terms.js` links the first mention of a term on each page to the section that explains it, like Wikipedia. A new parameter or concept with a section of its own gets an entry; `make docs` checks the targets (`scripts/check-terms.py`). Write a term the same way everywhere, so it is found: `foldProvider` in `code`, "line wrapping" in the text.
- Notes use the site's admonitions (`!!! note`, `!!! warning "Title"`), not GitHub's `> [!NOTE]`. The README is for GitHub and keeps `> [!NOTE]`.
- The colors of the site (`docs/stylesheets/extra.css`) come from the demo app and the editor, each with a comment naming its source. Don't give `.md-nav__link--active` a margin or padding: the theme draws that box with its own padding.
- A release updates the version in `README.md` and `docs/getting-started/install.md`. Before a release, check the docs against the code and fix any drift.

## Writing docs

The user pages (all but the design documents) are for an Android developer who meets KodeEditor for the first time. On a page:

- Full sentences with their verbs. A list of several things is a bulleted list.
- Explain a term with things the reader knows, the first time it appears, then an example. Never explain a term with two other new terms.
- Show before you tell: a feature gets a short example first, and the text says which part of it is which.
- One word for one thing: "the bar next to the text" (not gutter, except for the API), "the text" of a `KodeEditorState`, "others" for other users and agents. API names stay as they are.
- Each detail has one home and the other pages link to it: Getting started has no defaults or edge cases, Usage has every parameter with its default, Guides use parameters only as far as their goal needs them, Reference lists the API, the design documents say why.

## Commits and PRs

- Commit messages are short and lower case, e.g. `fix crash`, `migrate library to material 3`.
- Dependency updates come from dependabot. Don't bump dependencies in feature PRs.
