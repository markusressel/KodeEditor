.PHONY: build docs docs-serve

ZENSICAL  ?= uvx zensical@0.1.7
DOCS_PORT ?= 8001

clean:
	./gradlew clean

build:
	./gradlew assembleDebug
apk: build
app: build

publish:
	./gradlew publishMavenPublicationToMavenLocal

buildRelease:
	./gradlew assembleRelease

install: build
	adb install ./app/build/outputs/apk/**/*.apk

installRelease: buildRelease
	adb install ./app/build/outputs/apk/**/*.apk

run: install open

runRelease: installRelease openRelease

open:
	adb shell am start -n "de.markusressel.kodeeditor.local/de.markusressel.kodeeditor.demo.ComposeMainActivity" -a android.intent.action.MAIN -c android.intent.category.LAUNCHER

openRelease:
	adb shell am start -n "de.markusressel.kodeeditor.local/de.markusressel.kodeeditor.demo.ComposeMainActivity" -a android.intent.action.MAIN -c android.intent.category.LAUNCHER

docs: ## Build the documentation site into site/ (a broken link or anchor fails)
	${ZENSICAL} build --clean --strict
	python3 scripts/check-terms.py site

docs-serve: ## Serve the documentation on http://localhost:$(DOCS_PORT), rebuilt on changes
	${ZENSICAL} serve --dev-addr localhost:${DOCS_PORT}
