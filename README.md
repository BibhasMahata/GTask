<p align="center">
  <img src="./docs/assets/icon-oled-192.png" alt="GTask Logo" width="96" height="96" />
</p>

<h1 align="center">GTask — Calm Study Planner, Focus Tracker &amp; Streak Collector</h1>

<p align="center">
  <strong>Offline-first. Zero ads. Zero accounts. Privacy-hardened.</strong><br/>
  Built natively in Jetpack Compose for Android with a matching responsive offline-first Web App (PWA).
</p>

<p align="center">
  <a href="https://github.com/BibhasMahata/GTask/releases/latest"><img src="https://img.shields.io/github/v/release/BibhasMahata/GTask?color=F59E0B&label=Android%20APK" alt="Latest APK" /></a>
  <a href="https://bibhasmahata.github.io/GTask/"><img src="https://img.shields.io/badge/Web%20App-Try%20Live%20PWA-38BDF8?logo=googlechrome&logoColor=white" alt="Live Web App" /></a>
  <a href="./CHANGELOG.md"><img src="https://img.shields.io/badge/Updates-CHANGELOG.md-A855F7" alt="Changelog" /></a>
  <img src="https://img.shields.io/badge/Privacy-100%25%20Offline%20%7C%20No%20Trackers-10B981" alt="Privacy" />
</p>

<p align="center">
  <a href="https://bibhasmahata.github.io/GTask/"><strong>Launch Web App ↗</strong></a> &nbsp;·&nbsp;
  <a href="https://github.com/BibhasMahata/GTask/releases/latest"><strong>Download Android APK (v2.22) ↓</strong></a> &nbsp;·&nbsp;
  <a href="https://bibhasmahata.github.io/GTask/privacy.html"><strong>Privacy Policy</strong></a> &nbsp;·&nbsp;
  <a href="./CHANGELOG.md"><strong>Read Full Changelog</strong></a>
</p>

---

## Why GTask?

Most study timers trap you behind subscriptions, noisy gamification, or cloud accounts that track your habits. **GTask (`v2.22`)** is built for deep, quiet work:

- **Calm, Self-Explanatory UI & Built-In `? Guide`:** Clean, clutter-free layout across Android and Web with plain-English labels, unified course & progress dashboards, tabbed Focus companion tools, a 5-category Settings hub, and a **`? Guide`** pill in every screen header explaining what every tool does.

- **Flip to Focus (No Countdown Stress):** Lay your phone face-down and GTask starts counting up automatically — 1 vibration buzz to start, 2 buzzes when you pick it up to pause, with optional Do Not Disturb. On PC/Web, tap Spacebar with synthesized tactile buzz feedback.
- **Dynamic Island Focus Music Player:**
  - **Android:** Native **30% / 35% / 40% Music Volume Cap** via `AudioManager` while Focus Mode is active (auto-restores your original volume when done), quick-launch for **Spotify** & **YouTube Music**, and hardware-synced Play/Pause/Prev/Next transport controls with zero notification-listener permissions (Play-Protect-clean sideloading).
  - **Web App:** Sleek floating **draggable & minimizable** glass music island with YouTube / YouTube Music cover art & marquee title, animated glowing wave ribbons, plus **3 offline Focus Soundscapes** (*Warm Brown Noise*, *Midnight Rain*, *Velvet Lo-Fi Drone*).
- **21 Themes (Featuring Weather- & Season-Aware "Live Theme" + Okabe-Ito Color-Blind Safe Palettes):**
  - **Live Theme** (evolved from *Living Sky*) blends **real-time local weather** (type your city once — zero GPS permission, asked **only** when selecting *Live Theme*), **calendar seasons** (*Spring Blossoms 🌸*, *Summer Sun & Night Fireflies ✨*, *Monsoon Rain 🌧️*, *Autumn Leaves 🍂*, *Winter Snow ❄️*), and **6 day/night sky phases** across both the app and Android home-screen widgets!
  - **Pinnable Seasonal & Accessibility Themes:** Pin **Spring Blossom**, **Monsoon Rain**, **Autumn Study**, or **Winter Noel** permanently anytime (100% offline, zero weather requests), or enable **Okabe Daylight** / **Okabe Midnight** color-blind-safe high-contrast themes (with non-color `· / • / ✦` heatmap intensity markers, **100% / 115% / 130% Display Text Size**, and **Reduce Motion**).
  - Plus **4 exclusive streak-unlock themes** (*Crimson Ember*, *Solstice Gold*, *Aurora Prism*, *Eternal Diamond*).
- **Study Superpowers (Course Lecture Forecast, Morning Ritual, Routine Auto-Scheduler, Doubts Inbox & Distraction Log):**
  - **Lecture-Level Course Progress & Expiry Forecast:** Tick `"Lecture 15 of 92"` right on Plans or Today and see a live completion date & days-ahead buffer against your course access expiry date.
  - **2-Minute Morning Planning Ritual & Routine-Aware Auto-Scheduler:** Save fixed daily life blocks once (*Sleep*, *Meals*, *Night Writing*, *YouTube Recording/Editing*) and let GTask auto-fit study & carryover tasks strictly into open study windows — never scheduling over sleep or real life.
  - **Post-Focus Reflection Notes & Doubts Inbox:** Capture what you covered right after finishing a Focus session, park tricky questions in your **Doubts Inbox**, and turn any doubt into a 25-minute Today task in 1 tap.
  - **1-Tap Distraction Log & Peak-Hour Trigger Insights:** Log distractions (*Phone / Social*, *Noise*, *Fatigue*, *Mind wandered*) in 1 tap inside the OLED Focus Dial without breaking your timer, and uncover your worst vulnerability windows & focus purity % in **Stats**.
  - **1-Tap Smart Catch-Up, Spaced Repetition (`+3d & +7d`) & 5.5s Undo Everywhere:** Shift missed study days forward (`+1d`), spread overdue blocks evenly over 3 days, queue 15-minute spaced recall blocks, or instantly revert any delete/bulk reschedule via the 5.5-second **`Undo`** toast/snackbar (or **`Ctrl+Z`** on Web).
- **Streak Freeze Shields (`🛡️`), Smart Habit Nudges & Quick Actions (`Ctrl+K`):**
  - **Streak Freeze Shields:** Earn `1` shield automatically every `7` real active study days (hold up to `3`) to bridge 1-day real-life slips without adding fake hours to study stats, with cyan shield outlines on the 35-day heatmap.
  - **Smart Habit-Learned Study Nudges & Quiet Hours:** Learns your median focus start time over the last 14 days to nudge you 5 minutes early, while staying **100% silent** during enabled *Sleep* & *Work/Creator* routine blocks.
  - **Home-Screen App Shortcuts & `Ctrl+K` Quick Launcher:** Long-press any GTask Android launcher icon (across all 6 streak icons) or installed PWA icon for 1-tap *Start Focus*, *Add Task*, *Morning Ritual*, and *Today's Tasks* shortcuts — plus an in-app **`⚡ Quick`** command sheet and a **30-Second Interactive Feature Tour**.
- **Phone ↔ Laptop Offline Sync, Study Buddies (`GBUDDY1:`), 9:16 Story Cards & Study Report PDF:**
  - **Phone ↔ Laptop Offline Sync:** Transfer full roadmaps, timestamped tasks, and streaks between Android and Web via universal **`.gtask` bundles** or **2-way Quick-Beam QR codes** (100% offline pure-JS & Kotlin QR matrix generators + 1-tap phone camera `gtask://beam` handoff + Web webcam/image QR scanner, zero servers).
  - **Offline Study Buddy via QR (`GBUDDY1:`):** Swap **only** your nickname, streak, crest, and weekly focus hours with friends offline (`gtask://buddy` & `#buddy=` Smart Links — zero tasks, notes, doubts, or cloud server).
  - **Shareable 9:16 Story Cards, Weekly Wrapped & Study Report PDF:** Export Instagram-story-sized (`1080×1920`) **"Day X of [Course/Subject]"** cards, high-DPI **Weekly "Study Wrapped" PNGs**, and formal multi-section vector **Study Accountability Report PDFs** for parents, mentors, or accountability partners.
  - **Zero-Telemetry Local Diagnostics & Store Readiness:** Inspect the 40-entry local diagnostic ring buffer anytime and share sanitized reports via **Report a Bug**, backed by JUnit + Python/Web automated test suites, Fastlane / F-Droid metadata ([`fastlane/`](./fastlane/)), and a hosted [Privacy Policy](./PRIVACY_POLICY.md).
- **Local Syllabus & Roadmap Importer:** Drop in a `.docx`, `.pdf`, `.md`, or `.txt` study roadmap and parse it 100% on-device into structured Months, Weeks, Days, Goals, and Self-Checks.
- **In-Place Self-Updater & Updates Notification Corner (Zero Data Loss):** Tap the top-right **🔔 Bell** corner on Android or Web anytime to browse categorized release highlights (*New · Fixes · Security*), track unread updates, and trigger 1-tap in-place updates (verified with SHA-256 signing certificate pinning on Android) while keeping all your tasks, plans, streaks, themes, and encrypted keys intact.

---

## 6 Custom App Icons & Streak Rewards

Every major milestone unlocks new collector passes, app icons, and exclusive themes — and you can tap any locked badge in **Streak & Badges** to preview its reward before unlocking!

| Default (`0d`) | 3 Months (`90d`) | 5 Months (`150d`) | 6 Months (`180d`) | 9 Months (`270d`) | 1 Year (`365d`) |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="./docs/assets/icon-oled-192.png" width="56" /> | <img src="./docs/assets/icon-sky-192.png" width="56" /> | <img src="./docs/assets/icon-crimson-192.png" width="56" /> | <img src="./docs/assets/icon-solstice-192.png" width="56" /> | <img src="./docs/assets/icon-aurora-192.png" width="56" /> | <img src="./docs/assets/icon-eternal-192.png" width="56" /> |
| **Obsidian OLED** | **Living Sky** | **Crimson Ember** *(+Theme)* | **Solstice Gold** *(+Theme)* | **Aurora Prism** *(+Theme)* | **Eternal Diamond** *(+Theme)* |

---

## Android vs. Web App Feature Matrix

| Feature | Android App (`com.arc.app`) | Web App (PWA) |
|---|---|---|
| Tasks, Plans, Roadmaps & Stats | Room SQLite (`gtask_v3.db`) | `localStorage` + JSON Backup |
| Face-Down Focus Tracker | Hardware accelerometer + proximity + DND | Spacebar / button + synthesized PC buzz |
| Focus Music Island | Hardware-synced Play/Pause/Skip, Spotify / YT Music quick-launch & **30–40% volume cap** | Draggable & minimizable island + YouTube & 3 offline soundscapes |
| Themes & Accessibility | **21 themes** (incl. **Live Theme** & **Okabe-Ito Color-Blind Safe ♿**), `100%/115%/130%` text scale, Reduce Motion, TalkBack + 6 launcher icons | **21 themes** (incl. **Live Theme** & **Okabe-Ito Color-Blind Safe ♿**), `100%/115%/130%` text scale, Reduce Motion, ARIA/focus rings + live favicon switching |
| Sync, Buddies, Stories & PDF | `.gtask` + Quick-Beam QR (`gtask://beam`), **Study Buddy QR (`gtask://buddy`)**, **9:16 Story PNG**, Weekly Wrapped & **Vector Study Report PDF** | `.gtask` + Quick-Beam QR & Scanner, **Study Buddy QR (`#buddy=`)**, **9:16 Story PNG**, Weekly Wrapped & **Pure-JS Vector Study Report PDF** |
| Quick Settings, Shortcuts & Undo | System **Flip to Focus** Tile, **4 Home-Screen App Shortcuts**, **`⚡` Quick Launcher**, **5.5s Undo Snackbar** & Gentle Interval Buzz | **4 PWA App Shortcuts**, **`Ctrl+K` Quick Launcher**, **`Ctrl+Z` / 5.5s Undo Toast** & Spacebar PC buzz |
| Home-Screen Widgets | **5 interactive theme-synced widgets** (*Focus Goal Dial*, *7-Day Rhythm Bar Graph*, *Up Next Agenda*, *35-Day Streak Heatmap*, *Active Study Roadmap*) | Installable Desktop & Mobile PWA |
| In-App Updates & What's New | **🔔 Notification Corner** + **Settings → App Updates** (in-place, keeps all data) | **🔔 Notification Corner** + **Settings → Check & Update Web App** (keeps all data) |

---

## Security & Privacy Architecture

| Layer | Android Hardening | Web PWA Hardening |
|---|---|---|
| **Local-Only Data** | `allowBackup="false"`, zero cloud sync, permanent transactional wipe | 100% local storage, zero analytics or third-party trackers |
| **Secret Storage** | Android Keystore **AES-256-GCM** (random 12-byte IV) | Non-extractable IndexedDB Web Crypto **AES-256-GCM** |
| **Update Security** | **SHA-256 APK cert pinning**, package ID match, anti-downgrade, 50 MB cap | Network-first SW (`no-cache`), clears HTTP assets only |
| **UI & Injection Defense** | `filterTouchesWhenObscured` tapjacking guard + optional `FLAG_SECURE` | Strict CSP (`object-src 'none'`, `base-uri 'none'`) + prototype-pollution guard |
| **Network & Imports** | HTTPS-only, SSRF/IPv6/CGNAT/credential blocking, Zip-bomb & XXE limits | HTTPS-only AI endpoints, strict JSON backup schema allowlist |

---

## Getting Started

- **Web App (No Install Required):** Open [bibhasmahata.github.io/GTask](https://bibhasmahata.github.io/GTask/) — works offline after first load and can be installed as a PWA on Windows, macOS, Linux, iOS, or Android.
- **Android App (Android 8.0+):** Download the latest signed release APK from [GitHub Releases](https://github.com/BibhasMahata/GTask/releases/latest). Starting with **`v2.16`**, release APKs are signed with a dedicated release certificate (`BibhasMahata`) instead of the generic debug key, and `v2.16.1+` removes invasive notification-listener / self-installer permissions so sideloading installs cleanly (uninstall any older `v2.15.x` build once before installing).
- **Build & Run Automated Tests from Source:**
  ```bash
  python tests/gtask_automated_tests.py
  ./gradlew :app:testDebugUnitTest :app:assembleRelease
  ```

---

## Version History

See **[CHANGELOG.md](./CHANGELOG.md)** for the full release-by-release log of everything added, fixed, and removed across both Android and Web from `v2.0` to `v2.22`.
