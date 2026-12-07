# GTask — Calm Study Planner, Focus Tracker & Streak Collector

[![Latest Release](https://img.shields.io/github/v/release/BibhasMahata/GTask?color=F59E0B&label=Latest%20APK)](https://github.com/BibhasMahata/GTask/releases/latest)
[![Live Web App](https://img.shields.io/badge/Web%20App-Live%20PWA-38BDF8?logo=googlechrome&logoColor=white)](https://bibhasmahata.github.io/GTask/)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20%7C%20Web%20PWA-10B981)](https://github.com/BibhasMahata/GTask/releases/latest)
[![Changelog](https://img.shields.io/badge/Updates-CHANGELOG.md-A855F7)](./CHANGELOG.md)

**GTask (`v2.14`)** is a calm, offline-first, security-hardened study planner and open-ended Focus tracker built in **Jetpack Compose (Android)** with a matching **responsive offline-first Web App (PWA)**.

> **Try it instantly in your browser:** https://bibhasmahata.github.io/GTask/  
> **Download Android APK (`v2.14`):** https://github.com/BibhasMahata/GTask/releases/latest  
> **Full Version History (Android & Web):** [CHANGELOG.md](./CHANGELOG.md)

---

## Highlights

- **Open-Ended Face-Down Focus Mode:** Lay your phone face-down to start tracking deep work with physical vibration haptics (1 buzz start, 2 buzzes pause) and optional Do Not Disturb. On PC/Web, press Spacebar with synthesized tactile buzz feedback.
- **Dynamic Island Focus Music Player:**
  - **Android:** Native **30% / 35% / 40% Music Volume Cap** via `AudioManager` (automatically restores your original volume after Focus), quick-launch for **Spotify** & **YouTube Music**, plus live song title, artist, album cover art, and accurate Play/Pause sync via `MediaSessionManager`.
  - **Web App:** Floating **draggable & minimizable** glass music island with live YouTube / YouTube Music cover art & marquee title, animated glowing wave ribbons, plus 3 offline Focus Soundscapes (*Warm Brown Noise*, *Midnight Rain*, *Velvet Lo-Fi Drone*).
- **16 Live Themes & 6 Dynamic App Icons:**
  - 12 built-in themes (including time-adaptive **Living Sky** and seasonal **Winter Noel** Christmas theme with falling snow, settling snowdrifts, and a rare midnight Santa flyby) + **4 exclusive streak-unlock themes** (*Crimson Ember* at 150d, *Solstice Gold* at 180d, *Aurora Prism* at 270d, *Eternal Diamond* at 365d).
  - Default **Obsidian OLED** logo + 5 unlockable alternate app icons (starting with **Living Sky Horizon** at 90 days) with live Android launcher icon switching and tappable reward previews even while locked.
- **Offline Study Roadmaps:** Import `.docx`, `.pdf`, `.md`, or `.txt` syllabi 100% locally on-device into structured Months, Weeks, Days, Goals, and Self-Checks.
- **In-Place Self-Updater (Zero Data Loss):** Update directly from **Settings → App Updates** on Android or **Settings → Check & Update Web App** on Web while keeping all tasks, study plans, streaks, themes, and encrypted keys intact.
- **3 Home-Screen Widgets (Android):** *Study Time*, *Subjects*, and *Today & Upcoming* with live widget picker previews.

---

## Security & Privacy Architecture

| Protection | Android App | Web App (PWA) |
|---|---|---|
| **Storage** | 100% local Room DB (`allowBackup="false"`) | 100% local `localStorage` + `IndexedDB` |
| **Secret Encryption** | Android Keystore **AES-256-GCM** | Web Crypto **AES-256-GCM** (non-extractable) |
| **Update Integrity** | **SHA-256 APK signing cert pinning** + anti-downgrade + 50 MB cap | Network-first SW + asset-only cache refresh |
| **UI / XSS Defense** | `filterTouchesWhenObscured` tapjacking guard + optional `FLAG_SECURE` | Strict CSP (`object-src 'none'`, `base-uri 'none'`) + prototype-pollution guard |
| **Network & Imports** | HTTPS-only, SSRF/IPv6/CGNAT/credential blocking, Zip-bomb & XXE limits | HTTPS-only AI endpoints, strict JSON backup schema allowlist |

---

## Recent Updates

See [CHANGELOG.md](./CHANGELOG.md) for the complete version-by-version breakdown of what was added, fixed, and removed across both Android and Web.
