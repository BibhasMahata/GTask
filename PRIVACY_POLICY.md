# GTask Privacy Policy

**Effective Date:** December 23, 2026  
**Hosted Web Copy:** `https://bibhasmahata.github.io/GTask/privacy.html`  
**Application:** GTask (`com.arc.app` on Android & GTask PWA Web App)

## 1. Summary — Zero Telemetry, 100% Local-First

GTask does **not** run any backend server, requires **no user account**, embeds **zero advertising, analytics, or crash-reporting SDKs**, and **never collects, sells, or transmits your personal study data**.

- **Tasks, Roadmaps, Notes, Doubts & Study History:** Stored 100% locally on your device (`SQLite` in private app storage on Android with `android:allowBackup="false"`, and `localStorage` on the Web App).
- **Phone ↔ Laptop Sync & Study Buddy QR:** `.gtask` export files, `GTASK1:` Quick-Beam QR codes, and `GBUDDY1:` Study Buddy QR cards transfer data directly peer-to-peer offline. Study Buddy QR cards encode **only** your chosen nickname, streak count, crest name, 7-day focus minutes, and optional active subject — never your tasks, notes, or doubts.
- **Local Crash & Error Diagnostics:** Runtime diagnostics are kept strictly in a bounded 40-entry local ring buffer on your device. Nothing is ever uploaded automatically; logs are shared only if you explicitly copy them or submit a GitHub issue.

## 2. Optional User-Initiated Network Requests

GTask makes network calls **only** when you explicitly enable or trigger one of these optional features:

1. **Update Checks (GitHub Releases & Pages Manifest):** Queries `api.github.com/repos/BibhasMahata/GTask/releases/latest` and `bibhasmahata.github.io/GTask/version.json` to notify you of verified updates. Android in-place APK updates verify the pinned SHA-256 signing certificate (`653302ec06acd1dc5ab43db49a270b886d9fb50914be0694c5fff987be87f6ee`) before launching the system package installer.
2. **Live Theme Weather (City Name Only — Zero GPS):** Only if you choose *Live Theme* and type a city name, GTask queries Open-Meteo (`geocoding-api.open-meteo.com` / `api.open-meteo.com`) for weather code and temperature. GTask requests **zero location/GPS permissions**.
3. **Optional HTTPS AI Syllabus Cleanup:** Off by default. Only if you supply your own HTTPS API endpoint and API key (encrypted locally via Android Keystore `AES-256-GCM` or Web Crypto `AES-256-GCM` IndexedDB vault) and tap AI cleanup.
4. **Web App YouTube Focus Island:** Only when you paste a YouTube URL into the Web Focus Music Island (`youtube.com` embed/oEmbed).

## 3. Android Permissions Transparency

| Permission | Purpose |
| --- | --- |
| `INTERNET` / `ACCESS_NETWORK_STATE` | GitHub update checks, optional city weather lookup, and optional user-configured HTTPS AI endpoint. |
| `POST_NOTIFICATIONS` | Task alarms, daily study digests, and Smart Habit Nudges. |
| `SCHEDULE_EXACT_ALARM` / `USE_FULL_SCREEN_INTENT` / `RECEIVE_BOOT_COMPLETED` | Ringing scheduled study task alarms accurately at the timestamp you set and restoring alarms after reboot. |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` / `WAKE_LOCK` / `VIBRATE` | Keeping the face-down Flip-to-Focus sensor active with screen off and delivering flip haptics. |
| `ACCESS_NOTIFICATION_POLICY` | Enabling Android Do Not Disturb during face-down Focus sessions (only when toggled on). |
| `REQUEST_INSTALL_PACKAGES` | Direct in-app self-updates from official SHA-256-verified GitHub Release APKs (excluded automatically on `fdroid` / `play` flavor builds if required). |

GTask requests **NO** `CAMERA`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `READ_CONTACTS`, `RECORD_AUDIO`, or `BIND_NOTIFICATION_LISTENER_SERVICE` permissions.

## 4. Data Deletion & User Control

You can export your complete data to `.gtask.json` or `.pdf` anytime, or permanently wipe all local tasks, plans, sessions, Study Buddies, diagnostic logs, and encrypted keys in 1 tap via **Settings → Clear all local data** (or by uninstalling the app / clearing browser site data).

## 5. Contact

Questions or security disclosures can be opened at: `https://github.com/BibhasMahata/GTask/issues`
