# Install

KodeEditor is an Android library for Jetpack Compose. Your app needs:

- `minSdk` 24 or higher,
- `compileSdk` 37 with the minor API level 1 (Android 17.1) or higher, and the Android Gradle plugin 9.1 or newer:
  Compose 1.13, which KodeEditor uses, requires both,
- core library desugaring turned on, because KodeEditor is built with it (see below),
- Jetpack Compose. Most default colors of the editor come from the `MaterialTheme` of Material 3.

```kotlin
android {
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}
```

## Add the dependency

KodeEditor is published through [JitPack](https://jitpack.io), so add JitPack to the repositories of your build, for
example in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Then add KodeEditor to the dependencies of your app module:

```kotlin
dependencies {
    implementation("com.github.markusressel:KodeEditor:11.0.1")
}
```

`11.0.1` is the version: the [releases](https://github.com/markusressel/KodeEditor/releases) list all of them, and the
version selector at the top of this site shows the documentation of each one.

KodeEditor brings [KodeHighlighter](https://github.com/markusressel/KodeHighlighter), the library that highlights the
text, with all its languages. You don't add it yourself. R8 removes the languages your app doesn't use from a release
build, unless the app finds languages by name: `KodeHighlighterLanguages.detectRuleBook` and the code blocks of
`MarkdownRuleBook()` keep all of them.

## Next

[Your first editor](first-editor.md) puts an editor on the screen.
