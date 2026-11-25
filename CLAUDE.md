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
| `ui/components` | `com.pantrixui.android.components`: 34 of the 108 components so far, in `elements`, `container.surface` and `inputs`, with what siblings share in `common`; the rest come in `date`, `container`, `navigation`, `overlay`, `data` and `chart`, as the design's stages bring them. `screenshots/` holds each scene's two images |
| `ui/testing` | `com.pantrixui.android.testing`: helpers for an app's tests: finding by tag, `PantrixTestTheme`, doubles of the platform's services, assertions, and a test clock that announces what the test changed |
| `ui/material3` | `com.pantrixui.android.material3`: the bridge between Pantrix's theme and Material 3's, the one module that may use Material |
| `tooling/detekt-rules` | `com.pantrixui.android.detekt`: the rule set `PantrixUIRule`, the library's rules and the ones an app keeps |
| `app` | The demo: `com.pantrixui.android.demo` |
| `build-logic` | The convention plugins: `pantrix.android.library`, `pantrix.android.compose`, `pantrix.android.app`, `pantrix.codequality` (detekt, ktlint, Kover, Roborazzi), `pantrix.demo.detekt`, `pantrix.lint`, `pantrix.coverage`, `pantrix.parity`, `pantrix.parity.tokens`; the ABI dump and the parameter order (`abi/`), the size budgets (`size/`) and the parity checks of the ABI and of the screenshots (`parity/`, `checkParity` and `checkImageParity`), with their tests |
| `config/detekt` | `detekt.yml` for the library, `demo.yml` for the demo |
| `docs` | `JETPACK_COMPOSE_LIBRARY.md`, the design; `OPEN_ITEMS.md` |

Android: minSdk 24, compileSdk 37, targetSdk 36. Versions in `gradle/libs.versions.toml`.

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
- **Coverage:** `:koverVerify`, by hand: the merged modules' lines at 94 percent at the least (owner, 2026-11-05).
- Never `./gradlew --stop`: it stops the IDE's daemon too.
- Say what was verified, on which device, and what was not.
