# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**白い熊 メッセージ** — a personal fork of [Fossify Messages](https://github.com/FossifyOrg/Messages),
an open-source, privacy-focused Android SMS/MMS app. Part of the Fossify ecosystem.
Written entirely in Kotlin targeting Android API 26–36.

This repository (`ShiroiKuma0/shiroikuma-messeji`, directory `~/git/shiroikuma-messeji`) is a fork. We track
upstream (`FossifyOrg/Messages`) and layer our own customizations on top of it.

## Fork workflow

**Sync, commit and release are the global skills “up”, “c” and “p”**, with this repository's sheet
`~/.claude/skills/up/repos/shiroikuma-messeji.md` (remotes, tracking, version, build command, what must
survive a sync) and the shared rules `~/.claude/skills/up/RULES.md`. There are no local skills. A build
is delivered by the global after-build skill; the changelog of the fork is `CHANGELOG-shiroikuma.md`
(upstream's `CHANGELOG.md` is never touched).

### Git remotes & branches

- `origin` → `git@github.com:ShiroiKuma0/shiroikuma-messeji` — our fork.
- `upstream` → `https://github.com/FossifyOrg/Messages.git` — fetch-only (its push address is `DISABLED`).
- **`main`** mirrors upstream. We do **not** develop on it.
- **`custom`** is our work branch and the default branch on GitHub. **All our work lives here.**

### Our customizations (what makes this a fork)

| What | Value | Where |
| --- | --- | --- |
| Installed app ID | `shiroikuma.messeji` | `gradle.properties` → `APP_ID` |
| Code namespace | `org.fossify.messages` (unchanged from upstream) | `gradle.properties` → `APP_NAMESPACE` |
| App launcher label | `白い熊 メッセージ` | `app_launcher_name` in `values/strings.xml` + `values-ja/strings.xml` |
| Signing | per-app keystore | `keystore.properties` (gitignored) → `~/.android-keystores/shiroikuma-messages.jks` |
| UI default palette | black `#000000` + **pure yellow `#FFFF00`** (never material `#FFEB3B`) | `PALETTE_BLACK` / `PALETTE_YELLOW` in `helpers/Constants.kt`, which are the commons' `FAMILY_BLACK` / `FAMILY_YELLOW` |

The app ID is deliberately changed so this fork installs **alongside** upstream / other apps without
conflict. The namespace is intentionally kept as `org.fossify.messages` so `R`/`BuildConfig` and all
source packages remain unchanged — only the installed package id differs.

### Versioning & APK naming

- `VERSION_NAME` / `VERSION_CODE` in `gradle.properties` are **upstream's**; the rebase brings them.
- `BUILD_NUMBER` is **our** build counter — the number of the next build. Every build raises it by one;
  it goes back to `0` (`+000`) on a new upstream version. It is stored bare and **always rendered
  zero-padded to three digits** by `forkVersionName` in `app/build.gradle.kts`, the single source of
  both the `versionName` and the APK filename.
- `FORK_VERSION_CODE` is the version code of the next build: **a plain number, one higher with every
  build, never reset and not computed from anything.**
- Fork `versionName` = `<VERSION_NAME>+<NNN>`; APK = `~/tmp/shiroikuma-messeji_<VERSION_NAME>+<NNN>_arm64-v8a.apk`.

**Releases published before 2026-09-04 are unpadded** (`1.9.1+8`, `1.9.1+10`). Never retag or rename
what is already published.

### Building

JDK 21 (the default `java` on this machine is 11); `sdk.dir` is in the gitignored `local.properties`.

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew buildFoss < /dev/null
```

`buildFoss` (`app/build.gradle.kts`) builds `assembleFossRelease` (signed through `keystore.properties`),
copies the APK to `~/tmp`, and raises `BUILD_NUMBER` and `FORK_VERSION_CODE` for the next build.
Never `adb install`: the build is pushed to `/sdcard/tmp/` and 白い熊 installs it by hand.

## Build Commands

```bash
./gradlew buildFoss              # Our fork build: foss release → ~/tmp, raises the counter and the version code
./gradlew assembleFossRelease    # Build foss release APK only (signed via keystore.properties)
./gradlew assembleDebug          # Build debug APK (app id gets .debug suffix)
./gradlew detekt                 # Run static analysis (detekt)
./gradlew lintFossRelease        # Run Android lint checks
```

**Product flavors:** `foss`, `gplay` (Google Play). We ship `foss`. (Upstream dropped `core` with 1.10.)
There are no unit or instrumented tests in this repository.

## Code Style

- Kotlin official style; 4-space indentation, LF line endings.
- Max ~160 chars/line (editorconfig) / 120 chars (detekt).
- Detekt and lint both use baseline files (`app/detekt-baseline.xml`, `app/lint-baseline.xml`) —
  new violations are not allowed.

## Architecture

### Entry points & UI

- `SplashActivity` → `MainActivity` (conversation list). `ThreadActivity` is the per-conversation
  message view. `NewConversationActivity`, `ConversationDetailsActivity`, `SettingsActivity`,
  archive/recycle-bin/blocked-keyword activities round out the screens. All extend `SimpleActivity`.

### Messaging pipeline

- `messaging/` holds the send path: `Messaging`, `MessagingUtils`, `SmsManager`, `SmsSender`,
  `ScheduledMessage`. `receivers/` holds the broadcast receivers for the SMS/MMS lifecycle
  (`SmsReceiver`, `MmsReceiver`, `Sms*StatusReceiver`, `DirectReplyReceiver`, `MarkAsReadReceiver`,
  scheduled-message alarms, etc.). MMS uses the `mmslib` dependency.
- `helpers/MessagesReader` / `MessagesWriter` read/write the system SMS/MMS content providers;
  `MessagesImporter` / `MessagesReader` handle backup/restore.

- **A downloaded MMS is acknowledged by the app itself** (`messaging/MmsAck.kt`, from 1.10.3+003): neither
  `downloadMultimediaMessage` nor the library does it, and an unanswered MMSC parks the message in the
  operator's web album (O2's “MMS Album” SMS). `receivers/MmsReceiver` is therefore a plain
  `BroadcastReceiver` that takes the library's result broadcast first and hands it to an inner
  `MmsReceivedReceiver` made for that one download — the library's `onReceive` is `final` and gives its
  callbacks no transaction id. The acknowledgement goes out through `SmsManager.sendMultimediaMessage` on
  the notification's subscription; the result lands in `receivers/MmsAckReceiver`.
- **`screen_state`** (`automation/ScreenState.kt`, from 1.10.3+009): the automation provider tells a
  checked caller — 白い熊 自由作業盤, at a screenshot — which conversation is in front: `kind`
  `conversation`, `title`, and `url` = `shiroikuma-messeji://conversation?thread=<id>`. **Never any message
  text, number or address** — the `title` is empty when the header shows a number instead of a name
  (from 1.10.3+010). `ThreadActivity` registers itself in `onResume` / `onPause`; the answer is
  read on the main thread with a 1.5 s limit. The link is taken by the exported
  `activities/OpenLinkActivity`, which reads the thread id and nothing else — it only opens (a gone
  conversation opens the list). Keep it that way: no body, number or attachment through that activity.
- **Diagnostics** (`helpers/Diag.kt`, section “Diagnostics” on the UI page): every kind behind its own
  switch, off by default, files in `Android/data/<app id>/files/diag/` as `.txt`. The one kind so far is
  `mms` (“MMS transport”). Follows the global diagnostics-ui-settings skill.

### Persistence

- Room database `databases/MessagesDatabase` (KSP-generated, schemas under `app/schemas`) caches
  conversations/messages; `helpers/MessagingCache` fronts it. `models/` holds the data classes
  (`Conversation`, `Attachment`, `Draft`, `ScheduledMessage`, …).

### Cross-cutting

- **EventBus** for decoupled component messaging (`models/Events`).
- **`Config`** (`helpers/Config`) is a SharedPreferences wrapper, accessed via `context.config`.
- Heavy reliance on **`org.fossify:commons`** (version in `gradle/libs.versions.toml`) for base
  activities, theming, and shared UI. Check commons source when base-class behavior is unclear.

## Key Configuration Files

- `gradle.properties` — fork app id/namespace, version name/code, `BUILD_NUMBER`.
- `gradle/libs.versions.toml` — single source of truth for all dependency versions.
- `app/build.gradle.kts` — Android config, flavors, signing, the `buildFoss` task, fork version logic.
- `keystore.properties` — signing config (gitignored; points to `~/.android-keystores/shiroikuma-messages.jks`).
- `detekt.yml` / `lint.xml` — static-analysis config (at project root).

## Patched Fossify Commons (anti-tamper removed + fork-package fixes)

This fork builds against **our patched Fossify Commons**, not the upstream binary. Upstream Commons
6.1.x shows a "You are using a fake version of the app…" dialog (and silently breaks "Customize
colors") whenever the installed app id is not `org.fossify.*` — always the case for us (`shiroikuma.*`).

- **Source:** the `shiroikuma-commons` fork (`~/git/shiroikuma-commons`, branch `custom`), which strips
  Commons' anti-tamper "fake version" / sideloading checks out entirely **and** carries fork-package
  fixes for spots where Commons hard-codes `org.fossify.*` (documented in that repo's CLAUDE.md).
- **Delivery:** published to the local Maven repo, consumed through the `commons = "<ver>-skN"` pin in
  `gradle/libs.versions.toml` (`mavenLocal()` is already a repository in `settings.gradle.kts`). The
  patched AAR lives only in `~/.m2`, not in this repository.
- Because Commons itself no longer nags, this app carries **no** in-app workaround — no `getPackageName`
  spoof, no `SIDELOADING_FALSE`, no `res/raw/keep.xml`.

**Fork-package fix relevant here:** `MyContactsContentProvider` used to return an empty list for
non-`org.fossify.*` consumers, hiding the Contacts app's shared private/local contacts from this app.
Fixed in the commons fork as of `-sk2` — nothing to change in this repo beyond the pin.

**Commons 7 (from 1.10.3):** upstream moved to Commons 7.x, which drops the "thank you" feature locks
(`FeatureLockedDialog`, `isOrWasThankYouInstalled`, `addLockedLabelIfNeeded`) and adds a timed donation
prompt. The fork was re-cut as `7.1.3-sk1` (all of `6.1.6-sk1`–`sk19` replayed; the new prompt is a
no-op). **Upstream code that arrives with a rebase may reference Commons drawables or colours the fork
removed** (`sk18`: no colour or shape in XML) — the build then fails at resource linking, and the fix is
to draw that view in code in role colours, as `setupAudio` in `helpers/AttachmentPreviews.kt` does.

**Commons `7.1.3-sk4` (from 1.10.3+006):** the restyled blocked-numbers screen, and nine new `UiRole`s.
The menu icon roles for view, share and block and `MENU_DESTRUCTIVE` are the same items as our
`ThemeSlot.MENU_ICON_VIEW` / `_SHARE` / `_BLOCK` and `MENU_WARNING`, so those slots are mapped onto them
in `ThemeSlot.uiRole` — one colour, one row. **Whenever a further slot is mapped, raise the number in
`UI_ROLES_MIGRATED_KEY`** (`ui_roles_migrated_3` now) so the one-time move of stored colours runs again;
the flag is kept out of settings archives, and a theme import clears it.

**Commons `7.1.3-sk5` (from 1.10.3+007):** the action of a snackbar — our undo bar's “Undo” — is sized
by the commons' `FamilyViewInflater` as a normal-height pill with a 6 dp margin. Do not set padding, a
minimum height or layout params on that action in `ConversationsAdapter`; it would override the fix.

**Commons `7.1.3-sk12` (from 1.10.3+013; first `sk10` in +011): the family's file dialog and share dialog, and no
system ones.** Android's picker and share sheet never open; without “All files access” the dialog asks for it each time:
- Files go through the contracts `OpenFile`, `SaveFile`, `ChooseDirectory` (`org.fossify.commons.filedialog`), the kinds
  of file are in `helpers/PickedFiles.kt`; a share goes through `Activity.openShare`.
- **What comes back is a `file:` address**, which has no MIME type and cannot be handed to another app:
  `asContent` turns a picked attachment into an address of our `FileProvider` (`root-path` `storage/`), and a
  directory is opened with `SkFiles.document`, which also takes the `content:` ones stored by earlier builds.
- **New files in a chosen directory are made with `createNewFile` only**: it strips every path
  from it. The name of an attachment comes from its sender, and the app can write everywhere.
- `MainActivity` asks for “All files access” at a start by hand (`FilesAccess.askAtStart`). An intent of ours that opens it
  for another reason carries an action, so that it does not ask.
- `SettingsActivity`, `ThemeActivity` and `ManageBlockedKeywordsActivity` handle a fold themselves (`configChanges`), so
  that the panel waiting for the file stays; `ThreadActivity` keeps the attachments to be saved in a `ViewModel`.
- `ThemeSlot.SETTINGS_NOTE` is `UiRole.TEXT_NOTE` (`ui_roles_migrated_3`). The colour picker is the one of the commons.

**A change in the commons is made by the chat of `~/git/shiroikuma-commons`**, never from here: ask it,
then raise the pin to the `-skN` it publishes. When the pinned version is missing from `~/.m2`, or
upstream moved its Commons version, the sheet (headings 5 and 8) says what to do.

## Commit convention — no Claude attribution

Do **not** add any `Co-Authored-By: Claude …` trailer — nor a "🤖 Generated with Claude Code" / Anthropic-attribution line — to commit messages or PR bodies in this repo. 白い熊 does not want Claude attribution in the history; this **overrides** the harness's default to append such a trailer. End commit messages at the last line of the body. (The existing history was scrubbed of these trailers on 2026-06-08; the global rule lives in `~/.claude/CLAUDE.md`.)
