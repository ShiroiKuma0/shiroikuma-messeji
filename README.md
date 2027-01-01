<div align="center">

<img src="graphics/icon.webp" width="120" alt="白い熊 メッセージ icon" />

# 白い熊 メッセージ

**A black-and-pure-yellow SMS/MMS app with per-element theming, per-element fonts, and Sino-Japanese time & imperial-era dates.**

A fork of [Fossify Messages](https://github.com/FossifyOrg/Messages) with **major additions**: filing tabs that file every conversation (自分 · 個人 · 仕事 · 買物 · 認証 …) with one-tap filing of unknown senders, an SMS-over-Jami bridge that turns a SIM-less phone into one with pseudo-SIMs, a SIM menu with drawn SIM-card badges, a 送信済み list and per-tab search, day headers in the style of 白い熊 電話, a granular per-element Theme & Colors system (black `#000000` / pure yellow `#FFFF00` by default), per-element font family/weight/size, full category export/import (messages included), headless backup driven from 白い熊 自由作業盤, a verified data door that lets 白い熊 応用管理 restore this app *with its messages* onto a wiped phone, swipe-left / swipe-right actions on the conversation list with undo-delete, an alpha-capable color picker, Japanese kanji clock readings and 令和 imperial-era dates, a 設定 toolbar launcher, and a fully black/yellow chrome — pill menus with icons, action bar, dialogs, and toasts included.

Installs **side-by-side** with Fossify Messages (app id `shiroikuma.messeji`).

**📥 Latest release: [`1.10.3+013`](https://github.com/ShiroiKuma0/shiroikuma-messeji/releases/latest)** — [all releases & APK downloads »](https://github.com/ShiroiKuma0/shiroikuma-messeji/releases)

</div>

---

## 🗂️ Filing tabs — every conversation filed

Under the search bar sits a row of paper filing tabs: **自分 · 個人 · 仕事 · 買物 · 認証 · 用事 · 宣伝**, then **未分類 · 送信済み · 全部** at the end. Each tab carries a bold unread counter, and the tab you leave open is the one you come back to. Long-press a tab to create, rename or delete one, mark everything in it read or unread, or look its name up in 白い熊 辞書 (辞書で引く); long-press and drag to reorder. Tab text is half as big again as stock by default, settable on the UI page, and the bar scrolls sideways when the tabs run past the screen. A sender the app can't place gets an outlined **未分類** tag — tap it, pick a tab, filed. Long-press any conversation to move it elsewhere. Unknown senders of login codes land in 認証 by themselves; commercial senders and short codes come pre-filed. **送信済み** lists every sent message, newest first, and a checkbox narrows search to the current tab. Your own filing lives in the app's settings — never in the code — and travels with Export / Import.

---

## 📡 SMS over Jami — a SIM-less phone with pseudo-SIMs

Leave the SIMs in a phone at home and carry one without any: through 白い熊 自由作業盤 and Jami, the carried phone gets up to ten **pseudo-SIMs** that sit in the SIM selector beside real ones, each with its own name, badge and colours. Messages arriving on them are stored, threaded, notified and filed exactly like real SMS — unread until you have seen them — and a reply, inline from the notification included, goes back the way the conversation came. Sends report sent, delivered or failed like a real SIM's. Each line can carry its own phone numbers, so 白い熊 リン電話 can answer a ringing or missed call with an SMS from the very line the call came in on.

---

## 📶 A SIM menu and drawn SIM badges

The compose bar's SIM selector spans the whole row by default (smaller sizes on the UI page). A tap opens a menu of every SIM and pseudo-SIM by badge and full name, instead of cycling blindly. Badges are drawn SIM cards that widen for up to three bold characters, with their own fill, text and ring colours, in the selector, the menu and every date header.

---

## 📅 Day headers

The conversation list and the 送信済み list are split by day — **今日**, **昨日**, then **令和八年十月二十九日（木曜日）** — each header underlined, with a full-width divider above, exactly as in 白い熊 電話's call log. Font, size and the colours of text, divider and underline are all set on the UI page.

---

## 🎨 Granular per-element theming, black & pure yellow

Every visible element — search bar, conversation list, message bubbles, the conversation header, compose bar, buttons, dialogs, switches, menus, lists, system bars — has its own colour role on the **白い熊 メッセージ UI** page, in a section named after its surface. No colour is fixed in a layout: each role defaults to black or pure yellow (`#FFFF00`) and is changed with a tap on its swatch, and “Reset all colours” puts everything back. The whole chrome follows: overflow menu, contextual action bar, popup menus, every dialog (the date and time pickers are drawn by the app in the same roles), the undo bar, and even toasts raised in the background.

---

## 👆 Swipe to act — and undo

Flick a conversation **right** to delete it, **left** to toggle read / unread — or pick any of *nothing · delete · toggle read · archive · pin / unpin* for each direction on the UI page. A short flick is enough: once the drag passes about 40 dp the yellow strip turns solid, and on release it runs out to the end of the row, holds for a beat, and the action lands. Delete doesn't nag: the conversation goes at once and a black, yellow-framed **Undo** bar waits bottom right for five seconds before anything is actually removed. Prefer the old Yes/No? “Ask before deleting” brings it back.

---

## ✒️ Per-element fonts

Every themed text element can also pick its own **font family, weight, and size**, with a live sample line that redraws as you tweak. Import any font file via an “Add font…” picker and it becomes available to every element; the font picker previews each font in its own typeface.

---

## 📦 Full export/import — messages included

The UI page opens with an **Export / Import** section: pick an export directory once and the page shows your newest export at a glance. The panel exports **everything, by category** — the messages themselves (SMS · MMS, stock-backup-compatible JSON), theme & colours, fonts (including your imported font files), date & time formats, app settings, conversations, and blocked keywords — into a single ZIP, with a live done/total counter while thousands of messages stream through. Import merges back selectively and offers a one-tap restart.

---

## 🤖 Backed up in one run, from 自由作業盤

The app answers an intent from 白い熊 自由作業盤's 保存復元 project: it runs that same category export headlessly — no screen, no tapping — writes one ZIP wherever it was told to, and replies with the path and the real byte size. While it works it reports **real counts, never a percentage**: 「区分 3/7 — 設定」 as it walks the categories, 「メッセージ 1234/8942」 while the messages stream through — and it keeps reporting through a stalled write, so a slow destination reads as *working* rather than *dead*. It also **answers which items should start ticked**, so 自由作業盤's picker opens on the same selection as the app's own, and a running export can be **stopped from outside** — it unwinds at the next entry boundary and removes the half-written archive, leaving the backup directory exactly as it found it.

The switch now ships **on**, and the authorization token is **optional**: 「認証トークンを使用しますか？」 sits beneath it, off by default, and the token row appears only if you ask for one. A pasted secret cannot survive a wipe — which is exactly the situation the next section exists for.

---

## 🗄️ Restored with its messages, onto a wiped phone

A separate **data door** lets 白い熊 応用管理 back this app up *with its data* and put it back on a clean phone — the case no APK backup can cover, because an app's own storage is unreadable without root. It is a `ContentProvider` rather than another broadcast for one decisive reason: **a broadcast cannot tell you who sent it.** Every caller is checked three ways before a byte moves — the **exact package name** (never a prefix, which any sideloaded app could simply claim), the **uid the kernel reports**, and a **pinned signing certificate**. The archive travels through a **file descriptor the caller opened**, so this app never writes into someone else's backup directory and the permission expires the moment that descriptor closes.

**Restoring exists only here** — never as a broadcast. An import overwrites this app's data, and an unauthenticated door to that would let any app on the phone rewrite your message history.

## 🔗 A screenshot of a conversation keeps a link to it

When 白い熊 自由作業盤 takes a screenshot while a conversation is open, it asks this app what is on the screen — the method `screen_state` of the same provider, `content://shiroikuma.messeji.automation`, behind the same caller check. The answer is a flat bundle of strings:

| key | value |
| --- | --- |
| `result` | `OK`, or `ERROR:<why>` — an error means “no link”, never a fault |
| `kind` | `conversation` |
| `title` | the name of the conversation as its header shows it — empty when the header shows a number instead of a name |
| `url` | `shiroikuma-messeji://conversation?thread=<thread id>` |

**No message text leaves the app this way** — no words, no number, no address; the link carries the thread id alone. The list of conversations, settings, a conversation opened from the recycle bin and the app's lock answer `ERROR:no conversation on the screen`; a main thread that does not answer within 1.5 s gives `ERROR:busy`.

The link is opened with `Intent(ACTION_VIEW, Uri.parse(url)).setPackage("shiroikuma.messeji")` — that is how 白い熊 書類管理 opens the link of a filed picture. It **only opens**: nothing in a link can fill the compose field or send a message, and it needs no token. A conversation that no longer exists opens the list; a locked app asks for its unlocking first.

**And the restore cannot lie about what it wrote.** Android only lets the *default SMS app* write to the message store, and it enforces that by quietly discarding every insert while still answering as though it worked — so a restore can report thousands of messages into an empty phone and be believed. Every message is now **read back** after it is written, and only a confirmed one is counted; if the store takes nothing, the restore **stops after fifty** rather than spending thousands of round trips proving it. What comes back is not a code but an instruction: whether the app is not the SMS app yet, or is *shown* as the SMS app while Android still refuses the writes — a real state, and a different fix — with the steps to put it right and the reassurance that the messages are still in the backup.

---

## 🕐 Japanese time & imperial-era dates

Today’s messages show a Sino-Japanese clock reading (午前八時); older ones an imperial-era date (令和八年五月十四日（木曜日）) — in the conversation list, in-thread date separators, and search results. Both are configurable under 日時の表示形式: kanji / system / 24-hour / 12-hour time, and an imperial-dates toggle.

---

## 💬 A redrawn conversation, with call routes

Every message is a traced bubble with its own footer — time, SIM badge, delivery mark — and the avatar on its side edge; a dashed frame means still sending, a red one failed (tap to send again). The header floats over the list: rings for back and ⋮, a pill for name and number, and a call pill that carries the badge of the route it will use. A tap calls through that route — a SIM or a concrete account of 白い熊 臨電話 — and a long-press picks it; the route is shared with 白い熊 連絡先. Your own picture for the right side is chosen on the UI page and positioned in its circle before it is set. Long-pressing ⋮ jumps straight to the UI page.

---

## 🧑 人 avatar for pictureless contacts

Contacts without a photo get a brush-stroke yellow 人 glyph instead of the generated colored-letter avatar — everywhere: conversation list, thread, contacts, search, autocomplete.

---

## 📂 One file dialog, one share dialog

Attaching, saving, importing and exporting all open the **file dialog of the 白い熊 apps** — five looks for the list, the directories used last, and a search by name, tags or regular expression through everything below — and sharing opens their **share dialog**, whose pills can be moved, renamed, recoloured and hidden. Android's picker and share sheet never appear. The file dialog needs the access to all files, which the app asks for at its start. Every colour of both is set on the UI page.

---

## 🌈 Alpha-capable color picker with recents

The theme color picker adds an **alpha/transparency slider** (the stock one is opaque-only), sliders for red, green and blue with a preview, and a shared recently-used-colors row, so translucent element colors are a first-class option.

---

## 🔓 No “fake version” nag

Built against a patched Fossify Commons that removes the anti-tamper/sideloading check entirely (it misfires on any renamed fork), and fixes Commons’ hard-coded `org.fossify.*` package assumptions — including reading 白い熊 連絡先’s private contacts, so their names show on conversations and in search.

## Built on Fossify Messages

A fork of [Fossify Messages](https://github.com/FossifyOrg/Messages) (app id `shiroikuma.messeji`, so it coexists with the official build). Fossify builds open-source, privacy-focused Android apps free of ads and unnecessary permissions; all credit for the messaging core goes to them. The code remains under the [GPL-3.0 license](LICENSE).

## Building

```bash
git clone git@github.com:ShiroiKuma0/shiroikuma-messeji.git
cd shiroikuma-messeji
# Requires JDK 17+, the Android SDK, and the patched Commons published to mavenLocal
# (see CLAUDE.md — github.com/ShiroiKuma0/shiroikuma-commons, branch custom).
./gradlew buildFoss        # signed foss release APK → ~/tmp/, auto-bumps BUILD_NUMBER
```
