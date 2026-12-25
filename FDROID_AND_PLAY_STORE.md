# Google Play Store & F-Droid Submission Readiness Guide

GTask (`com.arc.app`) includes standard Fastlane repository metadata under [`fastlane/metadata/android/en-US/`](./fastlane/metadata/android/en-US/) and a hosted zero-telemetry Privacy Policy at `https://bibhasmahata.github.io/GTask/privacy.html` ([`PRIVACY_POLICY.md`](./PRIVACY_POLICY.md)).

---

## 1. Fastlane / F-Droid Metadata Structure

```text
fastlane/metadata/android/en-US/
├── title.txt                (<= 30 chars)
├── short_description.txt    (<= 80 chars)
├── full_description.txt     (<= 4000 chars)
└── changelogs/
    ├── 34.txt               (v2.22, versionCode 34, <= 500 chars)
    └── default.txt
```

- **Zero proprietary Google Play Services / Firebase dependencies:** GTask uses purely open-source AndroidX / Jetpack Compose, `org.json`, and `pdfbox-android` libraries from Maven Central & Google Maven.
- **Reproducible JDK 17 + Gradle 9.5 Build:**
  ```bash
  ./gradlew :app:testDebugUnitTest :app:assembleRelease
  ```

### Note on `REQUEST_INSTALL_PACKAGES` for Store Submissions
- Direct GitHub Release builds include `android.permission.REQUEST_INSTALL_PACKAGES` so existing GitHub users can self-update in-place with SHA-256 certificate pinning (`AppUpdater.kt`).
- When submitting to **Google Play** or **F-Droid** (where the store client handles updates), remove `<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />` in a store flavor manifest (`tools:node="remove"`) so Play Console's Request Install Packages declaration is not triggered.

---

## 2. Google Play Console — Data Safety Questionnaire Answers

| Play Console Question | Answer for GTask |
| --- | --- |
| **Does your app collect or share any of the required user data types?** | **No** (`0` bytes collected, `0` bytes shared) |
| **Is all user data encrypted in transit?** | **Yes** (`android:usesCleartextTraffic="false"` + strict `https://` endpoint validation) |
| **Do you provide a way for users to request that their data is deleted?** | **N/A (No server/account data)** — In-app **Settings → Clear all local data** wipes 100% of local SQLite, Keystore, and diagnostic files immediately |
| **Advertising ID (`AD_ID`) used?** | **No** |
| **Foreground Service (`FOREGROUND_SERVICE_SPECIAL_USE`) declaration:** | Active user-initiated face-down Flip-to-Focus timer (`FocusSessionService` using accelerometer gravity + wake lock + DND) and scheduled study alarm ringtone (`TaskRingService` with full-screen alarm dismissal). |
| **Exact Alarm (`SCHEDULE_EXACT_ALARM`) declaration:** | User-scheduled study task alarms & reminders that must ring at the exact user-specified clock timestamp. |
| **Privacy Policy URL:** | `https://bibhasmahata.github.io/GTask/privacy.html` |

---

## 3. F-Droid `fdroiddata` Recipe Template (`metadata/com.arc.app.yml`)

```yaml
Categories:
  - Time
  - Writing
  - Science & Education
License: MIT
AuthorName: Bibhas Mahata
WebSite: https://bibhasmahata.github.io/GTask/
SourceCode: https://github.com/BibhasMahata/GTask
IssueTracker: https://github.com/BibhasMahata/GTask/issues
Changelog: https://github.com/BibhasMahata/GTask/blob/main/CHANGELOG.md

AutoName: GTask

RepoType: git
Repo: https://github.com/BibhasMahata/GTask.git

Builds:
  - versionName: '2.22'
    versionCode: 34
    commit: v2.22
    subdir: app
    gradle:
      - yes

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: '2.22'
CurrentVersionCode: 34
```
