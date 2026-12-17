/*
 * Links like Wikipedia's: the first mention of a term on a page links to the place that explains it. A term is a word
 * or phrase of the text ("line wrapping", case-insensitive) or a parameter or type in `code` (`foldProvider`, exact).
 * Not linked: mentions on the page the term points to, in headings, code blocks and existing links.
 *
 * Targets are paths of the site (as in the address bar after /KodeEditor/<version>/), with an anchor. `make docs`
 * checks that each one exists (scripts/check-terms.py), so keep the TERMS block valid JSON.
 */

// in a scope of its own: the scripts of the site share the global one
(() => {
  // TERMS-BEGIN
  const TERMS = {
    "text": {
      "line wrapping": "usage/view/#line-wrapping",
      "range style": "usage/text/#styles-on-ranges-of-the-text",
      "range styles": "usage/text/#styles-on-ranges-of-the-text",
      "rule book": "usage/highlighting/",
      "color scheme": "usage/highlighting/",
      "fold provider": "usage/folding/",
      "view state": "usage/view/#scrolling-from-the-app",
      "line decoration": "usage/decorations/",
      "line decorations": "usage/decorations/",
      "bar next to the text": "usage/gutter/",
      "read-only": "usage/text/#read-only-and-disabled",
      "settle rule": "usage/others/#names-of-others",
      "inline fold": "usage/folding/#within-a-line",
      "hardware keyboard": "usage/keyboard/#hardware-keyboards",
      "demo app": "reference/demo-app/"
    },
    "code": {
      "KodeEditorState": "usage/text/",
      "rememberKodeEditorState": "usage/text/",
      "KodeEditorListener": "usage/text/#changes-of-the-user",
      "onLocalEdit": "usage/text/#changes-of-the-user",
      "onStateChanged": "usage/text/#changes-of-the-user",
      "TextSplice": "usage/text/#changes-of-the-user",
      "setText": "usage/text/#changing-it-from-the-app",
      "setRangeStyles": "usage/text/#styles-on-ranges-of-the-text",
      "applyRemote": "usage/others/#changes-of-others",
      "readOnly": "usage/text/#read-only-and-disabled",
      "enabled": "usage/text/#read-only-and-disabled",
      "languageRuleBook": "usage/highlighting/",
      "colorScheme": "usage/highlighting/",
      "colors": "usage/colors/",
      "KodeEditorColors": "usage/colors/",
      "KodeEditorDefaults.editorColors()": "usage/colors/",
      "textStyle": "usage/colors/#text-style",
      "lineWrapping": "usage/view/#line-wrapping",
      "lineWrapping = true": "usage/view/#line-wrapping",
      "minZoom": "usage/view/#zoom",
      "maxZoom": "usage/view/#zoom",
      "keepCursorVisible": "usage/view/#following-the-cursor",
      "KodeEditorViewState": "usage/view/#scrolling-from-the-app",
      "rememberKodeEditorViewState()": "usage/view/#scrolling-from-the-app",
      "viewState": "usage/view/#scrolling-from-the-app",
      "scrollToPosition": "usage/view/#scrolling-from-the-app",
      "scrollToRange": "usage/view/#scrolling-from-the-app",
      "scrollToLine": "usage/view/#scrolling-from-the-app",
      "lineAt": "usage/view/#scrolling-from-the-app",
      "onUserMovedView": "usage/view/#when-the-user-moves-the-view",
      "isUserMovingView": "usage/view/#when-the-user-moves-the-view",
      "scrollbarStyle": "usage/view/#scrollbars",
      "KodeEditorScrollbarStyle": "usage/view/#scrollbars",
      "gutterColumns": "usage/gutter/",
      "KodeEditorGutterColumn": "usage/gutter/#a-column",
      "rememberLineNumberColumn": "usage/gutter/#line-numbers",
      "lineDecorations": "usage/decorations/",
      "KodeEditorLineDecoration": "usage/decorations/",
      "overlay": "usage/decorations/#overlay",
      "KodeEditorLayout": "usage/decorations/#the-layout-of-the-text",
      "onTextLayout": "usage/decorations/#the-layout-of-the-text",
      "foldProvider": "usage/folding/",
      "KodeEditorFoldProvider": "usage/folding/#writing-a-provider",
      "KodeEditorFoldProviders": "usage/folding/#built-in-providers",
      "BraceFoldProvider": "usage/folding/#providers-for-other-languages",
      "IndentFoldProvider": "usage/folding/#providers-for-other-languages",
      "setFolded": "usage/folding/#folding-from-the-app",
      "search": "usage/search/",
      "KodeEditorSearch": "usage/search/",
      "rememberKodeEditorSearch": "usage/search/",
      "KodeEditorSearchQuery": "usage/search/#what-to-find",
      "autoCorrect": "usage/keyboard/#the-soft-keyboard",
      "keyBindings": "usage/keyboard/#changing-the-keys",
      "KodeEditorDefaults.keyBindings": "usage/keyboard/#changing-the-keys",
      "KodeEditorKeyBinding": "usage/keyboard/#changing-the-keys",
      "animations": "usage/animations/",
      "KodeEditorAnimations": "usage/animations/",
      "appearance": "usage/animations/#changes-of-others-and-big-changes",
      "KodeEditorAppearance": "usage/animations/#changes-of-others-and-big-changes",
      "KodeEditorReveal": "usage/others/#text-that-an-agent-writes",
      "rememberKodeEditorReveal": "usage/others/#text-that-an-agent-writes",
      "remoteCursors": "usage/others/#cursors-of-others",
      "KodeEditorRemoteCursor": "usage/others/#cursors-of-others",
      "remoteCursorLabel": "usage/others/#names-of-others",
      "KodeEditorLabels": "usage/others/#names-of-others",
      "KodeEditorRemoteLabel": "usage/others/#names-of-others",
      "KodeEditorSettleRule": "usage/others/#names-of-others",
      "keepViewOnRemoteChanges": "usage/others/#the-view-of-the-user"
    }
  };
  // TERMS-END

  const SKIP = "pre, a, h1, h2, h3, h4, h5, h6, .headerlink";

  function escape(text) {
    return text.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  // the root of this version of the site, from the theme's link to the home page (/KodeEditor/dev/, or / in a preview)
  function siteRoot() {
    const home = document.querySelector("a.md-logo");
    return home ? new URL(home.getAttribute("href"), location.href) : new URL("/", location.href);
  }

  function link(root, target, child) {
    const a = document.createElement("a");
    a.href = new URL(target, root).href;
    a.className = "ke-term";
    a.append(child);
    return a;
  }

  function linkPage() {
    const article = document.querySelector(".md-content article");
    if (!article) return;
    const root = siteRoot();
    const page = (path) => path.replace(/index\.html$/, "");
    const here = page(location.pathname);
    const onThisPage = (target) => page(new URL(target, root).pathname) === here;

    // config keys and commands in code, by their exact text
    const linkedCode = new Set();
    for (const code of article.querySelectorAll("code")) {
      if (code.closest(SKIP)) continue;
      const key = code.textContent.trim();
      const target = TERMS.code[key];
      if (!target || linkedCode.has(key) || onThisPage(target)) continue;
      linkedCode.add(key);
      code.replaceWith(link(root, target, code.cloneNode(true)));
    }

    // words and phrases of the text, longest first, case-insensitive, whole words
    const lookup = Object.fromEntries(Object.entries(TERMS.text).map(([k, v]) => [k.toLowerCase(), v]));
    const phrases = Object.keys(lookup).sort((a, b) => b.length - a.length);
    const pattern = new RegExp(`\\b(${phrases.map(escape).join("|")})\\b`, "i");
    const linked = new Set();
    const walker = document.createTreeWalker(article, NodeFilter.SHOW_TEXT, {
      acceptNode: (node) =>
        node.parentElement.closest(SKIP + ", code") ? NodeFilter.FILTER_REJECT : NodeFilter.FILTER_ACCEPT,
    });
    const nodes = [];
    while (walker.nextNode()) nodes.push(walker.currentNode);
    for (let node of nodes) {
      let match;
      while (node && (match = pattern.exec(node.nodeValue))) {
        const phrase = match[1].toLowerCase();
        const target = lookup[phrase];
        const end = match.index + match[1].length;
        if (linked.has(phrase) || onThisPage(target)) {
          // look on behind this mention
          node = end < node.nodeValue.length ? node.splitText(end) : null;
          continue;
        }
        linked.add(phrase);
        const word = node.splitText(match.index);
        const rest = word.length > match[1].length ? word.splitText(match[1].length) : null;
        word.replaceWith(link(root, target, word.cloneNode()));
        node = rest;
      }
    }
  }

  if (typeof document$ !== "undefined") {
    document$.subscribe(linkPage);
  } else {
    document.addEventListener("DOMContentLoaded", linkPage);
  }
})();
