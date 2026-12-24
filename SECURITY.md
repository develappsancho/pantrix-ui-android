# Security Policy

Türkçesi: [SECURITY.tr.md](./SECURITY.tr.md)

## Supported versions

The latest release gets security fixes, in a new version of its own: 1.0.1 for a hole found in 1.0.0. An older release
gets none, since an app that compiles with one version of 1.x compiles with every later one
([CONTRIBUTING.md](./CONTRIBUTING.md#compatibility)).

## Reporting a vulnerability

Do not report a vulnerability in an issue, a pull request or a discussion: everyone who can read the repository can read
those.

Report it through GitHub's private vulnerability reporting: the **Security** tab of
[the repository](https://github.com/develappsancho/pantrix-ui-android), then **Report a vulnerability**. Only the
maintainer, [@developersancho](https://github.com/developersancho), reads it.

A report says:

- the version or commit, the Android versions and the devices it shows on;
- what an attacker can do, and what it takes;
- the steps that show it, with a proof of concept if there is one.

## What happens next

- **Within 5 working days:** an answer that the report arrived.
- **Within 30 days:** an assessment and a plan. They say whether it is a vulnerability, how severe it is, and when a fix
  can come.
- **The fix:** it comes in a release. The vulnerability is then described in the changelog's `Security` section and,
  once the repository is public, in a GitHub security advisory.
- **Credit:** the reporter is named for the find, if they wish.

Please keep the vulnerability to yourself until the fix is out.

## What is in scope

The library's own code, and above all what it promises:

- **Analytics carry no text.** An interaction is described by identity, never by content: text a person typed or read
  never goes into an event. A component that puts it there is a vulnerability, not a bug.
- **Files.** What the file API reads from Android's pickers and from drops.
- **The clipboard.** What the clipboard API copies, and when; text Android marks as sensitive stays so.
- **Input the app does not control.** A component that reads such input must not crash or hang on it.
- **What is published.** The artifacts under `com.pantrixui.android`.

## What is not in scope

- **The demo,** unless what it shows comes from the library.
- **A vulnerability in a dependency.** Report it to that project. When Pantrix UI Android exposes it, it is in scope
  here.
