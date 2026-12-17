# Development

These pages are for people who work on KodeEditor, or on an app that has to behave the same way. They describe how
parts of the editor work and why.

| Page | What it describes |
|---|---|
| [Revealing text in chunks](../reveal.md) | the rules for text that arrives in chunks and the cursor at its head, with all numbers. The MkDocsEditor Android app and its web client follow them too |
| [How a person types](../typing-pattern.md) | the timing of a person who types, for fake users and tests |
| [Showcase](showcase.md) | the animation of the README and the home page, and how to record it again |

## The repository

| Module | What it holds |
|---|---|
| `library` | the library, package `de.markusressel.kodeeditor.library` |
| `app` | the demo app, package `de.markusressel.kodeeditor.demo` |
| `build-logic` | the Gradle convention plugins. The versions of dependencies are in `gradle/libs.versions.toml` |

`AGENTS.md` in the root of the repository describes the layout of the library's packages, the code style and the
rules for commits and pull requests.

## Build and test

```bash
./gradlew app:assembleDebug                                    # build the demo app
./gradlew library:testDebugUnitTest app:testDebugUnitTest      # run the tests
make docs                                                      # build this site, a broken link fails
make docs-serve                                                # preview this site on http://localhost:8001
```

The Compose UI tests of the library run on the JVM with Robolectric, no device needed. The builds need JDK 21.
