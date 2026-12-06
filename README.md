# GTask (`com.arc.app`)

A calm, offline-first Android study planner, open-ended face-down Focus tracker, and streak collector built with Jetpack Compose and Material 3.

## Highlights
- **Today & Plans**: Dynamic 6-phase sun/moon header, animated waveform progress bars, confetti celebrations on task/goal completion, and an offline `.docx` / `.pdf` / `.md` / `.txt` study roadmap importer (with optional HTTPS AI cleanup).
- **Focus Mode**: Open-ended face-down focus tracker with full-height theme-synced OLED ambient dial, physical vibration confirmation on every flip (1 buzz face-down, 2 buzzes face-up), and optional Do Not Disturb.
- **Stats & Day Breakdown**: Tappable 7-day bar chart opening an interactive 6 AM–11 PM hourly breakdown, subject split, and a swipeable 5-week Activity Heatmap / auto-growing Monthly Comparison curved line graph.
- **Streak & Badges**: Interactive swipeable 3-card Holographic Collector Pass, 9 living timepiece crests, and social sharing via scoped `FileProvider`.
- **11 Live Themes**: Includes **Living Sky** (shifts across all 6 sun/moon phases of the day), Warm Paper, Espresso Ink, Sage Linen, Sky Frost, Sakura Cream, Midnight Indigo, Obsidian Gold, Cyber Neon, and Synthwave Pulse.

## Security Hardening
- Android Keystore **AES-256-GCM** encryption for optional AI API keys
- `allowBackup="false"`, `usesCleartextTraffic="false"`, and HTTPS-only network security config
- SSRF/private-IP blocking on AI endpoints and bounded XXE/zip-bomb-hardened document parsers
- Dynamic `FLAG_SECURE` Recents/screenshot protection and lock-screen notification redaction
- R8-minified release build (**3.85 MB**)

## Build
```bash
./gradlew assembleDebug assembleRelease
```
