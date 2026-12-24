# Pantrix UI Android

Pantrix UI's design system for Android alone, on Google's Compose (`androidx.compose.*`), with **no Material
dependency**: the same components, names, tokens, presets and automation tags as Pantrix UI's Compose Multiplatform
library (`/Users/developersancho/AndroidStudioProjects/pantrix-ui-cmp`), written for Android. Coordinates:
`com.pantrixui.android`. The design is `docs/JETPACK_COMPOSE_LIBRARY.md`.

## How I want you to work

You are my eyes on the code. If something catches your attention while reading code or logs — a bug, a risk, a smell,
something surprising — flag it, even if it is unrelated to the task at hand. I will never see it unless you tell me.

## The owner's rules

- **The owner commits.** Never a git command that writes (`add`, `commit`, `restore`, `reset`, `stash`, `checkout`,
  `mv`, `rm`, `tag`, `init`); read-only git is fine. Each hand-over ends with one commit message, one line
  `[TYPE][Summary]` with no body and no trailers (`CONTRIBUTING.md#commits`), the new files to add, and a commit by path:
  the commit skill, `.claude/skills/commit`, prepares it.
- **Reports to the owner in Turkish.** Code, KDoc and commit messages in English; the languages of everything else are in
  `CONTRIBUTING.md`.
- **Nothing of the Compose Multiplatform library is used here** (owner, 2026-11-05): "android kütüphane projemizde cmp
  kütüphanemize ait modül kütüphane kullanmıyoruz. android kütüphanemize taşıyoruz." No module, artifact, tool or test of
  that library is a dependency of this project; what this project needs, it writes, the detekt rules included. The only
  thing read from it is what the parity check compares: its files at the pinned commit, by `git show`.
- **Written by hand, from scratch** (owner, 2026-11-05). The Compose Multiplatform library is the measure: its public
  API, file names, KDoc, tests, screenshots, tokens, strings and tags. Its files are never copied or converted by a tool.
- **Its changes come in at the end of each stage** of the plan: the pinned commit moves on purpose then, and the
  difference goes into that stage's hand-over.
- **Open items.** What catches your eye and is outside the work at hand goes into `docs/OPEN_ITEMS.md`, under its
  heading, and gets a line in the report. A closed item is ticked and dated, never deleted. A small thing inside the work
  at hand is fixed at once instead. A gap in the Compose Multiplatform library goes into that library's
  `docs/OPEN_ITEMS.md`.
- **Nothing of yours in `.claude/`**, but the commit skill, `.claude/skills/commit`, which the owner asked for (2026-11-05).
- **build-logic's convention plugins are Kotlin classes** (`Plugin<Project>`), never precompiled `.gradle.kts` scripts.

## Project map

| Path | What it is |
| :--- | :--- |
| `ui/annotations` | `com.pantrixui.android.annotations`: `@PantrixComponent`, `@PantrixExample`, `@PantrixComponentPart` |
| `ui/foundation` | `com.pantrixui.android.foundation`: the theme and presets, the tokens, accessibility, the adaptive window, languages, the platform's services |
| `ui/components` | `com.pantrixui.android.components`: the 108 components, in `elements`, `inputs`, `container`, `navigation`, `overlay`, `date`, `data` and `chart`, with what siblings share in `common`. `screenshots/` holds each scene's two images |
| `ui/testing` | `com.pantrixui.android.testing`: helpers for an app's tests: finding by tag, `PantrixTestTheme`, doubles of the platform's services, assertions, a test clock that announces what the test changed, and what Android tells an overlay's window (`Windows.kt`) |
| `ui/material3` | `com.pantrixui.android.material3`: the bridge between Pantrix's theme and Material 3's, the one module that may use Material |
| `tooling/detekt-rules` | `com.pantrixui.android.detekt`: the rule set `PantrixUIRule`, the library's rules and the ones an app keeps |
| `app` | The demo, `com.pantrixui.android.demo`: `samples/` (one file per page), `navigation/DemoComponent.kt` (the pages and their sections), `translations/`; `app/maestro`, a Maestro flow for each page in its section's folder (opened by `pantrixui-android://page/<key>`), the shell's and the foldable's, run by `:app:maestroTest` and kept with the pages by `MaestroFlowsTest` |
| `samples/pantrix-analytics` | A sample app, never published: the connector between the components' events and an analytics product (`ProductAnalytics`), its tracking plan, a checkout screen and their tests |
| `samples/pantrix-material3` | A sample app, never published: one theme, Material's or Pantrix's, made into the other by the bridge (`SampleThemes`), one form in both systems' components and their tests |
| `build-logic` | The convention plugins: `pantrix.android.library`, `pantrix.android.compose`, `pantrix.android.sample` (a sample's library), `pantrix.android.app`, `pantrix.codequality` (detekt, ktlint, Kover, Roborazzi), `pantrix.demo.detekt`, `pantrix.demo.catalog` (the demo's catalogue, written from its examples and the library's sources: `generateDemoCatalog`), `pantrix.demo.maestro` (`maestroTest`), `pantrix.lint`, `pantrix.coverage` (with `updateLineCoverage`), `pantrix.parity`, `pantrix.parity.tokens`, `pantrix.publish` (what a module is published as and where), `pantrix.release` (`changeVersion`, `releaseNotes`); the ABI dump and the parameter order (`abi/`), the size budgets (`size/`) and the parity checks of the ABI and of the screenshots (`parity/`, `checkParity` and `checkImageParity`), `pantrix.ai` (the documents for coding assistants: `generateAiDocs`, with the checks of the skill and of the guides' two languages) and the notice of the licences an all-in-one jar bundles (`licenses/`), with their tests |
| `tooling/release` | `release.sh`: `prepare`, `publish` (with `--dry-run`) and `next`, and the page of the Maven repository on GitHub Pages; the owner commits, tags and pushes (`docs/guide/publishing/PUBLISHING_GUIDE.md`) |
| `config/detekt` | `detekt.yml` for the library, `demo.yml` for the demo |
| `ai` | The documents for coding assistants and their MCP server: `ai/schema` holds the JSON Schema of `pantrix-ui-android.json` and `ai/skills/pantrix-ui-android` the skill, both written by hand; `ai/mcp` writes the documents into `ai/generated`, which git ignores, from the library's and the demo's sources at every build (`generateAiDocs`, the `pantrix.ai` plugin), reads the skill and the guides against the library, and is the MCP server that answers from them (`com.pantrixui.android.mcp`; `allJar` makes the jar that runs by itself, with the licences of what it bundles from `ai/mcp/licenses`) |
| `docs` | `JETPACK_COMPOSE_LIBRARY.md`, the design; `OPEN_ITEMS.md`; `guide/<key>/`: each guide in a folder of its own, in Turkish, with the English of those for apps beside it (`*.en.md`) |

Android: minSdk 24, compileSdk 37.2, targetSdk 36. Versions in `gradle/libs.versions.toml`.

## Checks

- `./gradlew build`: compiles, tests, Android lint (warnings are errors), detekt, ktlint, `checkKotlinAbi` and
  `checkParity` for every library module.
- `./gradlew :build-logic:test` and `./gradlew :tooling:detekt-rules:test`.
- **Public API:** `checkKotlinAbi`; `updateKotlinAbi` when a change is meant, the new `api/<module>.api` in the same
  change. Kotlin's own ABI validation does not see an Android library under AGP 9's built-in Kotlin, so build-logic
  writes the dump itself, with Kotlin's ABI tools (`abi/AbiTasks.kt`). `updateKotlinAbi` first runs
  `checkParameterOrder`: a new parameter goes last (`-Ppantrix.abi.acceptBreakingSignatures=true` for a break that is
  meant).
- **Parity:** `checkParity` compares each module's dump with the Compose Multiplatform library's module of the same name,
  at `pantrix-cmpCommit` in the version catalogue, read from `pantrix.cmp.dir` (gradle.properties). What is still to
  write is listed in `build/reports/parity/parity.txt`; anything extra, a stale known difference
  (`parity/known-differences.txt`) or a gap in a package declared complete (`parity/complete.txt`) fails. The tokens:
  `:ui:foundation`'s `DesignTokensTest`, against the design system's `tokens.json` at the same commit, which
  `cmpDesignTokens` (`pantrix.parity.tokens`) writes into the build.
- **Bundle size:** `checkBundleSize`, by hand, not part of `build`: each module's release AAR against its
  `size-budget.txt`. Raising a budget (`updateBundleSize`) is the owner's decision.
- **Coverage:** `:koverVerify :updateLineCoverage`, by hand: the merged modules' lines at 94 percent at the least
  (owner, 2026-11-05), and the rewritten `line-coverage.txt`, which the demo's overview shows, in the same change.
- **The demo:** `:app:testDebugUnitTest` (Robolectric: every page in both languages, the catalogue, the flows kept with
  the pages); the flows the change reaches on the emulator, `:app:maestroTest -Pmaestro.flows=… -Pmaestro.device=…`.
- **The samples:** `:samples:pantrix-analytics:shared:testDebugUnitTest` and
  `:samples:pantrix-material3:shared:testDebugUnitTest`.
- **The documents for coding assistants:** `:ai:mcp:test` when the public API, an annotation, the demo, the skill, a
  guide or the server changed: it writes the documents, reads the skill and the guides against the library and tries
  the server over stdio and HTTP. A new guide for apps raises `GUIDES` in `PantrixToolsTest`.
- Never `./gradlew --stop`: it stops the IDE's daemon too.
- Say what was verified, on which device, and what was not.
