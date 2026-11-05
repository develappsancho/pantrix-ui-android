---
name: commit
description: Proposes the commit for finished work in Pantrix UI Android, as one subject line in the repository's [TYPE][Summary] style (DEV, FIX, TEST, DOCS, CI, RELEASE) plus the files that belong in it, without staging or committing, since the owner commits. Use when asked for a commit message ("commit mesajı öner", "commit mesajı ne olsun", "tek commit mesajı") or when finished work is handed over.
allowed-tools: Bash(git status:*), Bash(git diff:*), Bash(git log:*), Bash(git show:*)
---

# Commit proposal

The owner commits in this repository. This skill prepares what they need for it: the checks the change needs, the
message, and the files that belong in it. It never changes the index or the history, and in the working tree it writes
only what the checks in 4 rewrite and the changelog lines 4 asks for.

## Never

- Run `git init`, `git add`, `git commit`, `git mv`, `git rm`, `git restore`, `git reset`, `git stash`, `git checkout`
  or any other git command that changes the index, the working tree or the history. Only read-only git: `status`,
  `diff`, `log`, `show`. A file is moved with plain `mv`.
- Add a body or trailers. The history has neither: no `Co-Authored-By`, no `Signed-off-by`.

## 1. Read the state

```bash
git log -10 --format='%h %s'
git status --short --untracked-files=all
git diff --stat
git diff --cached --stat
```

- Where the directory is not a git repository yet, the first commit is the owner's to make: give them `git init -b main`
  before the commands of 5, and every file of the project that `.gitignore` does not leave out.
- The owner commits mid-work, so what `git log` already has is done. Propose only for what is left, and say so when
  nothing is.
- The index can hold the owner's own staged work that has nothing to do with this change. A plain `git commit` would
  take it along: say so, and give the commit by path (see 5).
- Read the diff of every file you propose (`git diff -- <path>`, or the file itself when it is untracked). Propose only
  what you have seen.

## 2. Choose the files

In: the files of the finished work, and only those. They include what its checks rewrote (see 4): a module's ABI dump
under `ui/<module>/api/`, its `parity/known-differences.txt` and `parity/complete.txt`, the screenshots under
`ui/<module>/screenshots/` recorded again for it, and `CHANGELOG.md` and `CHANGELOG.tr.md` when the change has a line
there (see 4).

Out, each one named in the answer with the reason:
- scratch files, temporary probe tests and debug output;
- build outputs, and anything under `build/`;
- `local.properties`, which holds the machine's own paths and tokens;
- a screenshot recorded again with no change a person can see, which only its pixels' rounding moved: keep the
  committed one (`git show HEAD:<path> > <path>`);
- changes that are not part of the work handed over, such as the owner's own edits in the working tree.

## 3. Write the message

One line, `[TYPE][Summary]`: two bracketed parts with nothing between them, and no full stop.

**TYPE**, by what the commit is for:

| Type | For | Tests and docs of the same change |
| :--- | :--- | :--- |
| `DEV` | New or changed behaviour: components, API, refactors, build logic, dependencies, tooling, the demo | ride along |
| `FIX` | Behaviour that was wrong and is now right: a bug, a crash, a wrong colour | ride along |
| `TEST` | Only tests: test sources and helpers, screenshots, and the setup they run on | — |
| `DOCS` | Only documentation: `docs/`, the root files, and comment or KDoc changes on their own | — |
| `CI` | Only what the CI service runs: its workflows, and scripts only CI calls | — |
| `RELEASE` | Preparing or marking a release: the version, the changelog, the publishing setup | — |

- A commit that mixes takes the type of its main purpose: a fix with its regression test is `FIX`, a component with its
  tests and docs is `DEV`.
- Every hand-over is one commit with one message, as the owner commits it: never suggest a split. When it holds several
  purposes, it takes the type of the main one.

**Summary**
- English, imperative, starting with a capitalised verb: `Add`, `Update`, `Remove`, `Use`, `Write`, `Draw`.
- Do not repeat the type: `[FIX][Fix …]` says it twice. Say what is right now instead.
- Say what changed, not how the work went: `[FIX][Draw the disabled icon button border in the disabled colour]`, not
  `[FIX][Address review comments]`.
- Name components and APIs by their public names: `Add PantrixButton and PantrixIconButton`.
- Several changes go in the one line, each a summary of its own that starts with a capitalised verb, listed with
  commas and `and` before the last. It stays one line, since there is no body to overflow into.
- Aim for 72 characters or fewer for a single change. A hand-over of several changes runs as long as their list needs:
  the length is never a reason to split it.

Examples:

```
[DEV][Add PantrixButton and PantrixIconButton]
[FIX][Draw the disabled icon button border in the disabled colour]
[TEST][Record the elements' screenshots light and dark]
[DOCS][Say how the parity check reads the other library]
[DEV][Add the foundation's tokens and presets, Move the pinned commit to 1a2b3c4d and Add what it changed]
```

## 4. Before handing it over

The build, the tests, detekt and `lintKotlin`, the public API, the parity check and the screenshots are yours to run.
CONTRIBUTING.md holds the rules of these checks; where this skill and it part, CONTRIBUTING.md is right.

- **Nothing of Pantrix UI's Compose Multiplatform library is used:** no module, artifact, tool or test of it is a
  dependency, and none of its files is copied. A change that adds one is not handed over.
- **Everything:** `./gradlew build`: compiles, tests, Android lint (warnings are errors), detekt, ktlint,
  `checkKotlinAbi` and `checkParity` for every library module.
- **Style:** when Kotlin changed, `./gradlew detekt lintKotlin` (`formatKotlin` fixes the layout; it forbids trailing
  commas). After a change to `tooling/detekt-rules`, run detekt with `--no-daemon`, so that a warm daemon does not keep
  the old rules, and run `./gradlew :tooling:detekt-rules:test`.
- **Public API:** when a public declaration changed, `./gradlew checkKotlinAbi`. When it fails and the change is meant,
  `./gradlew updateKotlinAbi`, and propose the rewritten `api/<module>.api` with the change. A failure the change did not
  mean is a finding to report, not a dump to update.
- **Parity:** `./gradlew checkParity`. Say in the answer how many declarations each module has written of how many
  (`build/reports/parity/parity.txt`). A difference that is meant has its line in the module's
  `parity/known-differences.txt`, with its reason; a package that is finished has its line in `parity/complete.txt`. At
  the end of a stage, when the pinned commit (`pantrix-cmpCommit`) moves, the work its new dumps add is in the same
  hand-over.
- **build-logic:** when it changed, `./gradlew :build-logic:test`.
- **A new component** carries `@PantrixComponent` on its primary overload with two or more `@PantrixExample`s, its
  previews light and dark, its colour tests, its screenshots light and dark named as the other library names the scene,
  its demo page and Maestro flow, and its place in `UntaggedControl`'s controls when a person acts on it.
- **Screenshots:** when a component's look changed, `./gradlew verifyRoborazziDebug`; when the change is meant, record
  it again with `recordRoborazziDebug`, look at the dark images too, and propose the rewritten images with the change.
- **On a device:** a change that is seen or touched is tried on the Android emulator.
- **The changelog:** a change a user of the library can see (a new or changed public API, a change in behaviour or look,
  a fix they would notice) has a line under `Unreleased` in `CHANGELOG.md`, in the section of its kind, and the same
  line in Turkish in `CHANGELOG.tr.md`. CONTRIBUTING.md says what counts and how a line is written. When the lines are
  missing, write them and propose both files with the change. Build logic, tests, the demo and documentation alone have
  no line.
- **The root files** change with their Turkish copies, in the same shape; the design (`docs/JETPACK_COMPOSE_LIBRARY.md`)
  changes with its copy in the Compose Multiplatform library's `docs/`.
- Say what was verified (which checks, on which device) and what was not.

## 5. Answer

In the language the owner writes in; the message itself stays English.

1. The one message, alone in a fenced block, ready to copy.
2. The files: modified, new (untracked, so they need `git add`) and deleted.
3. What was left out, and why.
4. Warnings: unrelated staged entries, what the checks in 4 rewrote and why, and anything not run or not verified.

Give the commit as two commands, one `git add` for the new files and one `git commit`, whatever the hand-over holds. The
commit goes by path: it commits only the paths named, with their deletions, and leaves the rest of the index as it is:

```bash
git add <new files>
git commit -m "[TYPE][…]" -- <every file in the commit>
```
