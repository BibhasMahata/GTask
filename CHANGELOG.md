# GTask Changelog — Android & Web App

Every version of **GTask** (`com.arc.app` on Android & offline-first PWA on Web) is tracked below with what was **Added**, **Changed / Fixed**, and **Removed**.

---

## v2.22 (Latest) — Clean Self-Explanatory UI Revamp, Study Buddy QR, 9:16 Story Cards, Study Report PDF, Local Diagnostics & Accessibility
### Android & Web App (PWA)
- **Improved (Clean, Self-Explanatory Frontend & UI Revamp + Built-In `? Guide`):** Decluttered **Today** down to one calm checklist card with plain-English **Auto-Schedule Day** & **My Daily Routine** helper tiles (removing duplicate banners so tasks stay front and center), unified **Plan Detail** into a single **Course Progress & Pace** card with a collapsible adjustments drawer, reorganized **Focus Timer** with a collapsible *Timer Preferences* drawer + 3-tab companion switcher (*Study Music*, *Doubts*, *Today's Sessions*), grouped **Settings** into a 5-category tabbed hub (*Appearance*, *Schedule & Alarms*, *Sync & Export*, *Help & Updates*, *Privacy & AI*), and added a **`? Guide`** button in every screen header explaining what every feature does in plain everyday English.
- **Added (Offline Study Buddy via QR — `GBUDDY1:`):** Two phones or browsers can swap **only** nickname, current/best streak, unlocked crest, 7-day study minutes, focus purity %, and optional active course/subject (`GBUDDY1:<base64url>`, zero tasks, notes, doubts, or cloud servers). Supports 1-tap phone camera Smart Links (`#buddy=...` & `gtask://buddy?code=...` deep-link handoff with zero Android camera permission), Web webcam/image QR scanning, SQLite v5 persistence + `.gtask` sync, and a side-by-side **`🤝 Study Buddies`** accountability card on **Streak & Crests** with 5.5s `Undo`.
- **Added (Shareable `1080×1920` 9:16 Progress Story Cards):** Added Instagram/WhatsApp Story-sized (`1080×1920` 9:16) **"Day X of [Course/Subject]"** progress cards with live preview, editable Day #, Course/Subject, and Today's Highlight line, 3 visual vibes (*Theme Glow*, *Obsidian Gold*, *Aurora Night*), 7-day rhythm capsule chart, KPI tiles, and 1-tap Share / Save PNG from **Stats**, **Plan Detail**, and **Quick Actions (`Ctrl+K`)**.
- **Added (Exportable Multi-Section Study Accountability Report PDF):** Generates crisp multi-page A4 (`595×842 pt`) vector Study Accountability Report PDFs 100% offline (`android.graphics.pdf.PdfDocument` on Android via scoped `FileProvider` Share + `CreateDocument` Save, and a pure-JS zero-dependency ISO PDF-1.4 vector generator on Web) covering 30-day KPIs, 14-day focus bar chart, study roadmaps & course lecture forecasts, subject breakdown bars, Study Buddies snapshot, and recent session reflections.
- **Added (Automated Test Suites):** Added JVM JUnit 4 unit test suite (`GTaskCoreLogicTest.kt`) covering lecture expiry forecasting, overnight quiet-hour/routine math, streak & freeze shield bridging, ISO/IEC 18004 QR Version 1–20 matrix encoding, `GBUDDY1:` UTF-8 round-trips, and diagnostic secret redaction, paired with automated contract/store tests (`tests/gtask_automated_tests.py`) and conditional in-browser `window.__GTASK_TEST__` verification hooks.
- **Added (Zero-Telemetry Local Crash & Error Diagnostics + Report a Bug):** Installed a 100% local 40-entry sanitized diagnostic ring buffer (`LocalDiagnosticsLogger` chaining `Thread.UncaughtExceptionHandler` on Android & `error`/`unhandledrejection` listeners on Web, redacting emails/Bearer/`sk-` tokens and making `0` background network calls) with an in-app **`🩺 Local Diagnostics & Report a Bug`** viewer that copies sanitized reports or prefills a GitHub Issue.
- **Added (Play Store & F-Droid Listing Readiness):** Added complete Fastlane / F-Droid repository metadata (`fastlane/metadata/android/en-US/`), Play Console Data Safety & F-Droid YAML build recipe (`FDROID_AND_PLAY_STORE.md`), and a CSP-hardened hosted Privacy Policy (`PRIVACY_POLICY.md` & `docs/privacy.html`, precached offline by `sw.js`).
- **Added (Accessibility Pass — 21 Total Themes):** Added **2 Okabe-Ito color-blind-safe high-contrast themes** (*Okabe Daylight* & *Okabe Midnight* with non-color `· / • / ✦` heatmap intensity markers), **`100% / 115% / 130%` Display Text Size** scaling (`LocalDensity` `fontScale` on Android & responsive `data-font-scale` on Web), **`Reduce Motion`** toggle (pauses falling weather particles & confetti), visible `:focus-visible` keyboard rings, and TalkBack / ARIA checkbox, switch, dialog, and heatmap semantics.

---

## v2.21 — Quick Actions, Streak Freeze Shields, Smart Habit Nudges, Undo Everywhere & Feature Tour
### Android & Web App (PWA)
- **Added (Home-Screen App Shortcuts & `⚡ Quick` / `Ctrl+K` Command Launcher):** Added 4 static home-screen shortcuts (*Start Focus*, *Add Task*, *Morning Ritual*, *Today's Tasks*) across `.MainActivity`, all 6 streak-unlockable Android `<activity-alias>` launcher icons (`res/xml/shortcuts.xml`), and the Web PWA manifest (`?action=focus|add|ritual|today`), paired with an in-app **`⚡ Quick`** command sheet (`Ctrl+K` / `Cmd+K` on Web).
- **Added (`🛡️ Streak Freeze Shields`):** Earn `1` Streak Freeze Shield automatically per `7` real active study days (up to `3` held at once, persisted in `streak_freezes` SQLite v4 on Android & `DB.freezeDays` on Web, and synced in `.gtask` bundles). Protects 1-day missed slips automatically on launch (toggleable) or via 1-tap **`🛡️ Repair Missed Day`** on **Streak & Crests** without adding fake study hours, and highlights protected days with a cyan border on the **35-Day Heatmap**.
- **Added (Smart Habit-Learned Study Nudge & Quiet-Window Protection):** Analyzes the last 14 days of focus sessions (`>= 5m`) to learn your median daily study start time and schedules a calm nudge `5 minutes earlier`, while suppressing daily summary/nudge notifications during enabled *Sleep* and *Work/Creator* `RoutineBlock`s (and shifting any colliding nudge `+5m` past the quiet block).
- **Added (5.5-Second Interactive `Undo` Everywhere + `Ctrl+Z`):** Added full pre-mutation state snapshots and an interactive 5.5-second **`Undo`** button on Web Toasts (`+ Ctrl+Z`) and Android Material3 Snackbars across Task/Plan/Doubt/Routine deletes, *Clear Done*, *Move Overdue to Today*, *Shift Schedule +1d*, *Spread Over 3d*, *Auto-Fit Free Slots*, *Morning Ritual* commit, *Streak Shield Repair*, and *Quick-Beam QR Sync* merges.
- **Added (First-Run & On-Demand 3-Screen Interactive Feature Tour):** Clean 3-slide interactive walkthrough (*1. Flip to Focus & Music Island*, *2. Course Forecast & Routine Auto-Fit*, *3. Offline QR Sync, 5 HD Widgets & Streak Shields*) that opens automatically **strictly** on fresh empty installs (never interrupting upgrading users with existing data) and can be launched anytime via **`✨ 30-Sec Feature Tour`** in **Settings** or Today's empty state.

---

## v2.20 — Course Lecture Forecast, Morning Ritual, Routine Auto-Scheduler, Doubts Inbox & Distraction Log
### Android & Web App (PWA)
- **Added (Lecture-Level Course Progress & Access Expiry Forecast):** Track exact watched vs. total lectures (`Lecture 15 of 92 · 16%`) with `-1 / +1 / +2 / +5` quick controls on **Plan Detail**, **Plans**, and **Today**, paired with a live pace forecast showing your projected finish date and days-ahead/behind buffer relative to your course access expiry date.
- **Added (Routine-Aware Life Blocks & Free-Slot Auto-Scheduler):** Save fixed daily life blocks (*Sleep*, *Meals*, *Night Writing*, *YouTube Recording / Editing*, including overnight wrap-around blocks and weekday/weekend day masks, plus a 1-tap *Creator & Student Routine Preset*). Tapping **`⚡ Auto-Fit Free Slots`** places unscheduled and carryover tasks strictly into open study windows with 10-minute breathing buffers and automatic alarm scheduling.
- **Added (2-Minute Morning Planning Ritual):** Daily check-in sheet on **Today** combining yesterday's unfinished carryovers (*Auto-fit*, *Spread over 3d*, or *Keep*), today's active life blocks & free study capacity, and a live preview of today's auto-fitted study schedule locked in with 1 tap.
- **Added (Post-Focus Session Notes & Doubts Inbox):** Automatic **`📝 Quick Focus Reflection`** sheet after completing a Focus session (`"What did you cover?"` saved on the session & shown in Focus/Day Breakdown logs + `"Any doubts to revisit?"` routed straight into a new **`❓ Doubts Inbox`** with *Open / Resolved* filtering and 1-tap **`📅 +Task`** scheduling into a 25-minute free study slot).
- **Added (1-Tap Distraction Log & Stats Trigger Analytics):** Subtle **`⚡ Got distracted`** pill inside the active OLED Focus Dial (*Phone / Social*, *Noise / People*, *Fatigue*, *Mind wandered*) that logs timestamped triggers without interrupting your timer, powering a new **`⚡ Distraction & Focus Purity Insights`** card in **Stats** (*Pure Flow %*, *Worst 2-Hour Vulnerability Window*, and *Top Triggers* breakdown).
- **Improved (Universal `.gtask` Sync Schema):** Extended cross-platform `.gtask` JSON export/import on both Android (SQLite v3 additive migration, zero data loss) and Web to include lecture counts, routine blocks, session notes, doubts, and distraction logs.

---

## v2.19.3 (Patch) — Stress-Test, 500-Task Performance & Pixel-Alignment Hardening
### Android & Web App (PWA)
- **Fixed (Multi-Byte UTF-8 Quick-Beam QR Capacity & Zero Truncation):** Expanded both pure-Kotlin and pure-JS offline ISO/IEC 18004 QR matrix encoders from Version 15 (`520` bytes) to **Version 20 (`858` bytes)**, removed silent mid-stream byte slicing, and added UTF-8 byte-safe adaptive bundling so Hindi/Devanagari/Bengali/emoji task titles + `#beam=` Smart Links round-trip 100% intact.
- **Improved (500+ Task High-Volume Performance):** Virtualized Android's Today task list via `LazyColumn` `itemsIndexed`, replaced `queryPlans()` 4-level nested N+1 SQLite cursors with 7 flat batched queries (`O(N)` in-memory grouping), and added progressive 80-row rendering (`Show more tasks`) on Web so toggling tasks under 500-task roadmaps stays snappy (`< 60 ms`).

### Android & Home-Screen Widgets
- **Fixed (Widget Hit-Zone Precision & Uniform Aspect Scaling):** Widened `hit_mode_toggle` (`48/39/13` header split) in `widget_canvas_agenda.xml` so tapping `"Upcoming ▾"` never triggers `Quick Add`, and switched `WidgetCanvasKit.createWidgetSurface` to uniform aspect-preserving scaling so `fitCenter` never letterboxes or shifts checkbox/`▶` tap zones when widgets are resized small.
- **Fixed (Fractional Goal Formatting & Narrow `320dp` Ellipsis):** Formatted fractional daily study goals (`45m`, `1.5h`) accurately in Stats KPI cards and `Weekly Study Wrapped` PNGs instead of integer-dividing to `0h` / `1h`, and added `TextOverflow.Ellipsis` guards on `UP NEXT`, Catch-Up buttons, and 3-column Stats cards.

### Web App (PWA)
- **Fixed (Unbroken URL / Long-Token Containment Across All Views):** Added `overflow-wrap: anywhere` and `min-width: 0` / `flex-shrink: 0` guards across Task Detail `<h1>`, Today `UP NEXT`, Focus quick-pick chips & session logs, Focus Dial `WORKING ON`, Day Breakdown rows, and Plan Detail topics.
- **Fixed (Floating Element Collisions & Toast Stacking):** Anchored default Floating Music Island on the bottom-left clear of the mobile `+` FAB (zero overlap even at `320×568`), added dynamic bottom scroll clearance when the island is open, removed leading fade clipping on Music Island marquee text, raised `What's New` popover z-index with an explicit `✕` close button, and moved deduplicated single-slot toasts to the top center clear of modal & Focus Dial buttons.
- **Fixed (`320px`–`1100px` Responsive Breakpoints & Form Alignment):** Kept `.today-layout` and `.grid-2` spacious single-column across `900px–1099px` when the `272px` desktop sidebar activates (preventing the `171px` right-column squeeze), unified `44px` `.inp` heights and responsive `.form-grid-2` date/time columns, switched Focus interval chips to an even 5-column grid, removed fixed-height clipping on the `320px` 3D Collector Pass, added `flex-wrap` gaps on card headers, and switched Clear Data to high-contrast `#DC2626` danger red.

---

## v2.19.2 (Patch) — Full QA Stability, Mobile Layout & Alarm/Schedule Fixes
### Android & Web App (PWA)
- **Fixed (Smart Catch-Up `Keep Sundays Free`):** **`⏭ Shift Schedule +1d`** and **`⚖ Spread Over 3d`** now skip Sundays automatically whenever a roadmap has `Keep Sundays free` enabled, and `Spread Over 3d` is now always accessible directly inside Web Plan Detail.
- **Fixed (Exam Pace Past/Today Deadlines):** Replaced clamped `"1d left"` math on past target dates with explicit **`Due today`** (`0d`) and **`Expired Xd ago`** amber warning states across Today, Plans, and Plan Detail on both Android and Web.
- **Fixed (Locked Crest Share Captions & Grammar):** Sharing a locked milestone preview now generates an honest `"Chasing ... (X/Yd)"` progress caption instead of `"Unlocked ..."`, and fixed singular/plural day & task counts on collector passes.

### Android
- **Fixed (One-Time Missed Alarm Re-Ringing):** `TaskRingScheduler` no longer rolls unchecked one-time (`RecurrenceRule.NONE`) tasks whose scheduled timestamp already passed onto the next day; only recurring tasks (`Daily`, `Weekdays`, `Weekly`) advance to their next occurrence.

### Web App (PWA)
- **Fixed (Mobile `390×844` Horizontal Overflow):** Switched mobile `.today-layout` and `.grid-2` columns to `minmax(0, 1fr)` with `min-width: 0; overflow-x: clip`, eliminating horizontal scrolling and right-edge clipping on Today, Stats, and Streak & Crests.
- **Fixed (Focus Dial Light-Theme Backdrop & Floating Music Island):** Added solid `#08080D` backing beneath the Focus Dial halo gradient so light themes never bleed through, moved the default Music Island anchor to bottom-right so it never overlaps page headers, clamped dragged island coordinates on `window.resize`, and synced active Focus soundscape preset chips on Next/Prev.
- **Fixed (Sync & Detail Polish):** Unified task recurrence field (`recur`) across Web Task Detail and `.gtask` exports, added editable planned focus minutes in Web Task Detail, added dynamic `Expand ▾ / Collapse ▴` month accordion labels, improved light-theme muted text contrast on *Warm Paper* & *Spring Blossom*, and replaced raw browser stream errors on malformed `#beam=` links with a clear validation message.

---

## v2.19.1 (Patch) — Web App Quick-Beam QR Code & 1-Tap Phone Camera Sync
### Web App (PWA) & Android
- **Fixed & Added (Web App Offline Quick-Beam QR Code):** Added a pure-JS ISO/IEC 18004 Reed-Solomon QR code matrix generator (`Versions 1–15`, 100% offline, zero external CDNs) inside **Settings → Phone ↔ Laptop Quick-Beam QR**, rendering a crisp scannable QR code on `<canvas>` with **`💾 Save QR PNG`**, **`📋 Copy Sync Code`**, and toggleable **`✨ 1-Tap Phone Camera Link`** vs **`🔒 Raw GTASK1 Code`** modes.
- **Added (2-Way Webcam / Image QR Scanner on Web):** Added a **`📷 Scan / Paste`** tab inside the Web Quick-Beam modal supporting live browser camera QR scanning (`BarcodeDetector` + `getUserMedia`) and **`🖼️ Scan QR Image`** screenshot decoding alongside text/JSON paste.
- **Added (1-Tap Phone Camera Deep-Link Handoff — Zero Android Camera Permission):** Scanning the Web App's Smart Link QR (`#beam=GTASK1:...`, kept 100% client-side in the URL fragment) with any phone camera opens an instant handoff sheet that launches **GTask Android** via `gtask://beam?code=...` (`MainActivity`), automatically merging tasks, rescheduling alarms, and refreshing all 5 home-screen widgets — plus added Smart Link QR mode and a 1-tap **`⚡ Paste & Merge`** clipboard button on Android.

---

## v2.19 — Weather- & Season-Aware "Live Theme"
### Android & Web App (PWA)
- **Changed & Expanded (`Living Sky` → `Live Theme`):** Upgraded *Living Sky* into **Live Theme**, an adaptive atmosphere engine combining **real-time local weather**, **calendar seasons**, and **day/night sky phases** across the workspace and all 5 Android home-screen widgets:
  - **Live Weather Overrides:** Automatically shifts into soothing **Monsoon Rain** raindrops whenever it is actively raining/storming in your city, or **Live Snowfall** when snowing.
  - **All-Season Rotation:** Smoothly cycles through **Spring Blossoms** 🌸 (drifting sakura petals), **Summer Sun & Night Fireflies** ✨, **Monsoon Rain** 🌧️, **Autumn Study** 🍂 (drifting maple/amber leaves), and **Winter Snow** ❄️ across day and night palettes.
  - **Zero-GPS Conditional City Prompt:** Asks for your city name **only** when you choose **Live Theme** (checked quietly every 45 minutes via Open-Meteo HTTPS with zero location permissions and full offline season/clock fallback; all other themes never prompt or make weather requests).
- **Added (`Spring Blossom` Standalone Theme — 19 Total Themes):** Kept **Winter Noel**, **Monsoon Rain**, and **Autumn Study** as separate pinnable themes and added **Spring Blossom** 🌸 so any seasonal look can also be pinned permanently offline.

---

## v2.18 — Study Superpowers, Offline Phone↔Laptop Sync, Weekly Wrapped & Ambient Packs
### Android & Web App (PWA)
- **Added (1-Tap Smart Catch-Up Rescheduler):** Shift overdue & upcoming roadmap blocks forward cleanly (`⏭ Shift Schedule +1d`) or distribute missed blocks evenly across the next 3 days (`⚖ Spread Over 3d`) with automatic rolling 21-day Android alarm rescheduling.
- **Added (Course Expiry / Exam Pace Tracker):** Pin an exam or course access expiry deadline to any roadmap plan to display live countdown days and required daily block velocity (`Xd left · Y blocks/day needed`) across Today, Plans, and Plan Detail.
- **Added (1-Tap Spaced Repetition Queue):** Tap **`+Revise`** on completed tasks or **`🧠 +3d & +7d`** inside Task Detail to auto-schedule lightweight 15-minute recall check-ins 3 days and 7 days out.
- **Added (Gentle Interval Buzz & Pick-Up Discipline Stats):** Optional **`25m / 45m / 50m / 60m`** soft pulse inside Focus Mode without pausing the open-ended timer, plus **Pick-Up Discipline** tracking (*Longest Unbroken Stretch*, *Avg Pickups / Session*, and *% Zero-Pickup Deep Work*) in Stats.
- **Added (Phone ↔ Laptop 100% Offline Sync):** Universal **`.gtask` JSON bundle** export/import and **Quick-Beam QR / `GTASK1:` compressed sync codes** to move roadmaps, timestamped tasks, and streaks between Web and Android with zero cloud servers.
- **Added (Weekly "Study Wrapped" PNG Card):** 1-tap high-DPI (`1080×1350`) theme-synced weekly summary PNG exporter in Stats (Android `FileProvider` share sheet & Gallery save; Web PNG download).
- **Added (Seasonal Ambient Themes — 18 Total Themes):** Added **Monsoon Rain** 🌧️ (calm angled raindrops & slate-sky palette) and **Autumn Study** 🍂 (warm mahogany-amber palette & drifting leaves) alongside **Winter Noel**.

### Android Exclusive
- **Added (System Quick Settings Tile):** Native `FlipFocusTileService` (**"Flip to Focus"**) in the Android notification pull-down shade — tap once from any app to arm the face-down sensor and jump straight into the OLED Focus Dial.

---

## v2.17.1 (Patch) — Crisp Native-DPI & De-Cluttered Home-Screen Widgets
### Android
- **Fixed (Sharpness & Zero Stretching):** Replaced fixed `320px`/`480px` `fitXY` widget bitmaps with dynamic per-instance native-DPI rendering (`getAppWidgetOptions` × device display density + `onAppWidgetOptionsChanged` + `fitCenter`), eliminating upscaling blur and aspect-ratio oval distortion on `1080p`/`1440p` screens and live widget resizes.
- **Improved (Spacious De-Cluttered Layout):** Increased outer breathing room to `18–20dp`, switched to crisp `sans-serif-medium` / `sans-serif` bold typography hierarchy, replaced noisy nested boxes in the **Up Next Agenda** with clean hairline dividers, removed colliding per-bar top numbers in the **7-Day Rhythm Graph** in favor of clean capsule bars, made the **2×2 Focus Dial** CTA a compact floating pill, and made **35-Day Streak Heatmap** cells true `1:1` rounded squares.

### Web App (PWA)
- **Updated:** Synced release announcements, `version.json`, and Android APK download links to **`v2.17.1`**.

---

## v2.17 — 5 Distinct Theme-Synced Home-Screen Widgets
### Android
- **Redesigned & Expanded (3 → 5 Widgets):** Replaced the identical 3-line text cards with **5 distinct, interactive, high-DPI Canvas home-screen widgets** synced directly to your active GTask palette (including *Living Sky*, *Obsidian Gold*, *Cyber Neon*, and *Winter Noel* frosted snow-caps):
  1. **Focus Goal Dial (`2×2`):** Radial daily goal progress ring, live streak badge, and 1-tap `▶ Start Flip Focus` button that launches directly into an armed Flip-to-Focus session.
  2. **Study Rhythm Graph (`4×2`):** Interactive `⇄ Subjects` / `⇄ 7-Day Bars` toggle right on the widget switching between a 7-day vertical gradient bar graph (with dashed daily goal reference line & daily average) and horizontal multi-color top subject bars.
  3. **Up Next & Schedule Agenda (`4×3`):** Featured `UP NEXT` block with 1-tap Focus `▶` button, interactive circular checkboxes to mark tasks done directly from the home screen, `Today ⇄ Upcoming` mode switcher, and `＋` Quick-Add shortcut.
  4. **35-Day Streak Heatmap (`4×2`):** 5-week (`7×5`) GitHub-style daily consistency matrix, active & best streak counter, and current unlocked collector crest badge.
  5. **Active Study Roadmap (`4×2`):** Live course roadmap progress bar, `Day X of Y` pace pill, completion `%` badge, and next scheduled block with 1-tap Focus `▶` launch.
- **Added:** Automatic widget repainting whenever you switch GTask themes or app icons, log study sessions, complete tasks, or update active study plans, plus distinct Android 12+ widget picker previews.

### Web App (PWA)
- **Updated:** Synced release announcements, `version.json`, and Android APK download links to **`v2.17`**.

---

## v2.16.6 — Cross-Platform Live Update Feed
### Android & Web App
- **Added:** Shared live update manifest (`docs/version.json`) synced across both Android (`AppUpdater.fetchLiveAnnouncements` + `notifyNewAnnouncementIfUnseen`) and Web (`app.js`), so Android phones also receive status-bar notifications and Notification Corner cards for Web & ecosystem updates without requiring an unnecessary APK reinstall.

---

## v2.16.5 (Web Patch) — Winter Noel Card Snow-Caps & Sidebar Fix
### Web App (PWA)
- **Fixed:** Clipped Winter Noel `.arc-card` and `.swipe-card` snow-caps cleanly inside rounded card borders (`overflow: hidden`, matching Android's smooth scalloped top curve) so white corners never poke outside card edges.
- **Fixed:** Aligned `.christmas-forest-bg` and `#christmas-canvas` strictly to the workspace (`left: 272px` on desktop `>= 900px`; `bottom: 58px` on mobile `< 900px`) so pine trees and bottom snowdrifts never bleed over the left sidebar or APK card.
- **Added:** Automatic one-time Web upgrade announcement toast & browser alert (`announceWebUpgradeIfNeeded`) plus background 10-minute version polling.

---

## v2.16.4 — Automatic Push Update Alerts & Live Release Fix Notes
### Android & Web App
- **Added:** Android status-bar update notifications (`BigTextStyle`, checked on app launch and every 6 hours via `ReminderWorker`) listing what was fixed in each newly pushed release; tapping opens GTask directly into the Notification Corner bottom sheet.
- **Added:** Live **"What’s Fixed in This Update"** summary parsed directly from GitHub Releases inside the Notification Corner and **Settings → App Updates** on both Android and Web.

---

## v2.16.3 — Direct In-App Self-Updater Restored
### Android
- **Restored:** Direct in-app streaming APK download, live progress bar, SHA-256 signing certificate verification, and direct Android Package Installer launch (`REQUEST_INSTALL_PACKAGES`), while keeping `BIND_NOTIFICATION_LISTENER_SERVICE` removed so Play Protect Enhanced Fraud Protection does not block sideloading.

---

## v2.16.2 — Auto-Scheduled Roadmap Timestamp Alarms
### Android & Web App
- **Added:** Automatic timestamp parsing on roadmap imports — tasks starting with `[10:15am-1:00pm]` or `[3:30pm-6:30pm]` automatically extract real start times (`10:15` / `15:30`), real planned durations (`165m` / `180m`), enable task alarms, and schedule rolling 21-day Android exact alarms & Web alarm rings.
- **Added:** `-1d / Today / +1d` quick start-date controls on Step 3 of Android's New Plan Wizard.

---

## v2.16 & v2.16.1 — Dedicated Release Signing & Smooth Sideloading
### Android
- **Changed:** Switched release APK signing from the generic debug key to a dedicated 4,096-bit RSA release certificate (`CN=BibhasMahata, O=GTask`, kept outside Git).
- **Removed:** Removed `GTaskMediaListenerService` (`BIND_NOTIFICATION_LISTENER_SERVICE`) so Google Play Protect Enhanced Fraud Protection does not block sideloaded installs; music controls & 30–40% volume capping continue operating directly via `AudioManager`.

---

## v2.15.1 (Patch) — Android Flip-to-Focus Sensor Fix
### Android
- **Fixed:** `FaceDownDetector` no longer gets blocked by `TYPE_PROXIMITY` staying "far" on raised phone cases, dark desks, or virtual/under-display proximity sensors.
- **Changed:** Switched orientation detection to `TYPE_GRAVITY` / low-pass-filtered `TYPE_ACCELEROMETER` (`SENSOR_DELAY_UI`) with clean hysteresis (`az < -6.8` face-down, `az > -3.5` face-up) and 350ms settle debounce.
- **Fixed:** Started the flip sensor immediately inside `FocusSessionManager.armSession()`, added `ServiceCompat.startForeground(..., FOREGROUND_SERVICE_TYPE_SPECIAL_USE)` + `PARTIAL_WAKE_LOCK` in `FocusSessionService`, and computed elapsed focus time using `SystemClock.elapsedRealtime()`.

---

## v2.15 — Updates Notification Corner
### Android
- **Added:** Top-right **Updates Notification Corner** (`🔔` bell button + pulsing unread badge) right next to Settings across **Today**, **Plans**, **Focus**, and **Stats**.
- **Added:** **What’s New** bottom sheet (`UpdatesNotificationBottomSheet`) with `All / New / Fixes / Security` filter chips, persistent read/unread tracking (`seen_update_ids` in `ArcPreferences`), **Mark all read**, and a direct **Full Changelog ↗** link.
- **Added:** Silent background GitHub Releases check that displays an inline **Update available** banner with live download progress and 1-tap in-place APK installation (SHA-256 cert pinned, preserves 100% of local data).

### Web App (PWA)
- **Added:** Top-right **Updates Notification Corner** (`🔔` bell button + pulsing unread badge) next to Settings across all main tabs, opening a frosted glass **What’s New** popover.
- **Added:** Category filters (`All / New / Fixes / Security`), tap-to-read + **Mark all read** persisted in `localStorage` (`gtask_pwa_state_v4`), `Escape`/click-outside dismissal, and a live GitHub Releases check with a 1-tap in-place **Update now** banner.

---

## v2.14 — Natural Multi-Tiered Pine Forest & Proper Placement
### Android
- **Changed:** Replaced plain triangle trees with 2 depth layers of **natural multi-tiered evergreen pine silhouettes** (scalloped drooping boughs, trunks, light snow dusting, misty hills, and twinkling fairy lights) in `ChristmasForestBackdrop`.
- **Fixed:** Placed the pine forest backdrop strictly **behind** screen cards and **above** the 4 bottom navigation icons (`Today · Plans · Focus · Stats`) so it never overlaps navigation controls.

### Web App (PWA)
- **Fixed:** Moved the **Winter Noel** pine forest backdrop into a dedicated `#christmas-forest-bg` layer behind the workspace so the natural multi-tiered evergreen pines are clearly visible (and sit cleanly above the mobile tabbar).
- **Changed:** Upgraded the sculpted settled snow-drift caps on `.arc-card` edges with frosted glass depth.

---

## v2.13 — Winter Noel Visual Polish
### Android & Web App
- **Added:** Layered evergreen **Christmas pine tree silhouettes** with warm golden star tips & twinkling ornaments along the winter night background horizon.
- **Added:** Sculpted **settled snow-drift caps** along the top edges of every card box when **Winter Noel** is active.

---

## v2.12 — Winter Noel Christmas Theme
### Android & Web App
- **Added:** **Winter Noel** seasonal Christmas theme (cozy pine-midnight palette with warm cranberry-crimson & candlelight gold accents).
- **Added:** Constant gentle **falling snowflakes** with wind sway and soft **settled snowdrifts** along the bottom edge (plus subtle frosted snow-caps on cards in the Web App).
- **Added:** **Rare Midnight Santa Flyby** — only between `23:00–02:59` local time with a rare ~4% per-minute chance and 45-minute cooldown, Santa's sleigh & reindeer (with a tiny glowing red Rudolph nose and golden stardust trail) glide across the sky.

---

## v2.11
### Android
- **Added:** Live **MediaSession** integration (`GTaskMediaListenerService`) to display the real currently playing **song title, artist, and album cover art** on the Focus Music Island (works with Spotify, YouTube Music, Apple Music, and any media player).
- **Fixed:** Pause & Resume inversion bug on the Focus Music Pill — now polls real `MediaController` / `AudioManager.isMusicActive` state and sends explicit `play()` / `pause()` commands instead of blind toggle keys.
- **Changed:** Synced version across Gradle (`versionCode = 13`, `versionName = "2.11"`), README, and release metadata.

### Web App (PWA)
- **Added:** **Draggable Focus Music Island** — drag the floating pill anywhere on screen (mouse or touch, clamped inside viewport).
- **Added:** **Minimize / Expand (`−` / `⤢`)** mode collapsing the island into a sleek mini-pill (spinning cover art + play/pause).
- **Added:** Instant YouTube `oEmbed` metadata lookup so the real song title, artist, and cover thumbnail load immediately on the island.
- **Fixed:** Sidebar Android download card now dynamically displays the true current version (`v2.11`) instead of stale `v2.3`.
- **Changed:** Removed `"OLED"` wording from the Web Focus button (`Ready – enter Focus Dial`).
- **Removed:** Removed the non-functional Web audio volume cap controls (native `30–40%` volume capping remains exclusive to the Android app via `AudioManager`).

---

## v2.10
### Android
- **Fixed:** Declared Android 11+ `<queries>` for `com.spotify.music`, `com.spotify.lite`, `com.google.android.apps.youtube.music`, and `com.google.android.youtube` so Spotify and YouTube Music are detected and launched reliably.

### Web App (PWA)
- **Fixed:** Built the YouTube embed `<iframe>` with `allow="autoplay; encrypted-media"` before load, switched Service Worker fetches to `cache: 'no-cache'`, and cache-busted `app.js` / `styles.css` so updates load immediately.
- **Fixed:** Prevented redundant re-renders from re-triggering the island pop-in animation when pausing/resuming; added broken thumbnail fallback.
- **Changed:** Compacted the Dynamic Island pill dimensions (`300px` max width, `38px` circular art).

---

## v2.9
### Android
- **Added:** Native **30% / 35% / 40% Music Volume Cap** via `AudioManager` during Focus Mode, with automatic clamping of accidental volume bumps and automatic volume restoration when Focus ends.
- **Added:** Frosted-glass **Dynamic Island Focus Music Pill** with animated glowing wave ribbons and Spotify / YT Music quick-launch buttons.

### Web App (PWA)
- **Added:** Floating **Dynamic Island Music Pill** supporting YouTube / YouTube Music links plus 3 built-in offline **Focus Soundscapes** (*Warm Brown Noise*, *Midnight Rain*, *Velvet Lo-Fi Drone*).

---

## v2.8 — Security Hardening Update
### Android
- **Added:** Cryptographic **APK SHA-256 signing certificate pinning**, package ID check (`com.arc.app`), anti-downgrade `versionCode` check, and 50 MB hard cap in `AppUpdater`.
- **Added:** **Tapjacking / screen-overlay defense** (`filterTouchesWhenObscured = true`) on `MainActivity`.
- **Added:** Release logcat stripping (`Log.v/d/i`) via R8 and automatic stale update APK cleanup on startup.
- **Fixed:** Hardened SSRF & URL checks to block embedded credentials (`user:pass@host`), CGNAT, multicast, and IPv6 ULA ranges.

### Web App (PWA)
- **Added:** Strict JSON backup import sanitization with prototype-pollution reviver (`__proto__`, `constructor`, `prototype`) and field allowlists.
- **Added:** Tightened Content Security Policy (`object-src 'none'`, `base-uri 'none'`, `form-action 'none'`, `upgrade-insecure-requests`).

---

## v2.7 — In-App Self-Updater
### Android
- **Added:** **Settings → App Updates** — checks GitHub Releases over HTTPS, downloads the signed APK with live progress inside GTask, and launches Android's in-place updater via scoped `FileProvider` (preserving all local data).

### Web App (PWA)
- **Added:** **Settings → Check & Update Web App** — refreshes the Service Worker (`SKIP_WAITING`) and clears only HTTP asset caches while preserving `localStorage` and `IndexedDB`.

---

## v2.6 — 4 New Streak Icons & Exclusive Themes
### Android & Web
- **Added:** 4 new Nano Banana streak-unlockable app icons paired with 4 exclusive themes:
  - **150 Days (5 Months):** **Crimson Ember** icon + theme
  - **180 Days (6 Months):** **Solstice Gold** icon + theme
  - **270 Days (9 Months):** **Aurora Prism** icon + theme
  - **365 Days (1 Year):** **Eternal Diamond** icon + theme
- **Added:** Tappable reward previews on every milestone badge even while locked.

---

## v2.5
### Android & Web
- **Added:** Tappable 3-month (`90-day`) badge reward preview showing the **Living Sky Horizon** logo before unlocking.
- **Added:** Synthesized PC/desktop **vibration buzz sound** via Web Audio API when Focus starts (1 buzz) or pauses (2 buzzes).
- **Fixed:** Switched Web Service Worker to network-first and cleared legacy `v1/v2/v3` demo streak caches.

---

## v2.4 — New Brand Logos & Dynamic Launcher Switching
### Android & Web
- **Added:** New default **Obsidian OLED Focus Ring** app logo across Android adaptive icons (`mipmap-*dpi`) and Web PWA icons.
- **Added:** **Living Sky Horizon** alternate app logo unlocked at a 90-day (3-month) streak with dynamic Android `<activity-alias>` switching.

---

## v2.3
### Android
- **Added:** Real home-screen widget previews (`previewLayout` + `previewImage`) for all 3 widgets (*Study Time*, *Subjects*, *Today & Upcoming*).
- **Fixed:** Compose `BackHandler` navigation so Android's Back button returns cleanly through screens instead of exiting immediately.
- **Fixed:** `Settings` `"Active"` pill text wrapping and permanent transactional `clearAllLocalData()` wiping all 9 Room tables and legacy DBs.

---

## v2.2 — Clean Slate Release
### Android & Web
- **Removed:** Removed all pre-seeded sample AI/ML/Algorithms/Linear Algebra tasks, plans, and demo streaks from both Android (`gtask_v3.db`) and Web PWA.

---

## v2.1
### Android
- **Fixed:** Launch crash (`ServiceConfigurationError` on `Dispatchers.Main`) caused by R8 stripping `AndroidDispatcherFactory.<init>()`, clamped night star alpha, and enabled APK Signature Schemes v2 + v3.

---

## v2.0 — Initial Public Release
### Android & Web
- **Added:** Complete offline-first study planner, open-ended face-down Focus tracker, 11 live themes (including time-adaptive *Living Sky*), 9 collectible streak medallions with holographic shareable passes, local `.docx`/`.md`/`.txt`/`.pdf` roadmap parser, Android Keystore AES-256-GCM API key vault, and matching responsive Web PWA on GitHub Pages.
