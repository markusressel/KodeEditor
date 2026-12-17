# Demo app

The demo app, the module `app` of the repository, shows the editor with a Markdown document: highlighting, folding,
warnings and bookmarks in the bar, search and replace, another user who types and an agent who writes. Its code shows
how an app uses most features, in
[`ComposeMainActivity.kt`](https://github.com/markusressel/KodeEditor/blob/master/app/src/main/java/de/markusressel/kodeeditor/demo/ComposeMainActivity.kt).

## Install it

Every build of `master` that changes more than the documentation publishes the demo app as a pre-release `build-<n>` on
GitHub: a release build with R8, signed with the public key `.ci/debug.keystore`. The newest 5 are kept. They are built
from the current code, which can be ahead of the latest release of the library.

The easiest way to install and update it is [Obtainium](https://github.com/ImranR98/Obtainium):

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/markusressel/KodeEditor"><img src="../../images/badge_obtainium.png" alt="Get it on Obtainium" width="161"></a>

1. Open the link on the phone. Obtainium shows **Add App** with the address filled in.
2. Turn on **Include prereleases**, because the demo builds are pre-releases.
3. Tap **Add** and **Install**. Everything else stays at its default.

Without the link, enter the address `https://github.com/markusressel/KodeEditor` in **Add App** yourself.

Without **Include prereleases**, Obtainium reports "Could not find a suitable release", because the releases of the
library have no APK. All builds have the same key and get a higher version code from CI, so they update each other, and
Obtainium offers each new build as an update.

## Build it yourself

```bash
make run   # builds the debug app, installs it with adb and starts it
```

A local build is called `KodeEditor DEV` and has the application ID `de.markusressel.kodeeditor.local`, so it can be
installed next to a build from CI.
