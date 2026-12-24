# Contributing to Pantrix UI Android

Türkçesi: [CONTRIBUTING.tr.md](./CONTRIBUTING.tr.md)

This file says how a change comes into Pantrix UI Android, what it carries and how it is checked. Its rules are the
project's own, and every change follows them, whoever writes it.

## Before you start

- A bug or an idea starts as an issue: what you saw or want, on which Android versions and devices, and how to see it.
- A larger change starts as a design proposal in its issue, before any code: a new component, a new module or a change
  to public API. The proposal says what the change is for, a sketch of its API and where it lives, the options weighed,
  and the questions still open. Code follows once the proposal is agreed.
- A vulnerability is never reported in an issue: [SECURITY.md](./SECURITY.md) says how to report one.
- Everyone taking part follows the [code of conduct](./CODE_OF_CONDUCT.md).

## Setting up

- JDK 21 or newer, and the Android SDK with platform 37.2. The library runs on API 24 and newer.
- For the parity checks alone, Pantrix UI's Compose Multiplatform library checked out beside this one, at
  `../pantrix-ui-cmp` (`gradle.properties`, `pantrix.cmp.dir`): they read its files. Without it they are skipped, the
  build says so, and everything else runs as it does.
- The Gradle wrapper (`./gradlew`) brings its own Gradle.

## The library's measure

- **Written by hand.** Pantrix UI's Compose Multiplatform library is the measure of this one: its public API (names,
  parameters and their order, defaults, file names), its KDoc, its tests, its screenshots, its tokens, its strings and
  its tags. Its files are never copied, and never converted by a tool.
- **Nothing of it is a dependency.** No module, artifact, tool or test of that library is used here; what this project
  needs, it writes. The parity check reads its files at the pinned commit, and nothing else.
- **Its changes come in at the end of a stage.** The pinned commit (`pantrix-cmpCommit` in `gradle/libs.versions.toml`)
  moves on purpose then, and the difference between the two commits' dumps is the work that stage's hand-over adds.

## The library's rules

- **No Material in the library.** detekt's `NoMaterialImport` reports an import of it. The one module that uses it is the
  bridge, `ui/material3`, and no other module depends on it. The demo does not use Material either.
- **Text goes through Pantrix's own wrappers**, not `BasicText`, `BasicTextField` or `BasicSecureTextField`. detekt's
  `NoFoundationPrimitive` reports them.
- **`tagKey` is a component's last parameter.** A new public parameter or field goes right before it, and only the
  content lambda the component draws comes after it, which a call writes outside its brackets. A call that gives its
  arguments by position keeps working up to the key, which it names; in what takes no key, a new parameter goes last.
  detekt's `TagKeyLast` reports a key that is not last.
- **`PantrixStrings` holds words only.** A setting is a component's parameter; a strings function takes the choice. A new
  field has its words in each built-in pack, English, Turkish and Arabic, and `PantrixStringsTest` holds what each says.
- **Automation tags are `Component_key`,** from `tagKey`, qualified by the test scope. Visible text is never the source
  of a tag.
- **KDoc says in full sentences what something is for,** not how it is drawn, and describes each parameter and property.
- **Sizes and colours come from tokens and styles.** A component's sizes live in its style or in a named constant of its
  own geometry; its colours come from the theme or from its own colours.
- **Code shared by sibling components** goes in a `common` package next to them.
- **Android's own ways:** resources from `R`; the clipboard, haptics, files, system settings and folds through Android's
  APIs. An API above API 24 is never called without a check: Android lint's `NewApi` stops the build.

detekt holds most of these rules with the project's own rule set, `tooling/detekt-rules`. A finding is fixed, or
suppressed where it stands with its reason on the same line. There is no baseline.

## Compatibility

From 1.0.0 on the library keeps to [Semantic Versioning](https://semver.org/spec/v2.0.0.html), and this is what it
promises an app within 1.x, as the Compose Multiplatform library does:

- **Source.** An app that compiles with one version compiles with every later one as it is. A name, a parameter, a
  type or a default that a call relies on goes only in 2.0.0. What is to go is deprecated first, with what takes its
  place.
- **Not the compiled form.** Code compiled against one version is not promised to run on another: a new parameter,
  even one with a default, changes a function's compiled signature, and a new field that of a class's constructor. An
  app that raises the version compiles again, which Gradle does by itself. A library built on Pantrix publishes a
  version of its own for each version of Pantrix it is to run on. A release's notes name the public declarations
  whose compiled form changed.
- **Automation tags** keep their form, since an app's tests find components by them.
- **Looks and words** may be refined in a minor version, and the changelog says so.

So a hidden overload or constructor for the compiled form's sake is not written. `updateKotlinAbi` holds the source
promise: [the guide to tracking the API](./docs/guide/api-surface-tracking/API_SURFACE_TRACKING_GUIDE.md) says what it
checks and what it cannot see.

## A new component

It comes in the same change with:

- `@PantrixComponent` on its primary overload, with two or more `@PantrixExample`s; a part of a component carries
  `@PantrixComponentPart(of = …)` in their place.
- Its tests, and its screenshots light and dark, named as the Compose Multiplatform library names the same scene.
- Its previews, in a `…Previews.kt` beside its file: `…Preview` in the light theme and `…DarkPreview` in the dark one.
- Colour tests that tell the roles apart: the light theme gives several roles one colour, and code that reads the wrong
  one passes there.
- A page in the demo, with its Maestro flow.
- Its place in `UntaggedControl`'s controls (`tooling/detekt-rules`), for a control a person acts on, with a case in its
  test.
- Its place in the skill, `ai/skills/pantrix-ui-android`, where it says what to use for what.

## The demo

- **A page** is a line in
  [`DemoComponent`](./app/src/main/kotlin/com/pantrixui/android/demo/navigation/DemoComponent.kt) and a file in
  [`samples/`](./app/src/main/kotlin/com/pantrixui/android/demo/samples):
  - `@DemoPage(component, api = […])` on an object whose KDoc is the summary and `- **Feature.**` lines;
  - `@DemoExample(component, title, uses = […], windowed = …, folds = …)` on each example composable, in the order
    they are shown.

  The build writes the catalogue from them before the demo is compiled; `./gradlew :app:generateDemoCatalog` writes it
  alone.
- **Every public name in an example's code.** A new public function, class or overload is called in at least one
  example, and is not only named in its KDoc. In `api` an extension is written with its receiver:
  `"Modifier.clearFocusOnTap"`.
- **Two languages:**
  - The demo's texts are written in Turkish; their English is in `app/src/main/translations/en`.
  - The library's KDoc is shown on the API tabs; its Turkish is in `app/src/main/translations/tr`.
  - After a change, the missing entries are listed under `app/build/reports/demoCatalog/translations`, and
    `DemoCatalogTest` fails until both are filled.
- **Every page in both languages:** `DemoPagesTest` draws each one.
- **Every page has a Maestro flow**, `app/maestro/flows/<section>/<page>.yaml`: it opens the page by its link,
  `pantrixui-android://page/<key>`, visits every example's card in the page's order, opens its code, and checks the
  component's main behaviour in at least one. `MaestroFlowsTest` fails while a page or an example has no flow.

## Before you open a pull request

Run what the change can affect, and say in the pull request what was verified, on which devices, and what was not.

- **Everything:** `./gradlew build`: compiles, tests, Android lint (warnings are errors), detekt, ktlint,
  `checkKotlinAbi` and `checkParity`.
- **Style and static analysis:** `./gradlew detekt lintKotlin`. After a change to `tooling/detekt-rules`, run detekt
  with `--no-daemon`, so that a warm daemon does not keep the old rules.
- **Public API:** `./gradlew checkKotlinAbi` when a public declaration changed; `./gradlew updateKotlinAbi` only when
  the change is meant, with the rewritten `api/<module>.api` in the same change.
  - `updateKotlinAbi` first checks that a new parameter went right before `tagKey`, or last in what takes no key
    (`checkParameterOrder`): every function of the dump it replaces still has one that starts with its parameters, or
    takes them with more right before its key. Where a function takes its key is read from the module's sources, since
    the dump names no parameter. A break that is meant is accepted with `-Ppantrix.abi.acceptBreakingSignatures=true`.
- **Parity:** `./gradlew checkParity`. A difference that is meant gets a line in the module's
  `parity/known-differences.txt` with its reason; a package that is finished gets its line in `parity/complete.txt`.
  The tokens are held to the design system's `tokens.json` at the same commit by `DesignTokensTest`, in
  `:ui:foundation`'s tests.
- **Bundle size:** `./gradlew checkBundleSize` when a library module changed: it weighs each module's release AAR
  against the budget in its `size-budget.txt`. It is not part of `build`, and the pull request says how much each
  module grew. Raising a budget with `updateBundleSize` is the owner's decision; the new `size-budget.txt` then goes in
  the same change.
- **Coverage:** `./gradlew :koverVerify :updateLineCoverage` when library code changed: the merged modules' line
  coverage is held to 94 percent at the least, and the rewritten `line-coverage.txt`, the figure the demo's overview
  shows, goes in the same change. Neither is part of `build`.
- **The demo:** `./gradlew :app:testDebugUnitTest` when the demo changed.
- **Maestro:** the flows the change reaches, on the Android emulator:
  `./gradlew :app:maestroTest -Pmaestro.flows=flows/form/checkbox.yaml -Pmaestro.device=<serial>`.
  - A new or changed page: its flow. A part that several components share: their sections
    (`-Pmaestro.flows=flows/form,flows/date`). The demo's shell: `flows/shell`.
  - Before a release, and with an upgrade of Compose: the whole suite.
  - The flows of a foldable, `flows/fold`, run on a foldable that is open, and only when they are asked for.
- **The samples:** `./gradlew :samples:pantrix-analytics:shared:testDebugUnitTest` and
  `./gradlew :samples:pantrix-material3:shared:testDebugUnitTest` when a sample or the bridge changed.
- **The build's code and the rules:** `./gradlew :build-logic:test :tooling:detekt-rules:test`.
- **The documents for coding assistants and their MCP server:** `./gradlew :ai:mcp:test` when the library's public API,
  a component's annotations, the demo, the skill in `ai/skills`, the README's first example, a guide in `docs`, the
  server or its dependencies changed. Their build stops on a component no page documents, on an example or a skill that
  names the library as it is not, on a text of the demo without its English, on a guide for apps without its English
  or whose English has parted from its Turkish, and on a module the server's jar bundles that its notice of licences
  does not list ([the coding assistants guide](./docs/guide/ai/AI_GUIDE.en.md)).
  - Every name of the library in the skill's code is imported there.
  - A new guide for apps raises `GUIDES` in `ai/mcp`'s `PantrixToolsTest`.
- **On a device:** a change that is seen or touched is tried on the Android emulator.

## Open items

- What catches the eye during a change and lies outside it, a bug, a risk, an inconsistency, something that could not
  be checked, goes into [docs/OPEN_ITEMS.md](./docs/OPEN_ITEMS.md) under its heading: where it is, what it is, and the
  fix proposed. The pull request names it.
- A small thing inside the change is fixed in it instead.
- A closed item is ticked and dated, with what closed it, and is never deleted.

## The changelog

[CHANGELOG.md](./CHANGELOG.md), and its Turkish copy [CHANGELOG.tr.md](./CHANGELOG.tr.md), say what changed for someone
who uses the library.

- **What gets a line:** a change a user of the library can see gets a line under `Unreleased`, in the same commit: a new
  or changed public API, a change in behaviour or look, a fix a user would notice. Build logic, tests, the demo and
  documentation alone get none.
- **Where:** the line goes in the section of its kind: `Added`, `Changed`, `Deprecated`, `Removed`, `Fixed` or
  `Security`.
- **How:** it names the public API it is about and says, in one sentence, what changed for the user. A change that breaks
  a call or a behaviour starts with **Breaking:**.
- **Both files:** the same line goes in the Turkish copy, in its section.
- **A line that is not released yet** is brought up to date: a change to what a line under `Unreleased` lists updates
  that line, rather than adding one under `Changed` or `Removed`.

## Commits

A commit message is one line, `[TYPE][Summary]`, and nothing else: no body and no trailers.

| Type | For |
| :--- | :--- |
| `DEV` | New or changed behaviour: features, API, refactors, build logic, dependencies, tooling, the demo |
| `FIX` | Behaviour that was wrong and is now right |
| `TEST` | Only tests, and the setup they run on |
| `DOCS` | Only documentation |
| `CI` | Only what the CI service runs |
| `RELEASE` | Preparing or marking a release |

- A commit that mixes takes the type of its main purpose; work handed over at once is one commit with one message.
- The summary is English, imperative, and starts with a capitalised verb; it names components and APIs by their public
  names; several changes are listed in it, each with its own verb, with commas and `and` before the last. It has no full
  stop.

## Languages

- **Code, KDoc and commit messages** are in English.
- **The files at the root** (this one, the README, the changelog, the security policy and the code of conduct) are in
  English, each with a Turkish copy beside it (`*.tr.md`), and the two are changed together.
- **The design and the open items** in `docs/` are in Turkish.
- **The demo's texts**, its pages' KDoc among them, are written in Turkish, with their English in the translation files.
- **The guides** are written in Turkish, each in a folder of its own under `docs/guide/`, named by its key
  (`docs/guide/date-time/DATE_TIME_GUIDE.md`). A guide for apps has its English beside it (`DATE_TIME_GUIDE.en.md`),
  and the two are changed together:
  - Each links the other on its third line, after the title.
  - The English has the Turkish's shape: the same headings with their numbers, the same tables and blocks of code, the
    same list items and images.
  - Only the guides about the repository's own building stay Turkish, and `generateAiDocs` knows them by name:
    `REPOSITORY_GUIDES` in `AiDocsPlugin`.
  - A new guide gets a line in the list of guides in `README.md`.

## Licence

Pantrix UI Android is licensed under the [Apache License 2.0](./LICENSE). A contribution is made under the same licence:
there is no separate agreement to sign and no sign-off line in commits.
