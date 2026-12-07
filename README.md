<div align="center">

# GTask

**A calm, offline-first Android study planner, open-ended face-down Focus tracker, and streak collector — engineered for deep work without the clutter.**

[![Launch Web App](https://img.shields.io/badge/Launch_Web_App-Live_PWA-2F6B4F?style=for-the-badge&logo=googlechrome&logoColor=white)](https://bibhasmahata.github.io/GTask/)
[![Download v2.1 APK](https://img.shields.io/badge/Download-GTask_v2.1_(4.29_MB)-C2562F?style=for-the-badge&logo=android&logoColor=white)](https://github.com/BibhasMahata/GTask/releases/tag/v2.1)
[![Platform](https://img.shields.io/badge/Android_8.0%2B_%7C_Web_PWA-3E7C59?style=for-the-badge)](https://bibhasmahata.github.io/GTask/)
[![Security](https://img.shields.io/badge/Keystore-AES--256--GCM-1E253D?style=for-the-badge)](https://github.com/BibhasMahata/GTask#security--privacy-first)

</div>

---

## Why GTask?

Most productivity apps drown you in feeds, subscriptions, and rigid countdown timers. **GTask** strips away the noise and gives you four focused spaces — **Today**, **Plans**, **Focus**, and **Stats** — wrapped in an adaptive interface that breathes with your day and keeps all your data strictly on your device.

> **[Get the latest release (`GTask-v2.1-release.apk` · 4.29 MB) ›](https://github.com/BibhasMahata/GTask/releases/tag/v2.1)**

---

## What Makes It Different

### 1. Face-Down Focus with Physical Flip Haptics
No forced 25-minute countdowns. Enter what you are working on (or tap a task from Today), set your phone **face-down**, and work as long as you want:
- **1 crisp buzz** when placed face-down — tracking starts (or resumes) and optional Do Not Disturb engages.
- **2 distinct buzzes** when picked face-up — tracking pauses so you can check how long you worked.
- **Full-Height OLED Ambient Dial** — a distraction-free dark dial synced to your active theme with `HH : MM : SS` elapsed readout and glowing sweep arc.

### 2. Offline Study Roadmap Importer
Turn raw syllabi and study schedules into daily scheduled tasks in three steps (**Choose → Check → Start**):
- Imports `.docx`, `.pdf`, `.md`, and `.txt` files—or pasted outlines—completely **offline** on-device.
- Organizes roadmaps into expandable **Months, Weeks, Days, Goals, Self-Checks, and Learning Links**.
- Respects **One task per day** and **Keep Sundays free** scheduling rules.
- Optional **HTTPS-only AI Cleanup** if you want to supply your own endpoint and API key.

### 3. Living Sky & 11 Adaptive Themes
- **Living Sky** automatically transitions across **6 time-of-day palettes** (*Midnight, Dawn, Morning, Afternoon, Evening, Night*) paired with a live animated sun/moon header icon.
- **10 more curated themes** ready to switch in one tap: *Warm Paper*, *Warm Paper Auto*, *Espresso Ink*, *Sage Linen*, *Sky Frost*, *Sakura Cream*, *Midnight Indigo*, *Obsidian Gold*, *Cyber Neon*, and *Synthwave Pulse*.

### 4. Tactile Progress, Stats & Day Breakdown
- **Animated Waveform Progress Bars** and **confetti paper-pop bursts** when you complete tasks, goals, or self-checks.
- **Tappable 7-Day Bar Chart** that opens a full **Day Breakdown** screen with an interactive **6 AM–11 PM hourly bar graph**, subject split, and timestamped session log.
- **Swipeable Analytics Card**: slide seamlessly between your theme-synced **5-Week Activity Heatmap** and an ever-growing **Monthly Comparison Curved Line Graph**.

### 5. Swipeable Holographic Collector Pass & 9 Crests
Every unbroken day builds toward **9 living timepiece medallions** (*Spark Keeper · 7d*, *Steady Flame · 14d*, *Iron Habit · 28d*, *Deep Forge · 60d*, *Quarter Master · 90d*, *Blaze Runner · 150d*, *Solstice Crown · 180d*, *Aurora Sentinel · 270d*, and *Eternal Sun · 365d*).
- Swipe through a **3-card Holographic Collector Pass** (*Focus*, *Rhythm*, and *Mastery* editions).
- Save crisp PNG passes to `Pictures/GTask` or share directly to Instagram, WhatsApp, X, LinkedIn, or Snapchat with customizable *Hype / Chill / Minimal* captions.

### 6. Reliable Alarms & Home Screen Widgets
- **Full-Screen Task Alarms** with custom system ringtone picker, snooze, and one-tap **Start Focus Now**.
- **3 Home Screen Widgets**: *Study Time*, *Subjects (7d)*, and *Today & Upcoming*.

---

## Security & Privacy First

GTask is built offline-first with defense-in-depth across storage, networking, and document parsing:

| Protection | Implementation |
| :--- | :--- |
| **Encrypted Secrets** | Optional AI API keys are encrypted with **Android Keystore AES-256-GCM** (unique 12-byte IV per write). |
| **Zero Cloud Leakage** | `allowBackup="false"`, strict `backup_rules.xml` & `data_extraction_rules.xml`, and zero analytics SDKs. |
| **Transport Hardening** | `usesCleartextTraffic="false"` and HTTPS-only `network_security_config.xml`. |
| **SSRF Protection** | AI endpoints validate `https://`, block redirects, and reject `localhost` / private / loopback IPs. |
| **Safe Document Parsers** | Bounded streams (`15 MB` file / `10 MB` XML / `300` PDF pages), max 200 ZIP entries, and XXE/DTD disabled. |
| **Screen & Lock Privacy** | Optional `FLAG_SECURE` (hides app in Recents & blocks screenshots) and lock-screen notification redaction. |
| **Lean Release Binary** | R8 code shrinking + resource shrinking (`isDebuggable="false"`), producing a **4.29 MB** release APK. |

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (`compose-bom:2026.02.01`), Material 3
- **Persistence:** Parameterized `SQLiteOpenHelper` + reactive Kotlin `StateFlow`
- **Background & Sensors:** Accelerometer + Proximity face-down detector, Foreground Services, `WorkManager`, `AlarmManager`
- **Document Parsing:** Hardened `ZipInputStream` + SAX XML (`.docx`) and `pdfbox-android` (`.pdf`)

---

## Install or Build

### Quick Install
1. Download **`GTask-v2.1-release.apk`** from [**Releases**](https://github.com/BibhasMahata/GTask/releases/tag/v2.1).
2. Open the APK on your Android 8.0+ phone and allow installation from your browser/files app.

### Build From Source
```bash
git clone https://github.com/BibhasMahata/GTask.git
cd GTask
# Ensure sdk.dir is set in local.properties (or ANDROID_HOME is exported)
gradle assembleRelease
```
