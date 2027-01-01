# Changelog — 白い熊 メッセージ

What the fork adds on top of Fossify Messages, newest first. Upstream's own history is in
`CHANGELOG.md`, which is kept exactly as upstream writes it.

## 1.10.3+013 — 2027-01-01

### 白い熊 メッセージ

Built on **Fossify Messages 1.10.3** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `7.1.3-sk12`** to build. Contains the builds `1.10.3+011` to `1.10.3+013`.

#### 📂 One file dialog for everything

- **Attaching, saving, importing and exporting open the file dialog of the 白い熊 apps** instead of Android's picker: attachments, backups of the messages, blocked keywords, fonts, your own picture, the app's exports and the diagnostics. Android's picker never comes any more: without the access to all files the dialog asks for it each time, and “Not now” chooses nothing.
- **The app asks for “Access to all files” when you start it**, with a word why, as long as it is not granted.
- **Attachments saved together never replace a file that is there**: a taken name gets a number. An attachment without an ending gets that of its type, and the name a sender gave it cannot lead out of the directory you chose.
- **Folding the phone no longer loses an export or a save** whose file dialog is open.

#### 📤 Our own share dialog

- **Sharing a message's text or the diagnostics opens the share dialog of the 白い熊 apps**, with pills you can move, edit and hide.

#### 🎨 UI page

- **Two new sections, “Share dialog” and “File dialog”**: every colour of both, the access to all files, the tag list for the search by tags and four measures of the filters.
- **The colour picker has sliders for red, green and blue, and a preview.**
- **The dim gold of explanations is one colour** for the UI page and the new dialogs.

#### 🌐 Languages

- **Every new text is there in Japanese too.**

## 1.10.3+010 — 2026-12-29

### 白い熊 メッセージ

Built on **Fossify Messages 1.10.3** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `7.1.3-sk5`** to build. Contains the builds `1.10.3+007` to `1.10.3+010`.

#### 🔗 A screenshot of a conversation keeps a link to it

- **A screenshot of a conversation keeps a link that opens it again.** Asked by 白い熊 自由作業盤 at a screenshot (`screen_state`), the app says which conversation is in front — its name and the link `shiroikuma-messeji://conversation?thread=<id>` — and **nothing of what is written in it**: no message text, no number (built as `1.10.3+009`).
- **No number gets into a screenshot either**: for a sender who is not a contact the header shows the number, and the app then gives no name at all; 白い熊 自由作業盤 names the picture after the app (built as `1.10.3+010`).
- **The link only opens.** It is taken by a small activity of its own that reads the thread id and nothing else, so no link can write or send a message; a conversation that is gone opens the list, and a locked app asks for its unlocking first.
- **Only the checked callers get an answer** — the same gate as every other automation method; the recycle bin answers that no conversation is on the screen.

#### ↩️ The undo bar

- **The “Undo” pill of the undo bar is a pill of normal height** and stands clear of the bar's frame, instead of being as tall as the bar and touching it (Commons `7.1.3-sk5`; built as `1.10.3+007`).

#### 🔧 Under the hood

- **The version code is a plain number of its own**, one higher with every build; it is no longer computed from upstream's code and the build counter (from `1.10.3+008`).
- **This changelog is a file of its own**, `CHANGELOG-shiroikuma.md`; `CHANGELOG.md` is upstream's again, word for word.
- **The repository carries no skills and no tracked settings of its own any more**; sync, commit and release follow the rules shared by all 白い熊 forks.

## 1.10.3+006 — 2026-11-26

### 白い熊 メッセージ

Built on **Fossify Messages 1.10.3** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `7.1.3-sk4`** to build.

#### 🚫 The blocked-numbers screen, redrawn

- **The list sits in an outlined box** headed “Blocked numbers (N)” and scrolls inside it, instead of filling the page with widely spaced lines.
- **Rows as tall as their text**, every second row faintly tinted, a 1 px line between them; two columns from 520 dp of width — the unfolded screen.
- **Numbers are shown grouped**, as +420-222-292-055. Copy still copies the number as it is stored.
- **Both menus are full-width icon pills with ›**: the ⋮ of a number (copy, unblock) and the ⋮ of the bar (add, import, export).
- **The two switch rows carry an icon** and are as tall as their content.

#### 🎨 One colour for one meaning

- **Four menu colours are now shared with the screens the commons draws**: the icons for view, share and block, and the row that deletes. Set once on the UI page, they colour the app's own menus and the blocked-numbers screen alike — still one row each.
- **A colour you had set for one of them is carried over** at the first start.
- **Five new settable roles under Lists**: list text, secondary list text, every second row, the list box frame and the list box heading.

#### 📦 Settings export and import

- **A theme from an older archive keeps all its colours**: a colour stored before its item became a shared role is moved to that role at the next start after an import. Before, such a colour was restored and then ignored.

#### 🇯🇵 Japanese

- **The 16 strings Commons 7 added without a Japanese translation are translated.**

## 1.10.3+005 — 2026-11-24

### 白い熊 メッセージ

Built on **Fossify Messages 1.10.3** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `7.1.3-sk1`** to build. Covers builds +003 – +005.

#### 📨 A downloaded MMS is acknowledged to the operator

- **The operator is told that an MMS arrived.** Neither the platform's download call nor the MMS library answers the operator's MMSC after a download, so the operator took every MMS for undelivered — O2 parked each one in its “MMS Album” and kept sending an SMS with a link for it. The app now answers itself.
- **The answer the MMS standard asks for**: `M-NotifyResp.ind` (status Retrieved, with the notification's transaction id) after a download the push started by itself, `M-Acknowledge.ind` (with the transaction id of the retrieved message) after one that was requested by hand.
- **On the SIM the notification came in on**: it goes out through the platform's own MMS sending for that subscription, over that operator's MMS connection — with WiFi on as well, and with no APN data of the app's own.
- **A blocked message is acknowledged too**: an MMS dropped for a blocked sender or a blocked keyword was fetched all the same, and the operator hears so.
- **To the address the operator wants**: where the carrier configuration says the answer belongs at the address the message was fetched from, it is sent there.
- **No crash on an unreadable download**: a download the library could not parse is no longer screened for blocked senders, which used to fail.

#### 🩺 Diagnostics

- **A new Diagnostics section**, last on the UI page: every diagnostic behind its own switch, off by default — nothing is recorded until a switch is on.
- **“MMS transport”**: each finished MMS download (SIM, transaction id, size) and the acknowledgement sent for it, with the result the platform and the operator gave.
- **Files in the app's own directory**, `Android/data/shiroikuma.messeji/files/diag/`, one per kind per day, as `.txt`.
- **Recorded data**: what is stored, a keep-for-N-days slider, Export into a dated subdirectory of a directory you pick, Share, and Purge behind a warning that says exactly what goes.
- **A notification while anything records**, with Mark (a numbered line in the files) and Turn all off.

#### 🖼️ A message without text says what it carries

- **The conversation list no longer shows an empty preview** for an MMS that is only a picture: the line reads “Picture”, “3 pictures”, “Video”, “Audio”, “Contact card”, “File” or “2 attachments”.
- **In italics**, so it is not read as the text of a message.

#### ✂️ Selecting text in a conversation

- **A long-press on a word selects that word**, with the system's own bar — copy, select all, share — and handles to widen the selection.
- **The whole message is still selected** by a long-press beside its text: on the frame, the time line or a picture.
- **A selected message stays readable**: the opaque slab that covered it is replaced by a see-through veil. Its colour is a new settable role, “Veil over a selected message and behind selected text”.

#### 🎨 The UI page

- **An icon on every section heading and every chip of the index**, the same on both, sized by its label.
- **Seven colours by what a section is**: the base (yellow), controls (green), words (light blue), the frame (heavy blue), reaching out (orange), warning (red) and a brief flash (rose) — each a settable role under Settings screen → “Section icons of this page”.
- **No two neighbouring sections share a colour** in the default order; Maintenance moved between Lists and Bars for that. An order you dragged is kept.
- **Row icons follow the label**: 1.25 × its text size, never under 18 dp, centred on the label's first line.
- **New default colours for four menu icon roles**: call heavy green `#00A550`, message heavy blue `#0066FF`, contact light blue `#00B0FF`, block rose `#FF3D7F` — off pure green, cyan and magenta. A colour you set yourself is untouched.

#### 💬 Long-press hints

- **The hint of a bar icon is drawn in the app's colours**: a black box with a yellow frame and yellow text, in the toast roles, instead of the platform's light grey box.

#### 🇯🇵 Japanese

- **Every new string is translated**, and the 54 strings that arrived with upstream 1.10.3 without a Japanese translation — the sending errors, the group message choice, the blocked-keyword export — are translated as well. The key sets of the two languages match.

## 1.10.3+002 — 2026-11-22

### 白い熊 メッセージ

Built on **Fossify Messages 1.10.3** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `7.1.3-sk1`** to build.

#### 📋 The conversation list, closer to 白い熊 臨電話's call history

- **A thin line between two conversations of one day**: 1 dp, dim, stopping 16 dp short of both edges, exactly as two calls of one day are parted in 臨電話. The last conversation of a day has none — the day's own full-width line follows it.
- **The 送信済み list carries the same line**, since both lists draw their day headers the same way.
- **The line's colour is settable**: a new role, “Line between conversations of one day”, on the UI page. By default it is the accent dimmed 45 % towards the background.
- **A smaller contact name**: 22 sp instead of 26.9 sp at the medium font size — the size 臨電話 gives a name in its call history. It still follows the app's font-size setting, and a size stored for the name on the UI page still overrides it.
- **The avatar shrinks with the name**, as it spans the row's two text lines.

## 1.10.3+001 — 2026-11-22

### 白い熊 メッセージ

Built on **Fossify Messages 1.10.3** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `7.1.3-sk1`** to build. The first build on the new upstream line.

#### 🎵 The audio player in the fork's colours

- **The player is drawn in the attachment roles**, like the document and contact tiles: a framed box on the “attachment preview ground”, a play disc and seek bar in the preview icon colour, the time in the preview text colour.
- **The remove button on an audio attachment** in the compose bar matches the one on the other attachment previews.

#### 📦 Commons 7

- **Built on the patched Commons `7.1.3-sk1`**: every fork patch of `6.1.6-sk1` – `sk19` replayed onto Fossify Commons 7.1.3.
- **No “feature locked” gate**: Commons 7 removed the Thank You locks, so blocking a number asks for confirmation directly.
- **No timed donation or rating prompt**: Commons 7 added one; the fork leaves it out.
- The `core` build flavour is gone upstream; the fork ships `foss` as before.

### Upstream Fossify Messages 1.9.2 – 1.10.3

Everything the fork adds is carried over unchanged. From upstream (1.9.2 – 1.10.3) it gains:

- **An inline audio player for MMS attachments**: a play button, a seek bar and the running time, in the conversation and in the compose bar's attachment preview.
- **Clearer error messages when a message fails to send**, MMS included.
- **Deleting from a notification removes the right message**: the notification now knows whether it is an SMS or an MMS.
- **MMS images sent together no longer stay on “Sending”**, and MMS image sending fails less often.
- **Group message creation works on Xiaomi devices.**
- **The action receivers are no longer exposed** to other apps.
- **No startup crash on Android 11 and below.**
- Updated translations.

## 1.9.1+066 — 2026-11-22

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk19`** to build. Covers builds +065 and +066.

#### 📎 The attachment panel, rebuilt

- **Eight framed tiles in two rows of four**: each action is a rounded frame around a large bare icon and its label, instead of a loose ringed icon over a label.
- **Frame and icon take the colour of what the tile does**: orange for photos, videos, recordings and files, cyan for a contact, blue for scheduling. The ripple is in the same colour.
- **The tile ground is a settable role of its own**, “Attachment panel button ground”, beside the other attachment roles on the UI page. It defaults to the background.
- **A label breaks only between words, never inside one.** When the longest word of any label is wider than its tile, all eight labels shrink together until it fits.
- **The panel is as tall as its tiles.** It used to be stretched to the keyboard's height, which left dead space beneath the buttons.
- **The panel closes by itself** once a photo, video, recording, file or contact is attached, or a send time is set. It stays open when an attachment is refused or the schedule dialog is cancelled.

## 1.9.1+064 — 2026-11-21

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk19`** to build. Covers builds +051 to +064.

#### 💬 The conversation, redrawn

- **Every message is a traced bubble with its own footer**: the time, the SIM or bridge badge and a delivery mark.
- **The avatar sits on the bubble's side edge**, theirs with a thick frame and yours with a thin one.
- **A dashed frame marks a message that is still sending or is scheduled; a red frame marks a failed one.** A tap on a failed message sends it again.
- **One bold, underlined day heading per day** replaces the per-message date lines and the floating date.
- **An unknown contact shows the 人 glyph fitted to the ring**, without the stock black square.
- **Sizes are set on the UI page**: message text, the time and badge line, and the avatars.

#### 🧑 Your own picture

- **A picture of your own for the right side of a conversation**, chosen under “Conversation bubbles” on the UI page.
- **The picked image is positioned before it is set**: it opens under a round window where a drag moves it and a pinch zooms it, and it can never leave the circle uncovered. Nothing is stored until OK.
- **The UI page shows the avatar whole**, large and in its ring. With no picture chosen it shows what the conversation shows: the phone's own profile picture, or 人.
- Photos are turned upright from their EXIF data.

#### 🎈 A floating conversation header

- **Back and ⋮ are rings, name and number a pill, the call button a pill**; the messages scroll beneath them.
- **The number is grouped with dashes.**
- **A long-press on ⋮ opens the UI page.**

#### 📞 Call routes

- **A tap on the call pill calls through the contact's route**: a SIM, or one concrete account of 白い熊 臨電話. A long-press picks the route.
- **The route's badge stands in front of the phone icon**, so the pill says how the call will go.
- **The route is shared with 白い熊 連絡先** (1.6.0+133 or newer): a route picked in either app is the route in both. Without that app, or with an older one, Messēji keeps its own.
- **Order of precedence:** the contact's route, then the SIM 白い熊 連絡先 holds for the number, then “Phone icon uses” on the UI page.
- **“Phone icon uses”** offers the concrete SIMs and the concrete 臨電話 accounts. When 臨電話 refuses to list its accounts, the picker says so.

#### ✍️ Compose bar

- **A tinted band under a thin line, with a squared field.**
- **The send button reads “Send” (送信).**

#### 🎨 Every colour is a role, set on the UI page

- **No colour is fixed in a layout any more.** Every colour reference left the XML; each surface takes its colour from a named role with a black or pure-yellow (`#FFFF00`) default, and each role has its own swatch on the UI page.
- **New sections on the UI page:** New conversation, Text, Buttons, Dialogs, Switches, Menus, Lists, Bars and system — beside Foundation, Conversation list, Message thread, Search bar and Settings screen.
- **Roles that were not settable before**, among others: headings, links, placeholders, input fields and the cursor; button frame, text and warning; the round + button; dialog ground, frame, title, text and note; switch on and off; checkbox and radio; menu frame and divider; list text, dividers and the fast scroller; status bar, navigation bar, tabs, progress, the notification accent; the conversation header, avatar halo and glyph, compose bar, attachments, the scheduled banner, the SIM chooser, selected-contact chips, the undo bar and the swipe background.
- **Roles shared with the other 白い熊 apps come from the commons**, so one store holds them; earlier per-element choices are carried over once.
- **“Reset all colours”** under Maintenance, behind a red confirmation.
- **The stock “Customize colors” screen is gone**, together with the stock theme system behind it.
- **Scheduling a message uses a date picker and a time picker drawn in the theme's roles**, in place of the platform's.
- Three things stay in XML because they are drawn before any code runs or cannot be otherwise: the window background at start, the launcher icons, and the placeholder fill of icon vectors (tinted from a role in code).

#### ⚙️ 白い熊 メッセージ UI page

- **A folding accordion**: every section folds, all folded at first; fold state and order are remembered and travel in the export.
- **A chip index at the top**: a tap unfolds a section and scrolls to it, a long-press drags it to reorder the sections. “Reset section order” puts them back.
- **Rows carry icons coloured by what they do**; explanations are dim gold with a left rule.

#### 🔧 Smaller changes

- **Dialogs that delete have a red main button.**
- **Menu icons are coloured by role** (call green, message blue, contact cyan, share orange, block magenta, delete red).
- **The ⋮ in the search bar is drawn at full height**; its dots used to touch and read as one short blob.
- **設定 left the search bar**; the settings are reached from the ⋮ menu and from the pill at the top of the UI page.

## 1.9.1+050 — 2026-11-20

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk10`** to build.

#### 👤 Private contacts show their picture

- **A contact stored privately in 白い熊 連絡先 now shows its picture**, in the conversation list and beside its received messages in a conversation. Until now such a contact got its name but always the 人 placeholder: both places asked only the system contacts for a picture.
- The picture comes from the address 白い熊 連絡先 hands out for each private contact, so Messēji must be allowed under that app's “Private contacts” setting — the same permission that already makes the names appear.

#### 🔢 The conversation header shows the number

- **The number the conversation is with stands as a second line under the name**, so a contact with several numbers says which one this conversation runs on. A group conversation lists all its numbers.
- The line is left out when the title already is the number (an unknown sender).
- **The header grows to fit both lines** instead of keeping a fixed height.
- **Everything in the header is in the accent colour** — name, number, back arrow, call button and overflow dots — where stock painted them white.

## 1.9.1+048 — 2026-11-17

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk10`** to build.

#### 📋 Menus — every action is an outlined pill

- **Every menu row that does something is a full-width outlined pill** with its icon inside at the left, so a menu shows at a glance which lines can be pressed. Rows that open a screen, a dialog or a picker end in a **›**.
- **Covered:** the toolbar and selection-bar overflow menus of the conversation list, the conversation, the archive, the recycle bin and the blocked keywords; the per-keyword popup; the tab long-press menu; the main ⋮ menu.
- **Every row has an icon** — the overflow-only actions (mark as read / unread, add number to contact, copy number, rename, conversation details, block number, restore, forward, select text, add person, import / export blocked keywords) gained one.
- **Destructive rows are drawn in a warning colour** — delete, empty archive, empty recycle bin, delete tab — frame, icon and label, still unfilled.
- **New colour: “Menu: destructive actions”** on the 白い熊 メッセージ UI page (default `#FF5252`).
- **The “Move to tab” picker** is a column of pills without icons, as a list of pure choices.
- **The SIM menu's rows are pills**; the current SIM stays bold.
- **A menu no longer scrolls while the screen has room:** opened from a row low on the screen, it is shifted up by what is missing below it.
- A checkable menu row would stay plain and carry the outlined switch instead of a checkbox; group dividers are a clear darker-yellow line as wide as the pills. (No menu uses either yet.)

#### ⚙️ 白い熊 メッセージ UI page — pressable rows are pills

- **A thick “Settings ›” pill at the top of the page** opens the app's own settings.
- **Export / Import** is the thick pill of its section, with the last-export status beneath it.
- **All files access** is a thin pill with its granted / needed state beneath.
- **Regenerate** (automation token) is a thin pill.
- Rows with a switch, a colour swatch, a slider or a value picker are unchanged.

## 1.9.1+047 — 2026-11-02

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk10`** to build.

#### 📡 SMS bridge (contract 1, rev 3)

- **Lines carry their phone numbers (DIDs):** `set_transports` takes an optional `dids` list, one comma-separated entry per pseudo-SIM, and `get_transports` returns it. A number listed under two lines is refused, naming the number.
- **`send_message` sends from a pseudo-SIM:** `from_did` picks the line by one of its numbers (an unknown number is refused with `no line for DID …`), or a pseudo-SIM `sub_id` names it directly. The message is queued exactly as the compose screen queues it — in the thread, `queued`, handed to the peer — and the answer is `id=out:<n>`, `state=queued`. If `from_did` and `sub_id` name different lines the send is refused.
- **白い熊 リン電話 may reply by SMS:** `shiroikuma.rindenwa` joins the pinned callers (package, uid and signing certificate checked), limited to `send_message` and `get_status`. Callers can now be limited to particular methods.

#### 👥 Contacts

- **Private contacts of 白い熊 連絡先 are visible:** built against Commons `6.1.6-sk10`, which reads `shiroikuma.renrakusaki`'s contacts provider first, so those people's names show on conversations and in search.

#### 💬 Conversation

- **Fixed: an SMS arriving while its conversation was open stayed out of sight** below the bottom edge. The list now scrolls to the new message when it was at its end; if you have scrolled up to read older messages, it stays put.

## 1.9.1+044 — 2026-11-01

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk9`** to build.

#### 📡 SMS bridge for 白い熊 自由作業盤 (contract 1, rev 2)

- **Pseudo-SIMs** (sub ids −100 to −109, at most ten) for a SIM-less carried phone. They join the SIM selector with their own name, badge (up to three characters) and fill, text and ring colours, all set by the peer through `set_transports`; `describe` reports the limits.
- **Sending on a pseudo-SIM** writes an OUTBOX row and hands its id to the peer, which reports sent / delivered / failed. Inline reply from the notification goes back over the conversation's own transport.
- **Receiving:** `inject_message` stores a message exactly like a real SMS or MMS — threaded, notified, filed — idempotent on (transport, remote id).
- **`inject_message` rejects a `from` that is not a sender address** (phone number, short code, sender name of up to 20 characters, or e-mail), instead of creating a conversation and a filing rule keyed on a display line.
- **Gateway mode** for the service phones holding the real SIMs: received SMS / MMS are journalled and hinted to the peer, with catch-up, and the peer can send from a chosen SIM.
- Every call goes through the existing AutomationProvider caller checks; broadcasts carry ids only. The bridge's bookkeeping lives in its own `bridge.db`. Backup and restore keep pseudo sub ids.

#### 📶 SIM selector, SIM menu and badges

- **The compose bar's SIM selector is as tall as the send button** by default; small / medium / full row height on the UI page (*Compose bar* section).
- **A tap opens a menu** of every SIM and pseudo-SIM, by badge and full name, the current one in bold, instead of cycling.
- **Badges are drawn SIM cards** that widen for two or three characters, with fill, text and ring colours, in the selector, the menu and the conversation's date headers. Badge text is bold.
- The selector is fully opaque; at 90 % opacity the ring over the fill showed a pale band.

#### 🗂️ Filing tabs

- **すべて既読にする / すべて未読にする** in a tab's long-press menu mark every conversation in it read or unread (全部 covers all; neither appears on 送信済み).
- **辞書で引く** in a tab's long-press menu looks its name up in 白い熊 辞書 (a toast says so if 辞書 is not installed).
- **Tab text is 150 % of stock by default**, settable on the UI page (*Tabs* section, 100–200 %). The bar grows with it and scrolls sideways when the tabs run past the screen.
- The tab menus, the filing menu and the main overflow menu carry the dialog border.

#### ✉️ Read and unread

- **Mark as read / mark as unread on single messages:** select messages in a conversation; both are in the action bar's menu. Marking unread returns to the list.
- **Marking a conversation unread flags only its latest received message**, so it counts as one new message, not every message it ever received. Applies to the list's *Mark as Unread*, the read / unread swipe, the conversation menu and the tab menu.
- **Fixed: a conversation left open in the background marked new messages read unseen.** It now marks read only while on screen; coming back to it still does.
- **Fixed: a new message could show as read, with no tab badge, on the first open of the list.** A conversation is now unread whenever it holds an unread received message (the phone's own per-thread flag lags a fresh insert). Overlapping background syncs no longer overwrite each other, and the list re-reads itself on every return to it.

#### 📋 Conversation list

- **Denser rows:** less padding above and below; name and preview 40 % larger; the avatar spans both lines. The gap below the preview matches the gap above the name.

#### 🔒 Fixes & security

- **Closed an arbitrary-send hole:** the mark-as-read, inline-reply and delete receivers are no longer exported — any app could send an SMS as 白い熊 メッセージ through the inline-reply receiver. Mark-as-read and delete intents are immutable.
- **Inline reply no longer replies from the wrong SIM:** the per-number SIM preference is read as a subscription id, not a list index.

## 1.9.1+029 — 2026-10-31

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk9`** to build.

#### 🗂️ Folder tabs and filing

- **A folder tab bar under the search bar**, drawn as stacked paper folders in the look of 白い熊 書類管理 and 白い熊 応用管理: the active folder rises out of a border line that runs under the others.
- **Default tabs:** 自分, 個人, 仕事, 買物, 認証, 用事, 宣伝 — then the fixed **未分類** (shown only while it holds something), **送信済み** and **全部**, always at the end.
- **A bold unread counter** in a filled circle on every tab heading (a pill from two digits, `99+` beyond).
- **The selected tab persists** across closing and reopening the app.
- **Long-press a tab** for a menu: *New tab* everywhere, *Rename tab* and *Delete tab* on your own tabs (delete asks first; a deleted tab's conversations fall back to their built-in tab or 未分類). Duplicate names are refused.
- **Long-press and drag a tab** to reorder it among your own tabs; neighbours slide aside as it passes.
- **Filing rules** map a sender to a tab: a named sender by its lowercased name, a number by its last nine digits (short codes whole). They are stored in the app's prefs and travel in Export / Import with the conversation settings.
- **Only commercial senders are built in** — about 90 named senders and short codes (shops, parcel lockers, banks, carriers, login-code services). Personal and work filing is never part of the code.
- **Unknown senders are marked**: an outlined **未分類** tag beside the date. Tap it, pick a tab, and the sender is filed.
- **Refile anything**: select conversations and use the new *Move to tab* action in the action bar.
- **Login codes file themselves**: an incoming message from a non-contact with no rule, whose text looks like a verification code, is filed under 認証 on arrival.
- **Bulk import**: a `filing-import.json` dropped into the app's external files directory is applied on start (tabs plus sender → tab rules) and renamed to `.done`.

#### 📤 送信済み

- A tab listing **every sent SMS**, newest first, straight from the telephony store; tap one to open its conversation at that message.

#### 🔍 Search within a tab

- A **"Search only in <tab>"** checkbox at the top of search, off by default and hidden on 全部. On 送信済み it narrows to sent messages.

#### 📅 Day headers

- **The conversation list and the 送信済み list are split by day**: 今日, 昨日, then the imperial-era date (or the regular date when imperial dates are off). Pinned conversations sit under their own ピン留め header.
- Drawn like 白い熊 電話's call log: a 2 dp full-width divider, the date 16 dp in, a 1 dp underline as wide as the text. Default size 27 sp.
- **Themeable** under *Conversation list* on the UI page: *Day header* (colour, font, weight, size), *Day divider line*, *Day header underline*. Until the header has a font of its own it borrows the 設 key's.
- Headers are a list decoration, not rows, so selection and swipe still act on one conversation at a time; a swiped row slides out from under its header.

#### 🈯 Japanese names everywhere

- The fixed tab names (未分類 / 送信済み / 全部) and the day words (今日 / 昨日 / ピン留め) stay Japanese even with *Use English language* on, matching your own tabs.

#### 🎨 Smaller changes

- The main overflow menu now uses the app's own themed popup, the same one the tab menus use.

## 1.9.1+025 — 2026-10-08

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build. Needs the patched **Commons `6.1.6-sk9`** to build.

#### 👆 Swipe gestures on the conversation list

- **Swipe right / swipe left**, each mapped to an action on the 白い熊 メッセージ UI page (new **Swipe gestures** section): *Nothing*, *Delete*, *Toggle read / unread*, *Archive*, *Pin / unpin*. Defaults: right deletes, left toggles read / unread.
- **Short swipes register.** About 40 dp of drag arms the swipe; a quick flick counts too. Below the arm point the strip is drawn faded, past it solid, so you can see when letting go will act. Releasing earlier springs the row back in 0.12 s.
- **The strip finishes the line.** On release the yellow strip runs out to the row's end (0.15 s), holds there for 0.2 s — the same for every action — and then the action lands: a deleted or archived row leaves, a toggled row snaps back with its new state. The swipe callback puts kept rows back itself, so a strip never lingers while the list refreshes.
- The strip names what will happen: *Mark as Unread* or *Mark as Read*, *Pin to the top* or *Unpin*, with a matching icon.
- Swiping is disabled while a multi-selection is active, so it never fights the contextual action bar. Archive is a no-op while archiving is turned off.
- Both settings travel in the **App settings** category of Export / Import.

#### ↩️ Delete with undo instead of a dialog

- **Swipe-delete no longer asks by default.** The conversation leaves the list at once and an **Undo** bar shows for 5 s — black, yellow text, 2 dp yellow frame, bottom right just above the **+** button.
- **Nothing is deleted until the bar is gone**, because a deleted thread cannot be brought back: the telephony rows are removed only when the bar times out, a second swipe-delete settles the first, or the list leaves the screen. Undo restores the row from the cache.
- A list refresh during the undo window (a new message arriving, a read toggle) cannot resurrect the row.
- **Ask before deleting** (UI page, off by default) brings back the Yes/No confirmation, without the undo bar.

#### 🟨 Black / yellow everywhere

- **Every dialog has a yellow frame.** Commons' opt-in dialog border (`sk3`) is now seeded once — yellow, 2 dp — so confirmations, pickers, rename, schedule and export dialogs stand out from the black list behind them. The date and time pickers when scheduling a message bypass Commons, so they get the same frame by hand. The border settings travel with **Theme & colours** in Export / Import.
- **The selection bar's overflow menu** (Mark as Unread, Add number to contact, Block number, …) showed white titles on its black, yellow-framed popup; the titles now follow the **Menu text** colour (yellow by default). Same in the message thread and the recycle bin.
- **The selection bar itself** (`1 / 426`, back arrow, icons) was still grey on the conversation list and in threads: the June recolouring covered only one of Commons' two list adapters. Commons `sk8` applies it to `MyRecyclerViewListAdapter` too — black bar, yellow title, icons, back arrow and overflow dots.
- **Toasts raised from background code** — an MMS send failure, a failed scheduled message, a direct-reply error — came up as the system's white bubble even with the app open. Commons `sk9` lets such a toast borrow the activity on screen, so it is themed like every other toast. With the app in the background Android shows only plain toasts, so those stay plain.

## 1.9.1+019 — 2026-09-08

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build.

**This release fixes silent data loss on restore.** Anyone restoring this app onto a new or wiped phone should take this build, and should not trust a "success" reported by any earlier one.

#### 🚨 Fixed — a restore reported 4,259 messages into an empty phone

Restoring onto a new phone put back every category, reported `OK:7 categories restored` and `Messages (SMS · MMS): 4259`, and left the app opening on **"No stored conversations have been found"**. The backup was perfect; the messages simply never landed.

Android only lets the **default SMS app** write to the message store, and it does not enforce that with an error. It is enforced as a denied `WRITE_SMS` app-op, and a denied app-op makes the Telephony provider **discard the insert and still hand back a Uri** — no exception, no null return. The importer counted attempts rather than writes and threw the insert's result away, so 4,259 no-ops were counted as 4,259 restored messages and reported as a success.

The proof was in the app's own behaviour: two consecutive restores each reported the same `4259`. The writer checks for a duplicate before every insert, so had the first run written anything, the second would have counted far fewer.

- **Every message is read back after it is written**, and only a message the store confirms is counted. `writeMmsMessage` already performed that read-back internally to obtain the row id it needs before writing parts and addresses — it simply never reported it.
- **A refusal is detected from the writes themselves.** If the store accepts none of the first fifty, the restore stops there rather than spending thousands of round trips proving it. Fifty rather than one, because a single MMS whose addresses yield no usable thread id can legitimately fail on its own merits.
- **The reply is an error, not an `OK`.** The remaining categories are still applied — they work, and they are useful — but the job comes back as a failure, so a backup tool records the restore as incomplete instead of filing it as done. Re-running once the phone is ready is idempotent: the writer skips anything already present.

This is the caveat [`1.9.1+012`](https://github.com/ShiroiKuma0/shiroikuma-messeji/releases/tag/1.9.1%2B012) documented in its `requires_permissions` note — that granting `READ_SMS` and `WRITE_SMS` is still not sufficient — now actually enforced instead of merely written down.

#### 🧭 An error that says what to do, and never contradicts your screen

The first cut of this fix asked `Telephony.Sms.getDefaultSmsPackage()` before writing anything, and refused a phone that was holding the SMS role all along: Android Q moved that role into `RoleManager`, and on EMUI the legacy `Settings.Secure` value the old call reads is still `null` while `dumpsys role` reports the role held. The result was a restore refused with "not the default SMS app" while the Settings screen in front of you named 白い熊 メッセージ as the SMS app.

- **No role API gates anything.** The refusal is decided solely by writes not landing. The role check asks `RoleManager` on Android 10 and later — as the app's own startup path always did — and is used only to *explain* a refusal, never to cause one.
- **Three states, three instructions**, carried in the reply itself because that is where you actually read it — in the backup tool's operation log, not in a system log you have to go fishing for:
  - **not the SMS app** — set it in Settings → Apps → Default apps → SMS app, then restore again;
  - **shown as the SMS app, writes still refused** — the setting was recorded without the permission that goes with it, so pick a *different* app and then pick 白い熊 メッセージ again; re-applying it is what grants the permission;
  - **everything checks out and it still failed** — restart the phone and try once more.
- Each one ends by saying that **nothing has been lost and the messages are still in the backup**, because that is the first thing worth knowing.
- The distinction is drawn from the `WRITE_SMS` app-op, which is what the provider actually consults. If the app cannot read its own app-op it assumes it is allowed — it will never accuse your phone on a guess.

#### 📡 Fixed — an import that went silent for its longest phase

An import spools the caller's archive, unzips it and parses the whole corpus before it can count a single message. The heartbeat stayed silent until that first count, so the longest stretch of the longest operation was the one stretch that emitted **nothing at all** — and a backup tool cannot tell a slow app from a dead one when both say the same nothing. On a batch restore, a メッセージ import was heard from zero times and failed as dead after ten minutes.

- **The channel now speaks the moment a job starts** and beats from there, carrying the contract's own "no count yet" value rather than inventing a number.
- **The spool counts bytes**, so the phase that reads the caller's descriptor — the read that can actually block — reports real progress instead of silence.
- **Every exit path replies.** The progress channel is built *inside* the guarded block (it used to sit above it, where anything it threw killed the worker with the reply address in scope and unused), and the worker catches `Throwable` rather than `Exception`, so an `OutOfMemoryError` — entirely possible when an import holds the archive and the parsed corpus in memory at once — can no longer exit in silence.

#### 🔢 Fixed — counters that read as broken

- **The export's counting phase reported `0/1443`**, a numerator pinned at zero against a climbing denominator, which reads as an export stuck on its first message rather than one still working out how many there are. It now reports "no count yet" and puts the running subtotal in words: 「メッセージを数えています… 2026件」.
- **Progress lines were rendered twice** — `Messages 0/1443 0/1,443 Messages` — because this app sent its own pre-formatted line under the key the backup tool uses as a *label* to place before the counts it formats itself. The words now travel only on lines that carry no numbers to collide with.
- **The in-app Export/Import dialog no longer throttles uncounted lines into silence.** Its "show every twentieth" rule is meaningless without a count and used to drop every such line, blanking the panel for exactly the phase the line exists to describe.

## 1.9.1+012 — 2026-09-05

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build.

**This release fixes a live defect in [`1.9.1+011`](https://github.com/ShiroiKuma0/shiroikuma-messeji/releases/tag/1.9.1%2B011).** Anyone on `+011` should take this build.

> **Note on testing:** the phone currently has `1.9.1+011` installed, so this release is *ahead* of the build that has been used. The fix below is verified by build and review, not yet by a cold-start restore on the device.

#### 🩹 Fixed — a refused foreground start left the caller waiting forever

The data door starts a foreground service to do the actual export or import. On Android 12 and later that promotion can be **refused outright** when the app is cold, which is exactly the case this whole feature exists for: an unattended backup batch, or a restore onto a freshly wiped phone.

`+011` caught that refusal, closed the caller's file descriptor and stopped — but **never answered**. By that point the caller had already, and correctly, been handed `OK:<job id>`, because starting the service had succeeded; only the promotion inside it failed. So the backup tool sat waiting out its entire timeout on a job that was never going to report, and the result was indistinguishable from an app that had never implemented the contract at all.

The service now reads the reply address **before** the call that can fail, answers a refusal with a proper terminal error, releases the descriptor and stops. Catching the exception was never the fix; answering it is.

- **The refusal is classified, so the repair offered actually matches the fault.** A dedicated `no-foreground-start` error is reported only when the throwable is the not-allowed exception **and** the app is not already exempt from battery optimisation. If the exemption is already held and the start was still refused, the cause is something a battery-settings button cannot touch, and the error stays descriptive instead of sending you to a setting that is already correct.
- **That exception class is matched by name, never by type.** It arrived in Android 12 and this app supports Android 8 and up, so a direct reference would fail to load on an older device — in a `catch` block, the natural way to write it is the wrong way.
- **The provider's own start site was deliberately left alone.** It returns its refusal as the return value of the call and never hands out a job id for work that will not run, so adding a broadcast there would answer the caller twice. Two start sites, two different correct fixes.

**How it was found:** the sister-app contract this implements is corrected in place while apps are being built from it, and now carries a revision stamp. Checking that stamp showed the document had moved eight minutes after `+011` was built — and re-reading it turned up this defect in already-published code.

#### 🔐 The restore now declares what it needs granted

`describe` gained a `requires_permissions` field, so a backup tool can ask for what a restore needs **before** streaming an archive rather than reporting a failure afterwards. A freshly installed app holds no runtime permissions at all, and the restore order is install → do not launch → import.

Derived from what the restore actually writes rather than from the kind of app this is: every settings-backed category needs nothing, while the **messages** category writes SMS and MMS rows, parts and addresses straight into the system Telephony provider. It therefore declares `READ_SMS` and `WRITE_SMS`.

**One caveat that the field cannot express**, stated here so it is not mistaken for a fault: granting both is still not sufficient, because the operative gate on that provider is being the **default SMS app** — a role you assign, and no permission prompt can hand it over. A non-empty declaration means "at least this", never "only this".

#### Unchanged on purpose

The headless export triggered by the older broadcast still runs inside the broadcast itself rather than on a service of its own, which is a real limitation for a large message archive. It predates this work and changing it is a change of mechanism rather than a fix, so it is left as a recommendation instead of being altered in a release meant to correct one specific defect.

## 1.9.1+011 — 2026-09-04

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build.

A packaging release: the fork's build counter is now **zero-padded to three digits**, matching every sister app. No behaviour changes — the automation contract v2 work landed in [`1.9.1+10`](https://github.com/ShiroiKuma0/shiroikuma-messeji/releases/tag/1.9.1%2B10).

#### 📦 Packaging

- **The build counter is zero-padded to three digits** — `1.9.1+011` rather than `1.9.1+11`. Unpadded, a plain string sort puts `+10` before `+9`, so downloads, release pages and tag lists stopped reading in build order exactly when there were enough builds for it to matter.
- The padding is applied in **one place**, the single value both the `versionName` and the APK filename are built from, so the artefact, the tag, the release title and the version the app reports about itself cannot drift apart.
- **`versionCode` is unchanged in kind** — still `<upstream code> × 10000 + <counter>`, so `230011` follows `230010` and this installs over an existing build normally.
- **Earlier releases are not retagged.** `1.9.1+8` and `1.9.1+10` stay exactly as published; padding starts from this build, so padded tags will sort below the older ones for a while.

## 1.9.1+10 — 2026-09-04

### 白い熊 メッセージ

Built on **Fossify Messages 1.9.1** · app id `shiroikuma.messeji`, so it installs side-by-side with the official build.

This release lands **automation contract v2**: the sister-app backup surface stops depending on a secret that has to be pasted by hand, and gains a verified **data door** so 白い熊 応用管理 can back this app up *with its messages* and restore it onto a wiped phone. This is also the fork's first changelog entry, so everything built on top of stock is listed below — the v2 work is marked **new in +10**.

#### 🆕 New in 1.9.1+10 — automation contract v2

- **The automation switch ships ON, and the token is now optional.** A new 「認証トークンを使用しますか？」 row sits beneath the master switch, **off by default**; the token row itself appears only when you ask for one, so a 48-character secret is never left sitting under a switch that ignores it. The reason is concrete: a pasted secret cannot survive a wipe, and restoring a wiped phone is exactly when the backup surface has to work.
- **A token sent to the app while it does not require one is ignored, never refused.** Tokens outlive the setting they were pasted for, and a caller still sending one must be served rather than failing half a backup batch.
- **One gate, one place.** The master switch and the token check now live in a single function that every entry point calls, so "disabled" and "bad token" cannot drift apart between doors.
- **New: a data door for backup *with data*.** A `ContentProvider` answering `describe` / `export` / `import` / `cancel` — a provider rather than a broadcast because **a broadcast cannot tell you who sent it**. Every caller is verified three ways before a byte moves: **exact package name** (never a prefix, which any sideloaded app could claim), the **uid the kernel reports**, and a **pinned signing certificate**.
- **The archive travels through a file descriptor the caller opened** — not a path, not a URI. The app never writes into someone else's backup directory, and the permission expires when the descriptor closes.
- **Restoring exists only at that door.** An import overwrites this app's data, so it is deliberately absent from the unauthenticated broadcast surface, where it would let any app on the phone rewrite your message history.
- **Capability discovery without waking the app** — three manifest entries readable even while the app is frozen, so a backup tool can tell whether this app can be backed up without launching it.
- **Fixed: a restore could report success while its settings never reached disk.** The restoring caller force-stops the app the instant it hears success — deliberately, since a shutting-down process would write stale settings back over the restore — and that force-stop is a `SIGKILL`, which discards an asynchronous preference write still in flight. Preferences are now committed synchronously before success is reported. Every other write on the restore path was audited and was already durable: message rows go through the system provider, MMS attachment bytes through a stream closed before return, fonts through a closing file write.
- **Fixed: a long export could look dead while working perfectly.** Progress was throttled but not heartbeated, so an export that stopped reporting stopped broadcasting. Since the data door writes into a descriptor that may be a pipe, a single write blocks for as long as the caller is slow to drain it — and this app streams every MMS attachment through it. The last true progress line is now re-sent every 20 seconds while a write stalls; nothing is invented, it repeats the truth rather than fabricating movement.

#### 📦 Export / Import — everything, by category

- A full **category export/import** on the 白い熊 メッセージ UI page: the messages themselves (SMS · MMS as stock-backup-compatible JSON), theme & colours, fonts *including imported font files*, date & time formats, app settings, conversations, and blocked keywords — all into **one ZIP**.
- Live **done/total counters** while thousands of messages stream through, and an import that **merges** per key rather than clearing, skipping categories the archive does not carry.
- Pick an export directory once; the page then shows the newest export at a glance.
- **Headless export** driven by 白い熊 自由作業盤's 保存復元 batch: the same export, no screen and no tapping, writing one ZIP wherever it is told to and replying with the path and real byte size.
- Progress as **real counts, never a percentage** — 「区分 3/7 — 設定」 walking the categories, 「メッセージ 1234/8942」 through the messages.
- The app **states which items should start ticked**, so the caller's picker opens on the same selection as the app's own.
- A running export can be **cancelled from outside**: it unwinds at the next entry boundary, deletes the half-written archive, and leaves the backup directory exactly as it found it.
- Archives are written to a temporary name and renamed only once complete, so a killed export never leaves something that looks like a backup.
- The automation switch, its token requirement and the token are all **excluded from the export**, so a restored archive can neither carry the secret nor silently re-gate the app.

#### 🎨 UI & theming

- **Granular per-element Theme & Colors system** with two-tier inheritance: foundation slots (background / primary / text) drive everything until a specific element is overridden.
- **Black `#000000` + pure yellow `#FFFF00`** as the seeded default — pure yellow, never material `#FFEB3B`; previously persisted material yellow is migrated once.
- **Per-element fonts**: family, weight and size per themed text element, with a live sample that redraws as you tweak, and an "Add font…" import that makes any font file available everywhere.
- **Alpha/transparency slider** in the colour picker (stock is opaque-only) plus a shared recently-used-colours row.
- Black/yellow chrome throughout — overflow menu, contextual action bar, popup menus, dialogs, and **toasts**.
- A **設定 toolbar pair**: 設 opens the UI page, 定 the regular Settings screen; each glyph is its own themeable element. Long-pressing the ⋮ overflow icon also jumps to the UI page.
- A brush-stroke yellow **人 glyph** for contacts without a photo, replacing the generated coloured-letter avatar everywhere it appears.
- Restyled app icon: yellow line-art bubble on black.
- Reorganised and prominently indented UI settings page hierarchy.

#### 🕐 Japanese time & imperial-era dates

- Today's messages show a **Sino-Japanese clock reading** (午前八時); older ones an **imperial-era date** (令和八年五月十四日（木曜日）) — in the conversation list, in-thread date separators, and search results.
- Configurable under 日時の表示形式: kanji / system / 24-hour / 12-hour, plus an imperial-dates toggle.

#### 🔓 Packaging & platform

- Built against **patched Fossify Commons**, which removes the anti-tamper "fake version" check that misfires on any renamed fork, and fixes Commons' hard-coded `org.fossify.*` assumptions — including reading the Contacts app's shared private contacts. No in-app workaround is carried as a result.
- App id **`shiroikuma.messeji`** with the code namespace deliberately left as `org.fossify.messages`, so only the installed package differs.
- Launcher label 白い熊 メッセージ in both English and Japanese resources.
- Fork versioning: `versionName` `<upstream>+<N>`, `versionCode` `<upstream code> * 10000 + N`.
- De-branded issue templates pointing at this fork.
