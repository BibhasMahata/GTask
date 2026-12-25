/* GTask Web App (PWA) v2.22 — Offline-first, zero external runtime dependencies, CSP hardened */
(() => {
  'use strict';

  const WEB_APP_VERSION = '2.22';
  const ANDROID_APK_VERSION = '2.22';
  const APK_RELEASE_URL = 'https://github.com/BibhasMahata/GTask/releases/tag/v2.22';
  const APK_DIRECT_URL = 'https://github.com/BibhasMahata/GTask/releases/download/v2.22/GTask-v2.22-release.apk';
  const LATEST_RELEASE_API = 'https://api.github.com/repos/BibhasMahata/GTask/releases/latest';
  const WEB_VERSION_MANIFEST = './version.json';
  const REPO_URL = 'https://github.com/BibhasMahata/GTask';
  const CHANGELOG_URL = 'https://github.com/BibhasMahata/GTask/blob/main/CHANGELOG.md';
  const PRIVACY_POLICY_URL = './privacy.html';
  const BUG_REPORT_BASE_URL = 'https://github.com/BibhasMahata/GTask/issues/new';
  const STORAGE_KEY = 'gtask_pwa_state_v4';
  const DIAG_STORAGE_KEY = 'gtask_diag_log_v1';
  const IDB_NAME = 'gtask_crypto_vault';

  const APP_UPDATES = [
    {
      id: '2.22',
      ver: 'v2.22',
      kind: 'new',
      title: 'Clean Self-Explanatory UI Revamp, Study Buddy QR, 9:16 Story Cards & PDF Report',
      desc: 'Decluttered every screen with plain-English labels, added a built-in "? Guide" explaining what every tool does, tabbed Focus & Settings views, offline Friend Streak QR, 9:16 Story Cards, printable 30-day PDF report, local error log, and Okabe-Ito color-blind themes.'
    },
    {
      id: '2.21',
      ver: 'v2.21',
      kind: 'new',
      title: 'Quick Actions, Streak Freeze Shields, Smart Habit Nudges, Undo Everywhere & Feature Tour',
      desc: '5 medium-impact polish upgrades: Home-screen App Shortcuts & Ctrl+K Quick Launcher, Streak Freeze Shields (earned every 7 active days to protect 1-day slips), Habit-Learned Study Nudges that stay quiet during Sleep & Creator blocks, 5.5s interactive Undo across bulk/delete actions (+ Ctrl+Z), and a 30-second interactive Onboarding Tour.'
    },
    {
      id: '2.20',
      ver: 'v2.20',
      kind: 'new',
      title: 'Course Lecture Forecast, Morning Ritual, Routine Auto-Scheduler, Doubts Inbox & Distraction Log',
      desc: '5 high-impact study upgrades: Lecture-level progress & access-expiry forecast on Plans, 2-minute Morning Planning Ritual, Routine-aware life blocks (Sleep/Meals/Writing/YouTube) with 1-tap Free-Slot Auto-Scheduling, Post-Focus Session Notes & Doubts Inbox, and 1-tap Focus Distraction Logger with peak-hour trigger analytics.'
    },
    {
      id: '2.19.3',
      ver: 'v2.19.3',
      kind: 'fix',
      title: 'Stress-Test & Pixel-Alignment Hardening (500+ Tasks, Multi-Byte QR & Breakpoints)',
      desc: 'Expanded Quick-Beam QR to Version 20 (858 bytes) with UTF-8 byte-safe adaptive bundling so emojis/Hindi/Devanagari never truncate, fixed unbroken-URL overflow, separated Music Island from mobile FAB, refined 320px–1100px breakpoints, virtualized 500+ task lists, and aligned Android widget hit-zones.'
    },
    {
      id: '2.19.2',
      ver: 'v2.19.2',
      kind: 'fix',
      title: 'Mobile Layout, Smart Sunday Catch-Up, Alarm & Stability Polish',
      desc: 'Fixed mobile horizontal overflow on Today/Stats/Streak, clamped Floating Music Island on window resize, prevented missed one-time Android alarms from re-ringing the next day, respected Keep Sundays Free during Smart Catch-Up, and fixed past-deadline Exam Pace & locked-crest share captions.'
    },
    {
      id: '2.19.1',
      ver: 'v2.19.1',
      kind: 'fix',
      title: 'Web App Quick-Beam QR Code & 1-Tap Phone Camera Sync',
      desc: 'Added a live 100% offline Quick-Beam QR code generator and webcam/image QR scanner directly inside the Web App, plus 1-tap phone camera deep-link handoff (gtask://beam) into GTask Android with zero Android camera permission.'
    },
    {
      id: '2.19',
      ver: 'v2.19',
      kind: 'new',
      title: 'Live Theme: Real-Time Weather, 4 Seasons & Day/Night Sky',
      desc: 'Living Sky is now Live Theme! Type your city once (zero GPS permission, asked only when picking Live Theme) and GTask automatically adapts to live Rain, Storms & Snow, cycles through Spring Blossoms, Summer Fireflies, Monsoon Rain, Autumn Leaves & Winter Snow, and keeps standalone seasonal themes pinnable.'
    },
    {
      id: '2.18',
      ver: 'v2.18',
      kind: 'new',
      title: 'Study Superpowers, Offline Phone↔Laptop Sync & Weekly Wrapped',
      desc: '8 major additions across Android & Web: 1-tap Smart Catch-Up Rescheduler, Course Expiry / Exam Pace Tracker, +3d/+7d Spaced Repetition, Android Quick Settings Flip-to-Focus Tile, Gentle Interval Buzz, Pick-Up Discipline Stats, 100% offline .gtask & QR Quick-Beam sync, Weekly Study Wrapped PNG share cards, and Monsoon Rain & Autumn Study ambient themes!'
    },
    {
      id: '2.17.1',
      ver: 'v2.17.1',
      kind: 'fix',
      title: 'Crisp Native-DPI & De-Cluttered Home Widgets',
      desc: 'Fixed blurry/stretched widget rendering by drawing each widget at your phone\'s exact pixel density & launcher cell aspect ratio, increased outer breathing room to 20dp, and replaced nested boxes with clean hairlines & capsule bars.'
    },
    {
      id: '2.17',
      ver: 'v2.17',
      kind: 'new',
      title: '5 Redesigned Theme-Synced Home-Screen Widgets',
      desc: 'All-new distinct Android widgets synced to your live GTask theme: 2×2 Focus Goal Dial with 1-tap Flip Focus, 4×2 interactive 7-Day Rhythm Bar Graph ⇄ Subjects chart, 4×3 checkable Up Next Agenda, 4×2 35-Day Streak Heatmap, and 4×2 Active Study Roadmap tracker.'
    },
    {
      id: '2.16.6',
      ver: 'v2.16.6',
      kind: 'new',
      title: 'Cross-Platform Live Update Feed',
      desc: 'Android and Web now share a live update feed so Android phones also get notified about Web & ecosystem updates automatically.'
    },
    {
      id: '2.16.5',
      ver: 'v2.16.5 (Web)',
      kind: 'fix',
      title: 'Web UI & Winter Noel Visual Polish',
      desc: 'Fixed Winter Noel card snow-caps protruding outside rounded borders, stopped pine forest & snowdrifts from bleeding across the sidebar, and aligned responsive headers & toasts.'
    },
    {
      id: '2.16.4',
      ver: 'v2.16.4',
      kind: 'new',
      title: 'Live Push Update Alerts & Release Fixes',
      desc: 'Automatically notifies you when a new patch is pushed and displays live "What\'s Fixed" release notes directly from GitHub before updating.'
    },
    {
      id: '2.16.3',
      ver: 'v2.16.3',
      kind: 'fix',
      title: 'Direct In-App Self-Updater & Timestamp Alarms',
      desc: 'Restored direct in-app Android APK downloader/installer and auto-scheduled task alarms from imported .md timestamps.'
    },
    {
      id: '2.15.1',
      ver: 'v2.15.1',
      kind: 'fix',
      title: 'Android Flip-to-Focus Sensor Patch',
      desc: 'Fixed face-down detection on Android devices with phone cases, dark desks, or virtual proximity sensors; added WakeLock & accurate elapsed timing.'
    },
    {
      id: '2.15',
      ver: 'v2.15',
      kind: 'new',
      title: 'Updates Notification Corner',
      desc: 'Tap the bell icon anytime to see what changed in each release, filter by New/Fixes/Security, and trigger 1-tap updates.'
    },
    {
      id: '2.14',
      ver: 'v2.14',
      kind: 'new',
      title: 'Winter Noel Pine Forest & Card Snow',
      desc: 'Natural multi-tiered evergreen pines behind your workspace, sculpted snow on card edges & rare midnight Santa.'
    },
    {
      id: '2.11',
      ver: 'v2.11',
      kind: 'fix',
      title: 'Focus Music Island Upgrades',
      desc: 'Live song title & album cover art on Android & Web, fixed Android Play/Pause sync, plus draggable & minimizable Web island.'
    },
    {
      id: '2.8',
      ver: 'v2.8',
      kind: 'sec',
      title: 'Security Hardening Update',
      desc: 'SHA-256 APK signing cert pinning, anti-downgrade protection, tapjacking guard, strict CSP & backup sanitization.'
    },
    {
      id: '2.7',
      ver: 'v2.7',
      kind: 'new',
      title: 'In-Place Self-Updater',
      desc: 'Update directly without losing tasks, study plans, streaks, themes, or encrypted keys.'
    }
  ];

  function compareSemver(a, b) {
    const pa = String(a || '').replace(/^v/i, '').split('.').map(x => parseInt(x.replace(/\D/g, ''), 10) || 0);
    const pb = String(b || '').replace(/^v/i, '').split('.').map(x => parseInt(x.replace(/\D/g, ''), 10) || 0);
    const n = Math.max(pa.length, pb.length);
    for (let i = 0; i < n; i++) {
      const va = pa[i] || 0;
      const vb = pb[i] || 0;
      if (va !== vb) return va - vb;
    }
    return 0;
  }

  /* ==================== SAFE HELPERS, LOCAL DIAGNOSTICS (#15) & DATES ==================== */
  const $ = id => document.getElementById(id);
  const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]));

  function sanitizeDiagnosticText(raw, maxLen = 280) {
    return String(raw ?? '')
      .replace(/Bearer\s+[A-Za-z0-9._~+/-]+=*/gi, 'Bearer [REDACTED]')
      .replace(/\bsk-[A-Za-z0-9_-]{12,}\b/g, 'sk-[REDACTED]')
      .replace(/[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/g, '[EMAIL]')
      .replace(/\s+/g, ' ')
      .trim()
      .slice(0, maxLen);
  }

  function getLocalDiagnostics() {
    try {
      const raw = localStorage.getItem(DIAG_STORAGE_KEY);
      if (!raw) return [];
      const arr = JSON.parse(raw);
      return Array.isArray(arr) ? arr.slice(0, 40) : [];
    } catch {
      return [];
    }
  }

  function recordLocalDiagnostic(kind, message, source = '', stack = '') {
    try {
      const now = new Date();
      const entry = {
        id: now.getTime() + Math.floor(Math.random() * 1000),
        ts: now.getTime(),
        iso: now.toISOString(),
        kind: sanitizeDiagnosticText(kind || 'error', 24) || 'error',
        msg: sanitizeDiagnosticText(message || 'Unknown error', 260),
        src: sanitizeDiagnosticText(source || '', 120),
        stack: sanitizeDiagnosticText(stack || '', 360)
      };
      const prev = getLocalDiagnostics();
      const next = [entry, ...prev].slice(0, 40);
      localStorage.setItem(DIAG_STORAGE_KEY, JSON.stringify(next));
      return entry;
    } catch {
      return null;
    }
  }

  function clearLocalDiagnostics() {
    try { localStorage.removeItem(DIAG_STORAGE_KEY); } catch {}
  }

  window.addEventListener('error', ev => {
    const src = ev && ev.filename ? `${String(ev.filename).split('/').pop()}:${ev.lineno || 0}:${ev.colno || 0}` : 'window.onerror';
    const stack = ev && ev.error && ev.error.stack ? ev.error.stack : '';
    recordLocalDiagnostic('runtime', (ev && ev.message) || 'Uncaught script error', src, stack);
  });

  window.addEventListener('unhandledrejection', ev => {
    const reason = ev && ev.reason;
    const msg = reason instanceof Error ? reason.message : String(reason || 'Unhandled promise rejection');
    const stack = reason instanceof Error && reason.stack ? reason.stack : '';
    recordLocalDiagnostic('promise', msg, 'unhandledrejection', stack);
  });

  const pad2 = n => String(n).padStart(2, '0');

  function toDayKey(date = new Date()) {
    return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())}`;
  }

  function parseDayKey(key) {
    const [y, m, d] = String(key).split('-').map(Number);
    return new Date(y || 2026, (m || 1) - 1, d || 1, 12, 0, 0);
  }

  function addDays(dayKey, delta) {
    const dt = parseDayKey(dayKey);
    dt.setDate(dt.getDate() + delta);
    return toDayKey(dt);
  }

  function formatHumanDate(dayKey) {
    const today = toDayKey();
    if (dayKey === today) return 'Today';
    if (dayKey === addDays(today, -1)) return 'Yesterday';
    if (dayKey === addDays(today, 1)) return 'Tomorrow';
    const dt = parseDayKey(dayKey);
    return dt.toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric' });
  }

  function formatLongDate(dayKey) {
    const dt = parseDayKey(dayKey);
    return dt.toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric' });
  }

  function parseLeadingTimeSpec(rawText, fallbackMins = 45) {
    const trimmed = String(rawText || '').trim();
    const m = trimmed.match(/^\s*\[?\s*(\d{1,2})(?::(\d{2}))?\s*(am|pm)?(?:\s*[-–—]\s*(\d{1,2})(?::(\d{2}))?\s*(am|pm)?)?\s*\]?\s+(.+)$/i);
    if (!m) return { cleanTitle: trimmed, time: '', rangeNote: '', alarm: false, plannedMins: fallbackMins };
    const h1Raw = parseInt(m[1], 10);
    const m1Str = m[2] || '';
    const ap1 = (m[3] || '').toLowerCase();
    if (!Number.isFinite(h1Raw) || (!m1Str && !ap1)) {
      return { cleanTitle: trimmed, time: '', rangeNote: '', alarm: false, plannedMins: fallbackMins };
    }
    const min1 = m1Str ? parseInt(m1Str, 10) : 0;
    if (min1 < 0 || min1 > 59) return { cleanTitle: trimmed, time: '', rangeNote: '', alarm: false, plannedMins: fallbackMins };
    const to24 = (h, ap) => {
      if (ap === 'am') return (h < 1 || h > 12) ? null : (h === 12 ? 0 : h);
      if (ap === 'pm') return (h < 1 || h > 12) ? null : (h === 12 ? 12 : h + 12);
      return (h >= 0 && h <= 23) ? h : null;
    };
    const hr1 = to24(h1Raw, ap1);
    if (hr1 === null) return { cleanTitle: trimmed, time: '', rangeNote: '', alarm: false, plannedMins: fallbackMins };
    const time = `${pad2(hr1)}:${pad2(min1)}`;
    let rangeNote = time;
    let dur = fallbackMins;
    if (m[4]) {
      const h2Raw = parseInt(m[4], 10);
      const min2 = m[5] ? parseInt(m[5], 10) : 0;
      const hr2 = to24(h2Raw, (m[6] || ap1 || '').toLowerCase());
      if (hr2 !== null && min2 >= 0 && min2 <= 59) {
        rangeNote = `${time} – ${pad2(hr2)}:${pad2(min2)}`;
        const diff = ((hr2 * 60 + min2) - (hr1 * 60 + min1) + 1440) % 1440;
        if (diff >= 15 && diff <= 720) dur = diff;
      }
    }
    return { cleanTitle: m[7].trim() || trimmed, time, rangeNote, alarm: true, plannedMins: dur };
  }

  function fmtDur(secs) {
    const s = Math.max(0, Math.round(secs || 0));
    const m = Math.floor(s / 60);
    if (m < 1) return `${s}s`;
    const h = Math.floor(m / 60), r = m % 60;
    return h ? (r ? `${h}h ${r}m` : `${h}h`) : `${m} min`;
  }

  function isSafeWebUrl(raw) {
    const s = String(raw || '').trim();
    if (!s || s.length > 2048) return false;
    try {
      const u = new URL(s);
      if (u.username || u.password) return false;
      return (u.protocol === 'https:' || u.protocol === 'http:') && !!u.hostname;
    } catch {
      return false;
    }
  }

  function isSafeHttpsAiEndpoint(raw) {
    try {
      const u = new URL(String(raw || '').trim());
      if (u.protocol !== 'https:' || u.username || u.password) return false;
      const h = u.hostname.toLowerCase().replace(/^\[|\]$/g, '');
      if (!h || h === 'localhost' || h.endsWith('.local') || h.endsWith('.internal')) return false;
      if (h === '127.0.0.1' || h === '0.0.0.0' || h === '::1' || h === '::') return false;
      if (/^(10\.|127\.|0\.|192\.168\.|169\.254\.|100\.(6[4-9]|[7-9]\d|1[01]\d|12[0-7])\.|172\.(1[6-9]|2\d|3[01])\.)/.test(h)) return false;
      if (/^(fc|fd|fe80)/i.test(h)) return false;
      return true;
    } catch {
      return false;
    }
  }

  function safeJsonParse(raw) {
    return JSON.parse(raw, (k, v) => (k === '__proto__' || k === 'constructor' || k === 'prototype') ? undefined : v);
  }

  function sanitizeStr(v, maxLen = 300, fallback = '') {
    if (typeof v !== 'string') return fallback;
    return v.slice(0, maxLen);
  }

  function sanitizeDayKey(v, fallback = '') {
    return (typeof v === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(v)) ? v : fallback;
  }

  function sanitizeImportedState(parsed, preserveVaultFlag) {
    const base = createSeedState();
    const rawS = (parsed && typeof parsed.settings === 'object' && parsed.settings) ? parsed.settings : {};
    const validTones = ['marimba', 'crystal', 'pulse'];
    const migratedRawTheme = rawS.theme === 'Living Sky' ? 'Live Theme' : rawS.theme;
    const cleanSettings = {
      theme: (typeof migratedRawTheme === 'string' && Object.prototype.hasOwnProperty.call(THEMES, migratedRawTheme)) ? migratedRawTheme : base.settings.theme,
      appIcon: APP_ICONS.some(x => x.id === rawS.appIcon) ? rawS.appIcon : 'oled',
      simHour: (typeof rawS.simHour === 'number' && Number.isFinite(rawS.simHour)) ? Math.max(0, Math.min(23, Math.round(rawS.simHour))) : null,
      liveCityName: sanitizeStr(rawS.liveCityName, 64, '').trim(),
      liveCityLat: Number.isFinite(Number(rawS.liveCityLat)) ? Number(rawS.liveCityLat) : null,
      liveCityLon: Number.isFinite(Number(rawS.liveCityLon)) ? Number(rawS.liveCityLon) : null,
      liveWeatherCode: Number.isFinite(Number(rawS.liveWeatherCode)) ? Math.round(Number(rawS.liveWeatherCode)) : -1,
      liveTempC: Number.isFinite(Number(rawS.liveTempC)) ? Number(rawS.liveTempC) : null,
      liveWeatherUpdatedMs: Number.isFinite(Number(rawS.liveWeatherUpdatedMs)) ? Number(rawS.liveWeatherUpdatedMs) : 0,
      dailyGoalMins: (typeof rawS.dailyGoalMins === 'number' && Number.isFinite(rawS.dailyGoalMins)) ? Math.max(30, Math.min(960, Math.round(rawS.dailyGoalMins))) : 180,
      combineOneTask: typeof rawS.combineOneTask === 'boolean' ? rawS.combineOneTask : true,
      focusSilence: typeof rawS.focusSilence === 'boolean' ? rawS.focusSilence : true,
      focusVibrate: typeof rawS.focusVibrate === 'boolean' ? rawS.focusVibrate : true,
      focusIntervalMins: Number.isFinite(Number(rawS.focusIntervalMins)) ? Math.max(0, Math.min(180, Math.round(Number(rawS.focusIntervalMins)))) : 0,
      alarmTone: validTones.includes(rawS.alarmTone) ? rawS.alarmTone : 'marimba',
      morningSummary: typeof rawS.morningSummary === 'boolean' ? rawS.morningSummary : true,
      eveningCheckin: typeof rawS.eveningCheckin === 'boolean' ? rawS.eveningCheckin : true,
      aiEndpoint: isSafeHttpsAiEndpoint(rawS.aiEndpoint) ? String(rawS.aiEndpoint).trim() : base.settings.aiEndpoint,
      aiModel: sanitizeStr(rawS.aiModel, 80, base.settings.aiModel).trim() || base.settings.aiModel,
      hasEncryptedKey: Boolean(preserveVaultFlag),
      seenUpdateIds: Array.isArray(rawS.seenUpdateIds)
        ? rawS.seenUpdateIds.filter(x => typeof x === 'string' && x.length <= 24).slice(0, 50)
        : base.settings.seenUpdateIds,
      lastNotifiedUpdateTag: typeof rawS.lastNotifiedUpdateTag === 'string'
        ? rawS.lastNotifiedUpdateTag.slice(0, 24)
        : '',
      lastAnnouncedWebVersion: typeof rawS.lastAnnouncedWebVersion === 'string'
        ? rawS.lastAnnouncedWebVersion.slice(0, 24)
        : '',
      lastMorningRitualDay: sanitizeDayKey(rawS.lastMorningRitualDay, ''),
      autoStreakFreeze: typeof rawS.autoStreakFreeze === 'boolean' ? rawS.autoStreakFreeze : true,
      smartHabitNudge: typeof rawS.smartHabitNudge === 'boolean' ? rawS.smartHabitNudge : true,
      lastSmartNudgeDay: sanitizeDayKey(rawS.lastSmartNudgeDay, ''),
      onboardingDone: typeof rawS.onboardingDone === 'boolean' ? rawS.onboardingDone : true,
      fontScale: [100, 115, 130].includes(Number(rawS.fontScale)) ? Number(rawS.fontScale) : 100,
      reduceMotion: typeof rawS.reduceMotion === 'boolean' ? rawS.reduceMotion : false,
      buddyId: /^[A-Za-z0-9_-]{4,28}$/.test(String(rawS.buddyId || '')) ? String(rawS.buddyId) : base.settings.buddyId,
      buddyNickname: sanitizeStr(rawS.buddyNickname, 28, '').trim(),
      buddyShareSubject: typeof rawS.buddyShareSubject === 'boolean' ? rawS.buddyShareSubject : true
    };

    const cleanTasks = (Array.isArray(parsed.tasks) ? parsed.tasks : []).slice(0, 5000).map((t, idx) => {
      if (!t || typeof t !== 'object') return null;
      return {
        id: Number.isFinite(Number(t.id)) ? Number(t.id) : (Date.now() + idx),
        title: sanitizeStr(t.title, 240, 'Untitled task').trim() || 'Untitled task',
        subject: sanitizeStr(t.subject, 80, 'Personal').trim() || 'Personal',
        planId: Number.isFinite(Number(t.planId)) ? Number(t.planId) : null,
        planName: t.planName ? sanitizeStr(t.planName, 140) : null,
        kindLabel: t.kindLabel ? sanitizeStr(t.kindLabel, 60) : null,
        notes: sanitizeStr(t.notes, 2000, ''),
        dueDay: sanitizeDayKey(t.dueDay, toDayKey()),
        time: (typeof t.time === 'string' && /^\d{2}:\d{2}$/.test(t.time)) ? t.time : '',
        done: Boolean(t.done),
        plannedMins: Number.isFinite(Number(t.plannedMins)) ? Math.max(0, Math.min(1440, Math.round(Number(t.plannedMins)))) : 0,
        focusedMins: Number.isFinite(Number(t.focusedMins)) ? Math.max(0, Math.min(100000, Math.round(Number(t.focusedMins)))) : 0,
        recur: ['Never', 'Daily', 'Weekly', 'Weekdays'].includes(t.recur)
          ? t.recur
          : (['Daily', 'Weekly', 'Weekdays'].includes(t.repeat) ? t.repeat : 'Never'),
        alarm: Boolean(t.alarm)
      };
    }).filter(Boolean);

    const cleanSessions = (Array.isArray(parsed.sessions) ? parsed.sessions : []).slice(0, 20000).map((s, idx) => {
      if (!s || typeof s !== 'object') return null;
      return {
        id: Number.isFinite(Number(s.id)) ? Number(s.id) : (Date.now() + idx),
        title: sanitizeStr(s.title, 240, 'Focus session'),
        subject: sanitizeStr(s.subject, 80, 'Focus'),
        dayKey: sanitizeDayKey(s.dayKey, toDayKey()),
        startMs: Number.isFinite(Number(s.startMs)) ? Number(s.startMs) : Date.now(),
        secs: Number.isFinite(Number(s.secs)) ? Math.max(0, Math.min(86400, Math.round(Number(s.secs)))) : 0,
        pickups: Number.isFinite(Number(s.pickups)) ? Math.max(0, Math.round(Number(s.pickups))) : 0,
        longestSecs: Number.isFinite(Number(s.longestSecs)) ? Math.max(0, Math.round(Number(s.longestSecs))) : 0,
        note: sanitizeStr(s.note, 600, ''),
        distractions: Number.isFinite(Number(s.distractions)) ? Math.max(0, Math.round(Number(s.distractions))) : 0,
        distractionTags: sanitizeStr(s.distractionTags, 200, '')
      };
    }).filter(Boolean);

    const cleanPlans = (Array.isArray(parsed.plans) ? parsed.plans : []).slice(0, 100).map((pl, pi) => {
      if (!pl || typeof pl !== 'object') return null;
      const months = (Array.isArray(pl.months) ? pl.months : []).slice(0, 36).map((m, mi) => ({
        id: Number.isFinite(Number(m.id)) ? Number(m.id) : (pi * 100 + mi + 1),
        num: Number.isFinite(Number(m.num)) ? Number(m.num) : (mi + 1),
        title: sanitizeStr(m.title, 160, `Month ${mi + 1}`),
        objective: sanitizeStr(m.objective, 500, ''),
        weeks: (Array.isArray(m.weeks) ? m.weeks : []).slice(0, 12).map((w, wi) => ({
          id: Number.isFinite(Number(w.id)) ? Number(w.id) : (wi + 1),
          num: Number.isFinite(Number(w.num)) ? Number(w.num) : (wi + 1),
          title: sanitizeStr(w.title, 160, `Week ${wi + 1}`),
          days: (Array.isArray(w.days) ? w.days : []).slice(0, 14).map((d, di) => ({
            id: Number.isFinite(Number(d.id)) ? Number(d.id) : (di + 1),
            idx: Number.isFinite(Number(d.idx)) ? Number(d.idx) : (di + 1),
            topic: sanitizeStr(d.topic, 260, ''),
            practice: sanitizeStr(d.practice, 400, ''),
            done: Boolean(d.done)
          }))
        })),
        goals: (Array.isArray(m.goals) ? m.goals : []).slice(0, 40).map((g, gi) => ({
          id: Number.isFinite(Number(g.id)) ? Number(g.id) : (gi + 1),
          title: sanitizeStr(g.title, 240, ''),
          done: Boolean(g.done)
        })),
        checks: (Array.isArray(m.checks) ? m.checks : []).slice(0, 40).map((c, ci) => ({
          id: Number.isFinite(Number(c.id)) ? Number(c.id) : (ci + 1),
          question: sanitizeStr(c.question, 320, ''),
          done: Boolean(c.done)
        })),
        resources: (Array.isArray(m.resources) ? m.resources : []).slice(0, 30)
          .filter(r => r && typeof r === 'object' && isSafeWebUrl(r.url))
          .map(r => ({ title: sanitizeStr(r.title, 120, 'Resource'), url: String(r.url).trim() }))
      }));
      return {
        id: Number.isFinite(Number(pl.id)) ? Number(pl.id) : (Date.now() + pi),
        title: sanitizeStr(pl.title, 160, 'Study Plan'),
        sourceLabel: sanitizeStr(pl.sourceLabel, 80, 'Imported'),
        startDay: sanitizeDayKey(pl.startDay, toDayKey()),
        targetDay: pl.targetDay ? sanitizeDayKey(pl.targetDay, '') : '',
        active: Boolean(pl.active),
        keepSundaysFree: typeof pl.keepSundaysFree === 'boolean' ? pl.keepSundaysFree : true,
        totalLectures: Number.isFinite(Number(pl.totalLectures)) ? Math.max(0, Math.min(5000, Math.round(Number(pl.totalLectures)))) : 0,
        completedLectures: Number.isFinite(Number(pl.completedLectures)) ? Math.max(0, Math.min(5000, Math.round(Number(pl.completedLectures)))) : 0,
        months
      };
    }).filter(Boolean);

    const cleanRoutineBlocks = (Array.isArray(parsed.routineBlocks) ? parsed.routineBlocks : []).slice(0, 60).map((rb, ri) => {
      if (!rb || typeof rb !== 'object') return null;
      return {
        id: Number.isFinite(Number(rb.id)) ? Number(rb.id) : (Date.now() + ri),
        title: sanitizeStr(rb.title, 80, 'Routine Block').trim() || 'Routine Block',
        category: ['sleep', 'meal', 'work', 'break'].includes(rb.category) ? rb.category : 'work',
        startMins: Number.isFinite(Number(rb.startMins)) ? ((Math.round(Number(rb.startMins)) % 1440) + 1440) % 1440 : 0,
        endMins: Number.isFinite(Number(rb.endMins)) ? ((Math.round(Number(rb.endMins)) % 1440) + 1440) % 1440 : 60,
        daysMask: Number.isFinite(Number(rb.daysMask)) ? (Math.round(Number(rb.daysMask)) & 127) || 127 : 127,
        enabled: typeof rb.enabled === 'boolean' ? rb.enabled : true
      };
    }).filter(Boolean);

    const cleanDoubts = (Array.isArray(parsed.doubts) ? parsed.doubts : []).slice(0, 2000).map((d, di) => {
      if (!d || typeof d !== 'object') return null;
      const q = sanitizeStr(d.question, 400, '').trim();
      if (!q) return null;
      return {
        id: Number.isFinite(Number(d.id)) ? Number(d.id) : (Date.now() + di),
        question: q,
        subject: sanitizeStr(d.subject, 80, 'Study').trim() || 'Study',
        sessionId: Number.isFinite(Number(d.sessionId)) ? Number(d.sessionId) : null,
        dayKey: sanitizeDayKey(d.dayKey, toDayKey()),
        resolved: Boolean(d.resolved)
      };
    }).filter(Boolean);

    const cleanDistractions = (Array.isArray(parsed.distractions) ? parsed.distractions : []).slice(0, 5000).map((x, xi) => {
      if (!x || typeof x !== 'object') return null;
      return {
        id: Number.isFinite(Number(x.id)) ? Number(x.id) : (Date.now() + xi),
        ts: Number.isFinite(Number(x.ts)) ? Number(x.ts) : Date.now(),
        dayKey: sanitizeDayKey(x.dayKey, toDayKey()),
        hour: Number.isFinite(Number(x.hour)) ? Math.max(0, Math.min(23, Math.round(Number(x.hour)))) : 12,
        trigger: sanitizeStr(x.trigger, 60, 'Phone / Social'),
        sessionTitle: sanitizeStr(x.sessionTitle, 140, 'Focus')
      };
    }).filter(Boolean);

    const cleanFreezeDays = Array.from(new Set(
      (Array.isArray(parsed.freezeDays) ? parsed.freezeDays : [])
        .map(d => sanitizeDayKey(d, ''))
        .filter(Boolean)
    )).sort().slice(-365);

    const cleanBuddies = (Array.isArray(parsed.buddies) ? parsed.buddies : []).slice(0, 25).map((b, bi) => {
      if (!b || typeof b !== 'object') return null;
      const name = sanitizeStr(b.name, 28, '').trim();
      if (!name) return null;
      const d7Raw = Array.isArray(b.d7) ? b.d7 : [];
      const d7 = Array.from({ length: 7 }, (_, i) => Math.max(0, Math.min(1440, Math.round(Number(d7Raw[i]) || 0))));
      return {
        id: /^[A-Za-z0-9_-]{4,28}$/.test(String(b.id || '')) ? String(b.id) : `bd_imp_${bi}`,
        name,
        streakDays: Math.max(0, Math.min(9999, Math.round(Number(b.streakDays) || 0))),
        bestStreak: Math.max(0, Math.min(9999, Math.round(Number(b.bestStreak) || 0))),
        crest: sanitizeStr(b.crest, 36, 'Spark Starter').trim() || 'Spark Starter',
        todayMins: Math.max(0, Math.min(1440, Math.round(Number(b.todayMins) || 0))),
        weekMins: Math.max(0, Math.min(10080, Math.round(Number(b.weekMins) || 0))),
        d7,
        purityPct: Math.max(0, Math.min(100, Math.round(Number(b.purityPct ?? 100)))),
        subject: sanitizeStr(b.subject, 32, '').trim(),
        updatedMs: Number.isFinite(Number(b.updatedMs)) ? Number(b.updatedMs) : Date.now()
      };
    }).filter(Boolean);

    return {
      settings: cleanSettings,
      plans: cleanPlans,
      tasks: cleanTasks,
      sessions: cleanSessions,
      routineBlocks: cleanRoutineBlocks,
      doubts: cleanDoubts,
      distractions: cleanDistractions,
      freezeDays: cleanFreezeDays,
      buddies: cleanBuddies
    };
  }

  /* ==================== THEMES & LIVE THEME (WEATHER + SEASONS + SKY) ==================== */
  const THEMES = {
    'Live Theme':      { sw: ['#38BDF8', '#F59E0B'], kind: 'Weather · Season · Sky', dynamic: true },
    'Warm Paper':      { sw: ['#FBF7F0', '#C2562F'], kind: 'Light', p: { bg: '#FBF7F0', card: '#FFFFFF', ink: '#2B2520', mute: '#62574F', line: '#ECE4D8', acc: '#C2562F', accSoft: '#F6E3DA', ok: '#3E7C59', okSoft: '#E2F0E6', warn: '#B7791F', warnSoft: '#FBEFD9', dark: false } },
    'Warm Paper Auto': { sw: ['#FBF7F0', '#2A2420'], kind: 'Follows system', auto: true },
    'Espresso Ink':    { sw: ['#2A2420', '#E0A04A'], kind: 'Dark', p: { bg: '#1E1A17', card: '#2A2420', ink: '#F5EFE6', mute: '#A89F96', line: '#3B332D', acc: '#E0A04A', accSoft: '#3D2F1D', ok: '#58A87A', okSoft: '#1F3528', warn: '#E5B55C', warnSoft: '#3A2F1B', dark: true } },
    'Sage Linen':      { sw: ['#F3F1E7', '#2F6B4F'], kind: 'Light', p: { bg: '#F3F1E7', card: '#FCFBF7', ink: '#222B24', mute: '#68736A', line: '#E2DFD3', acc: '#2F6B4F', accSoft: '#DFECE5', ok: '#2F6B4F', okSoft: '#DFECE5', warn: '#B7791F', warnSoft: '#F7EED8', dark: false } },
    'Sky Frost':       { sw: ['#F2F6FA', '#2F5BD3'], kind: 'Light', p: { bg: '#F2F6FA', card: '#FFFFFF', ink: '#1B2433', mute: '#64748B', line: '#E2E8F0', acc: '#2F5BD3', accSoft: '#E0E8FB', ok: '#2F7D57', okSoft: '#DCF2E7', warn: '#B7791F', warnSoft: '#FEF3C7', dark: false } },
    'Sakura Cream':    { sw: ['#FBF2F2', '#8E3B6B'], kind: 'Light', p: { bg: '#FBF2F2', card: '#FFFFFF', ink: '#2E1F27', mute: '#826874', line: '#EEDCE0', acc: '#8E3B6B', accSoft: '#F5E1EC', ok: '#3E7C59', okSoft: '#E2F0E6', warn: '#B7791F', warnSoft: '#FBEFD9', dark: false } },
    'Midnight Indigo': { sw: ['#1C2033', '#8E9BFF'], kind: 'Dark', p: { bg: '#141827', card: '#1E2338', ink: '#EEF0FF', mute: '#9AA2C2', line: '#2D3452', acc: '#8E9BFF', accSoft: '#282F54', ok: '#5CC98C', okSoft: '#1D362B', warn: '#F2C14E', warnSoft: '#362E1B', dark: true } },
    'Obsidian Gold':   { sw: ['#000000', '#D9B66B'], kind: 'AMOLED', p: { bg: '#000000', card: '#121212', ink: '#F5F1E8', mute: '#9A948A', line: '#242424', acc: '#D9B66B', accSoft: '#2B2415', ok: '#58B37D', okSoft: '#162B1F', warn: '#E5B55C', warnSoft: '#2E2514', dark: true } },
    'Cyber Neon':      { sw: ['#05070C', '#18E6F2'], kind: 'Neon', p: { bg: '#05070C', card: '#0E1320', ink: '#E8FDFF', mute: '#7EA2B0', line: '#1C293B', acc: '#06B6D4', accSoft: '#102C36', ok: '#39E58C', okSoft: '#103022', warn: '#FFD166', warnSoft: '#332A14', dark: true } },
    'Synthwave Pulse': { sw: ['#170B26', '#FF3DBB'], kind: 'Neon', p: { bg: '#170B26', card: '#231238', ink: '#FCEEFF', mute: '#B394C9', line: '#3A2159', acc: '#FF3DBB', accSoft: '#3D1640', ok: '#4ADE80', okSoft: '#173324', warn: '#FBBF24', warnSoft: '#3B2C16', dark: true } },
    'Winter Noel':     { sw: ['#0E1B18', '#D94646'], kind: 'Christmas ❄', p: { bg: '#0E1B18', card: '#162723', ink: '#F8FAFC', mute: '#9FB6AF', line: '#243D36', acc: '#D94646', accSoft: '#3A1B20', ok: '#4ADE80', okSoft: '#153425', warn: '#F5C451', warnSoft: '#382F16', dark: true } },
    'Spring Blossom':  { sw: ['#FFF5F9', '#DB2777'], kind: 'Petals 🌸', p: { bg: '#FFF5F9', card: '#FFFFFF', ink: '#2D1B24', mute: '#6B4C5B', line: '#F5D8E6', acc: '#DB2777', accSoft: '#FCE7F3', ok: '#2E8B57', okSoft: '#E2F2E8', warn: '#D97706', warnSoft: '#FEF3C7', dark: false } },
    'Monsoon Rain':    { sw: ['#0D171E', '#38BDF8'], kind: 'Rain 🌧', p: { bg: '#0D171E', card: '#152632', ink: '#ECF6FA', mute: '#8AA9BA', line: '#223B4B', acc: '#38BDF8', accSoft: '#123247', ok: '#2DD4BF', okSoft: '#123535', warn: '#FBBF24', warnSoft: '#362D16', dark: true } },
    'Autumn Study':    { sw: ['#1A110D', '#EA580C'], kind: 'Leaves 🍂', p: { bg: '#1A110D', card: '#281A14', ink: '#FFF5EC', mute: '#C2A08B', line: '#3E281E', acc: '#EA580C', accSoft: '#422012', ok: '#84CC16', okSoft: '#233314', warn: '#F59E0B', warnSoft: '#3D2812', dark: true } },
    'Okabe Daylight':  { sw: ['#FAF9F5', '#0072B2'], kind: 'Color-Blind Light ♿', cbSafe: true, p: { bg: '#FAF9F5', card: '#FFFFFF', ink: '#111827', mute: '#4B5563', line: '#D1D5DB', acc: '#0072B2', accSoft: '#DBEAFE', ok: '#009E73', okSoft: '#D1FAE5', warn: '#D55E00', warnSoft: '#FFEDD5', dark: false } },
    'Okabe Midnight':  { sw: ['#0B101B', '#56B4E9'], kind: 'Color-Blind Dark ♿', cbSafe: true, p: { bg: '#0B101B', card: '#141C2B', ink: '#F9FAFB', mute: '#9CA3AF', line: '#293548', acc: '#56B4E9', accSoft: '#15324B', ok: '#009E73', okSoft: '#10352C', warn: '#E69F00', warnSoft: '#3B2A10', dark: true } },
    'Crimson Ember':   { sw: ['#16090D', '#F43F5E'], kind: '5m Streak', reqDays: 150, p: { bg: '#14090C', card: '#211015', ink: '#FFEEF1', mute: '#C2959F', line: '#3A1D26', acc: '#F43F5E', accSoft: '#3F1522', ok: '#4ADE80', okSoft: '#173124', warn: '#FB923C', warnSoft: '#3D2214', dark: true } },
    'Solstice Gold':   { sw: ['#12100B', '#EAB308'], kind: '6m Streak', reqDays: 180, p: { bg: '#110F0A', card: '#1D1911', ink: '#FFFAEB', mute: '#B8AD92', line: '#332C1D', acc: '#EAB308', accSoft: '#382D11', ok: '#52C483', okSoft: '#193224', warn: '#F59E0B', warnSoft: '#3A2912', dark: true } },
    'Aurora Prism':    { sw: ['#0B0F1A', '#2DD4BF'], kind: '9m Streak', reqDays: 270, p: { bg: '#0A0F1A', card: '#121B2E', ink: '#EEF7FF', mute: '#8CA3C0', line: '#21314F', acc: '#2DD4BF', accSoft: '#12363A', ok: '#34D399', okSoft: '#133329', warn: '#A855F7', warnSoft: '#2B1C45', dark: true } },
    'Eternal Diamond': { sw: ['#080E1E', '#38BDF8'], kind: '1y Streak', reqDays: 365, p: { bg: '#070D1C', card: '#101A33', ink: '#F0F9FF', mute: '#8EA9CC', line: '#20335A', acc: '#38BDF8', accSoft: '#12324F', ok: '#4ADE80', okSoft: '#133126', warn: '#818CF8', warnSoft: '#212654', dark: true } }
  };

  const APP_ICONS = [
    { id: 'oled',     title: 'Obsidian OLED',   reqDays: 0,   img: './assets/icon-oled-192.png',     pairedTheme: null },
    { id: 'sky',      title: 'Live Horizon',    reqDays: 90,  img: './assets/icon-sky-192.png',      pairedTheme: 'Live Theme' },
    { id: 'crimson',  title: 'Crimson Ember',   reqDays: 150, img: './assets/icon-crimson-192.png',  pairedTheme: 'Crimson Ember' },
    { id: 'solstice', title: 'Solstice Gold',   reqDays: 180, img: './assets/icon-solstice-192.png', pairedTheme: 'Solstice Gold' },
    { id: 'aurora',   title: 'Aurora Prism',    reqDays: 270, img: './assets/icon-aurora-192.png',   pairedTheme: 'Aurora Prism' },
    { id: 'eternal',  title: 'Eternal Diamond', reqDays: 365, img: './assets/icon-eternal-192.png',  pairedTheme: 'Eternal Diamond' }
  ];

  function skyPalette(hr) {
    if (hr >= 5 && hr < 7)   return { bg: '#FFF3EA', card: '#FFFFFF', ink: '#32211A', mute: '#8C6A5C', line: '#F2DDD0', acc: '#D96B27', accSoft: '#FDE3D2', ok: '#3E7C59', okSoft: '#E2F0E6', warn: '#B7791F', warnSoft: '#FBEFD9', dark: false };
    if (hr >= 7 && hr < 12)  return { bg: '#FFFDF4', card: '#FFFFFF', ink: '#2B251A', mute: '#7D725D', line: '#EFE7D1', acc: '#D97706', accSoft: '#FEF0C7', ok: '#3E7C59', okSoft: '#E2F0E6', warn: '#B7791F', warnSoft: '#FBEFD9', dark: false };
    if (hr >= 12 && hr < 17) return { bg: '#FFF8EC', card: '#FFFFFF', ink: '#2E2218', mute: '#826B58', line: '#F0DFC8', acc: '#EA580C', accSoft: '#FFEDD5', ok: '#3E7C59', okSoft: '#E2F0E6', warn: '#B7791F', warnSoft: '#FBEFD9', dark: false };
    if (hr >= 17 && hr < 20) return { bg: '#241E33', card: '#312845', ink: '#F8EFEA', mute: '#B8A8C9', line: '#43375C', acc: '#FF7B54', accSoft: '#4A2B36', ok: '#65C48D', okSoft: '#213B33', warn: '#F6C162', warnSoft: '#453424', dark: true };
    if (hr >= 20)            return { bg: '#151A2C', card: '#1E253D', ink: '#F1F4FA', mute: '#96A2BF', line: '#2C3654', acc: '#E08A1E', accSoft: '#362B1D', ok: '#5CC98C', okSoft: '#1B362D', warn: '#F5C451', warnSoft: '#362F24', dark: true };
    return                          { bg: '#0B0E18', card: '#131829', ink: '#E8EEFF', mute: '#8290B3', line: '#202842', acc: '#6366F1', accSoft: '#1F2547', ok: '#5CC98C', okSoft: '#142E26', warn: '#F2C14E', warnSoft: '#2E2718', dark: true };
  }

  function skyPhase(hr) {
    if (hr >= 5 && hr < 7) return {
      greeting: 'Good dawn', phase: 'Dawn', bg: 'linear-gradient(135deg,#FDE2B8,#F5A382)',
      svg: `<svg width="30" height="30" viewBox="0 0 32 32" fill="none"><g class="sun-bob"><circle cx="16" cy="20" r="6" fill="#FF9F43"/><path d="M16 9v3M9.5 13.5l2 2M22.5 13.5l-2 2" stroke="#D96B27" stroke-width="1.8" stroke-linecap="round"/></g><path d="M5 22h22" stroke="#9A4A2E" stroke-width="2" stroke-linecap="round"/><path d="M9 25.5h14" stroke="#9A4A2E" stroke-width="1.5" stroke-linecap="round" opacity=".55"/></svg>`
    };
    if (hr >= 7 && hr < 12) return {
      greeting: 'Good morning', phase: 'Morning', bg: 'linear-gradient(135deg,#FFF1C1,#FFD27D)',
      svg: `<svg width="30" height="30" viewBox="0 0 32 32" fill="none"><g class="sun-spin" stroke="#E67E22" stroke-width="2" stroke-linecap="round"><path d="M16 4v3.5M16 24.5V28M4 16h3.5M24.5 16H28M7.5 7.5l2.5 2.5M22 22l2.5 2.5M24.5 7.5L22 10M10 22l-2.5 2.5"/></g><circle class="sun-pulse" cx="16" cy="16" r="5.8" fill="#F59E0B"/></svg>`
    };
    if (hr >= 12 && hr < 17) return {
      greeting: 'Good afternoon', phase: 'Afternoon', bg: 'linear-gradient(135deg,#FFE49E,#FFA94D)',
      svg: `<svg width="30" height="30" viewBox="0 0 32 32" fill="none"><circle class="sun-pulse" cx="16" cy="16" r="10" fill="#F59E0B" opacity=".25"/><g class="sun-spin" stroke="#D95D24" stroke-width="2" stroke-linecap="round"><path d="M16 3.5v3M16 25.5v3M3.5 16h3M25.5 16h3M7.2 7.2l2.2 2.2M22.6 22.6l2.2 2.2M24.8 7.2l-2.2 2.2M9.4 22.6l-2.2 2.2"/></g><circle cx="16" cy="16" r="6.5" fill="#F97316"/></svg>`
    };
    if (hr >= 17 && hr < 20) return {
      greeting: 'Good evening', phase: 'Evening', bg: 'linear-gradient(135deg,#F29F74,#6B5B95)',
      svg: `<svg width="30" height="30" viewBox="0 0 32 32" fill="none"><circle class="tw1" cx="24" cy="8" r="1.2" fill="#FFF3C4"/><g class="sun-bob"><circle cx="16" cy="20" r="6" fill="#FF7B54"/></g><path d="M5 21.5h22" stroke="#3D2C5E" stroke-width="2" stroke-linecap="round"/><path d="M10 25h12" stroke="#3D2C5E" stroke-width="1.5" stroke-linecap="round" opacity=".6"/></svg>`
    };
    if (hr >= 20) return {
      greeting: 'Good night', phase: 'Night', bg: 'linear-gradient(135deg,#2C3554,#1A1F36)',
      svg: `<svg width="30" height="30" viewBox="0 0 32 32" fill="none"><g class="moon-rock"><path d="M21 18.8A7.5 7.5 0 0113.2 9a7.5 7.5 0 109.8 9.8z" fill="#FDE68A"/></g><circle class="tw1" cx="23.5" cy="9" r="1.4" fill="#FEF3C7"/><circle class="tw2" cx="25" cy="15" r="1" fill="#FEF3C7"/></svg>`
    };
    return {
      greeting: 'Midnight', phase: 'Midnight', bg: 'linear-gradient(135deg,#17192B,#0B0D17)',
      svg: `<svg width="30" height="30" viewBox="0 0 32 32" fill="none"><circle class="sun-pulse" cx="15" cy="16" r="9" fill="#93C5FD" opacity=".16"/><g class="moon-rock"><path d="M20.5 19.2A7 7 0 0112.8 9.5a7 7 0 109.2 9.7z" fill="#E0E7FF"/></g><circle class="tw1" cx="23" cy="8.5" r="1.5" fill="#E0E7FF"/><circle class="tw2" cx="8" cy="10" r="1.1" fill="#BFDBFE"/><circle class="tw1" cx="25" cy="16" r="1" fill="#E0E7FF"/></svg>`
    };
  }

  /* ==================== MILESTONES & CREST MEDALLIONS ==================== */
  const MILESTONES = [
    { days: 7,   label: '1 Full Week',  short: '1 Week',   badge: 'Spark Keeper',   tier: 'Bronze Ember',  c1: '#F59E0B', c2: '#B45309', trim: '#FDE68A',
      cards: [['#FFE4A3','#F59E0B','#9A3412','#431407'], ['#FFF1C2','#EA8A2E','#7C2D12','#2E1005'], ['#FDBA74','#C2410C','#581C0C','#1C0A04']],
      q1: 'Seven days of showing up turns intention into momentum.', q2: 'Consistency beats intensity every morning.', q3: 'A spark guarded for seven days becomes a flame.' },
    { days: 14,  label: '2 Full Weeks', short: '2 Weeks',  badge: 'Steady Flame',   tier: 'Amber Torch',   c1: '#FB923C', c2: '#C2410C', trim: '#FED7AA', img: './assets/badge_14.png',
      cards: [['#FED7AA','#F97316','#9A3412','#451A03'], ['#FEF08A','#EA580C','#7C2D12','#2B0E05'], ['#FDBA74','#DC2626','#6B1212','#260707']],
      q1: 'Two weeks in — consistency is starting to feel natural.', q2: 'Your rhythm is locking in day by day.', q3: 'Fourteen straight days of keeping your word.' },
    { days: 28,  label: '4 Full Weeks', short: '4 Weeks',  badge: 'Iron Habit',     tier: 'Silver Shield', c1: '#94A3B8', c2: '#334155', trim: '#E2E8F0', img: './assets/badge_28.png',
      cards: [['#F1F5F9','#94A3B8','#334155','#0F172A'], ['#E0F2FE','#64748B','#1E293B','#090E1A'], ['#CBD5E1','#475569','#1E1B4B','#090A14']],
      q1: 'Four unbroken weeks. You kept your promise to yourself.', q2: 'Habits forged in iron do not bend easily.', q3: 'A full month of showing up without excuses.' },
    { days: 60,  label: '2 Months',     short: '2 Months', badge: 'Deep Forge',     tier: 'Cobalt Gem',    c1: '#38BDF8', c2: '#1D4ED8', trim: '#BAE6FD', img: './assets/badge_60.png',
      cards: [['#BAE6FD','#3B82F6','#1E3A8A','#0B1120'], ['#A5F3FC','#0284C7','#1E40AF','#0C1938'], ['#C7D2FE','#2563EB','#172554','#070D21']],
      q1: 'Sixty days of focus. What felt hard at first is now who you are.', q2: 'Deep work compounds silently until it is undeniable.', q3: 'Two months forged in calm, daily focus.' },
    { days: 90,  label: '3 Months',     short: '3 Months', badge: 'Quarter Master', tier: 'Emerald Crest', c1: '#34D399', c2: '#047857', trim: '#A7F3D0',
      rewardIconId: 'sky', rewardIcon: './assets/icon-sky-192.png', rewardTitle: 'Living Sky Horizon Logo',
      rewardDesc: 'Unlocks the Living Sky Horizon alternate app logo across GTask — sidebar, browser tab icon, and Android launcher.',
      cards: [['#A7F3D0','#10B981','#065F46','#022C22'], ['#D9F99D','#059669','#0F766E','#042F2E'], ['#6EE7B7','#047857','#064E3B','#021D17']],
      q1: 'A whole season of daily progress. Small hours built something real.', q2: 'Ninety days turns ambition into craft.', q3: 'One full quarter — steady as roots.' },
    { days: 150, label: '5 Months',     short: '5 Months', badge: 'Blaze Runner',   tier: 'Crimson Star',  c1: '#FB7185', c2: '#BE123C', trim: '#FECDD3',
      rewardIconId: 'crimson', rewardIcon: './assets/icon-crimson-192.png', rewardTitle: 'Crimson Ember Logo + Theme', rewardTheme: 'Crimson Ember',
      rewardDesc: 'Unlocks the molten Crimson Ember app logo and its exclusive obsidian-burgundy theme across Web & Android.',
      cards: [['#FECDD3','#F43F5E','#9F1239','#4C0519'], ['#FED7AA','#E11D48','#881337','#360717'], ['#FDA4AF','#BE123C','#6B0F2B','#260410']],
      q1: 'Five months unbroken. Few people stay this committed.', q2: 'Momentum this strong pulls the future toward you.', q3: '150 straight days of relentless craft.' },
    { days: 180, label: 'Half a Year',  short: '6 Months', badge: 'Solstice Crown', tier: 'Gold Crown',    c1: '#FACC15', c2: '#A16207', trim: '#FEF08A', img: './assets/badge_180.png',
      rewardIconId: 'solstice', rewardIcon: './assets/icon-solstice-192.png', rewardTitle: 'Solstice Gold Logo + Theme', rewardTheme: 'Solstice Gold',
      rewardDesc: 'Unlocks the brushed 24k Solstice Gold app logo and its exclusive velvet-charcoal & gold theme.',
      cards: [['#FEF9C3','#EAB308','#A16207','#422006'], ['#FDE68A','#D97706','#854D0E','#331B04'], ['#FDE047','#CA8A04','#713F12','#261403']],
      q1: 'Half a year of showing up every single day. That is rare.', q2: '180 sunrises, zero broken chains.', q3: 'Crowned by daily discipline, not luck.' },
    { days: 270, label: '9 Months',     short: '9 Months', badge: 'Aurora Sentinel',tier: 'Violet Prism',  c1: '#C084FC', c2: '#6D28D9', trim: '#E9D5FF',
      rewardIconId: 'aurora', rewardIcon: './assets/icon-aurora-192.png', rewardTitle: 'Aurora Prism Logo + Theme', rewardTheme: 'Aurora Prism',
      rewardDesc: 'Unlocks the iridescent Aurora Prism app logo and its exclusive arctic twilight teal-violet theme.',
      cards: [['#E9D5FF','#A855F7','#6B21A8','#2E1065'], ['#F5D0FE','#9333EA','#581C87','#1E0938'], ['#DDD6FE','#7C3AED','#4C1D95','#1B0A3A']],
      q1: 'Nine months strong — your discipline lights the whole path.', q2: 'Three quarters of a year, completely unbroken.', q3: 'Rare patience builds extraordinary results.' },
    { days: 365, label: '1 Full Year',  short: '1 Year',   badge: 'Eternal Sun',    tier: 'Diamond Halo',  c1: '#38BDF8', c2: '#4F46E5', trim: '#E0F2FE',
      rewardIconId: 'eternal', rewardIcon: './assets/icon-eternal-192.png', rewardTitle: 'Eternal Diamond Logo + Theme', rewardTheme: 'Eternal Diamond',
      rewardDesc: 'Unlocks the flagship diamond-faceted Eternal Sun app logo and its exclusive celestial sapphire theme.',
      cards: [['#E0F2FE','#38BDF8','#6366F1','#1E1B4B'], ['#CCFBF1','#0EA5E9','#4338CA','#17153B'], ['#BAE6FD','#6366F1','#312E81','#0D0C26']],
      q1: '365 days without breaking the chain. Mastery in motion.', q2: 'Every season conquered. A full orbit of focus.', q3: 'One whole year of becoming who you promised to be.' }
  ];

  const gradCss = arr => `linear-gradient(155deg, ${arr[0]} 0%, ${arr[1]} 38%, ${arr[2]} 78%, ${arr[3]} 100%)`;

  function soberCrestSvg(days) {
    const spec = {
      7:   { en1: '#B84A1A', en2: '#6E260B', mt1: '#FFF0C2', mt2: '#D49B54', mt3: '#7D5122',
             emb: `<path d="M50 40L54.2 55.8L70 60L54.2 64.2L50 80L45.8 64.2L30 60L45.8 55.8Z" fill="url(#mt_${days})"/><circle cx="50" cy="60" r="2.2" fill="#FFFBEB"/>` },
      90:  { en1: '#174938', en2: '#0B281E', mt1: '#F5E6BE', mt2: '#B69553', mt3: '#6E572A',
             emb: `<circle cx="50" cy="61" r="14" stroke="url(#mt_${days})" stroke-width="1.6" fill="none" opacity=".6"/><path d="M50 43l3.6 14.4L68 61l-14.4 3.6L50 79l-3.6-14.4L32 61l14.4-3.6z" fill="url(#mt_${days})"/>` },
      150: { en1: '#6E1B2F', en2: '#3D0C19', mt1: '#F7D6C8', mt2: '#C78772', mt3: '#7A483A',
             emb: `<path d="M54 42L38 62h10l-3 17 17-21H52l2-16z" fill="url(#mt_${days})"/>` },
      270: { en1: '#3F2768', en2: '#21133A', mt1: '#EEF2FF', mt2: '#A8B0C8', mt3: '#5B6278',
             emb: `<path d="M56 69A15 15 0 0143 47a15 15 0 1018 19 11 11 0 01-5 3z" fill="url(#mt_${days})"/><path d="M59 46l1.8 5.2L66 53l-5.2 1.8L59 60l-1.8-5.2L52 53l5.2-1.8z" fill="url(#mt_${days})"/>` },
      365: { en1: '#1B3363', en2: '#0E1C3A', mt1: '#F9EBC7', mt2: '#CFA85C', mt3: '#7D602B',
             emb: `<circle cx="50" cy="61" r="15.5" stroke="url(#mt_${days})" stroke-width="2" fill="none"/><circle cx="50" cy="61" r="8.5" fill="url(#mt_${days})"/>` }
    }[days] || { en1: '#334155', en2: '#0F172A', mt1: '#F8FAFC', mt2: '#94A3B8', mt3: '#475569', emb: '' };

    return `<svg viewBox="0 0 100 100" style="width:100%;height:100%" xmlns="http://www.w3.org/2000/svg">
      <defs>
        <linearGradient id="mt_${days}" x1="15%" y1="10%" x2="85%" y2="90%"><stop offset="0%" stop-color="${spec.mt1}"/><stop offset="48%" stop-color="${spec.mt2}"/><stop offset="100%" stop-color="${spec.mt3}"/></linearGradient>
        <linearGradient id="en_${days}" x1="25%" y1="15%" x2="80%" y2="90%"><stop offset="0%" stop-color="${spec.en1}"/><stop offset="100%" stop-color="${spec.en2}"/></linearGradient>
      </defs>
      <path d="M23 18h54v51c0 6-11 13-27 19-16-6-27-13-27-19V18z" fill="url(#mt_${days})"/>
      <path d="M27.5 22.5h45v45.5c0 4.2-9 10-22.5 15.2-13.5-5.2-22.5-11-22.5-15.2V22.5z" fill="url(#en_${days})"/>
      <path d="M30 25h40v42c0 3.3-7.8 8.3-20 13-12.2-4.7-20-9.7-20-13V25z" fill="none" stroke="rgba(255,245,220,.26)" stroke-width=".9"/>
      <rect x="16" y="29" width="68" height="7.5" rx="1.6" fill="url(#mt_${days})"/>
      ${spec.emb}
    </svg>`;
  }

  function medallionHtml(m, sz = 58, locked = false) {
    const glow = locked
      ? '0 4px 10px rgba(0,0,0,.22)'
      : `0 12px 26px rgba(0,0,0,.42), 0 0 18px ${m.c1}55, 0 0 0 1.5px ${m.trim}dd`;
    const inner = m.img
      ? `<img src="${m.img}" alt="${esc(m.badge)}" style="width:78%;height:78%;object-fit:contain;filter:drop-shadow(0 5px 8px rgba(0,0,0,.6))" draggable="false"/>`
      : `<div style="width:82%;height:82%;filter:drop-shadow(0 5px 8px rgba(0,0,0,.55))">${soberCrestSvg(m.days)}</div>`;
    const dial = sz >= 46
      ? `<svg class="med-ring" style="position:absolute;inset:0;width:100%;height:100%;pointer-events:none" viewBox="0 0 100 100" fill="none">
           <circle cx="50" cy="50" r="44" stroke="${m.trim}" stroke-width="1" stroke-dasharray="2 5.5" opacity=".55"/>
         </svg>`
      : '';
    return `<div style="width:${sz}px;height:${sz}px;border-radius:999px;overflow:hidden;flex-shrink:0;position:relative;display:flex;align-items:center;justify-content:center;box-shadow:${glow};background:radial-gradient(circle at 50% 42%,${m.c1}70 0%,${m.c2}cc 55%,#0E0F17 100%);${locked ? 'opacity:.45;filter:grayscale(1)' : ''}">
      ${locked ? '' : `<div class="med-rays" style="position:absolute;inset:-12px;pointer-events:none;opacity:.45;background:repeating-conic-gradient(from 0deg,${m.trim}55 0deg 10deg,transparent 10deg 30deg)"></div>
      <div class="med-aura" style="position:absolute;inset:8px;border-radius:999px;pointer-events:none;background:radial-gradient(circle,${m.trim}55 0%,transparent 68%)"></div>`}
      ${dial}
      <div class="${locked ? '' : 'badge-pop'}" style="position:relative;z-index:2;width:100%;height:100%;display:flex;align-items:center;justify-content:center">${inner}</div>
      <div style="position:absolute;inset:0;border-radius:999px;pointer-events:none;background:linear-gradient(135deg,rgba(255,255,255,.26) 0%,transparent 42%,rgba(0,0,0,.3) 100%)"></div>
    </div>`;
  }

  /* ==================== ICONS & WAVEFORM ==================== */
  const IC = {
    today: '<svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" viewBox="0 0 24 24"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11"/></svg>',
    plans: '<svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" viewBox="0 0 24 24"><path d="M9 4L3 6v14l6-2 6 2 6-2V4l-6 2-6-2zM9 4v14M15 6v14"/></svg>',
    focus: '<svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" viewBox="0 0 24 24"><circle cx="12" cy="13" r="8"/><path d="M12 9v4l2.5 2.5M9 2h6"/></svg>',
    stats: '<svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" viewBox="0 0 24 24"><path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/></svg>',
    streak:'<svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" viewBox="0 0 24 24"><path d="M12 2l2.9 6.1L22 9.2l-5 4.8 1.2 6.9L12 17.7 5.8 20.9 7 14 2 9.2l7.1-1.1L12 2z"/></svg>',
    gear:  '<svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.9" viewBox="0 0 24 24"><circle cx="12" cy="12" r="3"/><path d="M12 2v2.5M12 19.5V22M4.9 4.9l1.8 1.8M17.3 17.3l1.8 1.8M2 12h2.5M19.5 12H22M4.9 19.1l1.8-1.8M17.3 6.7l1.8-1.8"/></svg>',
    back:  '<svg width="21" height="21" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M15 18l-6-6 6-6"/></svg>',
    play:  '<svg width="15" height="15" fill="currentColor" viewBox="0 0 24 24"><path d="M7 4v16l13-8z"/></svg>',
    bell:  '<svg width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M18 8a6 6 0 10-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.7 21a2 2 0 01-3.4 0"/></svg>',
    bellLg:'<svg width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M18 8a6 6 0 10-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.73 21a2 2 0 01-3.46 0"/></svg>',
    rep:   '<svg width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M17 1l4 4-4 4M3 11V9a4 4 0 014-4h14M7 23l-4-4 4-4M21 13v2a4 4 0 01-4 4H3"/></svg>',
    dl:    '<svg width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 3v12m0 0l-4-4m4 4l4-4M4 19h16"/></svg>'
  };

  function liveFlame(sz = 18) {
    return `<svg width="${sz}" height="${sz}" viewBox="0 0 24 24" fill="none" style="display:inline-block;vertical-align:middle;flex-shrink:0">
      <circle class="fl-sp" cx="15.5" cy="5.5" r="1.2" fill="#FDE047"/>
      <path class="fl-out" d="M12.3 2.2c.3 3.4-2.8 5.2-2.8 8.3 0 1.4.8 2.4 1.8 2.8-.5-1.4.2-3 1.5-4 1.7 1.8 4.2 3.9 4.2 7.2 0 3.3-2.5 5.5-5.5 5.5S6 19.7 6 16.3c0-3.5 2.4-6.2 4.3-8.7 1.1-1.5 1.8-3.2 2-5.4z" fill="#F97316"/>
      <path class="fl-in" d="M12 10.5c1.5 1.7 2.8 3.2 2.8 5.5 0 2-1.4 3.4-3.1-3.4s-3.1-1.4-3.1-3.4c0-1.9 1.2-3.4 2.4-4.7.4-.4.7-.6 1-.8z" fill="#FDE047"/>
    </svg>`;
  }

  const WAVE_D = Array.from({ length: 28 }, (_, i) => `${i ? '' : 'M0 6 '}q7 -4.2 14 0 t14 0`).join('');
  function wavyBar(pct, col = 'var(--acc)') {
    const p = Math.max(0, Math.min(100, Number(pct) || 0));
    return `<div class="wavy-wrap">
      ${p > 0 ? `<div class="wavy-active" style="width:${p}%">
        <div class="wavy-mask">
          <svg class="wave-track" width="784" height="12" viewBox="0 0 784 12" fill="none" preserveAspectRatio="none">
            <path d="${WAVE_D}" stroke="${col}" stroke-width="3.1" stroke-linecap="round"/>
          </svg>
        </div>
        ${p < 99.5 ? `<span class="wavy-dot" style="background:${col};box-shadow:0 0 6px ${col}"></span>` : ''}
      </div>` : ''}
      ${p < 99.5 ? `<div class="wavy-rest" style="${p > 0 ? 'margin-left:6px' : ''}"></div>` : ''}
    </div>`;
  }

  /* ==================== CLEAN EMPTY STATE & PERSISTENT STORAGE ==================== */
  function createSeedState() {
    return {
      settings: {
        theme: 'Live Theme',
        appIcon: 'oled',
        simHour: null,
        liveCityName: '',
        liveCityLat: null,
        liveCityLon: null,
        liveWeatherCode: -1,
        liveTempC: null,
        liveWeatherUpdatedMs: 0,
        dailyGoalMins: 180,
        combineOneTask: true,
        focusSilence: true,
        focusVibrate: true,
        alarmTone: 'marimba',
        morningSummary: true,
        eveningCheckin: true,
        aiEndpoint: 'https://api.openai.com/v1/chat/completions',
        aiModel: 'gpt-4o-mini',
        hasEncryptedKey: false,
        seenUpdateIds: ['2.8', '2.7'],
        lastNotifiedUpdateTag: '',
        lastAnnouncedWebVersion: '',
        lastMorningRitualDay: '',
        autoStreakFreeze: true,
        smartHabitNudge: true,
        lastSmartNudgeDay: '',
        onboardingDone: false,
        fontScale: 100,
        reduceMotion: false,
        buddyId: `bd_${Math.random().toString(36).slice(2, 10)}`,
        buddyNickname: '',
        buddyShareSubject: true
      },
      plans: [],
      tasks: [],
      sessions: [],
      routineBlocks: [],
      doubts: [],
      distractions: [],
      freezeDays: [],
      buddies: []
    };
  }

  function loadState() {
    try {
      // Remove any legacy pre-seeded caches so every user starts completely clean (0-day streak)
      localStorage.removeItem('gtask_pwa_state_v1');
      localStorage.removeItem('gtask_pwa_state_v2');
      localStorage.removeItem('gtask_pwa_state_v3');
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return createSeedState();
      const parsed = JSON.parse(raw);
      if (!parsed || !Array.isArray(parsed.tasks) || !Array.isArray(parsed.sessions)) return createSeedState();
      parsed.settings = Object.assign(createSeedState().settings, parsed.settings || {});
      if (parsed.settings.theme === 'Living Sky') parsed.settings.theme = 'Live Theme';
      parsed.plans = Array.isArray(parsed.plans) ? parsed.plans : [];
      parsed.routineBlocks = Array.isArray(parsed.routineBlocks) ? parsed.routineBlocks : [];
      parsed.doubts = Array.isArray(parsed.doubts) ? parsed.doubts : [];
      parsed.distractions = Array.isArray(parsed.distractions) ? parsed.distractions : [];
      parsed.freezeDays = Array.isArray(parsed.freezeDays) ? parsed.freezeDays.filter(d => /^\d{4}-\d{2}-\d{2}$/.test(d)) : [];
      parsed.buddies = Array.isArray(parsed.buddies) ? parsed.buddies : [];
      if (!parsed.settings.buddyId || !/^[A-Za-z0-9_-]{4,28}$/.test(parsed.settings.buddyId)) {
        parsed.settings.buddyId = `bd_${Math.random().toString(36).slice(2, 10)}`;
      }
      if (![100, 115, 130].includes(Number(parsed.settings.fontScale))) {
        parsed.settings.fontScale = 100;
      }
      // Don't pop first-run onboarding over existing upgrading users who already have data
      if ((parsed.tasks.length || parsed.plans.length || parsed.sessions.length) && typeof parsed.settings.onboardingDone !== 'boolean') {
        parsed.settings.onboardingDone = true;
      } else if (parsed.tasks.length || parsed.plans.length || parsed.sessions.length) {
        parsed.settings.onboardingDone = true;
      }
      return parsed;
    } catch {
      return createSeedState();
    }
  }

  let DB = loadState();
  function saveState() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(DB)); } catch {}
  }

  /* ==================== WEB CRYPTO AES-256-GCM VAULT FOR API KEY ==================== */
  const CryptoVault = {
    openDb() {
      return new Promise((resolve, reject) => {
        const req = indexedDB.open(IDB_NAME, 1);
        req.onupgradeneeded = () => req.result.createObjectStore('keys');
        req.onsuccess = () => resolve(req.result);
        req.onerror = () => reject(req.error);
      });
    },
    async getOrCreateKey() {
      const db = await this.openDb();
      const existing = await new Promise(res => {
        const tx = db.transaction('keys', 'readonly');
        const r = tx.objectStore('keys').get('aes_master');
        r.onsuccess = () => res(r.result);
        r.onerror = () => res(null);
      });
      if (existing) return existing;
      const key = await crypto.subtle.generateKey({ name: 'AES-GCM', length: 256 }, false, ['encrypt', 'decrypt']);
      await new Promise((res, rej) => {
        const tx = db.transaction('keys', 'readwrite');
        tx.objectStore('keys').put(key, 'aes_master');
        tx.oncomplete = () => res();
        tx.onerror = () => rej(tx.error);
      });
      return key;
    },
    async saveSecret(plain) {
      const text = String(plain || '').trim();
      if (!text) return this.clearSecret();
      const key = await this.getOrCreateKey();
      const iv = crypto.getRandomValues(new Uint8Array(12));
      const ct = new Uint8Array(await crypto.subtle.encrypt({ name: 'AES-GCM', iv }, key, new TextEncoder().encode(text)));
      const db = await this.openDb();
      await new Promise((res, rej) => {
        const tx = db.transaction('keys', 'readwrite');
        tx.objectStore('keys').put({ iv: Array.from(iv), ct: Array.from(ct) }, 'ai_api_blob');
        tx.oncomplete = () => res();
        tx.onerror = () => rej(tx.error);
      });
      DB.settings.hasEncryptedKey = true;
      saveState();
    },
    async loadSecret() {
      try {
        const db = await this.openDb();
        const rec = await new Promise(res => {
          const tx = db.transaction('keys', 'readonly');
          const r = tx.objectStore('keys').get('ai_api_blob');
          r.onsuccess = () => res(r.result);
          r.onerror = () => res(null);
        });
        if (!rec) return '';
        const key = await this.getOrCreateKey();
        const plainBuf = await crypto.subtle.decrypt({ name: 'AES-GCM', iv: new Uint8Array(rec.iv) }, key, new Uint8Array(rec.ct));
        return new TextDecoder().decode(plainBuf);
      } catch {
        return '';
      }
    },
    async clearSecret() {
      try {
        const db = await this.openDb();
        await new Promise(res => {
          const tx = db.transaction('keys', 'readwrite');
          tx.objectStore('keys').delete('ai_api_blob');
          tx.oncomplete = () => res();
          tx.onerror = () => res();
        });
      } catch {}
      DB.settings.hasEncryptedKey = false;
      saveState();
    }
  };

  /* ==================== RUNTIME UI STATE ==================== */
  const UI = {
    tab: 'today',         // 'today' | 'plans' | 'focus' | 'stats'
    sub: null,            // null | 'taskDetail' | 'planDetail' | 'newPlan' | 'dayBreakdown' | 'streak' | 'settings'
    filter: 'Today',
    taskLimit: 80,
    selectedTaskId: null,
    selectedPlanId: null,
    breakdownDay: toDayKey(),
    selectedHour: 9,
    actSlide: 0,
    selectedMonthIdx: null,
    selectedMilestoneIdx: 0,
    cardSlot: 0,
    shareVibe: 0,
    tourStep: 0,
    modal: null,          // null | 'quickAdd' | 'logTime' | 'sharePass' | 'liveCity' | 'qrBeam' | 'incomingBeam' | 'confirmClear' | 'morningRitual' | 'routineEditor' | 'postFocus' | 'onboardingTour' | 'quickActions'
    ritualLeftoverMode: 'autofit', // 'autofit' | 'spread' | 'keep'
    doubtFilter: 'open',  // 'open' | 'resolved'
    focusPanel: 'music',  // 'music' | 'doubts' | 'sessions'
    settingsTab: 'appearance', // 'appearance' | 'schedule' | 'sync' | 'help' | 'privacy'
    guideTab: 'today',    // 'today' | 'plans' | 'focus' | 'stats' | 'streak' | 'sync'
    postFocus: null,      // { sessionId, title, subject, secs, distractions }
    qrTab: 'show',        // 'show' | 'scan'
    qrMode: 'link',       // 'link' | 'raw'
    qrPayloadCache: '',
    qrCameraActive: false,
    incomingBeamCode: '',
    incomingBeamSummary: '',
    buddyTab: 'show',     // 'show' | 'scan'
    buddyMode: 'link',    // 'link' | 'raw'
    incomingBuddyCode: '',
    incomingBuddyPreview: null,
    storyDraft: {
      dayNum: 1,
      courseTitle: 'DSA & System Design',
      milestoneLine: '',
      vibe: 0
    },
    notif: {
      open: false,
      filter: 'all',      // 'all' | 'new' | 'fix' | 'sec'
      latestTag: '',
      latestVersion: '',
      releaseBullets: [],
      hasUpdate: false,
      checked: false
    },
    deferredInstallPrompt: null,
    ringingTask: null,
    firedAlarms: new Set(),
    // New Plan Wizard state
    wiz: {
      step: 1,
      mode: null,         // 'paste' | 'blank' | null
      pasteText: '',
      blankTitle: '',
      blankMonth: 'Month 1 · Core Topics',
      blankTopics: 'Day 1: Foundations | Solve 3 warmup problems\nDay 2: Core concepts | Build mini exercise\nDay 3: Review & practice | Timed drill',
      draft: null,
      startDay: toDayKey(),
      oneTaskPerDay: true,
      keepSundaysFree: true,
      busy: false
    },
    // Active Focus Session state
    focus: {
      phase: 'setup',     // 'setup' | 'waiting' | 'running' | 'paused'
      title: '',
      subject: 'Focus',
      taskId: null,
      secs: 0,
      startedAtLabel: '',
      startedMs: 0,
      silence: true,
      vibrate: true,
      distractions: 0,
      distractionTags: [],
      showDistractPicker: false
    },
    music: {
      visible: false,
      minimized: false,
      pos: null,
      mode: 'ambient',
      playing: false,
      userPaused: false,
      trackIdx: 0,
      title: 'Warm Brown Noise · Focus Soundscape',
      artUrl: '',
      ytUrlInput: '',
      ytVideoId: '',
      ytListId: ''
    }
  };

  /* ==================== FOCUS MUSIC ENGINE (YOUTUBE + AMBIENT, 30-40% CAP) ==================== */
  const AMBIENT_TRACKS = [
    { id: 'brown', title: 'Warm Brown Noise · Deep Focus', sub: 'Offline Soundscape' },
    { id: 'rain',  title: 'Midnight Rain · Calm Study',    sub: 'Offline Soundscape' },
    { id: 'drone', title: 'Velvet Lo-Fi Drone · Flow',     sub: 'Offline Soundscape' }
  ];
  let ambientNodes = null;
  let ytPlayer = null;
  let ytApiLoaded = false;

  function stopAmbientAudio() {
    if (ambientNodes) {
      try { ambientNodes.stop(); } catch {}
      ambientNodes = null;
    }
  }

  function startAmbientAudio(trackId, capPercent) {
    stopAmbientAudio();
    const ctx = ensureAudio();
    if (!ctx) return;
    const gainVal = Math.min(0.4, Math.max(0.05, (capPercent / 100) * 0.42));
    const master = ctx.createGain();
    master.gain.setValueAtTime(0.001, ctx.currentTime);
    master.gain.linearRampToValueAtTime(gainVal, ctx.currentTime + 0.35);
    master.connect(ctx.destination);

    const stopList = [];
    if (trackId === 'drone') {
      [110, 164.81, 220].forEach((freq, i) => {
        const osc = ctx.createOscillator();
        const f = ctx.createBiquadFilter();
        const g = ctx.createGain();
        osc.type = i === 1 ? 'triangle' : 'sine';
        osc.frequency.setValueAtTime(freq, ctx.currentTime);
        f.type = 'lowpass';
        f.frequency.setValueAtTime(340, ctx.currentTime);
        g.gain.setValueAtTime(i === 0 ? 0.45 : 0.25, ctx.currentTime);
        osc.connect(f); f.connect(g); g.connect(master);
        osc.start();
        stopList.push(() => { try { osc.stop(); } catch {} });
      });
    } else {
      const bufSize = ctx.sampleRate * 3;
      const buf = ctx.createBuffer(1, bufSize, ctx.sampleRate);
      const data = buf.getChannelData(0);
      let lastOut = 0;
      for (let i = 0; i < bufSize; i++) {
        const white = Math.random() * 2 - 1;
        if (trackId === 'brown') {
          lastOut = (lastOut + 0.02 * white) / 1.02;
          data[i] = lastOut * 3.2;
        } else {
          lastOut = 0.85 * lastOut + 0.15 * white;
          data[i] = lastOut * 1.4;
        }
      }
      const src = ctx.createBufferSource();
      src.buffer = buf;
      src.loop = true;
      const filter = ctx.createBiquadFilter();
      filter.type = trackId === 'brown' ? 'lowpass' : 'bandpass';
      filter.frequency.setValueAtTime(trackId === 'brown' ? 280 : 900, ctx.currentTime);
      if (trackId !== 'brown') filter.Q.setValueAtTime(0.6, ctx.currentTime);
      src.connect(filter);
      filter.connect(master);
      src.start();
      stopList.push(() => { try { src.stop(); } catch {} });
    }

    ambientNodes = {
      master,
      setCap(pct) {
        const nextGain = Math.min(0.4, Math.max(0.05, (pct / 100) * 0.42));
        master.gain.setTargetAtTime(nextGain, ctx.currentTime, 0.08);
      },
      stop() {
        stopList.forEach(fn => fn());
        try { master.disconnect(); } catch {}
      }
    };
  }

  function parseYouTubeUrl(raw) {
    try {
      const u = new URL(String(raw || '').trim());
      const h = u.hostname.toLowerCase();
      if (!/^(www\.|m\.|music\.)?(youtube\.com|youtu\.be)$/.test(h)) return null;
      let videoId = '';
      const listId = (u.searchParams.get('list') || '').replace(/[^A-Za-z0-9_-]/g, '');
      if (h.includes('youtu.be')) {
        videoId = u.pathname.replace(/^\//, '').split('/')[0].replace(/[^A-Za-z0-9_-]/g, '');
      } else if (/^\/(shorts|embed|live)\//.test(u.pathname)) {
        videoId = (u.pathname.split('/')[2] || '').replace(/[^A-Za-z0-9_-]/g, '');
      } else {
        videoId = (u.searchParams.get('v') || '').replace(/[^A-Za-z0-9_-]/g, '');
      }
      if (!videoId && !listId) return null;
      return { videoId, listId };
    } catch {
      return null;
    }
  }

  function ensureYouTubeApi(cb) {
    if (window.YT && window.YT.Player) { cb(); return; }
    window.onYouTubeIframeAPIReady = () => cb();
    if (!ytApiLoaded) {
      ytApiLoaded = true;
      const s = document.createElement('script');
      s.src = 'https://www.youtube.com/iframe_api';
      s.async = true;
      document.head.appendChild(s);
    }
  }

  function fetchYouTubeOEmbed(videoId) {
    if (!videoId) return;
    const url = `https://www.youtube.com/oembed?url=${encodeURIComponent('https://www.youtube.com/watch?v=' + videoId)}&format=json`;
    fetch(url).then(r => (r.ok ? r.json() : null)).then(data => {
      if (!data || UI.music.mode !== 'youtube') return;
      if (data.title) {
        UI.music.title = data.author_name ? `${data.title} — ${data.author_name}` : data.title;
      }
      if (data.thumbnail_url) {
        UI.music.artUrl = data.thumbnail_url;
      }
      renderMusicIsland();
    }).catch(() => {});
  }

  function playYouTubeInIsland(videoId, listId) {
    stopAmbientAudio();
    UI.music.mode = 'youtube';
    UI.music.visible = true;
    UI.music.playing = true;
    UI.music.userPaused = false;
    UI.music.ytVideoId = videoId;
    UI.music.ytListId = listId;
    UI.music.artUrl = videoId ? `https://i.ytimg.com/vi/${videoId}/mqdefault.jpg` : '';
    UI.music.title = listId ? 'Loading YouTube playlist...' : 'Loading YouTube track...';
    renderMusicIsland();
    if (videoId) fetchYouTubeOEmbed(videoId);

    if (ytPlayer && typeof ytPlayer.destroy === 'function') {
      try { ytPlayer.destroy(); } catch {}
    }
    ytPlayer = null;
    const host = $('yt-hidden-host');
    if (!host) return;
    host.innerHTML = '';

    const params = new URLSearchParams({
      enablejsapi: '1',
      autoplay: '1',
      controls: '0',
      playsinline: '1',
      rel: '0',
      modestbranding: '1',
      origin: window.location.origin
    });
    let src;
    if (videoId) {
      if (listId) params.set('list', listId);
      src = `https://www.youtube.com/embed/${encodeURIComponent(videoId)}?${params.toString()}`;
    } else {
      params.set('listType', 'playlist');
      params.set('list', listId);
      src = `https://www.youtube.com/embed/videoseries?${params.toString()}`;
    }

    const ifr = document.createElement('iframe');
    ifr.id = 'yt-player-frame';
    ifr.width = '220';
    ifr.height = '220';
    ifr.title = 'GTask focus audio';
    ifr.setAttribute('allow', 'autoplay; encrypted-media');
    ifr.setAttribute('referrerpolicy', 'strict-origin-when-cross-origin');
    ifr.src = src;
    host.appendChild(ifr);

    ensureYouTubeApi(() => {
      ytPlayer = new window.YT.Player('yt-player-frame', {
        events: {
          onReady: e => {
            e.target.unMute();
            if (!UI.music.userPaused) e.target.playVideo();
            setTimeout(() => { syncYtMetadata(e.target); renderMusicIsland(); }, 600);
          },
          onStateChange: e => {
            const S = window.YT.PlayerState;
            if (e.data === S.PLAYING) {
              try { e.target.unMute(); } catch {}
              UI.music.playing = true;
            } else if (e.data === S.PAUSED || e.data === S.ENDED) {
              UI.music.playing = false;
            } else {
              syncYtMetadata(e.target);
              renderMusicIsland();
              return;
            }
            syncYtMetadata(e.target);
            renderMusicIsland();
          },
          onError: e => {
            const code = e && e.data;
            UI.music.playing = false;
            UI.music.title = (code === 101 || code === 150 || code === 153)
              ? 'This video blocks embedding — try another link'
              : `YouTube playback error (${code || 'blocked'})`;
            renderMusicIsland();
            toast(UI.music.title);
          }
        }
      });
    });
  }

  function syncYtMetadata(player) {
    try {
      const data = player.getVideoData && player.getVideoData();
      if (data && data.title) {
        UI.music.title = data.author ? `${data.title} — ${data.author}` : data.title;
      }
      if (data && data.video_id) {
        UI.music.artUrl = `https://i.ytimg.com/vi/${data.video_id}/mqdefault.jpg`;
      }
    } catch {}
  }

  function playAmbientInIsland(idx) {
    if (ytPlayer && typeof ytPlayer.pauseVideo === 'function') {
      try { ytPlayer.pauseVideo(); } catch {}
    }
    const i = ((idx % AMBIENT_TRACKS.length) + AMBIENT_TRACKS.length) % AMBIENT_TRACKS.length;
    const tr = AMBIENT_TRACKS[i];
    UI.music.mode = 'ambient';
    UI.music.trackIdx = i;
    UI.music.visible = true;
    UI.music.playing = true;
    UI.music.title = tr.title;
    UI.music.artUrl = '';
    startAmbientAudio(tr.id, 35);
    renderMusicIsland();
    if (UI.tab === 'focus' && !UI.sub && UI.focus.phase === 'setup') {
      document.querySelectorAll('[data-action="play-ambient"]').forEach(btn => {
        btn.classList.toggle('on', Number(btn.dataset.idx) === i);
      });
    }
  }

  function clampMusicIslandPos() {
    if (!UI.music.pos || !UI.music.visible) return;
    const layer = $('music-island-layer');
    const w = (layer && layer.offsetWidth) || (UI.music.minimized ? 132 : 300);
    const h = (layer && layer.offsetHeight) || 64;
    const maxL = Math.max(8, window.innerWidth - w - 8);
    const maxT = Math.max(8, window.innerHeight - h - 8);
    UI.music.pos.x = Math.max(8, Math.min(maxL, UI.music.pos.x));
    UI.music.pos.y = Math.max(8, Math.min(maxT, UI.music.pos.y));
    if (layer && !layer.classList.contains('hidden')) {
      layer.classList.add('custom-pos');
      layer.style.left = `${UI.music.pos.x}px`;
      layer.style.top = `${UI.music.pos.y}px`;
    }
  }
  window.addEventListener('resize', clampMusicIslandPos);

  function bindIslandDrag(layer) {
    const pill = layer.querySelector('.music-island');
    if (!pill) return;
    let dragging = false, startX = 0, startY = 0, origL = 0, origT = 0;

    pill.addEventListener('pointerdown', e => {
      if (e.target.closest('button')) return;
      dragging = true;
      const rect = layer.getBoundingClientRect();
      startX = e.clientX;
      startY = e.clientY;
      origL = rect.left;
      origT = rect.top;
      pill.setPointerCapture(e.pointerId);
    });

    pill.addEventListener('pointermove', e => {
      if (!dragging) return;
      const rect = layer.getBoundingClientRect();
      const maxL = Math.max(8, window.innerWidth - rect.width - 8);
      const maxT = Math.max(8, window.innerHeight - rect.height - 8);
      const nextL = Math.max(8, Math.min(maxL, origL + (e.clientX - startX)));
      const nextT = Math.max(8, Math.min(maxT, origT + (e.clientY - startY)));
      UI.music.pos = { x: Math.round(nextL), y: Math.round(nextT) };
      layer.classList.add('custom-pos');
      layer.style.left = `${UI.music.pos.x}px`;
      layer.style.top = `${UI.music.pos.y}px`;
    });

    const endDrag = () => { dragging = false; };
    pill.addEventListener('pointerup', endDrag);
    pill.addEventListener('pointercancel', endDrag);
  }

  function renderMusicIsland() {
    const layer = $('music-island-layer');
    if (!layer) return;
    const m = UI.music;
    if (!m.visible) {
      document.body.classList.remove('music-island-open');
      layer.classList.add('hidden');
      layer.innerHTML = '';
      layer.dataset.sig = '';
      return;
    }
    document.body.classList.add('music-island-open');
    const wasHidden = layer.classList.contains('hidden');
    layer.classList.remove('hidden');
    layer.classList.toggle('mini', !!m.minimized);
    if (m.pos) {
      const maxL = Math.max(8, window.innerWidth - (m.minimized ? 132 : 300) - 8);
      const maxT = Math.max(8, window.innerHeight - 64 - 8);
      m.pos.x = Math.max(8, Math.min(maxL, m.pos.x));
      m.pos.y = Math.max(8, Math.min(maxT, m.pos.y));
      layer.classList.add('custom-pos');
      layer.style.left = `${m.pos.x}px`;
      layer.style.top = `${m.pos.y}px`;
    } else {
      layer.classList.remove('custom-pos');
      layer.style.left = '';
      layer.style.top = '';
    }

    const playIcon = m.playing
      ? '<svg width="18" height="18" fill="currentColor" viewBox="0 0 24 24"><rect x="6" y="4" width="4" height="16" rx="1.2"/><rect x="14" y="4" width="4" height="16" rx="1.2"/></svg>'
      : '<svg width="18" height="18" fill="currentColor" viewBox="0 0 24 24"><path d="M7 4.5v15l12.5-7.5z"/></svg>';

    const artInner = m.artUrl
      ? `<img src="${esc(m.artUrl)}" alt="Cover" />`
      : `<svg width="16" height="16" fill="none" stroke="#fff" stroke-width="2" viewBox="0 0 24 24"><path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/></svg>`;

    const mountedBefore = !wasHidden && !!layer.firstElementChild;
    const html = m.minimized ? `
      <div class="music-island mini-pill ${m.playing ? '' : 'paused'} ${mountedBefore ? 'no-pop' : ''}" title="Drag to move · Click expand for full controls">
        <div class="island-art ${m.playing ? 'spinning' : ''}">${artInner}</div>
        <button data-action="music-toggle" class="island-btn" aria-label="${m.playing ? 'Pause' : 'Play'}">${playIcon}</button>
        <button data-action="music-minimize" class="island-close" aria-label="Expand music island" title="Expand">⤢</button>
      </div>
    ` : `
      <div class="music-island ${m.playing ? '' : 'paused'} ${mountedBefore ? 'no-pop' : ''}" title="Drag anywhere on screen">
        <div class="island-art ${m.playing ? 'spinning' : ''}">${artInner}</div>
        <div class="island-body">
          <div class="island-top">
            <div class="island-marquee-wrap">
              <span class="island-marquee">${esc(m.title)}</span>
            </div>
          </div>
          <div class="island-controls">
            <button data-action="music-prev" class="island-btn" aria-label="Previous">
              <svg width="16" height="16" fill="currentColor" viewBox="0 0 24 24"><path d="M6 6h2v12H6zm3.5 6l8.5 6V6z"/></svg>
            </button>
            <button data-action="music-toggle" class="island-btn" aria-label="${m.playing ? 'Pause' : 'Play'}">
              ${playIcon}
            </button>
            <button data-action="music-next" class="island-btn" aria-label="Next">
              <svg width="16" height="16" fill="currentColor" viewBox="0 0 24 24"><path d="M16 6h2v12h-2zM6 18l8.5-6L6 6z"/></svg>
            </button>
          </div>
        </div>
        <div class="island-actions-col">
          <button data-action="music-minimize" class="island-close" aria-label="Minimize" title="Minimize">−</button>
          <button data-action="music-close" class="island-close" aria-label="Close" title="Close">✕</button>
        </div>
        <svg class="island-wave-svg" viewBox="0 0 260 28" preserveAspectRatio="none" aria-hidden="true">
          <defs>
            <linearGradient id="iw1" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stop-color="#F59E0B" stop-opacity="0"/>
              <stop offset="30%" stop-color="#F97316" stop-opacity="0.85"/>
              <stop offset="55%" stop-color="#FDBA74" stop-opacity="0.95"/>
              <stop offset="80%" stop-color="#F59E0B" stop-opacity="0.8"/>
              <stop offset="100%" stop-color="#F59E0B" stop-opacity="0"/>
            </linearGradient>
            <linearGradient id="iw2" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stop-color="#FED7AA" stop-opacity="0"/>
              <stop offset="45%" stop-color="#FECACA" stop-opacity="0.88"/>
              <stop offset="70%" stop-color="#FB923C" stop-opacity="0.78"/>
              <stop offset="100%" stop-color="#FB923C" stop-opacity="0"/>
            </linearGradient>
          </defs>
          <path class="island-w1" d="M10 28 Q 55 12, 95 20 T 175 14 T 250 28 Z" fill="url(#iw1)" />
          <path class="island-w2" d="M24 28 Q 78 6, 130 18 T 236 28 Z" fill="url(#iw2)" />
          <path class="island-w3" d="M40 28 Q 95 16, 145 8 T 220 28 Z" fill="url(#iw1)" opacity="0.72" />
        </svg>
      </div>
    `;
    const sig = html.replace(/ no-pop/g, '');
    if (mountedBefore && layer.dataset.sig === sig) return;
    layer.dataset.sig = sig;
    layer.innerHTML = html;
    bindIslandDrag(layer);
    const artImg = layer.querySelector('.island-art img');
    if (artImg) {
      artImg.addEventListener('error', () => {
        const holder = artImg.parentElement;
        artImg.remove();
        if (holder) holder.innerHTML = '<svg width="16" height="16" fill="none" stroke="#fff" stroke-width="2" viewBox="0 0 24 24"><path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/></svg>';
        UI.music.artUrl = '';
      }, { once: true });
    }
  }

  /* ==================== ANALYTICS & STREAK COMPUTATIONS ==================== */
  function getRealActiveDaySet() {
    const set = new Set();
    DB.sessions.forEach(s => { if ((s.secs || 0) >= 60) set.add(s.dayKey); });
    DB.tasks.forEach(t => { if (t.done && t.dueDay) set.add(t.dueDay); });
    return set;
  }

  function getActiveDaySet() {
    const set = getRealActiveDaySet();
    (DB.freezeDays || []).forEach(d => { if (/^\d{4}-\d{2}-\d{2}$/.test(d)) set.add(d); });
    return set;
  }

  function computeStreakShieldStatus() {
    const realSet = getRealActiveDaySet();
    const freezeSet = new Set((DB.freezeDays || []).filter(d => !realSet.has(d)));
    const realCount = realSet.size;
    const earnedTotal = Math.floor(realCount / 7);
    const usedCount = freezeSet.size;
    const available = Math.max(0, Math.min(3, earnedTotal - usedCount));
    const daysIntoNext = realCount % 7;
    const daysToNext = 7 - daysIntoNext;

    // Find most recent unprotected 1-day missed gap in the last 7 days where prior day was active
    const today = toDayKey();
    const effective = getActiveDaySet();
    let repairableDay = '';
    for (let back = 1; back <= 7; back++) {
      const cand = addDays(today, -back);
      if (!effective.has(cand) && effective.has(addDays(cand, -1))) {
        repairableDay = cand;
        break;
      }
    }

    return {
      realCount,
      earnedTotal,
      usedCount,
      available,
      maxHeld: 3,
      daysIntoNext,
      daysToNext,
      freezeDays: Array.from(freezeSet).sort().reverse(),
      repairableDay
    };
  }

  function autoProtectStreakWithFreezeIfNeeded() {
    if (DB.settings.autoStreakFreeze === false) return false;
    const st = computeStreakShieldStatus();
    if (st.available <= 0) return false;
    const today = toDayKey();
    const yesterday = addDays(today, -1);
    const twoDaysAgo = addDays(today, -2);
    const effective = getActiveDaySet();
    if (!effective.has(yesterday) && effective.has(twoDaysAgo)) {
      DB.freezeDays = Array.from(new Set([...(DB.freezeDays || []), yesterday]));
      saveState();
      return true;
    }
    return false;
  }

  function computeCurrentStreak() {
    const set = getActiveDaySet();
    if (!set.size) return 0;
    let cur = toDayKey();
    if (!set.has(cur)) cur = addDays(cur, -1);
    let streak = 0;
    while (set.has(cur)) {
      streak++;
      cur = addDays(cur, -1);
    }
    return streak;
  }

  function computeBestStreak() {
    const sorted = Array.from(getActiveDaySet()).sort();
    if (!sorted.length) return 0;
    let best = 1, cur = 1;
    for (let i = 1; i < sorted.length; i++) {
      if (addDays(sorted[i - 1], 1) === sorted[i]) {
        cur++;
        if (cur > best) best = cur;
      } else {
        cur = 1;
      }
    }
    return best;
  }

  function computeMonthlyTotals() {
    const now = new Date();
    const curYm = `${now.getFullYear()}-${pad2(now.getMonth() + 1)}`;
    const map = new Map();
    DB.sessions.forEach(s => {
      const ym = String(s.dayKey || '').slice(0, 7);
      if (/^\d{4}-\d{2}$/.test(ym)) map.set(ym, (map.get(ym) || 0) + (s.secs || 0));
    });
    let earliest = new Date(now.getFullYear(), now.getMonth() - 5, 1);
    map.forEach((_, ym) => {
      const [y, m] = ym.split('-').map(Number);
      const dt = new Date(y, m - 1, 1);
      if (dt < earliest) earliest = dt;
    });
    const out = [];
    const cursor = new Date(earliest.getFullYear(), earliest.getMonth(), 1);
    const end = new Date(now.getFullYear(), now.getMonth(), 1);
    while (cursor <= end) {
      const ym = `${cursor.getFullYear()}-${pad2(cursor.getMonth() + 1)}`;
      const hrs = +((map.get(ym) || 0) / 3600).toFixed(1);
      const lbl = cursor.toLocaleDateString('en-US', { month: 'short' });
      const full = cursor.toLocaleDateString('en-US', { month: 'long', year: 'numeric' }) + (ym === curYm ? ' (so far)' : '');
      out.push({ ym, lbl, full, hrs });
      cursor.setMonth(cursor.getMonth() + 1);
    }
    return out;
  }

  function computePlanProgress(plan) {
    let total = 0, done = 0;
    (plan.months || []).forEach(m => (m.weeks || []).forEach(w => (w.days || []).forEach(d => {
      total++;
      if (d.done) done++;
    })));
    return { total, done, pct: total ? Math.round((done / total) * 100) : 0 };
  }

  /* ==================== HIGH-IMPACT ENGINES (LECTURES, ROUTINE AUTO-SCHEDULER & DISTRACTIONS) ==================== */
  function computeLectureForecast(plan) {
    const total = Math.max(0, Number(plan && plan.totalLectures) || 0);
    const done = Math.max(0, Math.min(total || 999999, Number(plan && plan.completedLectures) || 0));
    if (total <= 0) return null;
    const pct = Math.min(100, Math.round((done / total) * 100));
    const rem = Math.max(0, total - done);
    const today = toDayKey();
    const startDay = (plan && plan.startDay) ? plan.startDay : today;
    const daysElapsed = Math.max(1, Math.round((parseDayKey(today) - parseDayKey(startDay)) / 86400000) + 1);
    const pacePerDay = done > 0 ? (done / daysElapsed) : 0;

    if (rem === 0) {
      return {
        total, done, pct: 100, rem: 0, pacePerDay, estFinishDay: today,
        statusKind: 'done',
        headline: `✓ All ${total} lectures completed!`,
        subline: plan.targetDay ? `Finished ahead of ${formatHumanDate(plan.targetDay)} access expiry` : 'Course 100% complete'
      };
    }

    const estDaysNeeded = pacePerDay > 0 ? Math.ceil(rem / pacePerDay) : null;
    const estFinishDay = estDaysNeeded !== null ? addDays(today, estDaysNeeded) : null;

    if (plan.targetDay) {
      const daysLeft = Math.round((parseDayKey(plan.targetDay) - parseDayKey(today)) / 86400000);
      if (daysLeft < 0) {
        return {
          total, done, pct, rem, pacePerDay, estFinishDay,
          statusKind: 'behind',
          headline: `⚠ Access expired ${Math.abs(daysLeft)}d ago · ${rem} lecture${rem === 1 ? '' : 's'} remaining`,
          subline: `Extend deadline date if you renewed course access`
        };
      }
      if (daysLeft === 0) {
        return {
          total, done, pct, rem, pacePerDay, estFinishDay,
          statusKind: 'behind',
          headline: `⚡ Access expires today · ${rem} lecture${rem === 1 ? '' : 's'} left`,
          subline: `Focus on priority remaining lectures today`
        };
      }
      const reqPerDay = +(rem / daysLeft).toFixed(1);
      if (pacePerDay > 0 && estDaysNeeded !== null && estFinishDay) {
        const margin = daysLeft - estDaysNeeded;
        if (margin >= 0) {
          return {
            total, done, pct, rem, pacePerDay, estFinishDay, reqPerDay, margin,
            statusKind: 'ahead',
            headline: `At this pace (${pacePerDay.toFixed(1)}/day) you'll finish on ${formatHumanDate(estFinishDay)} — ${margin === 0 ? 'right on expiry day!' : `${margin}d before access expires!`}`,
            subline: `${rem} lectures left · ${reqPerDay}/day required before ${formatHumanDate(plan.targetDay)}`
          };
        }
        return {
          total, done, pct, rem, pacePerDay, estFinishDay, reqPerDay, margin,
          statusKind: 'behind',
          headline: `At ${pacePerDay.toFixed(1)}/day you'd finish ${formatHumanDate(estFinishDay)} (${Math.abs(margin)}d after expiry)`,
          subline: `Step up to ${reqPerDay} lectures/day to beat ${formatHumanDate(plan.targetDay)} expiry`
        };
      }
      return {
        total, done, pct, rem, pacePerDay: 0, estFinishDay: null, reqPerDay,
        statusKind: reqPerDay > 3 ? 'behind' : 'neutral',
        headline: `Do ${reqPerDay} lectures/day to finish all ${total} before ${formatHumanDate(plan.targetDay)} (${daysLeft}d left)`,
        subline: `Tick +1 lecture as you watch to see your live completion date forecast`
      };
    }

    if (pacePerDay > 0 && estFinishDay) {
      return {
        total, done, pct, rem, pacePerDay, estFinishDay,
        statusKind: 'ahead',
        headline: `At ${pacePerDay.toFixed(1)} lectures/day, estimated finish: ${formatHumanDate(estFinishDay)}`,
        subline: `Pin your course expiry date below to track days-ahead buffer`
      };
    }
    return {
      total, done, pct, rem, pacePerDay: 0, estFinishDay: null,
      statusKind: 'neutral',
      headline: `${rem} of ${total} lectures left · Tick +1 as you progress`,
      subline: `Pin an access expiry date below for a live completion forecast`
    };
  }

  function fmtClock24(mins) {
    const m = ((Math.round(mins) % 1440) + 1440) % 1440;
    return `${pad2(Math.floor(m / 60))}:${pad2(m % 60)}`;
  }

  function fmtClock12(mins) {
    const m = ((Math.round(mins) % 1440) + 1440) % 1440;
    const hr24 = Math.floor(m / 60);
    const mn = m % 60;
    const ap = hr24 >= 12 ? 'PM' : 'AM';
    const hr12 = hr24 % 12 || 12;
    return `${hr12}:${pad2(mn)} ${ap}`;
  }

  function parseClockToMins(hhmm) {
    if (typeof hhmm !== 'string') return null;
    const m = hhmm.trim().match(/^(\d{1,2}):(\d{2})$/);
    if (!m) return null;
    const h = Number(m[1]), mn = Number(m[2]);
    if (h < 0 || h > 23 || mn < 0 || mn > 59) return null;
    return h * 60 + mn;
  }

  function buildCreatorStudentPreset() {
    const base = Date.now();
    return [
      { id: base + 1, title: 'Sleep', category: 'sleep', startMins: 240, endMins: 600, daysMask: 127, enabled: true },           // 04:00 – 10:00
      { id: base + 2, title: 'Breakfast', category: 'meal', startMins: 600, endMins: 630, daysMask: 127, enabled: true },        // 10:00 – 10:30
      { id: base + 3, title: 'Lunch & Power Nap', category: 'meal', startMins: 780, endMins: 900, daysMask: 127, enabled: true },// 13:00 – 15:00
      { id: base + 4, title: 'Dinner', category: 'meal', startMins: 1200, endMins: 1320, daysMask: 127, enabled: true },         // 20:00 – 22:00
      { id: base + 5, title: 'Night Writing', category: 'work', startMins: 1410, endMins: 120, daysMask: 127, enabled: true },   // 23:30 – 02:00
      { id: base + 6, title: 'YouTube Recording / Editing', category: 'work', startMins: 120, endMins: 240, daysMask: 127, enabled: true } // 02:00 – 04:00
    ];
  }

  function dayOfWeekBit(dayKey) {
    // JS getDay(): 0=Sun, 1=Mon..6=Sat -> bit 0=Mon .. bit 6=Sun
    const jsDay = parseDayKey(dayKey).getDay();
    return (jsDay + 6) % 7;
  }

  function formatDaysMaskLabel(mask) {
    const m = (Number(mask) || 127) & 127;
    if (m === 127) return 'Every day';
    if (m === 31) return 'Mon–Fri';
    if (m === 63) return 'Mon–Sat';
    if (m === 96) return 'Weekends';
    const names = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    return names.filter((_, i) => (m & (1 << i)) !== 0).join(', ');
  }

  function buildDayBusyTimeline(dayKey, fixedTasks = []) {
    const busy = new Uint8Array(1440);
    const bitToday = dayOfWeekBit(dayKey);
    const bitPrev = dayOfWeekBit(addDays(dayKey, -1));
    const blocks = Array.isArray(DB.routineBlocks) ? DB.routineBlocks : [];

    blocks.forEach(rb => {
      if (!rb || !rb.enabled) return;
      const mask = (Number(rb.daysMask) || 127) & 127;
      const st = ((rb.startMins % 1440) + 1440) % 1440;
      const en = ((rb.endMins % 1440) + 1440) % 1440;
      if (st === en) return;
      if (st < en) {
        if ((mask & (1 << bitToday)) !== 0) {
          for (let m = st; m < en; m++) busy[m] = 1;
        }
      } else {
        // Overnight block: [st..1439] on start day, [0..en-1] on following morning
        if ((mask & (1 << bitToday)) !== 0) {
          for (let m = st; m < 1440; m++) busy[m] = 1;
        }
        if ((mask & (1 << bitPrev)) !== 0) {
          for (let m = 0; m < en; m++) busy[m] = 1;
        }
      }
    });

    fixedTasks.forEach(t => {
      const st = parseClockToMins(t.time);
      if (st === null) return;
      const dur = Math.max(20, Math.min(240, Number(t.plannedMins) || 45));
      const end = Math.min(1440, st + dur + 10);
      for (let m = st; m < end; m++) busy[m] = 2;
    });

    return busy;
  }

  function isTaskCollidingWithRoutine(task, dayKey = task.dueDay) {
    const st = parseClockToMins(task.time);
    if (st === null) return false;
    const busy = buildDayBusyTimeline(dayKey, []);
    const dur = Math.max(20, Math.min(180, Number(task.plannedMins) || 45));
    for (let m = st; m < Math.min(1440, st + dur); m++) {
      if (busy[m] === 1) return true;
    }
    return false;
  }

  function computeFreeStudyWindows(dayKey, { respectClockNow = true, fixedTasks = [] } = {}) {
    const today = toDayKey();
    const busy = buildDayBusyTimeline(dayKey, fixedTasks);
    let minStart = 0;
    if (respectClockNow && dayKey === today) {
      const now = new Date();
      const rawNow = now.getHours() * 60 + now.getMinutes() + 10;
      minStart = Math.min(1440, Math.ceil(rawNow / 15) * 15);
    } else if (! (DB.routineBlocks && DB.routineBlocks.some(b => b.enabled))) {
      // Sensible daytime window (08:30 – 22:30) if user hasn't added routine blocks yet
      minStart = Math.max(minStart, 510);
      for (let m = 1350; m < 1440; m++) busy[m] = 1;
    }

    const windows = [];
    let i = minStart;
    while (i < 1440) {
      while (i < 1440 && busy[i] !== 0) i++;
      if (i >= 1440) break;
      // Snap start to clean 5-minute mark
      const winStart = Math.ceil(i / 5) * 5;
      let j = winStart;
      while (j < 1440 && busy[j] === 0) j++;
      if (j - winStart >= 25) {
        windows.push({ startMins: winStart, endMins: j, durationMins: j - winStart });
      }
      i = j + 1;
    }
    return windows;
  }

  function previewOrApplyRoutineAutoSchedule({ apply = false, includeOverdue = true, capPerDayToGoal = false } = {}) {
    const today = toDayKey();
    const planSkipSun = new Map(DB.plans.map(p => [p.id, p.keepSundaysFree !== false]));

    // Candidates: overdue pending tasks + today's pending tasks that lack a time or collide with routine blocks
    const candidates = DB.tasks.filter(t => {
      if (t.done) return false;
      if (includeOverdue && t.dueDay < today) return true;
      if (t.dueDay === today) {
        return !t.time || isTaskCollidingWithRoutine(t, today);
      }
      return false;
    }).sort((a, b) => {
      if (a.dueDay !== b.dueDay) return a.dueDay.localeCompare(b.dueDay);
      if (Boolean(a.planId) !== Boolean(b.planId)) return a.planId ? -1 : 1;
      return (a.id || 0) - (b.id || 0);
    });

    const candidateIds = new Set(candidates.map(t => t.id));
    const fixedToday = DB.tasks.filter(t => !t.done && t.dueDay === today && !candidateIds.has(t.id) && t.time);
    const todayWindows = computeFreeStudyWindows(today, { respectClockNow: true, fixedTasks: fixedToday });
    const todayFreeMins = todayWindows.reduce((a, w) => a + w.durationMins, 0);

    const maxDailyMins = capPerDayToGoal
      ? Math.max(90, (DB.settings.dailyGoalMins || 180) + 30)
      : 480;

    const placements = [];
    const remaining = [...candidates];

    for (let dayOffset = 0; dayOffset < 21 && remaining.length > 0; dayOffset++) {
      const curDay = addDays(today, dayOffset);
      const isSunday = parseDayKey(curDay).getDay() === 0;
      const fixedOnDay = DB.tasks.filter(t => !t.done && t.dueDay === curDay && !candidateIds.has(t.id) && t.time);
      const alreadyScheduledMins = fixedOnDay.reduce((a, t) => a + (Number(t.plannedMins) || 45), 0);
      let usedTodayMins = alreadyScheduledMins;

      const windows = computeFreeStudyWindows(curDay, { respectClockNow: dayOffset === 0, fixedTasks: fixedOnDay })
        .map(w => ({ cursor: w.startMins, endMins: w.endMins }));

      for (let ri = 0; ri < remaining.length; ) {
        const task = remaining[ri];
        const skipSun = task.planId ? (planSkipSun.get(task.planId) ?? false) : false;
        if (isSunday && skipSun) { ri++; continue; }

        const dur = Math.max(25, Math.min(180, Number(task.plannedMins) || 45));
        if (usedTodayMins + dur > maxDailyMins && dayOffset < 20) {
          break; // Spill remaining tasks cleanly to next study day
        }

        const win = windows.find(w => (w.endMins - w.cursor) >= dur);
        if (!win) {
          ri++;
          continue;
        }

        const startM = win.cursor;
        const endM = startM + dur;
        win.cursor = Math.ceil((endM + 10) / 5) * 5; // 10m breathing room
        usedTodayMins += dur;

        placements.push({
          task,
          dueDay: curDay,
          time: fmtClock24(startM),
          time12: fmtClock12(startM),
          end12: fmtClock12(endM),
          dur
        });
        remaining.splice(ri, 1);
      }
    }

    if (apply && placements.length) {
      placements.forEach(p => {
        p.task.dueDay = p.dueDay;
        p.task.time = p.time;
        if (!p.task.plannedMins) p.task.plannedMins = p.dur;
        p.task.alarm = true;
      });
      saveState();
    }

    return {
      placements,
      todayWindows,
      todayFreeMins,
      unplacedCount: remaining.length
    };
  }

  function computeDistractionInsights() {
    const today = toDayKey();
    const cut7 = addDays(today, -6);
    const logs7 = (DB.distractions || []).filter(d => d.dayKey >= cut7);
    const sess7 = (DB.sessions || []).filter(s => s.dayKey >= cut7);
    const pureCount = sess7.filter(s => !(s.distractions > 0) && !(s.pickups > 0)).length;
    const purityPct = sess7.length ? Math.round((pureCount * 100) / sess7.length) : 100;

    // Group triggers
    const trigMap = new Map();
    logs7.forEach(d => {
      const k = d.trigger || 'Phone / Social';
      trigMap.set(k, (trigMap.get(k) || 0) + 1);
    });
    const triggers = Array.from(trigMap.entries()).sort((a, b) => b[1] - a[1]);

    // Find worst 2-hour window
    const hrCounts = new Array(24).fill(0);
    logs7.forEach(d => {
      const h = Math.max(0, Math.min(23, Number(d.hour) || 0));
      hrCounts[h]++;
    });
    let worstStart = -1, worstSum = 0;
    for (let h = 0; h < 24; h++) {
      const sum2 = hrCounts[h] + hrCounts[(h + 1) % 24];
      if (sum2 > worstSum) {
        worstSum = sum2;
        worstStart = h;
      }
    }
    const peakWindowLabel = worstSum > 0
      ? `${fmtClock12(worstStart * 60).replace(':00 ', ' ')} – ${fmtClock12(((worstStart + 2) % 24) * 60).replace(':00 ', ' ')} (${worstSum}x)`
      : 'None logged (100% clean)';

    return {
      total7d: logs7.length,
      purityPct,
      pureCount,
      sessionCount: sess7.length,
      peakWindowLabel,
      triggers
    };
  }

  function computeSmartStudyNudge(now = new Date()) {
    const today = toDayKey(now);
    const yesterday = addDays(today, -1);
    const cut14 = addDays(today, -13);
    const dayFirstMap = new Map();
    (DB.sessions || []).forEach(s => {
      if ((s.secs || 0) < 300 || !s.startMs || !s.dayKey || s.dayKey < cut14) return;
      const dt = new Date(s.startMs);
      const mins = dt.getHours() * 60 + dt.getMinutes();
      if (!dayFirstMap.has(s.dayKey) || mins < dayFirstMap.get(s.dayKey)) {
        dayFirstMap.set(s.dayKey, mins);
      }
    });
    const firstMins = Array.from(dayFirstMap.values()).sort((a, b) => a - b);
    const learned = firstMins.length >= 2;
    const habitMins = learned
      ? firstMins[Math.floor(firstMins.length / 2)]
      : (firstMins.length === 1 ? firstMins[0] : 930); // default 3:30 PM
    const rawNudgeMins = (habitMins - 5 + 1440) % 1440;

    // Build quiet-hours mask from enabled Sleep & Creator/Work RoutineBlocks
    const quietMask = new Uint8Array(1440);
    const todayBit = dayOfWeekBit(today);
    const yestBit = dayOfWeekBit(yesterday);
    let quietBlockCount = 0;
    (DB.routineBlocks || []).forEach(b => {
      if (!b || !b.enabled || (b.category !== 'sleep' && b.category !== 'work')) return;
      const mask = (Number(b.daysMask) || 127) & 127;
      const st = ((Math.round(Number(b.startMins) || 0) % 1440) + 1440) % 1440;
      const en = ((Math.round(Number(b.endMins) || 0) % 1440) + 1440) % 1440;
      if (st === en) return;
      if ((mask & (1 << todayBit)) !== 0) {
        quietBlockCount++;
        if (st < en) {
          for (let m = st; m < en; m++) quietMask[m] = 1;
        } else {
          for (let m = st; m < 1440; m++) quietMask[m] = 1;
        }
      }
      if (st > en && (mask & (1 << yestBit)) !== 0) {
        for (let m = 0; m < en; m++) quietMask[m] = 1;
      }
    });

    const nowMins = now.getHours() * 60 + now.getMinutes();
    const isQuietNow = quietMask[nowMins] === 1;
    let safeNudgeMins = rawNudgeMins;
    let shiftedOutOfQuiet = false;
    if (quietMask[safeNudgeMins] === 1) {
      let guard = 0;
      while (quietMask[safeNudgeMins] === 1 && guard < 1440) {
        safeNudgeMins = (safeNudgeMins + 1) % 1440;
        guard++;
      }
      if (guard < 1440) {
        const padded = (safeNudgeMins + 5) % 1440;
        if (quietMask[padded] === 0) safeNudgeMins = padded;
        shiftedOutOfQuiet = true;
      }
    }

    return {
      learned,
      sampleDays: firstMins.length,
      habitMins,
      habit12: fmtClock12(habitMins),
      rawNudgeMins,
      safeNudgeMins,
      safeNudge24: fmtClock24(safeNudgeMins),
      safeNudge12: fmtClock12(safeNudgeMins),
      shiftedOutOfQuiet,
      isQuietNow,
      quietBlockCount
    };
  }

  /* ==================== WEB AUDIO SYNTHESIZER (ALARMS & TACTILE HAPTICS) ==================== */
  let audioCtx = null;
  let alarmLoopTimer = null;

  function ensureAudio() {
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (Ctx) audioCtx = new Ctx();
    }
    if (audioCtx && audioCtx.state === 'suspended') audioCtx.resume().catch(() => {});
    return audioCtx;
  }

  function playChimeBurst(tone = DB.settings.alarmTone) {
    const ctx = ensureAudio();
    if (!ctx) return;
    const now = ctx.currentTime;
    const notes = tone === 'crystal' ? [587.33, 880, 1174.66] : tone === 'pulse' ? [440, 440, 659.25] : [392, 523.25, 659.25, 783.99];
    notes.forEach((freq, idx) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = tone === 'pulse' ? 'triangle' : 'sine';
      osc.frequency.setValueAtTime(freq, now + idx * 0.13);
      gain.gain.setValueAtTime(0.001, now + idx * 0.13);
      gain.gain.exponentialRampToValueAtTime(0.22, now + idx * 0.13 + 0.03);
      gain.gain.exponentialRampToValueAtTime(0.0008, now + idx * 0.13 + 0.48);
      osc.connect(gain).connect(ctx.destination);
      osc.start(now + idx * 0.13);
      osc.stop(now + idx * 0.13 + 0.5);
    });
  }

  function startAlarmSound() {
    stopAlarmSound();
    playChimeBurst();
    alarmLoopTimer = setInterval(() => playChimeBurst(), 1600);
  }

  function stopAlarmSound() {
    if (alarmLoopTimer) {
      clearInterval(alarmLoopTimer);
      alarmLoopTimer = null;
    }
  }

  function playVibrationSound(kind) {
    try {
      const ctx = ensureAudio();
      if (!ctx) return;
      const now = ctx.currentTime;
      const pulses = kind === 'down'
        ? [{ start: 0, dur: 0.12 }]
        : [{ start: 0, dur: 0.085 }, { start: 0.145, dur: 0.085 }];

      pulses.forEach(({ start, dur }) => {
        const t0 = now + start;
        const t1 = t0 + dur;

        // Low tactile motor fundamental + subtle harmonic
        const osc = ctx.createOscillator();
        const sub = ctx.createOscillator();
        const lfo = ctx.createOscillator();
        const lfoGain = ctx.createGain();
        const filter = ctx.createBiquadFilter();
        const env = ctx.createGain();

        osc.type = 'triangle';
        osc.frequency.setValueAtTime(148, t0);
        sub.type = 'sine';
        sub.frequency.setValueAtTime(74, t0);

        // 36 Hz motor rattle modulation
        lfo.type = 'sine';
        lfo.frequency.setValueAtTime(36, t0);
        lfoGain.gain.setValueAtTime(0.08, t0);

        filter.type = 'lowpass';
        filter.frequency.setValueAtTime(360, t0);

        env.gain.setValueAtTime(0.0001, t0);
        env.gain.linearRampToValueAtTime(0.24, t0 + 0.01);
        env.gain.setValueAtTime(0.22, Math.max(t0 + 0.012, t1 - 0.015));
        env.gain.exponentialRampToValueAtTime(0.0001, t1);

        lfo.connect(lfoGain);
        lfoGain.connect(env.gain);
        osc.connect(filter);
        sub.connect(filter);
        filter.connect(env);
        env.connect(ctx.destination);

        osc.start(t0);
        sub.start(t0);
        lfo.start(t0);
        osc.stop(t1 + 0.02);
        sub.stop(t1 + 0.02);
        lfo.stop(t1 + 0.02);
      });
    } catch {}
  }

  function triggerFlipHaptic(kind) {
    if (!UI.focus.vibrate) return;
    let hwVibrated = false;
    try {
      const isMobile = /Android|iPhone|iPad|iPod/i.test(navigator.userAgent || '');
      if (isMobile && typeof navigator.vibrate === 'function') {
        hwVibrated = Boolean(navigator.vibrate(kind === 'down' ? [75] : [45, 60, 45]));
      }
    } catch {}
    if (!hwVibrated) {
      playVibrationSound(kind);
    }
    const box = $('focus-oled-layer');
    if (box) {
      box.classList.remove('buzz-once', 'buzz-twice');
      void box.offsetWidth;
      box.classList.add(kind === 'down' ? 'buzz-once' : 'buzz-twice');
    }
    toast(kind === 'down' ? 'Vibrated once · Focus started' : 'Vibrated twice · Focus paused');
  }

  /* ==================== UNDO ENGINE, CONFETTI & TOAST ==================== */
  let toastTimer = null;
  let pendingUndoFn = null;

  function captureUndoSnapshot() {
    try {
      return JSON.stringify({
        plans: DB.plans,
        tasks: DB.tasks,
        sessions: DB.sessions,
        routineBlocks: DB.routineBlocks,
        doubts: DB.doubts,
        distractions: DB.distractions,
        freezeDays: DB.freezeDays,
        buddies: DB.buddies,
        lastMorningRitualDay: DB.settings.lastMorningRitualDay
      });
    } catch {
      return '';
    }
  }

  function restoreUndoSnapshot(snapStr) {
    if (!snapStr) return false;
    try {
      const snap = JSON.parse(snapStr);
      DB.plans = snap.plans || [];
      DB.tasks = snap.tasks || [];
      DB.sessions = snap.sessions || [];
      DB.routineBlocks = snap.routineBlocks || [];
      DB.doubts = snap.doubts || [];
      DB.distractions = snap.distractions || [];
      DB.freezeDays = snap.freezeDays || [];
      DB.buddies = snap.buddies || [];
      if (typeof snap.lastMorningRitualDay === 'string') {
        DB.settings.lastMorningRitualDay = snap.lastMorningRitualDay;
      }
      saveState();
      render();
      return true;
    } catch {
      return false;
    }
  }

  function toastWithUndo(msg, snapStr) {
    if (!snapStr) { toast(msg); return; }
    toast(msg, {
      onUndo: () => {
        if (restoreUndoSnapshot(snapStr)) {
          toast('↺ Action undone');
        }
      }
    });
  }

  function executeLastUndo() {
    if (typeof pendingUndoFn === 'function') {
      const fn = pendingUndoFn;
      pendingUndoFn = null;
      fn();
      return true;
    }
    return false;
  }

  function toast(msg, opts = {}) {
    const host = $('toast-host');
    if (!host) return;
    if (toastTimer) {
      clearTimeout(toastTimer);
      toastTimer = null;
    }
    pendingUndoFn = typeof opts.onUndo === 'function' ? opts.onUndo : null;
    host.innerHTML = '';
    const el = document.createElement('div');
    el.className = 'toast-msg';
    const span = document.createElement('span');
    span.textContent = msg;
    el.appendChild(span);
    if (pendingUndoFn) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'toast-undo-btn';
      btn.dataset.action = 'trigger-toast-undo';
      btn.textContent = 'Undo';
      el.appendChild(btn);
    }
    host.appendChild(el);
    const stayMs = pendingUndoFn ? 5500 : 2500;
    toastTimer = setTimeout(() => {
      el.remove();
      toastTimer = null;
      pendingUndoFn = null;
    }, stayMs);
  }

  function isReducedMotionPreferred() {
    if (DB.settings && DB.settings.reduceMotion) return true;
    try {
      return Boolean(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);
    } catch {
      return false;
    }
  }

  function paperPop(clientX, clientY) {
    if (isReducedMotionPreferred()) return;
    const layer = $('confetti-layer');
    if (!layer) return;
    const x = typeof clientX === 'number' && clientX > 0 ? clientX : window.innerWidth * 0.5;
    const y = typeof clientY === 'number' && clientY > 0 ? clientY : window.innerHeight * 0.42;
    const cols = ['#F59E0B', '#F97316', '#10B981', '#38BDF8', '#A855F7', '#F43F5E', '#FDE047'];
    for (let i = 0; i < 26; i++) {
      const p = document.createElement('span');
      const ang = (Math.PI * 2 * (i / 26)) + (Math.random() - 0.5) * 0.45;
      const dist = 42 + Math.random() * 88;
      const tx = Math.cos(ang) * dist;
      const ty = Math.sin(ang) * dist - 18 + Math.random() * 34;
      const rot = `${Math.round(Math.random() * 540 - 270)}deg`;
      const w = 5 + Math.random() * 5, h = 4 + Math.random() * 5;
      p.className = 'confetti-p';
      p.style.cssText = `left:${x}px;top:${y}px;width:${w}px;height:${h}px;background:${cols[i % cols.length]};--tx:${tx.toFixed(1)}px;--ty:${ty.toFixed(1)}px;--rot:${rot};border-radius:${i % 3 === 0 ? '999px' : '2px'}`;
      layer.appendChild(p);
      setTimeout(() => p.remove(), 920);
    }
  }

  /* ==================== CLIENT-SIDE DOCX & TEXT ROADMAP PARSER ==================== */
  async function extractDocxText(file) {
    if (file.size > 15 * 1024 * 1024) throw new Error('File exceeds safe 15 MB limit.');
    const buf = await file.arrayBuffer();
    const bytes = new Uint8Array(buf);
    const view = new DataView(buf);

    // Locate End of Central Directory (EOCD) signature 0x06054b50
    let eocd = -1;
    for (let i = bytes.length - 22; i >= Math.max(0, bytes.length - 65557); i--) {
      if (view.getUint32(i, true) === 0x06054b50) { eocd = i; break; }
    }
    if (eocd < 0) throw new Error('Invalid .docx archive.');

    const totalEntries = view.getUint16(eocd + 10, true);
    if (totalEntries > 200) throw new Error('Archive exceeds safe 200-entry limit.');
    const cdOffset = view.getUint32(eocd + 16, true);

    let ptr = cdOffset;
    let docEntry = null;
    for (let e = 0; e < totalEntries && ptr + 46 <= bytes.length; e++) {
      if (view.getUint32(ptr, true) !== 0x02014b50) break;
      const method = view.getUint16(ptr + 10, true);
      const compSize = view.getUint32(ptr + 20, true);
      const uncompSize = view.getUint32(ptr + 24, true);
      const nameLen = view.getUint16(ptr + 28, true);
      const extraLen = view.getUint16(ptr + 30, true);
      const commentLen = view.getUint16(ptr + 32, true);
      const localOffset = view.getUint32(ptr + 42, true);
      const name = new TextDecoder().decode(bytes.subarray(ptr + 46, ptr + 46 + nameLen));
      if (name === 'word/document.xml') {
        docEntry = { method, compSize, uncompSize, localOffset };
        break;
      }
      ptr += 46 + nameLen + extraLen + commentLen;
    }
    if (!docEntry) throw new Error('word/document.xml not found in .docx.');
    if (docEntry.uncompSize > 10 * 1024 * 1024) throw new Error('Decompressed XML exceeds 10 MB safety cap.');

    const lo = docEntry.localOffset;
    if (view.getUint32(lo, true) !== 0x04034b50) throw new Error('Corrupt local ZIP header.');
    const lNameLen = view.getUint16(lo + 26, true);
    const lExtraLen = view.getUint16(lo + 28, true);
    const dataStart = lo + 30 + lNameLen + lExtraLen;
    const compSlice = bytes.subarray(dataStart, dataStart + docEntry.compSize);

    let xmlText = '';
    if (docEntry.method === 0) {
      xmlText = new TextDecoder().decode(compSlice);
    } else if (docEntry.method === 8 && typeof DecompressionStream !== 'undefined') {
      const ds = new DecompressionStream('deflate-raw');
      const writer = ds.writable.getWriter();
      writer.write(compSlice);
      writer.close();
      const resp = new Response(ds.readable);
      const ab = await resp.arrayBuffer();
      if (ab.byteLength > 10 * 1024 * 1024) throw new Error('XML exceeds safe 10 MB limit.');
      xmlText = new TextDecoder().decode(ab);
    } else {
      throw new Error('Unsupported compression in browser.');
    }

    const xmlDoc = new DOMParser().parseFromString(xmlText, 'application/xml');
    const paras = Array.from(xmlDoc.getElementsByTagNameNS('*', 'p'));
    const lines = [];
    for (const p of paras) {
      const texts = Array.from(p.getElementsByTagNameNS('*', 't')).map(n => n.textContent || '').join('');
      if (texts.trim()) lines.push(texts.trim());
    }
    return lines.join('\n');
  }

  function parseRoadmapText(titleHint, rawText) {
    const rawLines = String(rawText || '').split(/\r?\n/).map(l => l.trim()).filter(Boolean);
    const cleanTitle = (titleHint || 'Study Plan').replace(/\.(docx|md|txt|markdown)$/i, '').replace(/[_-]+/g, ' ').trim();
    const months = [];
    let curMonth = null;
    let curWeek = null;
    let section = 'days';

    const ensureMonth = () => {
      if (!curMonth) {
        curMonth = { title: 'Month 1 · Core Foundations', objective: '', weeks: [], goals: [], checks: [], resources: [] };
        months.push(curMonth);
      }
      return curMonth;
    };
    const ensureWeek = () => {
      const m = ensureMonth();
      if (!curWeek) {
        curWeek = { title: `Week ${m.weeks.length + 1}`, days: [] };
        m.weeks.push(curWeek);
      }
      return curWeek;
    };

    for (const line of rawLines) {
      const clean = line.replace(/^#+\s*/, '').replace(/^[-*•]\s*/, '').trim();
      if (!clean) continue;

      if (/^month\s*\d+/i.test(clean)) {
        curMonth = { title: clean, objective: '', weeks: [], goals: [], checks: [], resources: [] };
        months.push(curMonth);
        curWeek = null;
        section = 'days';
        continue;
      }
      if (/^week\s*\d+/i.test(clean)) {
        const m = ensureMonth();
        curWeek = { title: clean, days: [] };
        m.weeks.push(curWeek);
        section = 'days';
        continue;
      }
      if (/^(goals?|objectives?)\b[:\s-]*/i.test(clean)) {
        section = 'goals';
        const rest = clean.replace(/^(goals?|objectives?)\b[:\s-]*/i, '').trim();
        if (rest) ensureMonth().goals.push(rest);
        continue;
      }
      if (/^(self[- ]?checks?|questions?|quiz)\b[:\s-]*/i.test(clean)) {
        section = 'checks';
        const rest = clean.replace(/^(self[- ]?checks?|questions?|quiz)\b[:\s-]*/i, '').trim();
        if (rest) ensureMonth().checks.push(rest);
        continue;
      }
      const urlMatch = clean.match(/(https?:\/\/[^\s)]+)/i);
      if (urlMatch && isSafeWebUrl(urlMatch[1])) {
        const lbl = clean.replace(urlMatch[1], '').replace(/[-:|()[\]]/g, ' ').trim() || urlMatch[1];
        ensureMonth().resources.push({ title: lbl, url: urlMatch[1] });
        continue;
      }
      if (section === 'goals') { ensureMonth().goals.push(clean); continue; }
      if (section === 'checks') { ensureMonth().checks.push(clean); continue; }

      const w = ensureWeek();
      const stripped = clean.replace(/^day\s*\d+\s*[:.-]\s*/i, '');
      const parts = stripped.split(/\s*(?:\||—|–|->|Practice:)\s*/i);
      w.days.push({
        dayIndex: w.days.length + 1,
        topic: (parts[0] || stripped).slice(0, 140),
        practice: (parts[1] || '').slice(0, 140)
      });
    }

    if (!months.length || !months.some(m => m.weeks.some(w => w.days.length))) {
      return {
        title: cleanTitle || 'My Study Plan',
        sourceLabel: titleHint || 'Typed in',
        confidence: 65,
        months: [{
          title: 'Month 1 · Core Plan',
          objective: 'Steady daily progress',
          goals: ['Complete all Week 1 study blocks'],
          checks: ['Can I summarize the core concepts without notes?'],
          resources: [],
          weeks: [{
            title: 'Week 1 · Getting Started',
            days: [
              { dayIndex: 1, topic: 'Core Concepts & Setup', practice: 'Warmup exercises' },
              { dayIndex: 2, topic: 'Guided Practice Block', practice: 'Solve 3 problems' },
              { dayIndex: 3, topic: 'Review & Consolidation', practice: 'Self-test notes' }
            ]
          }]
        }]
      };
    }

    const dayCount = months.reduce((a, m) => a + m.weeks.reduce((b, w) => b + w.days.length, 0), 0);
    const confidence = Math.min(98, 72 + Math.min(26, dayCount * 2));
    return { title: cleanTitle, sourceLabel: titleHint || 'Imported', confidence, months };
  }

  /* ==================== THEME APPLICATION ==================== */
  function getEffectiveHour() {
    return DB.settings.simHour !== null ? DB.settings.simHour : new Date().getHours();
  }

  function detectLiveSeason() {
    const now = new Date();
    const m = now.getMonth() + 1;
    const d = now.getDate();
    const lat = DB.settings.liveCityLat;
    if (typeof lat === 'number' && lat < -5) {
      if (m >= 9 && m <= 11) return { id: 'spring', label: 'Spring', emoji: '🌸' };
      if (m === 12 || m <= 2) return { id: 'summer', label: 'Summer', emoji: '☀️' };
      if (m >= 3 && m <= 5) return { id: 'autumn', label: 'Autumn', emoji: '🍂' };
      return { id: 'winter', label: 'Winter', emoji: '❄️' };
    }
    const monsoonBelt = (typeof lat === 'number' && lat >= 5 && lat <= 34);
    if (m === 12 || m === 1 || (m === 2 && d < 15)) return { id: 'winter', label: 'Winter', emoji: '❄️' };
    if ((m === 2 && d >= 15) || m === 3 || m === 4) return { id: 'spring', label: 'Spring', emoji: '🌸' };
    if (m === 5 || m === 6) return { id: 'summer', label: 'Summer', emoji: '☀️' };
    if (m >= 7 && m <= 9 && monsoonBelt) return { id: 'monsoon', label: 'Monsoon', emoji: '🌧️' };
    if (m === 7 || m === 8) return { id: 'summer', label: 'Summer', emoji: '☀️' };
    return { id: 'autumn', label: 'Autumn', emoji: '🍂' };
  }

  function hasFreshLiveWeather() {
    const s = DB.settings;
    return typeof s.liveWeatherCode === 'number' && s.liveWeatherCode >= 0 &&
      s.liveWeatherUpdatedMs > 0 && (Date.now() - s.liveWeatherUpdatedMs) <= 6 * 3600 * 1000;
  }

  function isRainingCode(c) { return (c >= 51 && c <= 67) || (c >= 80 && c <= 82) || (c >= 95 && c <= 99); }
  function isStormCode(c) { return c >= 95 && c <= 99; }
  function isSnowCode(c) { return (c >= 71 && c <= 77) || c === 85 || c === 86; }

  function resolveLiveAmbientKind() {
    const th = DB.settings.theme;
    if (th === 'Winter Noel') return 'snow';
    if (th === 'Monsoon Rain') return 'rain';
    if (th === 'Autumn Study') return 'leaves';
    if (th === 'Spring Blossom') return 'petals';
    if (th === 'Live Theme') {
      const code = hasFreshLiveWeather() ? DB.settings.liveWeatherCode : -1;
      if (isRainingCode(code)) return 'rain';
      if (isSnowCode(code)) return 'snow';
      const season = detectLiveSeason().id;
      const hr = getEffectiveHour();
      if (season === 'spring') return 'petals';
      if (season === 'monsoon') return 'rain';
      if (season === 'autumn') return 'leaves';
      if (season === 'winter') return 'snow';
      return (hr >= 19 || hr < 5) ? 'fireflies' : 'none';
    }
    return 'none';
  }

  function getLiveStatusBadge() {
    if (DB.settings.theme !== 'Live Theme') return '';
    const season = detectLiveSeason();
    const fresh = hasFreshLiveWeather();
    const code = fresh ? DB.settings.liveWeatherCode : -1;
    const temp = (fresh && typeof DB.settings.liveTempC === 'number') ? ` · ${Math.round(DB.settings.liveTempC)}°C` : '';
    const city = DB.settings.liveCityName ? ` · ${DB.settings.liveCityName}` : ' · Set city ›';
    if (isStormCode(code)) return `⛈️ Storm${temp}${city}`;
    if (isRainingCode(code)) return `🌧️ Raining${temp}${city}`;
    if (isSnowCode(code)) return `🌨️ Snowing${temp}${city}`;
    return `${season.emoji} ${season.label}${temp}${city}`;
  }

  function resolveLivePalette(hr) {
    const isNight = hr >= 19 || hr < 6;
    const code = hasFreshLiveWeather() ? DB.settings.liveWeatherCode : -1;
    if (isRainingCode(code)) {
      return (isNight || isStormCode(code))
        ? THEMES['Monsoon Rain'].p
        : { bg: '#EAF2F7', card: '#FFFFFF', ink: '#172836', mute: '#5B768A', line: '#D3E2EC', acc: '#0284C7', accSoft: '#DFF0FA', ok: '#0F766E', okSoft: '#D9F2EE', warn: '#B7791F', warnSoft: '#FEF3C7', dark: false };
    }
    if (isSnowCode(code)) {
      return isNight
        ? { bg: '#0E1B18', card: '#162723', ink: '#F8FAFC', mute: '#9FB6AF', line: '#243D36', acc: '#38BDF8', accSoft: '#143342', ok: '#4ADE80', okSoft: '#153425', warn: '#F5C451', warnSoft: '#382F16', dark: true }
        : { bg: '#F0F6FA', card: '#FFFFFF', ink: '#182635', mute: '#60768C', line: '#DCE7F2', acc: '#2563EB', accSoft: '#E0ECFF', ok: '#059669', okSoft: '#DCF5EC', warn: '#B7791F', warnSoft: '#FEF3C7', dark: false };
    }
    const season = detectLiveSeason().id;
    if (season === 'spring') {
      return isNight
        ? { bg: '#1A1321', card: '#261B30', ink: '#FDF2F8', mute: '#C4A4B8', line: '#3B2A4A', acc: '#F472B6', accSoft: '#421E36', ok: '#4ADE80', okSoft: '#183626', warn: '#FBBF24', warnSoft: '#3B2E16', dark: true }
        : THEMES['Spring Blossom'].p;
    }
    if (season === 'monsoon') {
      return isNight
        ? THEMES['Monsoon Rain'].p
        : { bg: '#EAF2F7', card: '#FFFFFF', ink: '#172836', mute: '#5B768A', line: '#D3E2EC', acc: '#0284C7', accSoft: '#DFF0FA', ok: '#0F766E', okSoft: '#D9F2EE', warn: '#B7791F', warnSoft: '#FEF3C7', dark: false };
    }
    if (season === 'autumn') {
      return isNight
        ? THEMES['Autumn Study'].p
        : { bg: '#FDF6EE', card: '#FFFFFF', ink: '#2B1C14', mute: '#856756', line: '#F0DFCE', acc: '#C2410C', accSoft: '#FDE8D7', ok: '#3F7D20', okSoft: '#E5F2DC', warn: '#B7791F', warnSoft: '#FEF3C7', dark: false };
    }
    if (season === 'winter') {
      return isNight ? skyPalette(hr) : THEMES['Sky Frost'].p;
    }
    return skyPalette(hr);
  }

  async function geocodeAndFetchLiveCity(cityQuery) {
    const clean = String(cityQuery || '').trim();
    if (clean.length < 2) throw new Error('Enter a valid city name');
    const geoRes = await fetch(`https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(clean)}&count=1&language=en&format=json`);
    if (!geoRes.ok) throw new Error('Could not reach weather geocoding service');
    const geoData = await geoRes.json();
    if (!geoData.results || !geoData.results.length) throw new Error(`City '${clean}' not found`);
    const top = geoData.results[0];
    const wxRes = await fetch(`https://api.open-meteo.com/v1/forecast?latitude=${top.latitude}&longitude=${top.longitude}&current=temperature_2m,weather_code`);
    if (!wxRes.ok) throw new Error('Could not fetch live weather');
    const wxData = await wxRes.json();
    DB.settings.liveCityName = String(top.name || clean).slice(0, 48);
    DB.settings.liveCityLat = Number(top.latitude);
    DB.settings.liveCityLon = Number(top.longitude);
    DB.settings.liveWeatherCode = Number(wxData.current.weather_code ?? 0);
    DB.settings.liveTempC = Number(wxData.current.temperature_2m ?? 24);
    DB.settings.liveWeatherUpdatedMs = Date.now();
    saveState();
  }

  async function refreshLiveWeatherQuietlyIfDue() {
    const s = DB.settings;
    if (s.theme !== 'Live Theme' || !s.liveCityName || typeof s.liveCityLat !== 'number' || typeof s.liveCityLon !== 'number') return;
    if (s.liveWeatherUpdatedMs && (Date.now() - s.liveWeatherUpdatedMs) < 45 * 60 * 1000) return;
    try {
      const wxRes = await fetch(`https://api.open-meteo.com/v1/forecast?latitude=${s.liveCityLat}&longitude=${s.liveCityLon}&current=temperature_2m,weather_code`);
      if (!wxRes.ok) return;
      const wxData = await wxRes.json();
      s.liveWeatherCode = Number(wxData.current.weather_code ?? s.liveWeatherCode);
      s.liveTempC = Number(wxData.current.temperature_2m ?? s.liveTempC);
      s.liveWeatherUpdatedMs = Date.now();
      saveState();
      applyThemeVars();
      syncChristmasCanvas();
    } catch {}
  }

  function getActivePalette() {
    const tName = DB.settings.theme;
    const hr = getEffectiveHour();
    if (tName === 'Live Theme' || tName === 'Living Sky') return resolveLivePalette(hr);
    if (tName === 'Warm Paper Auto') {
      const sysDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
      return sysDark ? THEMES['Espresso Ink'].p : THEMES['Warm Paper'].p;
    }
    return (THEMES[tName] && THEMES[tName].p) || THEMES['Warm Paper'].p;
  }

  function applyThemeVars() {
    const pal = getActivePalette();
    const root = document.documentElement;
    ['bg', 'card', 'ink', 'mute', 'line', 'acc', 'accSoft', 'ok', 'okSoft', 'warn', 'warnSoft'].forEach(k => {
      root.style.setProperty(`--${k}`, pal[k]);
    });
    const scale = [100, 115, 130].includes(Number(DB.settings.fontScale)) ? Number(DB.settings.fontScale) : 100;
    root.setAttribute('data-font-scale', String(scale));
    root.classList.toggle('reduce-motion', Boolean(DB.settings.reduceMotion));
    const thMeta = THEMES[DB.settings.theme];
    root.classList.toggle('cb-theme', Boolean(thMeta && thMeta.cbSafe));
    const meta = $('meta-theme-color');
    if (meta) meta.setAttribute('content', pal.bg);
  }

  /* ==================== FOCUS ENGINE & WAKE LOCK ==================== */
  let focusTicker = null;
  let wakeLockSentinel = null;

  async function requestWakeLock() {
    try {
      if ('wakeLock' in navigator && !wakeLockSentinel) {
        wakeLockSentinel = await navigator.wakeLock.request('screen');
      }
    } catch {}
  }

  function releaseWakeLock() {
    if (wakeLockSentinel) {
      wakeLockSentinel.release().catch(() => {});
      wakeLockSentinel = null;
    }
  }

  function startFocusSessionTicker() {
    stopFocusSessionTicker();
    focusTicker = setInterval(() => {
      if (UI.focus.phase === 'running') {
        UI.focus.secs++;
        const curSeg = UI.focus.secs - (UI.focus.segBaseSecs || 0);
        if (curSeg > (UI.focus.longestSecs || 0)) UI.focus.longestSecs = curSeg;
        const intMins = DB.settings.focusIntervalMins || 0;
        if (intMins > 0 && UI.focus.secs > 0 && UI.focus.secs % (intMins * 60) === 0) {
          playVibrationSound('up');
          toast(`Gentle ${intMins}m nudge · Keep flowing or stretch`);
        }
        renderFocusOverlayOnly();
      }
    }, 1000);
  }

  function stopFocusSessionTicker() {
    if (focusTicker) {
      clearInterval(focusTicker);
      focusTicker = null;
    }
  }

  function armFocus() {
    const title = UI.focus.title.trim() || 'Deep Focus Session';
    UI.focus.title = title;
    UI.focus.secs = 0;
    UI.focus.pickups = 0;
    UI.focus.longestSecs = 0;
    UI.focus.segBaseSecs = 0;
    UI.focus.distractions = 0;
    UI.focus.distractionTags = [];
    UI.focus.showDistractPicker = false;
    UI.focus.startedAtLabel = '';
    UI.focus.startedMs = 0;
    UI.focus.phase = 'waiting';
    requestWakeLock();
    render();
  }

  function flipFaceDown() {
    if (UI.focus.phase === 'waiting' || UI.focus.phase === 'paused') {
      const now = new Date();
      if (!UI.focus.startedMs) {
        UI.focus.startedMs = now.getTime();
        UI.focus.startedAtLabel = `${pad2(now.getHours())}:${pad2(now.getMinutes())}`;
      }
      UI.focus.segBaseSecs = UI.focus.secs || 0;
      UI.focus.phase = 'running';
      startFocusSessionTicker();
      renderFocusOverlayOnly();
      triggerFlipHaptic('down');
    }
  }

  function pickPhoneUp() {
    if (UI.focus.phase === 'running') {
      const curSeg = (UI.focus.secs || 0) - (UI.focus.segBaseSecs || 0);
      UI.focus.longestSecs = Math.max(UI.focus.longestSecs || 0, curSeg);
      UI.focus.pickups = (UI.focus.pickups || 0) + 1;
      UI.focus.phase = 'paused';
      stopFocusSessionTicker();
      renderFocusOverlayOnly();
      triggerFlipHaptic('up');
    }
  }

  function cancelActiveFocus() {
    stopFocusSessionTicker();
    releaseWakeLock();
    UI.focus.phase = 'setup';
    UI.focus.secs = 0;
    render();
  }

  function finishActiveFocus(markTaskDone, ev) {
    stopFocusSessionTicker();
    releaseWakeLock();
    const secs = Math.max(60, UI.focus.secs || 60);
    const mins = Math.max(1, Math.round(secs / 60));
    const pickups = UI.focus.pickups || 0;
    const longestSecs = Math.max(UI.focus.longestSecs || 0, pickups === 0 ? secs : 0, Math.min(secs, 60));
    const today = toDayKey();

    const sessionId = Date.now();
    const dCount = UI.focus.distractions || 0;
    const dTags = Array.from(new Set(UI.focus.distractionTags || [])).join(', ').slice(0, 200);
    const savedTitle = UI.focus.title || 'Focus session';
    const savedSubj = UI.focus.subject || 'Focus';

    DB.sessions.unshift({
      id: sessionId,
      title: savedTitle,
      subject: savedSubj,
      dayKey: today,
      startMs: UI.focus.startedMs || sessionId,
      secs,
      pickups,
      longestSecs,
      note: '',
      distractions: dCount,
      distractionTags: dTags
    });

    if (UI.focus.taskId) {
      const t = DB.tasks.find(x => x.id === UI.focus.taskId);
      if (t) {
        t.focusedMins = (t.focusedMins || 0) + mins;
        if (markTaskDone && !t.done) {
          toggleTaskDoneById(t.id, ev);
        }
      }
    }
    saveState();
    UI.postFocus = {
      sessionId,
      title: savedTitle,
      subject: savedSubj,
      secs,
      distractions: dCount
    };
    UI.modal = 'postFocus';
    UI.focus = {
      phase: 'setup', title: '', subject: 'Focus', taskId: null, secs: 0,
      startedAtLabel: '', startedMs: 0,
      silence: DB.settings.focusSilence, vibrate: DB.settings.focusVibrate,
      distractions: 0, distractionTags: [], showDistractPicker: false
    };
    render();
    toast(markTaskDone ? `Saved ${fmtDur(secs)} & marked task done` : `Saved ${fmtDur(secs)} focus block`);
  }

  // Optional mobile browser DeviceOrientation face-down listener
  window.addEventListener('deviceorientation', e => {
    if (UI.focus.phase === 'setup' || e.beta == null) return;
    const absBeta = Math.abs(e.beta);
    if (absBeta > 152 && (UI.focus.phase === 'waiting' || UI.focus.phase === 'paused')) {
      flipFaceDown();
    } else if (absBeta < 115 && UI.focus.phase === 'running') {
      pickPhoneUp();
    }
  });

  /* ==================== TASK MUTATIONS ==================== */
  function toggleTaskDoneById(taskId, ev) {
    const t = DB.tasks.find(x => x.id === taskId);
    if (!t) return;
    t.done = !t.done;
    if (t.done) {
      paperPop(ev && ev.clientX, ev && ev.clientY);
      const recurRule = (t.recur && t.recur !== 'Never') ? t.recur : ((t.repeat && t.repeat !== 'None') ? t.repeat : 'Never');
      if (recurRule !== 'Never') {
        let nextDay = addDays(t.dueDay, 1);
        if (recurRule === 'Weekly') nextDay = addDays(t.dueDay, 7);
        if (recurRule === 'Weekdays') {
          let dt = parseDayKey(nextDay);
          while (dt.getDay() === 0 || dt.getDay() === 6) {
            dt.setDate(dt.getDate() + 1);
          }
          nextDay = toDayKey(dt);
        }
        DB.tasks.push({
          ...t,
          id: Date.now() + Math.floor(Math.random() * 1000),
          dueDay: nextDay,
          recur: recurRule,
          done: false,
          focusedMins: 0
        });
      }
    }
    saveState();
  }

  /* ==================== CANVAS PNG STREAK PASS RENDERER ==================== */
  function getPassStatsForSlot(m, slot) {
    const streakDays = computeCurrentStreak();
    const bestStreak = computeBestStreak();
    const subjMap = new Map();
    let totalSecs = 0;
    const dayMap = new Map();
    DB.sessions.forEach(s => {
      totalSecs += s.secs || 0;
      const sb = s.subject || 'Focus';
      subjMap.set(sb, (subjMap.get(sb) || 0) + (s.secs || 0));
      dayMap.set(s.dayKey, (dayMap.get(s.dayKey) || 0) + (s.secs || 0));
    });
    let topSubj = 'No sessions yet', topSubjSecs = 0;
    subjMap.forEach((v, k) => { if (v > topSubjSecs) { topSubj = k; topSubjSecs = v; } });
    let bestDaySecs = 0;
    dayMap.forEach(v => { if (v > bestDaySecs) bestDaySecs = v; });
    const avgSecs = dayMap.size ? Math.round(totalSecs / dayMap.size) : 0;
    const doneCount = DB.tasks.filter(t => t.done).length;

    if (slot === 0) return {
      tag: 'FOCUS', edition: 'FOCUS EDITION',
      s1L: 'LONGEST ACTIVITY', s1V: topSubj, s1S: fmtDur(topSubjSecs),
      s2L: 'TOTAL FOCUSED', s2V: `${Math.round(totalSecs / 3600)}h`, s2S: `${DB.sessions.length} deep blocks`,
      quote: m.q1, streakDays
    };
    if (slot === 1) return {
      tag: 'RHYTHM', edition: 'RHYTHM EDITION',
      s1L: 'BEST DAY', s1V: fmtDur(bestDaySecs), s1S: 'Peak focus block',
      s2L: 'DAILY AVERAGE', s2V: fmtDur(avgSecs), s2S: `Best streak ${bestStreak}d`,
      quote: m.q2, streakDays
    };
    return {
      tag: 'MASTERY', edition: 'MASTERY EDITION',
      s1L: 'TASKS DONE', s1V: `${doneCount} task${doneCount === 1 ? '' : 's'}`, s1S: 'Completed cleanly',
      s2L: 'SUBJECTS', s2V: `${subjMap.size} active`, s2S: `${m.tier} tier`,
      quote: m.q3, streakDays
    };
  }

  function renderPassCanvas(m, slot) {
    const info = getPassStatsForSlot(m, slot);
    const canvas = document.createElement('canvas');
    const w = 1080, h = 1480;
    canvas.width = w;
    canvas.height = h;
    const c = canvas.getContext('2d');

    c.fillStyle = '#0B0E18';
    c.fillRect(0, 0, w, h);

    // Rounded asymmetric pass path
    const x = 64, y = 80, cw = w - 128, ch = h - 160;
    c.save();
    c.beginPath();
    c.moveTo(x + 150, y);
    c.lineTo(x + cw - 44, y);
    c.quadraticCurveTo(x + cw, y, x + cw, y + 44);
    c.lineTo(x + cw, y + ch - 44);
    c.quadraticCurveTo(x + cw, y + ch, x + cw - 44, y + ch);
    c.lineTo(x + 44, y + ch);
    c.quadraticCurveTo(x, y + ch, x, y + ch - 44);
    c.lineTo(x, y + 150);
    c.quadraticCurveTo(x, y, x + 150, y);
    c.closePath();
    c.clip();

    const cols = m.cards[slot % 3];
    const bgGrad = c.createLinearGradient(x, y, x + cw, y + ch);
    bgGrad.addColorStop(0, cols[0]);
    bgGrad.addColorStop(0.38, cols[1]);
    bgGrad.addColorStop(0.78, cols[2]);
    bgGrad.addColorStop(1, cols[3]);
    c.fillStyle = bgGrad;
    c.fillRect(x, y, cw, ch);

    const vig = c.createLinearGradient(0, y, 0, y + ch);
    vig.addColorStop(0, 'rgba(10,10,20,0.12)');
    vig.addColorStop(1, 'rgba(10,10,20,0.68)');
    c.fillStyle = vig;
    c.fillRect(x, y, cw, ch);

    // Frosted right spine
    const spineX = x + cw - 118;
    c.fillStyle = 'rgba(255,255,255,0.9)';
    c.fillRect(spineX, y, 118, ch);

    c.save();
    c.translate(spineX + 46, y + 90);
    c.rotate(Math.PI / 2);
    c.fillStyle = '#18181B';
    c.font = '800 34px sans-serif';
    c.fillText('2026 GTASK', 0, 0);
    c.font = '700 24px sans-serif';
    c.fillStyle = 'rgba(24,24,27,0.72)';
    c.fillText(info.edition, 340, 0);
    c.restore();

    c.fillStyle = '#18181B';
    c.font = '800 30px sans-serif';
    c.textAlign = 'center';
    c.fillText(`${slot + 1}/3`, spineX + 59, y + ch - 52);

    // Center Medallion
    const cx = (x + spineX) / 2;
    const cy = y + 300;
    const medGrad = c.createRadialGradient(cx, cy, 20, cx, cy, 160);
    medGrad.addColorStop(0, cols[0]);
    medGrad.addColorStop(0.6, cols[1]);
    medGrad.addColorStop(1, '#0E0F17');
    c.beginPath();
    c.arc(cx, cy, 152, 0, Math.PI * 2);
    c.fillStyle = medGrad;
    c.fill();
    c.lineWidth = 5;
    c.strokeStyle = m.trim;
    c.stroke();

    // Crest shield
    c.beginPath();
    c.moveTo(cx - 64, cy - 76);
    c.lineTo(cx + 64, cy - 76);
    c.lineTo(cx + 64, cy + 32);
    c.quadraticCurveTo(cx, cy + 94, cx, cy + 94);
    c.quadraticCurveTo(cx, cy + 94, cx - 64, cy + 32);
    c.closePath();
    c.fillStyle = cols[2];
    c.fill();
    c.strokeStyle = m.trim;
    c.stroke();

    c.fillStyle = '#FEF3C7';
    c.font = '700 72px sans-serif';
    c.fillText('✦', cx, cy + 32);

    c.fillStyle = '#FFFFFF';
    c.font = '800 30px sans-serif';
    c.fillText(m.badge.toUpperCase(), cx, cy + 215);

    // Title & Stats
    const lx = x + 64;
    c.textAlign = 'left';
    c.fillStyle = '#FFFFFF';
    c.font = '800 84px sans-serif';
    c.fillText(m.label, lx, cy + 365);

    c.fillStyle = 'rgba(255,255,255,0.86)';
    c.font = '600 34px sans-serif';
    c.fillText(`${m.days} days unbroken · GTask`, lx, cy + 420);

    const divY = cy + 472;
    c.strokeStyle = 'rgba(255,255,255,0.3)';
    c.lineWidth = 2;
    c.beginPath();
    c.moveTo(lx, divY);
    c.lineTo(spineX - 52, divY);
    c.stroke();

    const col2 = lx + 395;
    c.fillStyle = 'rgba(255,255,255,0.78)';
    c.font = '700 24px sans-serif';
    c.fillText(info.s1L, lx, divY + 54);
    c.fillText(info.s2L, col2, divY + 54);

    c.fillStyle = '#FFFFFF';
    c.font = '800 44px sans-serif';
    c.fillText(String(info.s1V).slice(0, 15), lx, divY + 112);
    c.fillText(String(info.s2V).slice(0, 15), col2, divY + 112);

    c.fillStyle = '#FEF08A';
    c.font = '700 30px sans-serif';
    c.fillText(String(info.s1S).slice(0, 22), lx, divY + 158);
    c.fillStyle = 'rgba(255,255,255,0.88)';
    c.fillText(String(info.s2S).slice(0, 22), col2, divY + 158);

    // Quote
    const qY = divY + 215;
    c.beginPath();
    c.moveTo(lx, qY);
    c.lineTo(spineX - 52, qY);
    c.stroke();

    c.fillStyle = 'rgba(255,255,255,0.94)';
    c.font = 'italic 33px Georgia, serif';
    const words = `“${info.quote}”`.split(' ');
    let line = '', ty = qY + 58;
    for (const word of words) {
      const test = line ? `${line} ${word}` : word;
      if (c.measureText(test).width > spineX - lx - 60) {
        c.fillText(line, lx, ty);
        line = word;
        ty += 44;
      } else {
        line = test;
      }
    }
    if (line) c.fillText(line, lx, ty);

    c.restore();
    return canvas;
  }

  /* ==================== UPDATES NOTIFICATION CORNER ==================== */
  function getSeenUpdateSet() {
    const arr = Array.isArray(DB.settings.seenUpdateIds) ? DB.settings.seenUpdateIds : [];
    return new Set(arr);
  }

  function getUnreadUpdateCount() {
    const seen = getSeenUpdateSet();
    const unreadNotes = APP_UPDATES.filter(u => !seen.has(u.id)).length;
    return unreadNotes + (UI.notif.hasUpdate ? 1 : 0);
  }

  function renderNotifBellBtn() {
    const count = getUnreadUpdateCount();
    return `
      <button data-action="toggle-notif" class="notif-bell-btn ${UI.notif.open ? 'open' : ''}" aria-label="What's new and updates" title="What's new &amp; updates">
        ${IC.bellLg}
        ${count > 0 ? `<span class="notif-bell-badge">${count > 9 ? '9+' : count}</span>` : ''}
      </button>
    `;
  }

  function renderNotifPopover() {
    const layer = $('notif-popover-layer');
    if (!layer) return;
    if (!UI.notif.open) {
      layer.classList.add('hidden');
      layer.innerHTML = '';
      return;
    }
    const seen = getSeenUpdateSet();
    const filtered = APP_UPDATES.filter(u => UI.notif.filter === 'all' || u.kind === UI.notif.filter);
    const tagMeta = k => k === 'new' ? { cls: 't-new', lbl: 'New' } : k === 'fix' ? { cls: 't-fix', lbl: 'Fixed' } : { cls: 't-sec', lbl: 'Security' };

    layer.classList.remove('hidden');
    layer.innerHTML = `
      <div class="notif-popover" role="dialog" aria-label="What's new in GTask">
        <div class="np-head">
          <div class="np-title">What’s New <span class="np-ver">v${esc(WEB_APP_VERSION)}</span></div>
          <div style="display:flex;align-items:center;gap:6px">
            <button data-action="mark-all-notifs-read" class="np-mark">Mark all read</button>
            <button data-action="toggle-notif" class="np-mark" aria-label="Close What's New" style="color:var(--mute);font-size:13px;padding:3px 7px">✕</button>
          </div>
        </div>
        <div class="np-filters">
          ${[['all', 'All'], ['new', 'New'], ['fix', 'Fixes'], ['sec', 'Security']].map(([k, lbl]) => `
            <button data-action="set-notif-filter" data-filter="${k}" class="nf-chip ${UI.notif.filter === k ? 'on' : ''}">${lbl}</button>
          `).join('')}
        </div>
        <div class="np-list">
          ${UI.notif.hasUpdate ? `
            <div class="np-update-banner" style="flex-direction:column;align-items:stretch;gap:8px">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:8px">
                <div>
                  <div style="font-size:13px;font-weight:800;color:var(--acc)">Update ${esc(UI.notif.latestTag || ('v' + UI.notif.latestVersion))} available</div>
                  <div style="font-size:11px;color:var(--mute);margin-top:1px">Fetched live from GitHub Releases · Keeps all local data</div>
                </div>
                <span style="font-size:9.5px;font-weight:800;text-transform:uppercase;padding:2px 7px;border-radius:999px;background:var(--acc);color:#111522">New Patch</span>
              </div>
              ${UI.notif.releaseBullets && UI.notif.releaseBullets.length ? `
                <div style="background:color-mix(in srgb, var(--bg) 78%, transparent);border:1px solid var(--line);border-radius:11px;padding:8px 10px;font-size:11.5px;line-height:1.45;color:var(--ink)">
                  <div style="font-size:10px;font-weight:800;color:var(--acc);text-transform:uppercase;letter-spacing:.04em;margin-bottom:4px">What’s fixed in this update:</div>
                  ${UI.notif.releaseBullets.map(b => `<div style="margin-top:2px">• ${esc(b)}</div>`).join('')}
                </div>
              ` : ''}
              <div style="display:flex;align-items:center;justify-content:space-between;gap:8px">
                <span style="font-size:11px;color:var(--mute)">In-place verified update</span>
                <button data-action="check-web-update" class="np-ub-cta">Update now</button>
              </div>
            </div>
          ` : ''}
          ${filtered.map(u => {
            const t = tagMeta(u.kind);
            const isUnread = !seen.has(u.id);
            return `
              <button data-action="read-notif" data-id="${esc(u.id)}" class="n-item ${isUnread ? 'unread' : ''}">
                <div class="n-top">
                  <div class="n-left">
                    ${isUnread ? '<span class="n-dot"></span>' : ''}
                    <span class="n-tag ${t.cls}">${t.lbl}</span>
                  </div>
                  <span class="n-ver">${esc(u.ver)}</span>
                </div>
                <div class="n-title">${esc(u.title)}</div>
                <div class="n-desc">${esc(u.desc)}</div>
              </button>
            `;
          }).join('')}
        </div>
        <div class="np-foot">
          <span>${UI.notif.hasUpdate ? 'New release ready' : 'Synced with GitHub Releases'}</span>
          <a href="${CHANGELOG_URL}" target="_blank" rel="noopener noreferrer">Full Changelog ↗</a>
        </div>
      </div>
    `;
  }

  function summarizeReleaseNotes(rawBody, maxItems = 4) {
    return String(rawBody || '')
      .split(/\r?\n/)
      .map(l => l.trim())
      .filter(l => l && !l.startsWith('#') && !l.startsWith('*(') && !l.startsWith('---'))
      .map(l => l
        .replace(/^[-*•]\s*/, '')
        .replace(/\*\*([^*]+)\*\*/g, '$1')
        .replace(/`([^`]+)`/g, '$1')
        .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
        .trim()
      )
      .filter(l => l.length >= 6)
      .slice(0, maxItems);
  }

  function announceWebUpgradeIfNeeded() {
    const prev = DB.settings.lastAnnouncedWebVersion || '';
    if (prev === WEB_APP_VERSION) return;
    DB.settings.lastAnnouncedWebVersion = WEB_APP_VERSION;
    saveState();
    const topNote = APP_UPDATES[0];
    if (topNote) {
      setTimeout(() => {
        toast(`🔔 Updated to ${topNote.ver}: ${topNote.title} — tap the bell icon to see what was fixed!`);
        if ('Notification' in window && Notification.permission === 'granted' && prev) {
          try {
            new Notification(`GTask ${topNote.ver} Installed`, { body: topNote.desc });
          } catch {}
        }
      }, 650);
    }
  }

  async function checkLatestReleaseQuietly(forceRecheck = false) {
    if (UI.notif.checked && !forceRecheck) return;
    UI.notif.checked = true;
    try {
      let bestVer = WEB_APP_VERSION;
      let bestTag = '';
      let bestBullets = [];

      // 1. Check Web-specific version manifest (catches Web-only patches immediately without touching Android APK releases)
      try {
        const wRes = await fetch(`${WEB_VERSION_MANIFEST}?t=${Date.now()}`, { cache: 'no-store' });
        if (wRes.ok) {
          const wJson = await wRes.json();
          if (Array.isArray(wJson.announcements)) {
            let added = false;
            wJson.announcements.slice(0, 15).reverse().forEach(item => {
              if (!item || typeof item !== 'object') return;
              const id = String(item.id || '').trim().slice(0, 24);
              const title = String(item.title || '').trim().slice(0, 120);
              const desc = String(item.description || '').trim().slice(0, 360);
              if (!id || !title || !desc || APP_UPDATES.some(u => u.id === id)) return;
              const kr = String(item.kind || 'new').toLowerCase();
              const kind = kr.startsWith('fix') ? 'fix' : kr.startsWith('sec') ? 'sec' : 'new';
              APP_UPDATES.unshift({ id, ver: String(item.version || ('v' + id)).slice(0, 24), kind, title, desc });
              added = true;
            });
            if (added) render();
          }
          const wv = String(wJson.webVersion || '').replace(/^v/i, '').trim();
          if (wv && compareSemver(wv, bestVer) > 0) {
            bestVer = wv;
            bestTag = String(wJson.tag || ('v' + wv)).trim();
            bestBullets = Array.isArray(wJson.notes)
              ? wJson.notes.filter(x => typeof x === 'string').slice(0, 4)
              : [];
          }
        }
      } catch {}

      // 2. Also check GitHub Releases latest tag
      try {
        const res = await fetch(LATEST_RELEASE_API, {
          headers: { Accept: 'application/vnd.github+json' },
          cache: 'no-store'
        });
        if (res.ok) {
          const rel = await res.json();
          const tag = String(rel.tag_name || '').trim();
          const latestVer = tag.replace(/^v/i, '');
          if (latestVer && compareSemver(latestVer, bestVer) > 0) {
            bestVer = latestVer;
            bestTag = tag || ('v' + latestVer);
            bestBullets = summarizeReleaseNotes(rel.body, 4);
          }
        }
      } catch {}

      if (bestTag && compareSemver(bestVer, WEB_APP_VERSION) > 0) {
        UI.notif.latestTag = bestTag;
        UI.notif.latestVersion = bestVer;
        UI.notif.releaseBullets = bestBullets;
        UI.notif.hasUpdate = true;
        render();

        if (DB.settings.lastNotifiedUpdateTag !== bestTag) {
          DB.settings.lastNotifiedUpdateTag = bestTag;
          saveState();
          const summaryLine = bestBullets[0] || 'Tap the bell icon to see what was fixed and update in 1 click.';
          toast(`🔔 GTask ${bestTag} pushed — ${summaryLine}`);
          if ('Notification' in window && Notification.permission === 'granted') {
            try {
              new Notification(`GTask ${bestTag} Update Available`, {
                body: bestBullets.length ? bestBullets.map(b => `• ${b}`).join('\n') : summaryLine
              });
            } catch {}
          }
        }
      }
    } catch {}
  }

  /* ==================== SCREEN RENDERERS ==================== */
  function getActiveIconPath() {
    const best = Math.max(computeBestStreak(), computeCurrentStreak());
    const chosen = APP_ICONS.find(x => x.id === DB.settings.appIcon) || APP_ICONS[0];
    const active = best >= chosen.reqDays ? chosen : APP_ICONS[0];
    const href = active.img;
    const fav = $('app-favicon');
    if (fav && fav.getAttribute('href') !== href) fav.setAttribute('href', href);
    const touch = $('app-touch-icon');
    if (touch && touch.getAttribute('href') !== href) touch.setAttribute('href', href);
    return href;
  }

  function renderGuideBtn(section = 'today') {
    return `
      <button data-action="open-feature-guide" data-guide="${esc(section)}" class="guide-pill-btn" aria-label="How this screen works" title="Plain-English guide: what everything on this screen does">
        <span class="guide-pill-mark">?</span><span>Guide</span>
      </button>
    `;
  }

  function renderSidebar(streakDays) {
    const hr = getEffectiveHour();
    const sky = skyPhase(hr);
    const openTodayCount = DB.tasks.filter(t => t.dueDay === toDayKey() && !t.done).length;
    const activeKey = UI.sub === 'streak' ? 'streak' : UI.sub === 'settings' ? 'settings' : (!UI.sub ? UI.tab : '');
    const iconSrc = getActiveIconPath();

    return `
      <div>
        <div class="brand-row">
          <div class="brand-mark" style="padding:0;overflow:hidden">
            <img src="${iconSrc}" alt="GTask" style="width:100%;height:100%;object-fit:cover;border-radius:inherit;display:block" />
          </div>
          <div>
            <div class="brand-title">GTask</div>
            <div class="brand-sub">${esc(sky.phase)} · ${esc(DB.settings.theme)}</div>
          </div>
        </div>

        <button data-action="open-quick-add" class="sidebar-cta">+ Add New Task</button>

        <div class="nav-group-label">Daily Study</div>
        <div class="nav-list" style="margin-top:2px">
          <button data-action="nav-tab" data-tab="today" class="nav-item ${activeKey === 'today' ? 'active' : ''}">
            ${IC.today}
            <span class="nav-item-copy"><span>Today</span><span class="nav-item-sub">Your daily checklist</span></span>
            ${openTodayCount ? `<span class="nav-badge">${openTodayCount}</span>` : ''}
          </button>
          <button data-action="nav-tab" data-tab="plans" class="nav-item ${activeKey === 'plans' ? 'active' : ''}">
            ${IC.plans}
            <span class="nav-item-copy"><span>Courses &amp; Plans</span><span class="nav-item-sub">Syllabi &amp; roadmaps</span></span>
          </button>
          <button data-action="nav-tab" data-tab="focus" class="nav-item ${activeKey === 'focus' ? 'active' : ''}">
            ${IC.focus}
            <span class="nav-item-copy"><span>Focus Timer</span><span class="nav-item-sub">Study clock &amp; music</span></span>
          </button>
          <button data-action="nav-tab" data-tab="stats" class="nav-item ${activeKey === 'stats' ? 'active' : ''}">
            ${IC.stats}
            <span class="nav-item-copy"><span>Progress</span><span class="nav-item-sub">Hours, charts &amp; PDF</span></span>
          </button>
        </div>

        <div class="nav-group-label">Accountability &amp; App</div>
        <div class="nav-list" style="margin-top:2px">
          <button data-action="open-sub" data-sub="streak" class="nav-item ${activeKey === 'streak' ? 'active' : ''}">
            ${IC.streak}
            <span class="nav-item-copy"><span>Streaks &amp; Friends</span><span class="nav-item-sub">Badges &amp; friend QR</span></span>
            <span class="nav-badge" style="color:var(--acc)">${streakDays}d</span>
          </button>
          <button data-action="open-sub" data-sub="settings" class="nav-item ${activeKey === 'settings' ? 'active' : ''}">
            ${IC.gear}
            <span class="nav-item-copy"><span>Settings</span><span class="nav-item-sub">Themes, sync &amp; alarms</span></span>
          </button>
          <button data-action="open-feature-guide" data-guide="${esc(activeKey || 'today')}" class="nav-item">
            <span class="guide-pill-mark">?</span>
            <span class="nav-item-copy"><span>What Does What?</span><span class="nav-item-sub">Plain-English guide</span></span>
          </button>
        </div>
      </div>

      <div class="sidebar-footer">
        ${UI.deferredInstallPrompt ? `
          <button data-action="install-pwa" class="btn-soft" style="width:100%;padding:9px 12px;font-size:13px">Install Desktop / Web App</button>
        ` : ''}
        <a href="${APK_RELEASE_URL}" target="_blank" rel="noopener noreferrer" class="apk-card" style="padding:10px 12px;gap:3px">
          <div style="display:flex;align-items:center;justify-content:space-between">
            <span style="font-size:12.5px;font-weight:800;color:var(--acc)">📱 Android App · v${ANDROID_APK_VERSION}</span>
            ${IC.dl}
          </div>
          <div style="font-size:11.5px;color:var(--mute)">Face-down focus timer, alarms &amp; home widgets</div>
        </a>
      </div>
    `;
  }

  function renderTodayView(streakDays) {
    const today = toDayKey();
    const hr = getEffectiveHour();
    const sky = skyPhase(hr);
    const todayTasks = DB.tasks.filter(t => t.dueDay === today);
    const doneToday = todayTasks.filter(t => t.done).length;
    const overdue = DB.tasks.filter(t => t.dueDay < today && !t.done);
    const nextTask = todayTasks.find(t => !t.done);
    const activePlan = DB.plans.find(p => p.active) || DB.plans[0];
    const planProg = activePlan ? computePlanProgress(activePlan) : null;
    const openDoubts = (DB.doubts || []).filter(d => !d.resolved).length;
    const activeBlocks = (DB.routineBlocks || []).filter(b => b.enabled).length;
    const ritualDone = DB.settings.lastMorningRitualDay === today;

    const filtered = {
      'All': DB.tasks.filter(t => !t.done),
      'Today': todayTasks,
      'Upcoming': DB.tasks.filter(t => t.dueDay > today && !t.done),
      'Plan tasks': DB.tasks.filter(t => t.planId && !t.done),
      'Personal': DB.tasks.filter(t => !t.planId && !t.done),
      'Done': DB.tasks.filter(t => t.done)
    }[UI.filter] || todayTasks;

    const filterTabs = [
      ['Today', 'Today'],
      ['Upcoming', 'Upcoming'],
      ['All', 'All Open'],
      ['Plan tasks', 'Course Tasks'],
      ['Personal', 'Personal'],
      ['Done', 'Completed']
    ];

    return `
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:14px;min-width:0">
          <div style="width:48px;height:48px;border-radius:16px;display:flex;align-items:center;justify-content:center;flex-shrink:0;background:${sky.bg};box-shadow:0 4px 12px rgba(0,0,0,.08)">
            ${sky.svg}
          </div>
          <div style="min-width:0">
            <h1 class="page-title">${esc(sky.greeting)}</h1>
            <div class="page-sub" style="display:flex;align-items:center;gap:8px;flex-wrap:wrap">
              <span>${esc(formatLongDate(today))}</span>
              ${DB.settings.theme === 'Live Theme' ? `<button data-action="open-live-city" class="pill" style="background:var(--accSoft);color:var(--acc);padding:3px 9px;font-size:11.5px;font-weight:700">${esc(getLiveStatusBadge())}</button>` : ''}
            </div>
          </div>
        </div>
        <div style="display:flex;align-items:center;gap:7px;flex-wrap:wrap">
          ${renderGuideBtn('today')}
          <button data-action="open-quick-actions" class="icon-btn" title="Quick Menu (Ctrl+K)" aria-label="Quick Menu" style="border:1px solid var(--line);background:var(--card);border-radius:12px;font-size:15px">⚡</button>
          ${renderNotifBellBtn()}
          <button data-action="open-sub" data-sub="settings" class="icon-btn" aria-label="Settings" style="border:1px solid var(--line);background:var(--card);border-radius:12px">${IC.gear}</button>
        </div>
      </div>

      <div class="today-layout">
        <!-- Left calm summary column (single card + conditional missed-tasks helper) -->
        <div style="display:flex;flex-direction:column;gap:13px">
          <div class="arc-card" style="display:flex;flex-direction:column;gap:12px">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap">
              <div>
                <div style="font-size:11px;font-weight:800;letter-spacing:.06em;color:var(--mute);text-transform:uppercase">Today's Checklist</div>
                <div style="font-size:18px;font-weight:800;margin-top:2px">${doneToday} of ${todayTasks.length} completed</div>
              </div>
              ${(() => {
                const sh = computeStreakShieldStatus();
                return `
                  <button data-action="open-sub" data-sub="streak" class="pill" title="Open streaks, shields &amp; friend comparison" style="background:var(--accSoft);color:var(--acc);padding:6px 12px;font-size:12.5px;font-weight:700">
                    ${liveFlame(16)}<span>${streakDays}d streak${(sh.available > 0 || sh.usedCount > 0) ? ` · 🛡️ ${sh.available}` : ''}</span>
                  </button>
                `;
              })()}
            </div>

            <div>${wavyBar(todayTasks.length ? (doneToday / todayTasks.length) * 100 : 0, 'var(--ok)')}</div>

            ${activePlan ? (() => {
              let paceLine = '';
              const lec = computeLectureForecast(activePlan);
              if (lec) {
                const col = lec.statusKind === 'behind' ? 'var(--warn)' : 'var(--ok)';
                paceLine = `
                  <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-top:6px;font-size:12px">
                    <span style="font-weight:700">🎓 Lecture ${lec.done} of ${lec.total} (${lec.pct}%)</span>
                    ${lec.rem > 0 ? `<button data-action="bump-plan-lecture" data-id="${activePlan.id}" data-delta="1" class="pill" style="background:var(--accSoft);color:var(--acc);padding:2px 9px;font-size:11px;font-weight:800">+1 Watched</button>` : ''}
                  </div>
                  <div style="font-size:11.5px;color:${col};font-weight:600;margin-top:3px">${esc(lec.headline)}</div>
                `;
              } else if (activePlan.targetDay) {
                const rawDiff = Math.round((parseDayKey(activePlan.targetDay) - parseDayKey(today)) / 86400000);
                const remBlocks = DB.tasks.filter(x => x.planId === activePlan.id && !x.done).length;
                if (remBlocks === 0) {
                  paceLine = `<div style="font-size:12px;color:var(--ok);font-weight:700;margin-top:4px">✓ Finished ahead of ${esc(formatHumanDate(activePlan.targetDay))}!</div>`;
                } else if (rawDiff < 0) {
                  paceLine = `<div style="font-size:12px;color:var(--warn);font-weight:600;margin-top:4px">⚠ Target date passed (${remBlocks} tasks left)</div>`;
                } else if (rawDiff === 0) {
                  paceLine = `<div style="font-size:12px;color:var(--warn);font-weight:600;margin-top:4px">⚡ Due today (${remBlocks} left)</div>`;
                } else {
                  const perDay = (remBlocks / rawDiff).toFixed(1);
                  paceLine = `<div style="font-size:12px;color:var(--mute);margin-top:4px">Target ${esc(formatHumanDate(activePlan.targetDay))} · <b>~${perDay} tasks/day</b> to finish on time</div>`;
                }
              }
              return `
                <div style="padding:10px 12px;border-radius:13px;background:var(--bg);border:1px solid var(--line)">
                  <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;font-size:13px">
                    <span style="min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap"><span style="color:var(--mute)">Course:</span> <b style="cursor:pointer" data-action="open-plan" data-id="${activePlan.id}">${esc(activePlan.title)}</b></span>
                    <span class="pill" style="background:var(--accSoft);color:var(--acc);flex-shrink:0">${planProg.pct}%</span>
                  </div>
                  ${paceLine}
                </div>
              `;
            })() : ''}

            <div style="padding-top:2px">
              <div style="font-size:11px;font-weight:800;letter-spacing:.06em;color:var(--mute);text-transform:uppercase;margin-bottom:7px">Daily Helpers</div>
              <div class="action-tile-grid">
                <button data-action="open-morning-ritual" class="action-tile ${!ritualDone ? 'highlight' : ''}">
                  <span class="action-tile-title">☀️ Auto-Schedule Day</span>
                  <span class="action-tile-sub">Fits today's tasks into your free hours</span>
                </button>
                <button data-action="open-routine-editor" class="action-tile">
                  <span class="action-tile-title">🕒 My Daily Routine</span>
                  <span class="action-tile-sub">${activeBlocks ? `${activeBlocks} sleep/meal/work blocks saved` : 'Set sleep, meal & work hours'}</span>
                </button>
              </div>
              ${openDoubts > 0 ? `
                <button data-action="jump-doubts-inbox" style="margin-top:8px;width:100%;text-align:left;padding:9px 12px;border-radius:12px;background:var(--warnSoft);color:var(--warn);font-size:12.5px;font-weight:700;display:flex;justify-content:space-between;align-items:center">
                  <span>❓ ${openDoubts} saved study doubt${openDoubts === 1 ? '' : 's'} waiting</span>
                  <span>Review ›</span>
                </button>
              ` : ''}
            </div>
          </div>

          ${overdue.length ? `
            <div class="arc-card" style="background:var(--warnSoft);border-color:var(--line)">
              <div style="font-size:13.5px;font-weight:800;color:var(--warn)">
                ${overdue.length} unfinished task${overdue.length === 1 ? '' : 's'} from earlier days
              </div>
              <div style="font-size:12px;color:var(--mute);margin-top:3px;line-height:1.4">
                How would you like to catch up? (You can press <b>Undo</b> right after.)
              </div>
              <div style="margin-top:7px;display:flex;flex-direction:column;gap:4px">
                ${overdue.slice(0, 2).map(t => `<div style="font-size:12.5px;font-weight:600">• ${esc(t.title)} <span style="color:var(--mute);font-weight:400">(${esc(formatHumanDate(t.dueDay))})</span></div>`).join('')}
                ${overdue.length > 2 ? `<div style="font-size:11.5px;color:var(--mute)">+ ${overdue.length - 2} more</div>` : ''}
              </div>
              <div style="display:flex;gap:7px;margin-top:10px;flex-wrap:wrap">
                <button data-action="move-overdue" class="btn-ghost" style="flex:1;padding:7px 10px;font-size:12px;min-width:110px">Do all today</button>
                <button data-action="spread-overdue-3d" class="btn-soft" style="flex:1;padding:7px 10px;font-size:12px;min-width:120px">Spread over 3 days</button>
                <button data-action="shift-schedule-1d" class="btn-pri" style="flex:1;padding:7px 10px;font-size:12px;min-width:130px">Push schedule +1 day</button>
              </div>
            </div>
          ` : ''}
        </div>

        <!-- Right tasks column (front & center!) -->
        <div>
          <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;margin-bottom:10px">
            <div class="chip-row" style="flex:1">
              ${filterTabs.map(([val, lbl]) => `
                <button data-action="set-filter" data-filter="${val}" class="chip ${UI.filter === val ? 'on' : ''}">${lbl}</button>
              `).join('')}
            </div>
            <div style="display:flex;align-items:center;gap:6px;flex-shrink:0">
              ${UI.filter === 'Done' && filtered.length ? `<button data-action="clear-done-tasks" class="btn-ghost" style="padding:8px 11px;font-size:12.5px;color:var(--warn)">Clear completed</button>` : ''}
              <button data-action="open-quick-add" class="btn-pri" style="padding:8px 14px;font-size:13px">+ Add Task</button>
            </div>
          </div>

          <div class="arc-card" style="padding:6px 14px">
            ${(() => {
              if (!filtered.length) {
                const filterLabel = (filterTabs.find(([v]) => v === UI.filter) || [UI.filter, UI.filter])[1];
                return `
                  <div style="padding:32px 14px;text-align:center;color:var(--mute);font-size:14px">
                    <div style="font-size:16px;font-weight:800;color:var(--ink);margin-bottom:4px">No tasks in ${esc(filterLabel)}</div>
                    <div style="font-size:13px;max-width:360px;margin:0 auto;line-height:1.45">Add a single study task, or import a full course syllabus under <b>Courses &amp; Plans</b>.</div>
                    <div style="margin-top:14px;display:flex;justify-content:center;gap:8px;flex-wrap:wrap">
                      <button data-action="open-quick-add" class="btn-pri" style="font-size:13px;padding:9px 15px">+ Add a Task</button>
                      <button data-action="open-feature-guide" data-guide="today" class="btn-ghost" style="font-size:13px;padding:9px 14px">❓ See How GTask Works</button>
                    </div>
                  </div>
                `;
              }
              const lim = Math.max(80, UI.taskLimit || 80);
              const visibleTasks = filtered.slice(0, lim);
              const remCnt = filtered.length - visibleTasks.length;
              return visibleTasks.map(t => {
                const isNextUp = nextTask && t.id === nextTask.id && UI.filter === 'Today';
                const badge = t.planName
                  ? `<span class="pill" style="background:var(--accSoft);color:var(--acc);white-space:nowrap">${esc(t.planName)}${t.kindLabel ? ' · ' + esc(t.kindLabel) : ''}</span>`
                  : `<span class="pill" style="background:var(--line);color:var(--mute);white-space:nowrap">${esc(t.subject || 'Personal')}</span>`;
                const when = `${t.dueDay !== today ? formatHumanDate(t.dueDay) : ''}${t.dueDay !== today && t.time ? ' · ' : ''}${t.time || ''}`;
                return `
                  <div class="task-row">
                    <button data-action="toggle-task" data-id="${t.id}" class="chk ${t.done ? 'on' : ''}" role="checkbox" aria-checked="${t.done ? 'true' : 'false'}" aria-label="${esc((t.done ? 'Mark pending: ' : 'Mark done: ') + t.title)}">${t.done ? '✓' : ''}</button>
                    <button data-action="open-task" data-id="${t.id}" class="task-body">
                      <div class="task-title ${t.done ? 'done' : ''}">
                        ${isNextUp ? `<span class="pill" style="background:var(--acc);color:#fff;font-size:10px;font-weight:800;padding:1px 7px;margin-right:6px;vertical-align:middle">NEXT</span>` : ''}${esc(t.title)}
                      </div>
                      <div class="task-meta">
                        ${badge}
                        ${when ? `<span>${esc(when)}</span>` : ''}
                        ${t.alarm ? `<span style="color:var(--acc);display:inline-flex;align-items:center;gap:3px">${IC.bell}Alarm</span>` : ''}
                        ${((t.recur && t.recur !== 'Never') || (t.repeat && t.repeat !== 'None')) ? `<span style="display:inline-flex;align-items:center;gap:3px">${IC.rep}${esc(t.recur && t.recur !== 'Never' ? t.recur : t.repeat)}</span>` : ''}
                        ${t.focusedMins ? `<span>${t.focusedMins}m studied</span>` : ''}
                      </div>
                    </button>
                    ${!t.done
                      ? `<button data-action="focus-task" data-id="${t.id}" class="pill" title="Start Focus Timer for this task" style="background:var(--accSoft);color:var(--acc);padding:7px 11px;font-size:12px;font-weight:800;flex-shrink:0">${IC.play}<span>Focus</span></button>`
                      : (t.kindLabel !== 'Spaced Recall' ? `<button data-action="queue-spaced-rep" data-id="${t.id}" class="pill" title="Schedule quick 15-min revision in +3 and +7 days" style="background:var(--okSoft);color:var(--ok);padding:5px 10px;font-size:11.5px;font-weight:700;flex-shrink:0">↻ Revise</button>` : '')}
                  </div>
                `;
              }).join('') + (remCnt > 0 ? `
                <div style="padding:12px 4px 6px;text-align:center">
                  <button data-action="show-more-tasks" class="btn-soft" style="width:100%;font-size:13px">Show more tasks (${remCnt} remaining)</button>
                </div>
              ` : '');
            })()}
          </div>
        </div>
      </div>

      <button data-action="open-quick-add" class="fab-mobile" aria-label="Add task">+</button>
    `;
  }

  function renderTaskDetailView() {
    const t = DB.tasks.find(x => x.id === UI.selectedTaskId);
    if (!t) {
      return `<div class="arc-card"><p>Task not found.</p><button data-action="close-sub" class="btn-pri">Go back</button></div>`;
    }
    return `
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:8px;min-width:0;flex:1">
          <button data-action="close-sub" class="icon-btn" aria-label="Back" style="flex-shrink:0">${IC.back}</button>
          <div style="min-width:0;flex:1">
            <div style="font-size:12px;font-weight:700;color:var(--acc);overflow-wrap:anywhere">${esc(t.planName ? `${t.planName} · ${t.kindLabel || 'Task'}` : t.subject)}</div>
            <h1 class="page-title" style="font-size:22px;overflow-wrap:anywhere;word-break:break-word">${esc(t.title)}</h1>
          </div>
        </div>
        <button data-action="delete-task" data-id="${t.id}" class="btn-ghost" style="color:var(--warn);flex-shrink:0">Delete</button>
      </div>

      <div class="grid-2">
        <div style="display:flex;flex-direction:column;gap:12px">
          <div class="arc-card">
            <div class="section-label" style="margin-top:0">Task Title &amp; Notes</div>
            <input id="td-title" class="inp" value="${esc(t.title)}" placeholder="Task title" />
            <textarea id="td-notes" class="textarea" style="margin-top:10px" placeholder="Add study notes, links, or checklist details…">${esc(t.notes || '')}</textarea>
            ${t.origin ? `<div style="font-size:12px;color:var(--mute);margin-top:10px">From plan: ${esc(t.origin)}</div>` : ''}
          </div>

          <div class="arc-card">
            <div class="section-label" style="margin-top:0">Focus Progress &amp; Spaced Recall</div>
            <div style="display:flex;justify-content:space-between;font-size:14px;margin-bottom:8px">
              <span style="color:var(--mute)">Focused so far</span>
              <b>${t.focusedMins || 0} min${t.plannedMins ? ` / ${t.plannedMins} min planned` : ''}</b>
            </div>
            ${wavyBar(t.plannedMins ? ((t.focusedMins || 0) / t.plannedMins) * 100 : (t.done ? 100 : 0), 'var(--acc)')}
            ${t.kindLabel !== 'Spaced Recall' ? `
              <div style="display:flex;justify-content:space-between;align-items:center;margin-top:12px;padding-top:12px;border-top:1px solid var(--line)">
                <div>
                  <div style="font-size:13.5px;font-weight:700">Spaced Repetition</div>
                  <div style="font-size:12px;color:var(--mute)">Auto-schedule 15m recall blocks in +3d &amp; +7d</div>
                </div>
                <button data-action="queue-spaced-rep" data-id="${t.id}" class="pill" style="background:var(--okSoft);color:var(--ok);padding:6px 12px;font-size:12px;font-weight:800">🧠 +3d &amp; +7d</button>
              </div>
            ` : ''}
          </div>
        </div>

        <div style="display:flex;flex-direction:column;gap:12px">
          <div class="arc-card" style="display:flex;flex-direction:column;gap:10px">
            <div class="section-label" style="margin-top:0">Schedule &amp; Alarm</div>
            <div class="form-grid-2">
              <div>
                <label style="font-size:12px;color:var(--mute)">Due date</label>
                <input type="date" id="td-date" class="inp" value="${esc(t.dueDay)}" style="margin-top:4px" />
              </div>
              <div>
                <label style="font-size:12px;color:var(--mute)">Time (24h)</label>
                <input type="time" id="td-time" class="inp" value="${esc(t.time || '')}" style="margin-top:4px" />
              </div>
            </div>
            <div class="form-grid-2">
              <div>
                <label style="font-size:12px;color:var(--mute)">Subject</label>
                <input id="td-subject" class="inp" value="${esc(t.subject || 'Personal')}" style="margin-top:4px" />
              </div>
              <div>
                <label style="font-size:12px;color:var(--mute)">Repeat</label>
                <select id="td-repeat" class="inp" style="margin-top:4px">
                  ${(() => {
                    const curR = (t.recur && t.recur !== 'Never') ? t.recur : ((t.repeat && t.repeat !== 'None') ? t.repeat : 'Never');
                    return [['Never', 'None'], ['Daily', 'Daily'], ['Weekdays', 'Weekdays'], ['Weekly', 'Weekly']]
                      .map(([val, lbl]) => `<option value="${val}" ${curR === val ? 'selected' : ''}>${lbl}</option>`).join('');
                  })()}
                </select>
              </div>
            </div>
            <div>
              <label style="font-size:12px;color:var(--mute)">Planned focus minutes (optional)</label>
              <input type="number" id="td-planned-mins" class="inp" min="0" max="1440" value="${t.plannedMins || ''}" placeholder="e.g. 45" style="margin-top:4px" />
            </div>
            <div style="display:flex;align-items:center;justify-content:space-between;padding-top:6px">
              <div>
                <div style="font-size:14px;font-weight:600">Ring browser alarm at scheduled time</div>
                <div style="font-size:12px;color:var(--mute)">Triggers audio chime + full-screen prompt</div>
              </div>
              <span id="td-alarm" data-action="toggle-switch" class="switch ${t.alarm ? 'on' : ''}"></span>
            </div>
          </div>

          <div style="display:flex;gap:10px;flex-wrap:wrap">
            <button data-action="save-task-detail" data-id="${t.id}" class="btn-pri" style="flex:1">Save changes</button>
            ${!t.done ? `<button data-action="focus-task" data-id="${t.id}" class="btn-soft" style="flex:1">${IC.play}<span>Start focus</span></button>` : ''}
            <button data-action="toggle-task-and-back" data-id="${t.id}" class="btn-ghost">${t.done ? 'Mark pending' : 'Mark done'}</button>
          </div>
        </div>
      </div>
    `;
  }

  function renderPlansView() {
    return `
      <div class="page-header">
        <div>
          <h1 class="page-title">Courses &amp; Plans</h1>
          <div class="page-sub">Turn any course syllabus or topic list into daily study tasks</div>
        </div>
        <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
          ${renderGuideBtn('plans')}
          <button data-action="open-new-plan" class="btn-pri">+ New Plan</button>
          ${renderNotifBellBtn()}
          <button data-action="open-sub" data-sub="settings" class="icon-btn" aria-label="Settings" style="border:1px solid var(--line);background:var(--card);border-radius:12px">${IC.gear}</button>
        </div>
      </div>

      ${DB.plans.length ? `
        <div class="grid-2">
          ${DB.plans.map(p => {
            const prog = computePlanProgress(p);
            return `
              <div data-action="open-plan" data-id="${p.id}" class="arc-card clickable">
                <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px">
                  <div>
                    <div style="font-size:17px;font-weight:800">${esc(p.title)}</div>
                    <div style="font-size:12.5px;color:var(--mute);margin-top:2px">Started ${esc(formatHumanDate(p.startDay))} · ${esc(p.sourceLabel)}</div>
                  </div>
                  <span class="pill" style="background:${p.active ? 'var(--okSoft)' : 'var(--line)'};color:${p.active ? 'var(--ok)' : 'var(--mute)'};white-space:nowrap;flex-shrink:0">
                    ${p.active ? 'Active Course' : 'Saved'}
                  </span>
                </div>
                <div style="margin-top:14px">${wavyBar(prog.pct, prog.pct >= 100 ? 'var(--ok)' : 'var(--acc)')}</div>
                <div style="display:flex;justify-content:space-between;font-size:12.5px;color:var(--mute);margin-top:8px">
                  <span><b>${prog.pct}%</b> done (${prog.done}/${prog.total} days)</span>
                  ${p.targetDay ? (() => {
                    const rawDl = Math.round((parseDayKey(p.targetDay) - parseDayKey(toDayKey())) / 86400000);
                    const rem = DB.tasks.filter(x => x.planId === p.id && !x.done).length;
                    if (rem === 0) return `<span style="color:var(--ok);font-weight:700">✓ Complete</span>`;
                    if (rawDl < 0) return `<span style="color:var(--warn);font-weight:700">⚠ Target date passed</span>`;
                    if (rawDl === 0) return `<span style="color:var(--warn);font-weight:700">⚡ Due today (${rem} left)</span>`;
                    return `<span style="color:var(--acc);font-weight:700">🎯 ${rawDl}d left · ~${(rem / rawDl).toFixed(1)}/day</span>`;
                  })() : `<span>Open syllabus ›</span>`}
                </div>
                ${(() => {
                  const lec = computeLectureForecast(p);
                  if (!lec) return '';
                  const col = lec.statusKind === 'behind' ? 'var(--warn)' : (lec.statusKind === 'ahead' || lec.statusKind === 'done' ? 'var(--ok)' : 'var(--acc)');
                  return `
                    <div style="margin-top:10px;padding-top:10px;border-top:1px solid var(--line)">
                      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;font-size:12.5px">
                        <span style="font-weight:700">🎓 Lecture ${lec.done} of ${lec.total} (${lec.pct}%)</span>
                        ${lec.rem > 0 ? `<button data-action="bump-plan-lecture" data-id="${p.id}" data-delta="1" class="pill" style="background:var(--accSoft);color:var(--acc);padding:3px 10px;font-size:11.5px;font-weight:800">+1 Watched</button>` : `<span style="color:var(--ok);font-weight:800;font-size:12px">✓ All watched</span>`}
                      </div>
                      <div style="font-size:11.5px;color:${col};font-weight:600;margin-top:4px;line-height:1.35">${esc(lec.headline)}</div>
                    </div>
                  `;
                })()}
              </div>
            `;
          }).join('')}
        </div>
      ` : `
        <div class="arc-card" style="text-align:center;padding:38px 20px">
          <div style="font-size:18px;font-weight:800">No courses or study plans yet</div>
          <div style="font-size:13.5px;color:var(--mute);max-width:440px;margin:8px auto 18px;line-height:1.5">
            Upload a <b>.docx, .md, or .txt</b> syllabus, paste a course outline, or write a quick topic list — GTask automatically splits it into calm daily tasks.
          </div>
          <button data-action="open-new-plan" class="btn-pri">+ Create Your First Study Plan</button>
        </div>
      `}
    `;
  }

  function renderPlanDetailView() {
    const plan = DB.plans.find(p => p.id === UI.selectedPlanId);
    if (!plan) return `<div class="arc-card"><button data-action="close-sub" class="btn-pri">Back to Plans</button></div>`;
    const prog = computePlanProgress(plan);
    const today = toDayKey();
    const pTasks = DB.tasks.filter(x => x.planId === plan.id);
    const remBlocks = pTasks.filter(x => !x.done).length;
    const overdueCnt = pTasks.filter(x => !x.done && x.dueDay < today).length;
    const lec = computeLectureForecast(plan);
    const totL = Number(plan.totalLectures) || 0;
    const doneL = Number(plan.completedLectures) || 0;

    let deadlineSummary = 'No target finish date set';
    let deadlinePill = '';
    if (plan.targetDay) {
      const rawDiff = Math.round((parseDayKey(plan.targetDay) - parseDayKey(today)) / 86400000);
      if (remBlocks === 0) {
        deadlineSummary = `Target date: ${formatHumanDate(plan.targetDay)}`;
        deadlinePill = `<span class="pill" style="background:var(--okSoft);color:var(--ok);font-weight:800">✓ Completed</span>`;
      } else if (rawDiff < 0) {
        deadlineSummary = `Target ${formatHumanDate(plan.targetDay)} passed (${Math.abs(rawDiff)}d ago)`;
        deadlinePill = `<span class="pill" style="background:var(--warnSoft);color:var(--warn);font-weight:800">⚠ ${remBlocks} left</span>`;
      } else if (rawDiff === 0) {
        deadlineSummary = `Target date is Today`;
        deadlinePill = `<span class="pill" style="background:var(--warnSoft);color:var(--warn);font-weight:800">⚡ ${remBlocks} due today</span>`;
      } else {
        const perDay = (remBlocks / rawDiff).toFixed(1);
        const tight = (remBlocks / rawDiff) > 2.2;
        deadlineSummary = `Finish by ${formatHumanDate(plan.targetDay)} (${rawDiff}d left)`;
        deadlinePill = `<span class="pill" style="background:${tight ? 'var(--warnSoft)' : 'var(--okSoft)'};color:${tight ? 'var(--warn)' : 'var(--ok)'};font-weight:800">~${perDay} tasks/day</span>`;
      }
    }

    return `
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:8px;min-width:0">
          <button data-action="close-sub" class="icon-btn" aria-label="Back">${IC.back}</button>
          <div style="min-width:0">
            <h1 class="page-title" style="font-size:22px">${esc(plan.title)}</h1>
            <div class="page-sub">${prog.pct}% complete · ${prog.done} of ${prog.total} daily blocks done</div>
          </div>
        </div>
        <div style="display:flex;gap:8px;flex-wrap:wrap">
          <button data-action="open-story-card" data-plan="${plan.id}" class="btn-soft" title="Create a 9:16 'Day X of Course' image">📸 Share Day Story</button>
          ${!plan.active ? `<button data-action="set-active-plan" data-id="${plan.id}" class="btn-soft">Make Active</button>` : ''}
          <button data-action="delete-plan" data-id="${plan.id}" class="btn-ghost" style="color:var(--warn)">Delete</button>
        </div>
      </div>

      <!-- Unified Course Dashboard Card (replaces 3 separate stacked cards) -->
      <div class="arc-card" style="margin-bottom:14px;display:flex;flex-direction:column;gap:12px">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap">
          <div>
            <div style="font-size:15px;font-weight:800">Course Progress &amp; Pace</div>
            <div style="font-size:12.5px;color:var(--mute);margin-top:2px">${esc(deadlineSummary)}</div>
          </div>
          <div style="display:flex;align-items:center;gap:6px">
            ${deadlinePill}
            <span class="pill" style="background:var(--accSoft);color:var(--acc);font-weight:800">${prog.done} / ${prog.total} days</span>
          </div>
        </div>
        ${wavyBar(prog.pct, prog.pct >= 100 ? 'var(--ok)' : 'var(--acc)')}

        ${lec ? (() => {
          const statusCol = lec.statusKind === 'behind' ? 'var(--warn)' : (lec.statusKind === 'ahead' || lec.statusKind === 'done' ? 'var(--ok)' : 'var(--acc)');
          return `
            <div style="padding:11px 12px;border-radius:13px;background:var(--bg);border:1px solid var(--line)">
              <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-bottom:8px">
                <span style="font-size:13.5px;font-weight:800">🎓 Video Lectures: ${lec.done} of ${lec.total} (${lec.pct}%)</span>
                <div style="display:flex;gap:6px;flex-wrap:wrap">
                  <button data-action="bump-plan-lecture" data-id="${plan.id}" data-delta="-1" class="chip" style="padding:4px 10px;font-size:12px" ${doneL <= 0 ? 'disabled' : ''}>−1</button>
                  <button data-action="bump-plan-lecture" data-id="${plan.id}" data-delta="1" class="btn-pri" style="padding:5px 12px;font-size:12px" ${doneL >= totL ? 'disabled' : ''}>+1 Watched</button>
                  <button data-action="bump-plan-lecture" data-id="${plan.id}" data-delta="2" class="chip" style="padding:4px 10px;font-size:12px" ${doneL >= totL ? 'disabled' : ''}>+2</button>
                </div>
              </div>
              ${wavyBar(lec.pct, lec.pct >= 100 ? 'var(--ok)' : 'var(--acc)')}
              <div style="font-size:12px;font-weight:700;color:${statusCol};margin-top:6px">${esc(lec.headline)}</div>
            </div>
          `;
        })() : ''}

        <details class="clean-details">
          <summary>
            <span>⚙️ Adjust Target Date, Video Lecture Count, or Catch Up</span>
            <span class="acc-toggle-lbl" style="font-size:12px;color:var(--acc)"></span>
          </summary>
          <div class="clean-details-body" style="display:flex;flex-direction:column;gap:14px">
            <!-- 1. Lecture Counter -->
            <div>
              <div style="font-size:13px;font-weight:800">1. Track Total Video Lectures (Optional)</div>
              <div style="font-size:12px;color:var(--mute);margin-top:2px">Enter how many total lectures this course has so GTask can tell you if you'll finish before access expires.</div>
              <div style="display:flex;gap:8px;align-items:flex-end;flex-wrap:wrap;margin-top:8px">
                <div style="flex:1;min-width:110px">
                  <label style="font-size:11px;font-weight:700;color:var(--mute)">WATCHED SO FAR</label>
                  <input type="number" id="plan-lec-done" class="inp" min="0" max="5000" value="${doneL || 0}" style="margin-top:3px;padding:7px 10px" />
                </div>
                <div style="flex:1;min-width:110px">
                  <label style="font-size:11px;font-weight:700;color:var(--mute)">TOTAL LECTURES</label>
                  <input type="number" id="plan-lec-total" class="inp" min="0" max="5000" value="${totL || ''}" placeholder="e.g. 92" style="margin-top:3px;padding:7px 10px" />
                </div>
                <button data-action="save-plan-lectures" data-id="${plan.id}" class="btn-soft" style="padding:9px 14px;font-size:12.5px">Save Lectures</button>
              </div>
            </div>

            <!-- 2. Target Finish / Course Expiry Date -->
            <div style="padding-top:12px;border-top:1px solid var(--line)">
              <div style="font-size:13px;font-weight:800">2. Course Expiry or Exam Date</div>
              <div style="font-size:12px;color:var(--mute);margin-top:2px">Set your finish date to see how many tasks/lectures per day you need.</div>
              <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;margin-top:8px">
                ${plan.targetDay ? `
                  <button data-action="adjust-plan-target" data-id="${plan.id}" data-delta="-7" class="chip">-7 days</button>
                  <button data-action="adjust-plan-target" data-id="${plan.id}" data-delta="7" class="chip">+7 days</button>
                  <button data-action="adjust-plan-target" data-id="${plan.id}" data-delta="30" class="chip">+30 days</button>
                  <button data-action="clear-plan-target" data-id="${plan.id}" class="chip">Clear date</button>
                ` : `
                  <button data-action="set-plan-target-offset" data-id="${plan.id}" data-days="30" class="chip">In 30 days</button>
                  <button data-action="set-plan-target-offset" data-id="${plan.id}" data-days="60" class="chip">In 60 days</button>
                  <button data-action="set-plan-target-offset" data-id="${plan.id}" data-days="90" class="chip">In 90 days</button>
                `}
                <input type="date" data-action="pick-plan-target-date" data-id="${plan.id}" value="${esc(plan.targetDay || '')}" class="inp" style="width:auto;padding:5px 10px;font-size:12px" />
              </div>
            </div>

            <!-- 3. Gentle Catch-Up -->
            <div style="padding-top:12px;border-top:1px solid var(--line)">
              <div style="font-size:13px;font-weight:800">3. Fell Behind? Reschedule Gently</div>
              <div style="font-size:12px;color:var(--mute);margin-top:2px">Move unfinished tasks forward without deleting anything (supports 5-second Undo).</div>
              <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:8px">
                <button data-action="shift-plan-1d" data-id="${plan.id}" class="btn-pri" style="font-size:12.5px;padding:8px 14px">Push Unfinished Tasks +1 Day</button>
                <button data-action="spread-plan-3d" data-id="${plan.id}" data-id-ref="${plan.id}" class="btn-soft" style="font-size:12.5px;padding:8px 14px" ${overdueCnt === 0 ? 'disabled title="No missed tasks yet"' : ''}>Spread Missed Tasks Over 3 Days${overdueCnt > 0 ? ` (${overdueCnt})` : ''}</button>
              </div>
            </div>
          </div>
        </details>
      </div>

      <div style="display:flex;flex-direction:column;gap:12px">
        ${(plan.months || []).map((m, mi) => `
          <details ${mi === 0 ? 'open' : ''} class="arc-card" style="padding:0;overflow:hidden">
            <summary style="padding:15px 16px;cursor:pointer;display:flex;justify-content:space-between;align-items:center;font-weight:700">
              <div>
                <div style="font-size:16px">${esc(m.title)}</div>
                ${m.objective ? `<div style="font-size:12.5px;color:var(--mute);font-weight:400;margin-top:2px">${esc(m.objective)}</div>` : ''}
              </div>
              <span class="acc-toggle-lbl" style="font-size:12px;color:var(--acc);flex-shrink:0"></span>
            </summary>
            <div style="padding:0 16px 16px;border-top:1px solid var(--line)">
              ${(m.weeks || []).map((w, wi) => `
                <details ${mi === 0 && wi === 0 ? 'open' : ''} style="padding:10px 0;border-bottom:1px solid var(--line)">
                  <summary style="cursor:pointer;font-size:14px;font-weight:700">${esc(w.title)}</summary>
                  <div style="margin-top:8px;display:flex;flex-direction:column;gap:8px">
                    ${(w.days || []).map(d => `
                      <div style="display:flex;align-items:flex-start;gap:10px;padding:4px 0">
                        <button data-action="toggle-plan-day" data-plan="${plan.id}" data-day="${d.id}" class="sq ${d.done ? 'on' : ''}" style="margin-top:2px">${d.done ? '✓' : ''}</button>
                        <div style="font-size:12px;color:var(--mute);width:44px;flex-shrink:0;padding-top:2px">Day ${d.dayIndex}</div>
                        <div style="flex:1;min-width:0;overflow-wrap:anywhere">
                          <div style="font-size:14px;font-weight:600;${d.done ? 'text-decoration:line-through;color:var(--mute)' : ''}">${esc(d.topic)}</div>
                          ${d.practice ? `<div style="font-size:12.5px;color:var(--mute)">Practice: ${esc(d.practice)}</div>` : ''}
                        </div>
                      </div>
                    `).join('')}
                  </div>
                </details>
              `).join('')}

              ${(m.goals || []).length ? `
                <div class="section-label">GOALS · ${m.goals.filter(g => g.done).length}/${m.goals.length}</div>
                ${m.goals.map(g => `
                  <div style="display:flex;align-items:center;gap:10px;padding:5px 0;font-size:14px">
                    <button data-action="toggle-plan-goal" data-plan="${plan.id}" data-goal="${g.id}" class="sq ${g.done ? 'on' : ''}">${g.done ? '✓' : ''}</button>
                    <span style="${g.done ? 'text-decoration:line-through;color:var(--mute)' : ''}">${esc(g.title)}</span>
                  </div>
                `).join('')}
              ` : ''}

              ${(m.checks || []).length ? `
                <div class="section-label">SELF-CHECK</div>
                ${m.checks.map(c => `
                  <div style="display:flex;align-items:center;gap:10px;padding:5px 0;font-size:14px">
                    <button data-action="toggle-plan-check" data-plan="${plan.id}" data-check="${c.id}" class="sq ${c.done ? 'on' : ''}">${c.done ? '✓' : ''}</button>
                    <span style="${c.done ? 'text-decoration:line-through;color:var(--mute)' : ''}">${esc(c.question)}</span>
                  </div>
                `).join('')}
              ` : ''}

              ${(m.resources || []).length ? `
                <div class="section-label">LEARNING LINKS (SAFE HTTPS)</div>
                <div style="display:flex;flex-wrap:wrap;gap:8px">
                  ${m.resources.filter(r => isSafeWebUrl(r.url)).map(r => `
                    <a href="${esc(r.url)}" target="_blank" rel="noopener noreferrer" class="btn-soft" style="padding:7px 12px;font-size:12.5px">${esc(r.title)} ↗</a>
                  `).join('')}
                </div>
              ` : ''}
            </div>
          </details>
        `).join('')}
      </div>
    `;
  }

  function renderNewPlanWizard() {
    const w = UI.wiz;
    const steps = ['1. Choose source', '2. Check structure', '3. Schedule & start'];
    let body = '';

    if (w.step === 1) {
      body = `
        <div class="grid-2">
          <div style="display:flex;flex-direction:column;gap:12px">
            <button data-action="pick-roadmap-file" class="arc-card clickable" style="text-align:left">
              <div style="font-size:16px;font-weight:700">📄 Upload a file (.docx, .md, .txt)</div>
              <div style="font-size:13px;color:var(--mute);margin-top:4px">Parsed 100% locally in your browser — nothing leaves your device.</div>
            </button>
            <button data-action="wiz-mode" data-mode="paste" class="arc-card clickable" style="text-align:left;border-color:${w.mode === 'paste' ? 'var(--acc)' : 'var(--line)'}">
              <div style="font-size:16px;font-weight:700">📋 Paste syllabus or markdown</div>
              <div style="font-size:13px;color:var(--mute);margin-top:4px">Paste Months, Weeks, Days, Goals, and Links from Notion, Docs, or ChatGPT.</div>
            </button>
            <button data-action="wiz-mode" data-mode="blank" class="arc-card clickable" style="text-align:left;border-color:${w.mode === 'blank' ? 'var(--acc)' : 'var(--line)'}">
              <div style="font-size:16px;font-weight:700">✏️ Start blank</div>
              <div style="font-size:13px;color:var(--mute);margin-top:4px">Write your own plan title and daily study blocks directly.</div>
            </button>
          </div>

          <div class="arc-card">
            ${w.mode === 'blank' ? `
              <div style="font-size:15px;font-weight:700;margin-bottom:10px">Build a quick plan</div>
              <input id="wiz-blank-title" class="inp" value="${esc(w.blankTitle)}" placeholder="Plan name (e.g. System Design Sprint)" />
              <input id="wiz-blank-month" class="inp" value="${esc(w.blankMonth)}" style="margin-top:8px" placeholder="Month heading" />
              <textarea id="wiz-blank-topics" class="textarea" style="margin-top:8px;min-height:130px">${esc(w.blankTopics)}</textarea>
              <button data-action="wiz-parse-blank" class="btn-pri" style="width:100%;margin-top:10px">Continue to check ›</button>
            ` : `
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
                <span style="font-size:15px;font-weight:700">Paste roadmap text</span>
                <button data-action="wiz-fill-sample" style="font-size:12.5px;color:var(--acc);font-weight:700">Insert sample</button>
              </div>
              <textarea id="wiz-paste-area" class="textarea" style="min-height:185px" placeholder="Month 1: Backend Mastery\nWeek 1: APIs & SQL\nDay 1: Indexing & Query Plans | Optimize 3 queries\nDay 2: Transactions & Locks | Isolation lab\nGoals:\n- Build benchmark suite">${esc(w.pasteText)}</textarea>
              <button data-action="wiz-parse-paste" class="btn-pri" style="width:100%;margin-top:10px">Analyze roadmap ›</button>
            `}
          </div>
        </div>
      `;
    } else if (w.step === 2 && w.draft) {
      const d = w.draft;
      const weekCount = d.months.reduce((a, m) => a + m.weeks.length, 0);
      const dayCount = d.months.reduce((a, m) => a + m.weeks.reduce((b, wk) => b + wk.days.length, 0), 0);
      body = `
        <div class="arc-card" style="margin-bottom:12px">
          <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px">
            <div>
              <div style="font-size:12px;color:var(--mute)">DETECTED STRUCTURE</div>
              <div style="font-size:20px;font-weight:800;margin-top:2px">${d.months.length} month${d.months.length === 1 ? '' : 's'} · ${weekCount} week${weekCount === 1 ? '' : 's'} · ${dayCount} days</div>
            </div>
            <div style="text-align:right">
              <div style="font-size:12px;color:var(--mute)">PARSER CONFIDENCE</div>
              <div style="font-size:20px;font-weight:800;color:var(--ok)">${d.confidence}%</div>
            </div>
          </div>
          <div style="margin-top:12px">
            <label style="font-size:12px;color:var(--mute)">Plan Title</label>
            <input id="wiz-draft-title" class="inp" value="${esc(d.title)}" style="margin-top:4px" />
          </div>
        </div>

        <div style="display:flex;flex-direction:column;gap:10px;margin-bottom:14px">
          ${d.months.map(m => `
            <div class="arc-card compact">
              <div style="font-weight:700;font-size:15px">${esc(m.title)}</div>
              <div style="font-size:12.5px;color:var(--mute);margin-top:3px">
                ${m.weeks.length} week(s) · ${m.weeks.reduce((a, wk) => a + wk.days.length, 0)} day(s) · ${m.goals.length} goal(s) · ${m.checks.length} self-check(s)
              </div>
            </div>
          `).join('')}
        </div>

        <div style="display:flex;gap:10px">
          <button data-action="wiz-back-step" class="btn-ghost">‹ Back</button>
          <button data-action="wiz-to-step3" class="btn-pri" style="flex:1">Looks good · Next ›</button>
        </div>
      `;
    } else {
      body = `
        <div class="grid-2">
          <div class="arc-card" style="display:flex;flex-direction:column;gap:14px">
            <div>
              <label style="font-size:12.5px;font-weight:700;color:var(--mute)">START DATE</label>
              <input type="date" id="wiz-start-date" class="inp" value="${esc(w.startDay)}" style="margin-top:6px" />
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;gap:12px">
              <div>
                <div style="font-size:14.5px;font-weight:600">One task per day</div>
                <div style="font-size:12px;color:var(--mute)">Combine study topic + practice into a single daily card</div>
              </div>
              <span data-action="wiz-toggle-onetask" class="switch ${w.oneTaskPerDay ? 'on' : ''}"></span>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;gap:12px">
              <div>
                <div style="font-size:14.5px;font-weight:600">Keep Sundays free</div>
                <div style="font-size:12px;color:var(--mute)">Automatically skips Sundays when scheduling daily tasks</div>
              </div>
              <span data-action="wiz-toggle-sundays" class="switch ${w.keepSundaysFree ? 'on' : ''}"></span>
            </div>
          </div>

          <div class="arc-card" style="display:flex;flex-direction:column;justify-content:space-between;gap:14px">
            <div>
              <div style="font-size:16px;font-weight:800">Ready to generate daily tasks</div>
              <div style="font-size:13.5px;color:var(--mute);margin-top:6px">
                GTask will create your structured roadmap and place each day onto your calendar starting <b>${esc(formatHumanDate(w.startDay))}</b>.
              </div>
            </div>
            <div style="display:flex;gap:10px">
              <button data-action="wiz-back-step" class="btn-ghost">‹ Back</button>
              <button data-action="wiz-commit" class="btn-pri" style="flex:1">Create &amp; schedule plan</button>
            </div>
          </div>
        </div>
      `;
    }

    return `
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:8px">
          <button data-action="close-sub" class="icon-btn" aria-label="Back">${IC.back}</button>
          <h1 class="page-title" style="font-size:22px">New Study Plan</h1>
        </div>
      </div>

      <div style="display:flex;gap:8px;margin-bottom:18px">
        ${steps.map((s, idx) => `
          <div style="flex:1">
            <div style="height:5px;border-radius:999px;background:${idx < w.step ? 'var(--acc)' : 'var(--line)'}"></div>
            <div style="font-size:12px;margin-top:5px;font-weight:${idx + 1 === w.step ? '700' : '500'};color:${idx < w.step ? 'var(--ink)' : 'var(--mute)'}">${s}</div>
          </div>
        `).join('')}
      </div>

      ${body}
    `;
  }

  function renderFocusSetupView() {
    const today = toDayKey();
    const openToday = DB.tasks.filter(t => t.dueDay === today && !t.done);
    const todaySessions = DB.sessions.filter(s => s.dayKey === today);
    const todayTotalSecs = todaySessions.reduce((a, s) => a + (s.secs || 0), 0);
    const allDoubts = Array.isArray(DB.doubts) ? DB.doubts : [];
    const openD = allDoubts.filter(d => !d.resolved);
    const resD = allDoubts.filter(d => d.resolved);
    const panel = ['music', 'doubts', 'sessions'].includes(UI.focusPanel) ? UI.focusPanel : 'music';
    const intMins = DB.settings.focusIntervalMins || 0;
    const prefSummary = `${UI.focus.silence ? 'Mute chimes' : 'Chimes on'} · ${UI.focus.vibrate ? 'Haptics on' : 'Haptics off'} · ${intMins ? `${intMins}m nudge` : 'No break buzz'}`;

    return `
      <div class="page-header">
        <div>
          <h1 class="page-title">Focus Timer</h1>
          <div class="page-sub">Counts up while you study — no countdown stress. Press Space (Web) or flip phone face-down (Android) to start.</div>
        </div>
        <div style="display:flex;gap:8px;align-items:center">
          ${renderGuideBtn('focus')}
          ${renderNotifBellBtn()}
          <button data-action="open-sub" data-sub="settings" class="icon-btn" aria-label="Settings" style="border:1px solid var(--line);background:var(--card);border-radius:12px">${IC.gear}</button>
        </div>
      </div>

      <div class="grid-2" style="align-items:start">
        <!-- Primary Card: Start a Focus Session -->
        <div class="arc-card" style="display:flex;flex-direction:column;gap:14px">
          <div>
            <div style="font-size:17px;font-weight:800">🎯 Start a Study Session</div>
            <div style="font-size:12.5px;color:var(--mute);margin-top:3px">Pick one of today's tasks below, or type whatever you're studying right now.</div>
          </div>

          <div>
            <input id="focus-what-input" class="inp" value="${esc(UI.focus.title)}" placeholder="What are you studying? (e.g. Graphs Lecture 4)" />
            ${openToday.length ? `
              <div style="font-size:11px;font-weight:700;color:var(--mute);margin:10px 0 6px;text-transform:uppercase;letter-spacing:.05em">Or pick from Today's tasks:</div>
              <div class="chip-row">
                ${openToday.map(t => `
                  <button data-action="pick-focus-task" data-id="${t.id}" class="chip ${UI.focus.taskId === t.id ? 'on' : ''}">${esc(t.title)}</button>
                `).join('')}
              </div>
            ` : ''}
          </div>

          <button data-action="arm-focus" class="btn-pri" style="width:100%;padding:15px;font-size:15.5px">
            ▶ Start Focus Timer
          </button>

          <details class="clean-details">
            <summary>
              <span>⚙️ Timer Preferences</span>
              <span style="font-size:11.5px;font-weight:600;color:var(--acc)">${esc(prefSummary)}</span>
            </summary>
            <div class="clean-details-body" style="display:flex;flex-direction:column;gap:12px">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:10px">
                <div>
                  <div style="font-size:13.5px;font-weight:700">Pause task alarms while focusing</div>
                  <div style="font-size:11.5px;color:var(--mute)">Keeps in-app alarm chimes quiet until you pause or finish</div>
                </div>
                <span data-action="toggle-focus-silence" class="switch ${UI.focus.silence ? 'on' : ''}"></span>
              </div>
              <div style="display:flex;justify-content:space-between;align-items:center;gap:10px">
                <div>
                  <div style="font-size:13.5px;font-weight:700">Sound / vibration feedback on start &amp; pause</div>
                  <div style="font-size:11.5px;color:var(--mute)">1 soft pulse when timer starts · 2 pulses when paused</div>
                </div>
                <span data-action="toggle-focus-vibrate" class="switch ${UI.focus.vibrate ? 'on' : ''}"></span>
              </div>
              <div style="padding-top:8px;border-top:1px solid var(--line)">
                <div style="font-size:13.5px;font-weight:700">Optional gentle stretch reminder</div>
                <div style="font-size:11.5px;color:var(--mute);margin-bottom:8px">Plays a soft reminder chime every X minutes without stopping your timer</div>
                <div style="display:grid;grid-template-columns:repeat(5,minmax(0,1fr));gap:6px">
                  ${[[0, 'Off'], [25, '25m'], [45, '45m'], [50, '50m'], [60, '60m']].map(([m, lbl]) => `
                    <button data-action="set-focus-interval" data-mins="${m}" class="chip ${intMins === m ? 'on' : ''}" style="padding:7px 4px;font-size:12px;text-align:center">${lbl}</button>
                  `).join('')}
                </div>
              </div>
            </div>
          </details>
        </div>

        <!-- Secondary Tabbed Companion Card: Study Music | Saved Doubts | Today's Log -->
        <div class="arc-card" style="display:flex;flex-direction:column;gap:12px">
          <div class="seg-tabs" role="tablist" aria-label="Focus companion tools">
            <button data-action="set-focus-panel" data-panel="music" class="seg-btn ${panel === 'music' ? 'on' : ''}">🎵 Study Music</button>
            <button data-action="set-focus-panel" data-panel="doubts" class="seg-btn ${panel === 'doubts' ? 'on' : ''}">❓ Doubts${openD.length ? ` (${openD.length})` : ''}</button>
            <button data-action="set-focus-panel" data-panel="sessions" class="seg-btn ${panel === 'sessions' ? 'on' : ''}">🕒 Today (${fmtDur(todayTotalSecs)})</button>
          </div>

          ${panel === 'music' ? `
            <div style="display:flex;flex-direction:column;gap:10px">
              <div class="helper-banner">
                <b>Background Study Music:</b> Pick an offline ambient sound below, or paste a YouTube link. A small floating mini-player opens that you can drag anywhere on screen.
              </div>
              <div>
                <div style="font-size:12px;font-weight:700;color:var(--mute);margin-bottom:6px">BUILT-IN OFFLINE SOUNDSCAPES</div>
                <div style="display:flex;gap:6px;flex-wrap:wrap">
                  ${AMBIENT_TRACKS.map((tr, i) => `
                    <button data-action="play-ambient" data-idx="${i}" class="chip ${UI.music.visible && UI.music.mode === 'ambient' && UI.music.trackIdx === i ? 'on' : ''}">${esc(tr.title.split(' · ')[0])}</button>
                  `).join('')}
                </div>
              </div>
              <div style="padding-top:8px;border-top:1px solid var(--line)">
                <div style="font-size:12px;font-weight:700;color:var(--mute);margin-bottom:6px">OR PLAY YOUTUBE / YT MUSIC LINK</div>
                <div style="display:flex;gap:8px">
                  <input id="focus-yt-url" class="inp" value="${esc(UI.music.ytUrlInput)}" placeholder="Paste YouTube video or playlist link..." style="flex:1" />
                  <button data-action="play-yt-music" class="btn-pri" style="white-space:nowrap">Play</button>
                </div>
              </div>
            </div>
          ` : panel === 'doubts' ? `
            <div id="doubts-inbox-card" style="display:flex;flex-direction:column;gap:10px">
              <div class="helper-banner">
                <b>Saved Doubts:</b> When a tough question pops up while studying, park it here instead of opening Google/YouTube and losing focus. Clear them later!
              </div>
              <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
                <div style="display:flex;gap:5px">
                  <button data-action="set-doubt-filter" data-filter="open" class="chip ${UI.doubtFilter !== 'resolved' ? 'on' : ''}" style="padding:4px 10px;font-size:11.5px">Open (${openD.length})</button>
                  <button data-action="set-doubt-filter" data-filter="resolved" class="chip ${UI.doubtFilter === 'resolved' ? 'on' : ''}" style="padding:4px 10px;font-size:11.5px">Solved (${resD.length})</button>
                </div>
              </div>
              <div style="display:flex;gap:6px;flex-wrap:wrap">
                <input id="doubt-new-q" class="inp" placeholder="Write down a question to revisit later…" style="flex:2;min-width:160px;padding:8px 11px" />
                <input id="doubt-new-subj" class="inp" placeholder="Topic" value="${esc(UI.focus.subject && UI.focus.subject !== 'Focus' ? UI.focus.subject : 'Study')}" style="flex:0.8;min-width:84px;padding:8px 10px" />
                <button data-action="add-doubt-inline" class="btn-soft" style="padding:8px 12px;font-size:12.5px;font-weight:700">+ Save</button>
              </div>
              ${(() => {
                const list = UI.doubtFilter === 'resolved' ? resD : openD;
                return list.length ? list.map(d => `
                  <div style="display:flex;align-items:flex-start;gap:9px;padding:9px 0;border-top:1px solid var(--line)">
                    <button data-action="toggle-doubt" data-id="${d.id}" class="chk ${d.resolved ? 'on' : ''}" style="margin-top:1px" aria-label="Toggle solved">${d.resolved ? '✓' : ''}</button>
                    <div style="flex:1;min-width:0;overflow-wrap:anywhere">
                      <div style="font-size:13.5px;font-weight:600;${d.resolved ? 'text-decoration:line-through;color:var(--mute)' : ''}">${esc(d.question)}</div>
                      <div style="font-size:11.5px;color:var(--mute);margin-top:2px">
                        <span style="color:var(--acc);font-weight:700">${esc(d.subject)}</span> · ${esc(formatHumanDate(d.dayKey))}
                      </div>
                    </div>
                    ${!d.resolved ? `<button data-action="doubt-to-task" data-id="${d.id}" class="pill" style="background:var(--accSoft);color:var(--acc);padding:4px 9px;font-size:11px;font-weight:800;flex-shrink:0" title="Add as a 25-min task today">+ To Today</button>` : ''}
                    <button data-action="delete-doubt" data-id="${d.id}" class="icon-btn" style="width:26px;height:26px;font-size:12px;flex-shrink:0" aria-label="Delete doubt">✕</button>
                  </div>
                `).join('') : `
                  <div style="padding:18px 8px;text-align:center;color:var(--mute);font-size:13px">
                    ${UI.doubtFilter === 'resolved' ? 'No solved doubts yet.' : 'No open doubts right now!'}
                  </div>
                `;
              })()}
            </div>
          ` : `
            <div style="display:flex;flex-direction:column;gap:8px">
              <div style="display:flex;justify-content:space-between;align-items:baseline">
                <span style="font-size:14.5px;font-weight:800">Today · ${fmtDur(todayTotalSecs)} studied</span>
                <span style="font-size:12px;color:var(--mute)">${todaySessions.length} session${todaySessions.length === 1 ? '' : 's'}</span>
              </div>
              ${todaySessions.length ? todaySessions.map(s => {
                const dt = new Date(s.startMs || Date.now());
                const at = `${pad2(dt.getHours())}:${pad2(dt.getMinutes())}`;
                return `
                  <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px;padding:10px 0;border-bottom:1px solid var(--line);font-size:14px">
                    <div style="min-width:0;flex:1;overflow-wrap:anywhere">
                      <div style="font-weight:600">${esc(s.title)}</div>
                      <div style="font-size:12px;color:var(--mute)">${esc(s.subject)} · started ${at}${s.distractions > 0 ? ` · <span style="color:var(--warn)">⚡ ${s.distractions} distraction${s.distractions === 1 ? '' : 's'}</span>` : ' · <span style="color:var(--ok)">✓ Uninterrupted</span>'}</div>
                      ${s.note ? `<div style="font-size:12.5px;margin-top:4px;padding:6px 9px;border-radius:9px;background:var(--bg);color:var(--ink)">📝 ${esc(s.note)}</div>` : ''}
                    </div>
                    <span style="font-weight:700;color:var(--acc);flex-shrink:0;white-space:nowrap">${fmtDur(s.secs)}</span>
                  </div>
                `;
              }).join('') : `
                <div style="padding:26px 8px;text-align:center;color:var(--mute);font-size:13px">
                  No focus sessions recorded today yet. Start the timer on the left when you begin studying!
                </div>
              `}
            </div>
          `}
        </div>
      </div>
    `;
  }

  function renderFocusOverlayOnly() {
    const layer = $('focus-oled-layer');
    if (!layer) return;
    const f = UI.focus;
    if (f.phase === 'setup') {
      layer.classList.add('hidden');
      layer.innerHTML = '';
      return;
    }
    layer.classList.remove('hidden');

    const pal = getActivePalette();
    const isPaused = f.phase === 'paused';
    const arcCol = isPaused ? '#F59E0B' : pal.acc;
    const arcCol2 = isPaused ? '#EA580C' : pal.ok;
    const haloCol = isPaused ? 'rgba(245,158,11,0.24)' : `${pal.acc}44`;

    const hh = pad2(Math.floor(f.secs / 3600));
    const mm = pad2(Math.floor((f.secs % 3600) / 60));
    const ss = pad2(f.secs % 60);
    const R = 122, C = 2 * Math.PI * R;
    const frac = f.phase === 'waiting' ? 0.14 : ((f.secs % 60) / 60 || (f.secs > 0 ? 1 : 0.04));
    const ang = (-90 + frac * 360) * Math.PI / 180;
    const tipX = (140 + R * Math.cos(ang)).toFixed(1);
    const tipY = (140 + R * Math.sin(ang)).toFixed(1);

    const statusLbl = f.phase === 'waiting' ? 'READY TO FLIP' : f.phase === 'running' ? 'DEEP FOCUS · LIVE' : 'PAUSED';
    const subText = f.phase === 'waiting'
      ? '⬇ Flip phone face-down or press Space to start'
      : f.phase === 'running'
        ? `Started ${f.startedAtLabel || 'now'}${f.vibrate ? ' · Haptics on' : ''}`
        : `⏸ ${fmtDur(f.secs)} worked so far`;

    const linkedTask = f.taskId ? DB.tasks.find(t => t.id === f.taskId) : null;

    layer.style.background = `radial-gradient(circle at 50% 45%, ${haloCol} 0%, #08080D 66%), #08080D`;
    layer.innerHTML = `
      <div style="text-align:center;max-width:min(480px, calc(100vw - 36px))">
        <div style="font-size:11px;letter-spacing:.2em;text-transform:uppercase;color:rgba(255,255,255,.5);font-weight:700">Working on</div>
        <div style="font-size:21px;font-weight:800;margin-top:6px;overflow-wrap:anywhere;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden">${esc(f.title || 'Focus session')}</div>
      </div>

      <div class="oled-dial-box">
        <div class="${f.phase === 'running' ? 'oled-halo' : ''}" style="position:absolute;inset:16px;border-radius:999px;pointer-events:none;box-shadow:0 0 70px 14px ${haloCol}"></div>
        <svg style="position:absolute;inset:0;width:100%;height:100%" viewBox="0 0 280 280" fill="none">
          <defs>
            <linearGradient id="oledArc" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="${arcCol}"/>
              <stop offset="100%" stop-color="${arcCol2}"/>
            </linearGradient>
          </defs>
          <circle cx="140" cy="140" r="120" fill="#14131B"/>
          <circle cx="140" cy="140" r="${R}" stroke="rgba(255,255,255,.07)" stroke-width="4.2"/>
          <circle cx="140" cy="140" r="${R}" stroke="url(#oledArc)" stroke-width="4.8" stroke-linecap="round"
            stroke-dasharray="${C}" stroke-dashoffset="${C * (1 - frac)}" transform="rotate(-90 140 140)"
            style="filter:drop-shadow(0 0 6px ${arcCol})"/>
          <circle cx="${tipX}" cy="${tipY}" r="7.5" fill="${arcCol}" style="filter:drop-shadow(0 0 10px ${arcCol})"/>
          <circle cx="${tipX}" cy="${tipY}" r="3.2" fill="#FFFFFF"/>
        </svg>

        <div style="position:relative;z-index:2;text-align:center;padding:0 16px">
          <div style="font-size:11px;font-weight:700;letter-spacing:.2em;color:${isPaused ? '#FBBF24' : 'rgba(255,255,255,.72)'}">${statusLbl}</div>
          <div style="display:flex;align-items:flex-start;justify-content:center;gap:8px;margin-top:14px;font-variant-numeric:tabular-nums">
            <div><div style="font-size:38px;font-weight:300;line-height:1">${hh}</div><div style="font-size:11px;color:rgba(255,255,255,.45);margin-top:5px">hours</div></div>
            <span style="font-size:32px;font-weight:300;color:rgba(255,255,255,.45)">:</span>
            <div><div style="font-size:38px;font-weight:300;line-height:1">${mm}</div><div style="font-size:11px;color:rgba(255,255,255,.45);margin-top:5px">min</div></div>
            <span style="font-size:32px;font-weight:300;color:rgba(255,255,255,.45)">:</span>
            <div><div style="font-size:38px;font-weight:300;line-height:1">${ss}</div><div style="font-size:11px;color:rgba(255,255,255,.45);margin-top:5px">sec</div></div>
          </div>
          <div style="margin-top:14px;font-size:11.5px;font-weight:600;color:${arcCol};max-width:196px;margin-left:auto;margin-right:auto;line-height:1.35">${esc(subText)}</div>
        </div>
      </div>

      <div style="width:100%;max-width:400px;display:flex;flex-direction:column;gap:10px;text-align:center">
        ${(f.phase === 'running' || f.phase === 'paused') ? `
          <div style="display:flex;flex-direction:column;align-items:center;gap:8px;margin-bottom:2px">
            <button data-action="toggle-distract-picker" style="padding:7px 14px;border-radius:999px;background:rgba(245,158,11,.15);border:1px solid rgba(245,158,11,.38);color:#FCD34D;font-size:12.5px;font-weight:700">
              ⚡ Got distracted${f.distractions ? ` (${f.distractions})` : ''}
            </button>
            ${f.showDistractPicker ? `
              <div style="display:flex;gap:6px;flex-wrap:wrap;justify-content:center">
                ${[['Phone / Social', '📱 Phone'], ['Noise / People', '🔊 Noise'], ['Fatigue', '😴 Fatigue'], ['Mind wandered', '💭 Mind wandered']].map(([trig, lbl]) => `
                  <button data-action="log-focus-distraction" data-trigger="${esc(trig)}" style="padding:6px 11px;border-radius:999px;background:#1C1B26;border:1px solid rgba(255,255,255,.22);color:#F8FAFC;font-size:11.5px;font-weight:600">${lbl}</button>
                `).join('')}
              </div>
            ` : ''}
          </div>
        ` : ''}
        ${f.phase === 'waiting' ? `
          <button data-action="flip-down" class="btn-pri" style="width:100%;padding:14px;background:${arcCol}">⬇ Start Focus (or Flip Face-Down)</button>
          <button data-action="cancel-focus" style="color:rgba(255,255,255,.6);padding:10px;font-size:14px">Cancel</button>
        ` : f.phase === 'running' ? `
          <button data-action="pick-up" style="width:100%;padding:13px;border-radius:14px;border:1px solid rgba(255,255,255,.18);color:#FFFFFF;font-weight:600">⬆ Pause / Pick Up (Space)</button>
        ` : `
          <button data-action="flip-down" style="width:100%;padding:13px;border-radius:14px;border:1px solid rgba(255,255,255,.2);color:#FFFFFF;font-weight:600">⬇ Resume Focus</button>
          ${linkedTask ? `<button data-action="finish-focus-done" style="width:100%;padding:14px;border-radius:14px;background:#5CC98C;color:#0A2016;font-weight:800">Finish &amp; mark “${esc(linkedTask.title)}” done</button>` : ''}
          <button data-action="finish-focus-save" style="width:100%;padding:14px;border-radius:14px;background:${arcCol};color:#FFFFFF;font-weight:700">Finish &amp; save (${fmtDur(Math.max(60, f.secs))})</button>
          <button data-action="cancel-focus" style="color:rgba(255,255,255,.55);padding:8px;font-size:13px">Discard session</button>
        `}
      </div>
    `;
  }

  function renderMonthlyComparisonSvg(accColor) {
    const ms = computeMonthlyTotals();
    const maxH = Math.ceil(Math.max(30, ...ms.map(m => m.hrs)) / 10) * 10;
    const sel = UI.selectedMonthIdx !== null && UI.selectedMonthIdx < ms.length ? UI.selectedMonthIdx : ms.length - 1;
    const cur = ms[sel];
    const prev = sel > 0 ? ms[sel - 1] : null;
    const diff = prev && prev.hrs > 0.1 ? Math.round(((cur.hrs - prev.hrs) / prev.hrs) * 100) : null;
    const diffTxt = diff === null ? 'Baseline month' : `${diff >= 0 ? '+' : ''}${diff}% vs ${prev.lbl}`;
    const diffCol = diff === null ? 'var(--mute)' : (diff >= 0 ? 'var(--ok)' : 'var(--warn)');

    const stepX = 56, padL = 34, padR = 22, H = 182, topY = 22, botY = 152;
    const W = Math.max(310, padL + padR + Math.max(1, ms.length - 1) * stepX);
    const pts = ms.map((m, i) => ({
      x: padL + (ms.length === 1 ? (W - padL - padR) / 2 : i * ((W - padL - padR) / (ms.length - 1))),
      y: botY - (Math.min(maxH, m.hrs) / maxH) * (botY - topY),
      m, i
    }));

    let path = `M ${pts[0].x.toFixed(1)} ${pts[0].y.toFixed(1)}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const p0 = pts[i], p1 = pts[i + 1], cx = (p0.x + p1.x) / 2;
      path += ` C ${cx.toFixed(1)} ${p0.y.toFixed(1)}, ${cx.toFixed(1)} ${p1.y.toFixed(1)}, ${p1.x.toFixed(1)} ${p1.y.toFixed(1)}`;
    }
    const area = `${path} L ${pts[pts.length - 1].x.toFixed(1)} ${botY} L ${pts[0].x.toFixed(1)} ${botY} Z`;

    return `
      <div>
        <div style="display:flex;justify-content:space-between;align-items:baseline">
          <span style="font-weight:800;font-size:15.5px">Monthly comparison</span>
          <span style="font-size:12px;font-weight:700;color:${diffCol}">${esc(diffTxt)}</span>
        </div>
        <div style="display:flex;justify-content:space-between;font-size:12px;color:var(--mute);margin-top:2px">
          <span>${esc(cur.full)} · <b style="color:var(--ink)">${cur.hrs.toFixed(1)}h</b></span>
          <span>${ms.length} months tracked</span>
        </div>
      </div>

      <div style="overflow-x:auto;margin:6px -4px;padding:0 4px">
        <svg width="${W}" height="${H}" viewBox="0 0 ${W} ${H}" style="display:block">
          <defs>
            <linearGradient id="mLineFill" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="${accColor}" stop-opacity=".32"/>
              <stop offset="100%" stop-color="${accColor}" stop-opacity="0"/>
            </linearGradient>
          </defs>
          ${[0, 0.5, 1].map(f => {
            const y = (botY - f * (botY - topY)).toFixed(1);
            return `<line x1="${padL - 4}" y1="${y}" x2="${W - padR + 6}" y2="${y}" stroke="var(--line)" stroke-dasharray="3 3"/>
                    <text x="${padL - 8}" y="${+y + 3}" text-anchor="end" font-size="10" fill="var(--mute)">${Math.round(f * maxH)}h</text>`;
          }).join('')}
          <path d="${area}" fill="url(#mLineFill)"/>
          <path d="${path}" fill="none" stroke="${accColor}" stroke-width="3" stroke-linecap="round"/>
          ${pts.map(pt => {
            const on = pt.i === sel;
            return `<g data-action="select-month" data-idx="${pt.i}" style="cursor:pointer">
              ${on ? `<circle cx="${pt.x}" cy="${pt.y}" r="11" fill="${accColor}" opacity=".24"/>` : ''}
              <circle cx="${pt.x}" cy="${pt.y}" r="${on ? 5.5 : 4}" fill="${on ? accColor : 'var(--card)'}" stroke="${accColor}" stroke-width="2.4"/>
              <text x="${pt.x}" y="${pt.y - 11}" text-anchor="middle" font-size="10" font-weight="${on ? 700 : 500}" fill="${on ? 'var(--ink)' : 'var(--mute)'}">${Math.round(pt.m.hrs)}h</text>
              <text x="${pt.x}" y="${H - 7}" text-anchor="middle" font-size="11" font-weight="${on ? 700 : 500}" fill="${on ? accColor : 'var(--mute)'}">${esc(pt.m.lbl)}</text>
            </g>`;
          }).join('')}
        </svg>
      </div>

      <div style="display:flex;justify-content:space-between;font-size:11px;color:var(--mute)">
        <span>Click any month point to compare</span>
        <span>New months append automatically</span>
      </div>
    `;
  }

  function renderStatsView(streakDays, bestStreak) {
    const today = toDayKey();
    const pal = getActivePalette();
    const todaySecs = DB.sessions.filter(s => s.dayKey === today).reduce((a, s) => a + (s.secs || 0), 0);

    // Last 7 days
    const last7 = Array.from({ length: 7 }, (_, idx) => {
      const dKey = addDays(today, -(6 - idx));
      const secs = DB.sessions.filter(s => s.dayKey === dKey).reduce((a, s) => a + (s.secs || 0), 0);
      const dt = parseDayKey(dKey);
      return { dKey, short: dt.toLocaleDateString('en-US', { weekday: 'short' }).slice(0, 2), hrs: +(secs / 3600).toFixed(1), secs };
    });
    const max7Hrs = Math.max(2, ...last7.map(d => d.hrs));

    // 35-day heatmap
    const daySecsMap = new Map();
    DB.sessions.forEach(s => daySecsMap.set(s.dayKey, (daySecsMap.get(s.dayKey) || 0) + (s.secs || 0)));
    const hc = ['var(--line)', `${pal.acc}42`, `${pal.acc}8c`, pal.acc];
    const cells35 = Array.from({ length: 35 }, (_, i) => {
      const dKey = addDays(today, -(34 - i));
      const mins = Math.round((daySecsMap.get(dKey) || 0) / 60);
      const lvl = mins <= 0 ? 0 : mins < 45 ? 1 : mins < 110 ? 2 : 3;
      return { dKey, mins, lvl };
    });

    // Subject split (last 14d)
    const cut14 = addDays(today, -13);
    const subjMap = new Map();
    DB.sessions.filter(s => s.dayKey >= cut14).forEach(s => {
      const k = s.subject || 'Focus';
      subjMap.set(k, (subjMap.get(k) || 0) + (s.secs || 0));
    });
    const subjRows = Array.from(subjMap.entries()).sort((a, b) => b[1] - a[1]).slice(0, 5);
    const maxSubj = Math.max(60, subjRows[0] ? subjRows[0][1] : 60);

    const activePlan = DB.plans.find(p => p.active) || DB.plans[0];

    return `
      <div class="page-header">
        <div>
          <h1 class="page-title">Progress &amp; Reports</h1>
          <div class="page-sub">Your study hours, consistency calendar, and shareable reports</div>
        </div>
        <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
          ${renderGuideBtn('stats')}
          <button data-action="open-log-time" class="btn-soft">+ Log Past Study</button>
          ${renderNotifBellBtn()}
          <button data-action="open-sub" data-sub="settings" class="icon-btn" aria-label="Settings" style="border:1px solid var(--line);background:var(--card);border-radius:12px">${IC.gear}</button>
        </div>
      </div>

      <div class="grid-3" style="margin-bottom:14px">
        <div data-action="open-day" data-day="${today}" class="arc-card compact clickable">
          <div style="font-size:11px;font-weight:700;color:var(--mute)">STUDIED TODAY</div>
          <div style="font-size:21px;font-weight:800;margin-top:4px">${fmtDur(todaySecs)}</div>
          <div style="font-size:11.5px;color:var(--mute)">Daily goal: ${Math.round(DB.settings.dailyGoalMins / 60)}h</div>
        </div>
        <div data-action="open-sub" data-sub="streak" class="arc-card compact clickable">
          <div style="font-size:11px;font-weight:700;color:var(--mute)">CURRENT STREAK</div>
          <div style="font-size:21px;font-weight:800;margin-top:4px;color:var(--acc);display:flex;align-items:center;gap:4px">${liveFlame(19)}<span>${streakDays}d</span></div>
          <div style="font-size:11.5px;color:var(--acc);font-weight:600">Badges &amp; friends ›</div>
        </div>
        <div class="arc-card compact">
          <div style="font-size:11px;font-weight:700;color:var(--mute)">BEST STREAK</div>
          <div style="font-size:21px;font-weight:800;margin-top:4px">${bestStreak}d</div>
          <div style="font-size:11.5px;color:var(--mute)">All-time record</div>
        </div>
      </div>

      <!-- Unified Share Progress & Export Report Card -->
      <div class="arc-card" style="margin-bottom:14px">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-bottom:10px">
          <div>
            <div style="font-size:15.5px;font-weight:800">📤 Share Your Progress or Download Report</div>
            <div style="font-size:12px;color:var(--mute)">Generated 100% on your device — pick the format you need</div>
          </div>
        </div>
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:9px">
          <button data-action="open-story-card" class="action-tile">
            <span class="action-tile-title">📸 Daily Story Image (9:16)</span>
            <span class="action-tile-sub">“Day X of Course” vertical image for WhatsApp or Instagram Stories</span>
          </button>
          <button data-action="download-weekly-wrapped" class="action-tile">
            <span class="action-tile-title">🖼️ Weekly Summary Card</span>
            <span class="action-tile-sub">7-day study hours, top subject &amp; streak card (PNG)</span>
          </button>
          <button data-action="download-study-pdf" class="action-tile">
            <span class="action-tile-title">📄 30-Day Printable Report (PDF)</span>
            <span class="action-tile-sub">Clean A4 accountability report for yourself, parents, or mentors</span>
          </button>
        </div>
      </div>

      <div class="grid-2">
        <!-- Last 7 days bar chart -->
        <div class="arc-card">
          <div style="display:flex;justify-content:space-between;align-items:baseline;flex-wrap:wrap;gap:4px 10px">
            <span style="font-size:16px;font-weight:800">Last 7 days</span>
            <span style="font-size:12px;color:var(--acc);font-weight:600">Tap any day for hourly log ›</span>
          </div>
          <div style="display:flex;align-items:flex-end;gap:8px;height:152px;margin-top:16px">
            ${last7.map((d, idx) => {
              const isToday = idx === 6;
              const hPx = d.hrs > 0 ? Math.max(12, Math.round((d.hrs / max7Hrs) * 104)) : 6;
              return `
                <button data-action="open-day" data-day="${d.dKey}" style="flex:1;display:flex;flex-direction:column;align-items:center;gap:5px;padding:4px 0;border-radius:10px">
                  <span style="font-size:11px;color:${isToday ? 'var(--acc)' : 'var(--mute)'};font-weight:600">${d.hrs ? d.hrs + 'h' : ''}</span>
                  <div style="width:72%;height:${hPx}px;border-radius:8px 8px 4px 4px;background:${d.hrs === 0 ? 'var(--line)' : isToday ? 'var(--acc)' : `${pal.acc}99`}"></div>
                  <span style="font-size:12px;font-weight:${isToday ? '800' : '500'};color:${isToday ? 'var(--ink)' : 'var(--mute)'}">${esc(d.short)}</span>
                </button>
              `;
            }).join('')}
          </div>
        </div>

        <!-- 5-week Activity Calendar <-> Monthly Trend Graph with explicit segmented switcher -->
        <div id="stats-swipe-card" class="swipe-card">
          <div style="padding:12px 16px 0">
            <div class="seg-tabs">
              <button data-action="set-act-slide" data-slide="0" class="seg-btn ${UI.actSlide === 0 ? 'on' : ''}">📅 35-Day Calendar</button>
              <button data-action="set-act-slide" data-slide="1" class="seg-btn ${UI.actSlide === 1 ? 'on' : ''}">📈 Monthly Trend</button>
            </div>
          </div>
          <div id="stats-swipe-track" class="swipe-track" style="transform:translateX(${UI.actSlide === 0 ? '0%' : '-50%'})">
            <div class="swipe-slide">
              <div style="display:flex;justify-content:space-between;align-items:baseline">
                <span style="font-weight:800;font-size:15px">Daily consistency (last 5 weeks)</span>
                <span style="font-size:11.5px;color:var(--mute)">Tap any square</span>
              </div>
              <div class="heatmap-grid" style="margin:10px 0">
                ${cells35.map(c => {
                  const shielded = (DB.freezeDays || []).includes(c.dKey);
                  return `
                    <button data-action="open-day" data-day="${c.dKey}" data-lvl="${c.lvl}" aria-label="${esc(`${formatHumanDate(c.dKey)} (${c.dKey}): ${c.mins} minutes focused${shielded ? ', Streak Shield protected' : ''}`)}" title="${c.dKey}: ${c.mins} min${shielded ? ' · 🛡️ Protected by Streak Shield' : ''}" class="heat-cell" style="background:${hc[c.lvl]};${shielded ? 'box-shadow:inset 0 0 0 2px #38BDF8;' : ''}"></button>
                  `;
                }).join('')}
              </div>
              <div style="display:flex;align-items:center;justify-content:flex-end;gap:5px;font-size:11px;color:var(--mute)">
                <span>0m</span>
                ${hc.map(col => `<span style="width:11px;height:11px;border-radius:3px;background:${col};display:inline-block"></span>`).join('')}
                <span>2h+</span>
              </div>
            </div>

            <div class="swipe-slide">
              ${renderMonthlyComparisonSvg(pal.acc)}
            </div>
          </div>
        </div>

        <!-- Time by subject -->
        <div class="arc-card">
          <div style="font-size:16px;font-weight:800;margin-bottom:4px">Hours by Subject (Last 14 Days)</div>
          <div style="font-size:12px;color:var(--mute);margin-bottom:10px">Which topics received most of your study time</div>
          ${subjRows.length ? subjRows.map(([subj, secs], idx) => `
            <div style="padding:6px 0">
              <div style="display:flex;justify-content:space-between;font-size:13.5px;margin-bottom:5px">
                <span style="font-weight:600">${esc(subj)}</span>
                <span style="color:var(--mute)">${fmtDur(secs)}</span>
              </div>
              ${wavyBar((secs / maxSubj) * 100, idx % 2 === 0 ? 'var(--acc)' : 'var(--ok)')}
            </div>
          `).join('') : `<div style="color:var(--mute);font-size:13.5px">Complete a focus session to see your subject breakdown.</div>`}
        </div>

        <!-- Plain-English Focus Quality & Distraction Patterns (merges cryptic Pick-Up Discipline & Purity cards) -->
        ${(() => {
          const cut7 = addDays(today, -6);
          const wkSess = DB.sessions.filter(s => s.dayKey >= cut7);
          const longestSecs = DB.sessions.reduce((a, s) => Math.max(a, s.longestSecs || s.secs || 0), 0);
          const ins = computeDistractionInsights();
          const maxTrig = ins.triggers.length ? Math.max(1, ins.triggers[0][1]) : 1;
          const zeroPct = wkSess.length ? Math.round((wkSess.filter(s => !(s.pickups > 0) && !(s.distractions > 0)).length * 100) / wkSess.length) : 100;
          return `
            <div class="arc-card" style="display:flex;flex-direction:column;gap:11px">
              <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px">
                <div>
                  <div style="font-size:16px;font-weight:800">Uninterrupted Focus &amp; Distractions</div>
                  <div style="font-size:12px;color:var(--mute)">How smoothly you stayed focused over the last 7 days</div>
                </div>
                <span class="pill" style="background:${ins.purityPct >= 75 ? 'var(--okSoft)' : 'var(--warnSoft)'};color:${ins.purityPct >= 75 ? 'var(--ok)' : 'var(--warn)'};font-weight:800">
                  ${zeroPct}% uninterrupted
                </span>
              </div>
              <div style="display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:8px">
                <div style="padding:10px;border-radius:12px;background:var(--bg);border:1px solid var(--line)">
                  <div style="font-size:10px;font-weight:800;color:var(--mute)">LONGEST STRETCH</div>
                  <div style="font-size:17px;font-weight:800;color:var(--ok);margin-top:3px">${fmtDur(longestSecs)}</div>
                </div>
                <div style="padding:10px;border-radius:12px;background:var(--bg);border:1px solid var(--line)">
                  <div style="font-size:10px;font-weight:800;color:var(--mute)">DISTRACTIONS (7D)</div>
                  <div style="font-size:17px;font-weight:800;color:${ins.total7d > 0 ? 'var(--warn)' : 'var(--ok)'};margin-top:3px">${ins.total7d}</div>
                </div>
                <div style="padding:10px;border-radius:12px;background:var(--bg);border:1px solid var(--line);min-width:0">
                  <div style="font-size:10px;font-weight:800;color:var(--mute)">TOUGHEST TIME</div>
                  <div style="font-size:12px;font-weight:800;color:var(--ink);margin-top:5px;overflow-wrap:anywhere">${esc(ins.peakWindowLabel)}</div>
                </div>
              </div>
              ${ins.triggers.length ? `
                <div style="display:flex;flex-direction:column;gap:6px;padding-top:4px">
                  <div style="font-size:11px;font-weight:800;color:var(--mute);letter-spacing:.05em">MOST COMMON DISTRACTIONS</div>
                  ${ins.triggers.slice(0, 3).map(([trig, cnt]) => `
                    <div>
                      <div style="display:flex;justify-content:space-between;font-size:12.5px;margin-bottom:3px">
                        <span style="font-weight:600">${esc(trig)}</span>
                        <span style="color:var(--mute);font-weight:700">${cnt}x</span>
                      </div>
                      ${wavyBar((cnt / maxTrig) * 100, 'var(--warn)')}
                    </div>
                  `).join('')}
                </div>
              ` : `
                <div style="font-size:12px;color:var(--mute)">Tip: Tap <b>⚡ Got distracted</b> during a Focus session anytime your mind wanders to spot what interrupts you most.</div>
              `}
            </div>
          `;
        })()}

        <!-- Active plan month progress -->
        ${activePlan ? `
          <div class="arc-card">
            <div style="font-size:16px;font-weight:800;margin-bottom:10px">${esc(activePlan.title)} · Progress by Month</div>
            ${(activePlan.months || []).map(m => {
              let tot = 0, dn = 0;
              (m.weeks || []).forEach(w => (w.days || []).forEach(d => { tot++; if (d.done) dn++; }));
              const pct = tot ? Math.round((dn / tot) * 100) : 0;
              return `
                <div style="padding:6px 0">
                  <div style="display:flex;justify-content:space-between;font-size:13.5px;margin-bottom:5px">
                    <span style="font-weight:600">${esc(m.title)}</span>
                    <span style="color:var(--acc);font-weight:700">${pct}%</span>
                  </div>
                  ${wavyBar(pct, pct >= 100 ? 'var(--ok)' : 'var(--acc)')}
                </div>
              `;
            }).join('')}
          </div>
        ` : ''}
      </div>
    `;
  }

  function renderDayBreakdownView() {
    const dayKey = UI.breakdownDay;
    const today = toDayKey();
    const daySessions = DB.sessions.filter(s => s.dayKey === dayKey).sort((a, b) => (a.startMs || 0) - (b.startMs || 0));
    const totalSecs = daySessions.reduce((a, s) => a + (s.secs || 0), 0);
    const longestSecs = daySessions.reduce((a, s) => Math.max(a, s.secs || 0), 0);
    const goalPct = Math.min(100, Math.round(((totalSecs / 60) / Math.max(1, DB.settings.dailyGoalMins)) * 100));

    const buckets = {};
    for (let h = 6; h <= 23; h++) buckets[h] = 0;
    daySessions.forEach(s => {
      const hr = Math.min(23, Math.max(6, new Date(s.startMs || Date.now()).getHours()));
      buckets[hr] += Math.max(1, Math.round((s.secs || 0) / 60));
    });
    const maxHr = Math.max(30, ...Object.values(buckets));
    const selH = UI.selectedHour;

    return `
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:8px">
          <button data-action="close-sub" class="icon-btn" aria-label="Back">${IC.back}</button>
          <div>
            <h1 class="page-title" style="font-size:22px">${esc(formatHumanDate(dayKey))}</h1>
            <div class="page-sub">${esc(formatLongDate(dayKey))}</div>
          </div>
        </div>
        <div style="display:flex;gap:6px">
          <button data-action="shift-breakdown-day" data-delta="-1" class="btn-ghost" style="padding:8px 13px">‹ Prev</button>
          <button data-action="shift-breakdown-day" data-delta="1" ${dayKey >= today ? 'disabled' : ''} class="btn-ghost" style="padding:8px 13px">Next ›</button>
        </div>
      </div>

      <div class="grid-2">
        <div style="display:flex;flex-direction:column;gap:12px">
          <div class="arc-card">
            <div style="display:flex;justify-content:space-between;align-items:baseline">
              <div>
                <div style="font-size:11px;font-weight:700;color:var(--mute)">TOTAL WORKED</div>
                <div style="font-size:30px;font-weight:800;margin-top:2px">${fmtDur(totalSecs)}</div>
              </div>
              <span class="pill" style="background:${goalPct >= 100 ? 'var(--okSoft)' : 'var(--accSoft)'};color:${goalPct >= 100 ? 'var(--ok)' : 'var(--acc)'}">
                ${goalPct}% of ${Math.round(DB.settings.dailyGoalMins / 60)}h goal
              </span>
            </div>
            <div style="margin-top:12px">${wavyBar(goalPct, goalPct >= 100 ? 'var(--ok)' : 'var(--acc)')}</div>
            <div style="display:flex;justify-content:space-between;font-size:13px;color:var(--mute);margin-top:12px;padding-top:12px;border-top:1px solid var(--line)">
              <span>Sessions: <b style="color:var(--ink)">${daySessions.length}</b></span>
              <span>Longest block: <b style="color:var(--ink)">${fmtDur(longestSecs)}</b></span>
            </div>
          </div>

          <div class="arc-card">
            <div style="display:flex;justify-content:space-between;align-items:baseline;flex-wrap:wrap;gap:4px 10px">
              <span style="font-size:15.5px;font-weight:800">Hourly breakdown (6 AM – 11 PM)</span>
              <span style="font-size:12.5px;font-weight:700;color:var(--acc);white-space:nowrap">${pad2(selH)}:00–${pad2((selH + 1) % 24)}:00 · ${buckets[selH] || 0} min</span>
            </div>
            <div style="display:flex;align-items:flex-end;gap:4px;height:124px;margin-top:14px">
              ${Object.entries(buckets).map(([h, mins]) => {
                const on = +h === selH;
                const ht = mins ? Math.max(10, Math.round((mins / maxHr) * 96)) : 4;
                return `
                  <button data-action="select-hour" data-hour="${h}" style="flex:1;height:100%;display:flex;flex-direction:column;justify-content:flex-end;align-items:center">
                    <div style="width:100%;height:${ht}px;border-radius:4px 4px 0 0;background:${mins ? (on ? 'var(--acc)' : 'var(--accSoft)') : 'var(--line)'}"></div>
                    <span style="font-size:9.5px;color:${on ? 'var(--ink)' : 'var(--mute)'};margin-top:4px">${+h % 3 === 0 ? h : ''}</span>
                  </button>
                `;
              }).join('')}
            </div>
          </div>
        </div>

        <div class="arc-card">
          <div style="font-size:15.5px;font-weight:800;margin-bottom:8px">Session log (${daySessions.length})</div>
          ${daySessions.length ? daySessions.map(s => {
            const st = new Date(s.startMs || Date.now());
            const en = new Date((s.startMs || Date.now()) + (s.secs || 0) * 1000);
            const range = `${pad2(st.getHours())}:${pad2(st.getMinutes())} – ${pad2(en.getHours())}:${pad2(en.getMinutes())}`;
            return `
              <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px;padding:10px 0;border-bottom:1px solid var(--line)">
                <div style="min-width:0;flex:1;overflow-wrap:anywhere">
                  <div style="font-size:14.5px;font-weight:600">${esc(s.title)}</div>
                  <div style="font-size:12px;color:var(--mute);margin-top:2px">${range} · <span style="color:var(--acc)">${esc(s.subject)}</span>${s.distractions > 0 ? ` · <span style="color:var(--warn)">⚡ ${s.distractions}x</span>` : ''}</div>
                  ${s.note ? `<div style="font-size:12.5px;margin-top:4px;padding:6px 9px;border-radius:9px;background:var(--bg);color:var(--ink)">📝 ${esc(s.note)}</div>` : ''}
                </div>
                <span style="font-weight:700;font-size:14px;flex-shrink:0;white-space:nowrap">${fmtDur(s.secs)}</span>
              </div>
            `;
          }).join('') : `<div style="padding:28px 8px;text-align:center;color:var(--mute);font-size:13.5px">No sessions recorded on this date.</div>`}
        </div>
      </div>
    `;
  }

  function renderPassCardInner(m, slot, unlocked, isBack) {
    const info = getPassStatsForSlot(m, slot);
    return `
      ${isBack ? '' : '<div class="shine-bar"></div>'}
      <div style="flex:1;padding:18px 16px;display:flex;flex-direction:column;justify-content:space-between;min-width:0;${isBack ? 'opacity:.55' : ''};background:linear-gradient(180deg,rgba(12,12,24,.1) 0%,rgba(10,10,20,.64) 100%)">
        <div style="display:flex;flex-direction:column;align-items:center;margin:4px 0 10px">
          ${medallionHtml(m, 96, !unlocked)}
          <div style="margin-top:9px;display:inline-flex;align-items:center;gap:5px;padding:3px 11px;border-radius:999px;font-size:10.5px;font-weight:800;letter-spacing:.06em;background:rgba(0,0,0,.46)">
            ${liveFlame(13)}<span>${unlocked ? esc(m.badge.toUpperCase()) : `LOCKED · ${m.days}D`}</span>
          </div>
        </div>
        <div>
          <div style="font-size:25px;font-weight:900;line-height:1.05">${esc(m.label)}</div>
          <div style="font-size:12px;font-weight:600;opacity:.9;margin-top:2px">
            ${unlocked ? `${info.tag} PASS · CARD ${slot + 1} OF 3` : `Unlocks at ${m.days} unbroken days`}
          </div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:12px;padding-top:10px;border-top:1px solid rgba(255,255,255,.28)">
            <div style="min-width:0">
              <div style="font-size:9.5px;font-weight:800;opacity:.8">${info.s1L}</div>
              <div style="font-size:15px;font-weight:900;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(info.s1V)}</div>
              <div style="font-size:11px;font-weight:700;color:#FEF08A">${esc(info.s1S)}</div>
            </div>
            <div style="min-width:0">
              <div style="font-size:9.5px;font-weight:800;opacity:.8">${info.s2L}</div>
              <div style="font-size:15px;font-weight:900;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(info.s2V)}</div>
              <div style="font-size:11px;font-weight:600;opacity:.9">${esc(info.s2S)}</div>
            </div>
          </div>
          <div style="margin-top:10px;padding-top:8px;border-top:1px solid rgba(255,255,255,.22);font-size:11.5px;font-style:italic;opacity:.95">“${esc(info.quote)}”</div>
        </div>
      </div>
      <div style="width:34px;flex-shrink:0;display:flex;flex-direction:column;align-items:center;justify-content:space-between;padding:14px 0;background:rgba(255,255,255,.88);color:#18181B;${isBack ? 'opacity:.72' : ''}">
        <div class="holo-spine" style="font-size:11px;font-weight:900;letter-spacing:.12em">2026 GTASK</div>
        <div class="holo-spine" style="font-size:9px;font-weight:800;opacity:.75">${info.edition}</div>
        <div style="font-size:10px;font-weight:900">${slot + 1}/3</div>
      </div>
    `;
  }

  function renderStreakView(streakDays) {
    const m = MILESTONES[UI.selectedMilestoneIdx] || MILESTONES[0];
    const slot = UI.cardSlot % 3;
    const leftSlot = (slot + 2) % 3;
    const rightSlot = (slot + 1) % 3;
    const unlocked = streakDays >= m.days;
    const nextM = MILESTONES.find(x => streakDays < x.days);

    return `
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:8px">
          <button data-action="close-sub" class="icon-btn" aria-label="Back">${IC.back}</button>
          <div>
            <h1 class="page-title" style="font-size:22px">Streaks, Badges &amp; Friends</h1>
            <div class="page-sub">${streakDays}-day streak · Unlock app icons, streak shields &amp; compare with friends</div>
          </div>
        </div>
        <div style="display:flex;gap:8px;flex-wrap:wrap">
          ${renderGuideBtn('streak')}
          <button data-action="download-pass-png" class="btn-ghost">${IC.dl}<span>Save Pass</span></button>
          <button data-action="open-share-pass" class="btn-pri">Share Pass</button>
        </div>
      </div>

      <div class="grid-2" style="align-items:start">
        <div>
          <div class="pass-deck">
            <button data-action="set-card-slot" data-slot="${leftSlot}" class="holo-card stardust pass-back left" style="background:${gradCss(m.cards[leftSlot])}" aria-label="Show card ${leftSlot + 1}">
              ${renderPassCardInner(m, leftSlot, unlocked, true)}
            </button>
            <button data-action="set-card-slot" data-slot="${rightSlot}" class="holo-card stardust pass-back right" style="background:${gradCss(m.cards[rightSlot])}" aria-label="Show card ${rightSlot + 1}">
              ${renderPassCardInner(m, rightSlot, unlocked, true)}
            </button>
            <div id="pass-front-card" class="holo-card stardust pass-front" style="background:${gradCss(m.cards[slot])}">
              ${renderPassCardInner(m, slot, unlocked, false)}
            </div>
          </div>

          <div style="display:flex;justify-content:center;gap:6px;margin-top:8px">
            ${[0, 1, 2].map(i => `
              <button data-action="set-card-slot" data-slot="${i}" aria-label="Card ${i + 1}" style="height:7px;width:${slot === i ? '22px' : '7px'};border-radius:999px;background:${slot === i ? 'var(--acc)' : 'var(--line)'};transition:all .2s"></button>
            `).join('')}
          </div>
        </div>

        <div style="display:flex;flex-direction:column;gap:14px">
          ${(() => {
            const sh = computeStreakShieldStatus();
            const autoOn = DB.settings.autoStreakFreeze !== false;
            return `
              <div class="arc-card" style="border-color:#38BDF855">
                <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap">
                  <div style="font-size:15.5px;font-weight:800">🛡️ Streak Freeze Shields</div>
                  <span class="pill" style="background:rgba(56,189,248,.16);color:#38BDF8;font-weight:800">
                    ${sh.available} / ${sh.maxHeld} Ready
                  </span>
                </div>
                <div style="font-size:12.5px;color:var(--mute);margin-top:4px;line-height:1.45">
                  Earn 1 shield every 7 real study days (<b>${sh.daysIntoNext}/7</b> toward next). Protects a 1-day missed slip without adding fake study hours.
                </div>
                <div style="margin-top:10px">${wavyBar((sh.daysIntoNext / 7) * 100, '#38BDF8')}</div>
                <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;margin-top:11px;padding-top:10px;border-top:1px solid var(--line)">
                  <div>
                    <div style="font-size:13px;font-weight:700">Auto-protect 1-day slip</div>
                    <div style="font-size:11.5px;color:var(--mute)">Spends 1 shield automatically if yesterday was missed</div>
                  </div>
                  <button data-action="toggle-auto-freeze" role="switch" aria-checked="${autoOn ? 'true' : 'false'}" class="switch ${autoOn ? 'on' : ''}" aria-label="Toggle auto streak shield"></button>
                </div>
                ${sh.repairableDay && sh.available > 0 ? `
                  <button data-action="repair-streak-day" data-day="${esc(sh.repairableDay)}" class="btn-pri" style="width:100%;margin-top:10px">
                    🛡️ Repair Missed Day (${esc(formatHumanDate(sh.repairableDay))})
                  </button>
                ` : ''}
                ${sh.freezeDays.length ? `
                  <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:10px">
                    ${sh.freezeDays.slice(0, 5).map(d => `<span class="pill" style="background:rgba(56,189,248,.14);color:#38BDF8;font-size:11px">🛡️ ${esc(formatHumanDate(d))}</span>`).join('')}
                  </div>
                ` : ''}
              </div>
            `;
          })()}

          <!-- Feature #11: Study Buddy via Offline QR (Zero tasks/notes shared) -->
          ${(() => {
            const me = buildMyBuddySnapshot();
            const buddies = (DB.buddies || []).slice().sort((a, b) => (b.streakDays - a.streakDays) || (b.weekMins - a.weekMins));
            const fmtHrs = m => m >= 60 ? `${(m / 60).toFixed(1).replace(/\.0$/, '')}h` : `${m}m`;
            return `
              <div class="arc-card" style="display:flex;flex-direction:column;gap:10px">
                <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap">
                  <div>
                    <div style="font-size:15.5px;font-weight:800">🤝 Study Buddies (Offline QR)</div>
                    <div style="font-size:12px;color:var(--mute)">Swap streak, crest &amp; hours only — zero tasks, notes, or server</div>
                  </div>
                  <button data-action="open-study-buddy" class="btn-pri" style="padding:7px 12px;font-size:12px">🤝 Swap Buddy QR</button>
                </div>

                <div style="padding:10px 12px;border-radius:12px;background:var(--accSoft);border:1px solid var(--acc);display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap">
                  <div style="min-width:0">
                    <div style="font-size:13px;font-weight:800;color:var(--ink)">👤 ${esc(me.n)} <span style="font-size:11px;color:var(--acc)">(You)</span></div>
                    <div style="font-size:11.5px;color:var(--mute)">✦ ${esc(me.cr)}${me.sb ? ` · ${esc(me.sb)}` : ''} · ${me.pu}% Pure</div>
                  </div>
                  <div style="text-align:right;flex-shrink:0">
                    <div style="font-size:14px;font-weight:900;color:var(--acc)">🔥 ${me.st}d</div>
                    <div style="font-size:11px;color:var(--mute)">${fmtHrs(me.wm)} / 7d</div>
                  </div>
                </div>

                ${buddies.length ? `
                  <div style="display:flex;flex-direction:column;gap:8px">
                    ${buddies.map(b => {
                      const maxBar = Math.max(60, ...(b.d7 || [0]));
                      const daysAgo = Math.max(0, Math.floor((Date.now() - (b.updatedMs || Date.now())) / 86400000));
                      const syncLbl = daysAgo === 0 ? 'Synced today' : daysAgo === 1 ? 'Synced yesterday' : `Synced ${daysAgo}d ago`;
                      return `
                        <div style="padding:10px 12px;border-radius:12px;background:var(--bg);border:1px solid var(--line);display:flex;align-items:center;justify-content:space-between;gap:10px;flex-wrap:wrap">
                          <div style="min-width:0;flex:1">
                            <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap">
                              <span style="font-size:13.5px;font-weight:800">${esc(b.name)}</span>
                              <span class="pill" style="background:var(--okSoft);color:var(--ok);font-size:10.5px;padding:2px 7px">✦ ${esc(b.crest)}</span>
                            </div>
                            <div style="font-size:11.5px;color:var(--mute);margin-top:2px">
                              ${b.subject ? `<b style="color:var(--ink)">${esc(b.subject)}</b> · ` : ''}Today ${fmtHrs(b.todayMins)} · 7d ${fmtHrs(b.weekMins)} · ${b.purityPct}% Pure · ${syncLbl}
                            </div>
                          </div>
                          <div style="display:flex;align-items:flex-end;gap:2px;height:24px" aria-hidden="true">
                            ${(b.d7 || [0,0,0,0,0,0,0]).map(m => `<span style="width:4px;height:${m > 0 ? Math.max(5, Math.round((m / maxBar) * 24)) : 3}px;border-radius:2px;background:${m > 0 ? 'var(--acc)' : 'var(--line)'}"></span>`).join('')}
                          </div>
                          <div style="display:flex;align-items:center;gap:6px;flex-shrink:0">
                            <span style="font-size:13.5px;font-weight:900;color:var(--acc)">🔥 ${b.streakDays}d</span>
                            <button data-action="remove-study-buddy" data-id="${esc(b.id)}" class="icon-btn" style="width:26px;height:26px;font-size:12px" aria-label="Remove study buddy ${esc(b.name)}">✕</button>
                          </div>
                        </div>
                      `;
                    }).join('')}
                  </div>
                ` : `
                  <div style="font-size:12px;color:var(--mute);line-height:1.45">
                    No study buddies added yet. Tap <b>Swap Buddy QR</b> with a friend so you can compare streaks and weekly focus hours offline!
                  </div>
                `}
              </div>
            `;
          })()}

          ${nextM ? `
            <div class="arc-card">
              <div style="display:flex;justify-content:space-between;font-size:14px;font-weight:700;margin-bottom:8px">
                <span>Next crest · ${esc(nextM.badge)} (${esc(nextM.short)})</span>
                <span style="color:var(--acc)">${streakDays} / ${nextM.days} days</span>
              </div>
              ${wavyBar((streakDays / nextM.days) * 100, 'var(--acc)')}
              <div style="font-size:12px;color:var(--mute);margin-top:6px">${nextM.days - streakDays} more unbroken days to unlock ${esc(nextM.label)}.</div>
            </div>
          ` : ''}

          <div>
            ${m.rewardIcon ? (() => {
              const best = Math.max(computeBestStreak(), streakDays);
              const iconUnlocked = best >= m.days;
              const usingThis = DB.settings.appIcon === m.rewardIconId && iconUnlocked;
              const themeMeta = m.rewardTheme ? THEMES[m.rewardTheme] : null;
              return `
                <div class="arc-card" style="margin-bottom:14px;border-color:${iconUnlocked ? 'var(--ok)' : 'var(--acc)'};background:var(--accSoft)">
                  <div style="display:flex;align-items:center;gap:14px">
                    <img src="${m.rewardIcon}" alt="${esc(m.rewardTitle)}" style="width:62px;height:62px;border-radius:16px;object-fit:cover;flex-shrink:0;box-shadow:0 8px 20px rgba(0,0,0,.28)" />
                    <div style="flex:1;min-width:0">
                      <div style="font-size:10.5px;font-weight:800;letter-spacing:.07em;color:${iconUnlocked ? 'var(--ok)' : 'var(--acc)'}">
                        ${iconUnlocked ? 'UNLOCKED REWARD' : `${esc(m.short.toUpperCase())} REWARD PREVIEW`}
                      </div>
                      <div style="font-size:15.5px;font-weight:800;margin-top:2px">${esc(m.rewardTitle)}</div>
                      <div style="font-size:12px;color:var(--mute);margin-top:3px;line-height:1.4">${esc(m.rewardDesc)}</div>
                    </div>
                  </div>
                  ${themeMeta ? `
                    <div style="margin-top:10px;padding:8px 12px;border-radius:10px;background:${themeMeta.sw[0]};border:1px solid ${themeMeta.sw[1]}88;display:flex;align-items:center;justify-content:space-between">
                      <span style="display:flex;align-items:center;gap:8px;color:#fff;font-size:12px;font-weight:700">
                        <span style="width:12px;height:12px;border-radius:999px;background:${themeMeta.sw[1]}"></span>
                        Exclusive Theme · ${esc(m.rewardTheme)}
                      </span>
                      <span style="font-size:11px;font-weight:800;color:${themeMeta.sw[1]}">${iconUnlocked ? 'Unlocked' : 'Locked'}</span>
                    </div>
                  ` : ''}
                  <div style="margin-top:12px">
                    ${iconUnlocked ? `
                      <div style="display:flex;gap:8px;flex-wrap:wrap">
                        <button data-action="set-app-icon" data-icon="${usingThis ? 'oled' : m.rewardIconId}" class="${usingThis ? 'btn-ghost' : 'btn-pri'}" style="flex:1">
                          ${usingThis ? 'Active · Switch back to Obsidian OLED' : `Use ${esc(m.rewardTitle)} Everywhere`}
                        </button>
                      </div>
                    ` : `
                      <div style="display:flex;justify-content:space-between;font-size:11.5px;font-weight:700;margin-bottom:5px">
                        <span>Progress to unlock</span>
                        <span style="color:var(--acc)">${Math.min(best, m.days)} / ${m.days} days</span>
                      </div>
                      ${wavyBar((best / m.days) * 100, 'var(--acc)')}
                    `}
                  </div>
                </div>
              `;
            })() : ''}
            <div class="section-label" style="margin-top:0">All 9 Timepiece Crests · Tap any badge to preview rewards</div>
            <div class="grid-3">
              ${MILESTONES.map((x, idx) => {
                const ok = streakDays >= x.days;
                const sel = idx === UI.selectedMilestoneIdx;
                return `
                  <button data-action="select-milestone" data-idx="${idx}" class="arc-card compact" style="display:flex;flex-direction:column;align-items:center;text-align:center;border-width:${sel ? '2px' : '1px'};border-color:${sel ? 'var(--acc)' : 'var(--line)'}">
                    ${medallionHtml(x, 56, !ok)}
                    <div style="font-size:12.5px;font-weight:800;margin-top:8px">${esc(x.short)}</div>
                    <div style="font-size:11px;color:${ok ? 'var(--acc)' : 'var(--mute)'};font-weight:600">${esc(x.badge)}</div>
                    ${x.rewardIcon ? `<div style="margin-top:4px;font-size:9px;font-weight:800;padding:2px 7px;border-radius:999px;background:var(--accSoft);color:var(--acc)">${x.rewardTheme ? '★ Icon+Theme' : '★ Logo'}</div>` : ''}
                  </button>
                `;
              }).join('')}
            </div>
          </div>
        </div>
      </div>
    `;
  }

  function renderSettingsView() {
    const s = DB.settings;
    const effHr = getEffectiveHour();
    const tab = ['appearance', 'schedule', 'sync', 'help', 'privacy'].includes(UI.settingsTab) ? UI.settingsTab : 'appearance';
    const best = Math.max(computeBestStreak(), computeCurrentStreak());
    const chosenIcon = APP_ICONS.find(x => x.id === s.appIcon) || APP_ICONS[0];
    const curIcon = best >= chosenIcon.reqDays ? chosenIcon.id : 'oled';

    return `
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:8px">
          <button data-action="close-sub" class="icon-btn" aria-label="Back">${IC.back}</button>
          <div>
            <h1 class="page-title" style="font-size:22px">Settings</h1>
            <div class="page-sub">Organized cleanly into 5 sections so everything is easy to find</div>
          </div>
        </div>
        <div style="display:flex;gap:8px;align-items:center">
          ${renderGuideBtn('sync')}
        </div>
      </div>

      <!-- Clean 5-Category Segmented Tabs (eliminates 3,500px wall of 11 cards!) -->
      <div class="seg-tabs" role="tablist" aria-label="Settings categories" style="margin-bottom:16px">
        <button data-action="set-settings-tab" data-stab="appearance" class="seg-btn ${tab === 'appearance' ? 'on' : ''}">🎨 Appearance</button>
        <button data-action="set-settings-tab" data-stab="schedule" class="seg-btn ${tab === 'schedule' ? 'on' : ''}">⏰ Schedule &amp; Alarms</button>
        <button data-action="set-settings-tab" data-stab="sync" class="seg-btn ${tab === 'sync' ? 'on' : ''}">🔄 Sync &amp; Export</button>
        <button data-action="set-settings-tab" data-stab="help" class="seg-btn ${tab === 'help' ? 'on' : ''}">❓ Help &amp; Updates</button>
        <button data-action="set-settings-tab" data-stab="privacy" class="seg-btn ${tab === 'privacy' ? 'on' : ''}">🔒 Privacy &amp; AI</button>
      </div>

      ${tab === 'appearance' ? `
        <div class="grid-2" style="align-items:start">
          <div class="arc-card">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:10px">
              <div>
                <div style="font-size:15.5px;font-weight:800">Color Theme (21 Themes)</div>
                <div style="font-size:12px;color:var(--mute)">Active: <b style="color:var(--acc)">${esc(s.theme)}</b> · Includes color-blind safe palettes ♿</div>
              </div>
            </div>
            <div style="display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:8px">
              ${Object.entries(THEMES).map(([name, meta]) => {
                const req = meta.reqDays || 0;
                const unlocked = best >= req;
                const on = s.theme === name && unlocked;
                return `
                  <button data-action="set-theme" data-theme="${esc(name)}" style="text-align:left;padding:10px;border-radius:13px;background:var(--bg);border:${on ? '2px solid var(--acc)' : '1px solid var(--line)'};display:flex;align-items:center;gap:9px;opacity:${unlocked ? 1 : 0.62}">
                    <span style="width:26px;height:26px;border-radius:999px;flex-shrink:0;border:1px solid var(--line);background:linear-gradient(135deg,${meta.sw[0]} 50%,${meta.sw[1]} 50%);display:flex;align-items:center;justify-content:center;font-size:11px">${unlocked ? '' : '🔒'}</span>
                    <span style="min-width:0">
                      <span style="display:block;font-size:13px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(name)}</span>
                      <span style="display:block;font-size:11px;color:${on ? 'var(--acc)' : 'var(--mute)'}">${unlocked ? esc(meta.kind) : `${Math.min(best, req)}/${req}d streak`}</span>
                    </span>
                  </button>
                `;
              }).join('')}
            </div>

            ${s.theme === 'Live Theme' ? `
              <div style="margin-top:14px;padding-top:12px;border-top:1px solid var(--line);display:flex;flex-direction:column;gap:10px">
                <div style="display:flex;justify-content:space-between;align-items:center;gap:10px">
                  <div>
                    <div style="font-size:13px;font-weight:700">📍 Weather City: <span style="color:var(--acc)">${esc(s.liveCityName || 'Not set')}</span></div>
                    <div style="font-size:11.5px;color:var(--mute)">${s.liveCityName ? `${esc(getLiveStatusBadge())} · No GPS permission used` : 'Type your city so Live Theme shows rain or snow when it rains outside'}</div>
                  </div>
                  <button data-action="open-live-city" class="btn-soft" style="padding:6px 12px;font-size:12px">${s.liveCityName ? 'Change' : 'Set city'}</button>
                </div>
                <div>
                  <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:4px 10px;font-size:12.5px;margin-bottom:6px">
                    <span style="font-weight:700">Preview time of day (${pad2(effHr)}:00)</span>
                    ${s.simHour !== null ? `<button data-action="reset-sim-hour" style="color:var(--acc);font-weight:700">Reset to real clock</button>` : `<span style="color:var(--mute)">Following live clock</span>`}
                  </div>
                  <input type="range" min="0" max="23" value="${effHr}" data-action="sim-hour-range" style="width:100%;accent-color:var(--acc)" />
                </div>
              </div>
            ` : ''}
          </div>

          <div style="display:flex;flex-direction:column;gap:14px">
            <div class="arc-card" style="display:flex;flex-direction:column;gap:11px">
              <div>
                <div style="font-size:15.5px;font-weight:800">♿ Text Size &amp; Comfort</div>
                <div style="font-size:12px;color:var(--mute)">Make text bigger or turn off background weather animations</div>
              </div>
              <div>
                <div style="font-size:13px;font-weight:700;margin-bottom:6px">Display text size</div>
                <div style="display:flex;gap:6px;flex-wrap:wrap" role="group" aria-label="Display text size">
                  ${[[100, '100% Normal'], [115, '115% Large'], [130, '130% Extra Large']].map(([sc, lbl]) => `
                    <button data-action="set-font-scale" data-scale="${sc}" aria-pressed="${(s.fontScale || 100) === sc ? 'true' : 'false'}" class="chip ${(s.fontScale || 100) === sc ? 'on' : ''}" style="flex:1;text-align:center">${lbl}</button>
                  `).join('')}
                </div>
              </div>
              <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;padding-top:8px;border-top:1px solid var(--line)">
                <div>
                  <div style="font-size:13.5px;font-weight:700">Turn off background animations &amp; confetti</div>
                  <div style="font-size:11.5px;color:var(--mute)">Stops falling snow/rain particles and completion confetti</div>
                </div>
                <button data-action="toggle-reduce-motion" role="switch" aria-checked="${s.reduceMotion ? 'true' : 'false'}" class="switch ${s.reduceMotion ? 'on' : ''}" aria-label="Toggle reduce motion"></button>
              </div>
              <div style="display:flex;gap:6px;flex-wrap:wrap;padding-top:4px">
                <button data-action="set-theme" data-theme="Okabe Daylight" class="chip ${s.theme === 'Okabe Daylight' ? 'on' : ''}" style="flex:1;text-align:center">♿ High-Contrast Light</button>
                <button data-action="set-theme" data-theme="Okabe Midnight" class="chip ${s.theme === 'Okabe Midnight' ? 'on' : ''}" style="flex:1;text-align:center">♿ High-Contrast Dark</button>
              </div>
            </div>

            <div class="arc-card">
              <div style="font-size:15.5px;font-weight:800;margin-bottom:3px">App Logo (Unlocked by Streaks)</div>
              <div style="font-size:12px;color:var(--mute);margin-bottom:10px">Keep studying daily to unlock special app logos and matching themes</div>
              <div style="display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:8px">
                ${APP_ICONS.map(o => {
                  const unlocked = best >= o.reqDays;
                  const sel = curIcon === o.id;
                  const status = sel ? 'Active' : (unlocked ? 'Use' : `${o.reqDays}d`);
                  return `
                    <button data-action="set-app-icon" data-icon="${o.id}" style="padding:10px 8px;border-radius:14px;background:var(--bg);border:${sel ? '2px solid var(--acc)' : '1px solid var(--line)'};display:flex;flex-direction:column;align-items:center;gap:5px;text-align:center">
                      <img src="${o.img}" alt="${esc(o.title)}" style="width:44px;height:44px;border-radius:11px;object-fit:cover;opacity:${unlocked ? 1 : 0.45}" />
                      <span style="font-size:12px;font-weight:700;max-width:100%;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${esc(o.title)}</span>
                      <span style="font-size:10.5px;font-weight:700;color:${sel ? 'var(--acc)' : (unlocked ? 'var(--ok)' : 'var(--mute)')}">${esc(status)}</span>
                    </button>
                  `;
                }).join('')}
              </div>
            </div>
          </div>
        </div>
      ` : tab === 'schedule' ? `
        <div class="grid-2" style="align-items:start">
          <div class="arc-card" style="display:flex;flex-direction:column;gap:12px">
            <div>
              <div style="font-size:15.5px;font-weight:800">🕒 My Daily Routine (Sleep, Meals &amp; Work)</div>
              <div style="font-size:12.5px;color:var(--mute);margin-top:3px;line-height:1.45">
                Tell GTask when you sleep, eat, write, or record videos. When you click <b>Auto-Schedule Day</b> on the Today tab, GTask places study tasks <b>only</b> in your free hours.
              </div>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap">
              <button data-action="open-routine-editor" class="btn-pri" style="flex:1">🕒 Edit Routine Hours (${(DB.routineBlocks || []).filter(b => b.enabled).length})</button>
              <button data-action="open-morning-ritual" class="btn-soft" style="flex:1">☀️ Auto-Schedule Today</button>
            </div>
          </div>

          <div class="arc-card" style="display:flex;flex-direction:column;gap:12px">
            <div>
              <div style="font-size:15.5px;font-weight:800">⏰ Daily Study Goal &amp; Alarms</div>
              <div style="font-size:12px;color:var(--mute);margin-top:2px">Set your target daily focus hours and browser alarm sound</div>
            </div>
            <div>
              <div style="font-size:13px;font-weight:700;margin-bottom:6px">Daily study target</div>
              <div style="display:flex;gap:6px">
                ${[60, 120, 180, 240, 360].map(mins => `
                  <button data-action="set-goal" data-mins="${mins}" class="chip ${s.dailyGoalMins === mins ? 'on' : ''}" style="flex:1;text-align:center">${mins / 60}h</button>
                `).join('')}
              </div>
            </div>
            <div>
              <div style="font-size:13px;font-weight:700;margin-bottom:6px">Task alarm sound</div>
              <div style="display:flex;gap:6px">
                ${[['marimba', 'Warm Marimba'], ['crystal', 'Crystal Bell'], ['pulse', 'Digital Pulse']].map(([id, lbl]) => `
                  <button data-action="set-tone" data-tone="${id}" class="chip ${s.alarmTone === id ? 'on' : ''}" style="flex:1;text-align:center">${lbl}</button>
                `).join('')}
              </div>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap">
              <button data-action="test-alarm" class="btn-soft" style="flex:1">Test Alarm Sound</button>
              <button data-action="request-notif-perm" class="btn-ghost" style="flex:1">Enable Browser Alerts</button>
            </div>
            ${(() => {
              const nudge = computeSmartStudyNudge();
              const on = s.smartHabitNudge !== false;
              return `
                <div style="padding-top:10px;border-top:1px solid var(--line);display:flex;flex-direction:column;gap:6px">
                  <div style="display:flex;justify-content:space-between;align-items:center;gap:10px">
                    <div>
                      <div style="font-size:13.5px;font-weight:700">🧠 Smart Daily Study Reminder</div>
                      <div style="font-size:11.5px;color:var(--mute)">Reminds you 5 min before your usual study time (never during sleep or work hours)</div>
                    </div>
                    <button data-action="toggle-smart-nudge" class="switch ${on ? 'on' : ''}" aria-label="Toggle smart study reminder"></button>
                  </div>
                  <div style="font-size:12px;padding:8px 10px;border-radius:10px;background:var(--bg);border:1px solid var(--line);color:var(--mute)">
                    Next gentle reminder: <b style="color:var(--acc)">${esc(nudge.safeNudge12)}</b>${nudge.learned ? ` (based on your ${esc(nudge.habit12)} study habit)` : ''}
                  </div>
                </div>
              `;
            })()}
          </div>
        </div>
      ` : tab === 'sync' ? `
        <div class="grid-2" style="align-items:start">
          <div class="arc-card" style="display:flex;flex-direction:column;gap:12px">
            <div>
              <div style="font-size:11px;font-weight:800;color:var(--acc);letter-spacing:.06em">YOUR OWN DEVICES</div>
              <div style="font-size:16px;font-weight:800;margin-top:2px">📱 ↔ 💻 Sync My Phone &amp; Laptop</div>
              <div style="font-size:12.5px;color:var(--mute);margin-top:3px;line-height:1.45">
                Since GTask has no cloud account, use a <b>QR Code</b> (fast for tasks &amp; streaks) or a <b>.gtask Backup File</b> (best for huge syllabi) to move everything between your phone and computer.
              </div>
            </div>
            <button data-action="open-qr-beam" class="btn-pri" style="width:100%">📷 Sync via QR Code (Phone ↔ Laptop)</button>
            <div style="display:flex;gap:8px;flex-wrap:wrap">
              <button data-action="export-json" class="btn-soft" style="flex:1">💾 Download Backup (.gtask)</button>
              <button data-action="import-json" class="btn-ghost" style="flex:1">📂 Load Backup File</button>
            </div>
          </div>

          <div style="display:flex;flex-direction:column;gap:14px">
            <div class="arc-card" style="display:flex;flex-direction:column;gap:10px">
              <div>
                <div style="font-size:11px;font-weight:800;color:var(--ok);letter-spacing:.06em">WITH A FRIEND (PRIVATE)</div>
                <div style="font-size:15.5px;font-weight:800;margin-top:2px">🤝 Compare Streaks with a Friend</div>
                <div style="font-size:12.5px;color:var(--mute);margin-top:3px;line-height:1.45">
                  Different from device sync: this QR shares <b>only</b> your nickname, streak &amp; weekly study hours — <b>never</b> your tasks, plans, or notes.
                </div>
              </div>
              <button data-action="open-study-buddy" class="btn-soft" style="width:100%">🤝 Open Friend Streak QR</button>
            </div>

            <div class="arc-card" style="display:flex;flex-direction:column;gap:10px">
              <div>
                <div style="font-size:15.5px;font-weight:800">📄 Printable Study Report &amp; Story Cards</div>
                <div style="font-size:12.5px;color:var(--mute);margin-top:2px">Download a clean 30-day PDF report or a 9:16 daily progress image.</div>
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap">
                <button data-action="download-study-pdf" class="btn-soft" style="flex:1">📄 Download 30-Day PDF</button>
                <button data-action="open-story-card" class="btn-ghost" style="flex:1">📸 Create 9:16 Story</button>
              </div>
            </div>
          </div>
        </div>
      ` : tab === 'help' ? `
        <div class="grid-2" style="align-items:start">
          <div class="arc-card" style="display:flex;flex-direction:column;gap:12px">
            <div>
              <div style="font-size:16px;font-weight:800">❓ What Every Feature Does</div>
              <div style="font-size:12.5px;color:var(--mute);margin-top:3px;line-height:1.45">
                Open the plain-English guide anytime to see what each tab and button does, or replay the quick 3-slide welcome tour.
              </div>
            </div>
            <button data-action="open-feature-guide" data-guide="today" class="btn-pri" style="width:100%">📖 Open Plain-English Feature Guide</button>
            <div style="display:flex;gap:8px;flex-wrap:wrap">
              <button data-action="open-onboarding-tour" class="btn-soft" style="flex:1">✨ 3-Slide Welcome Tour</button>
              <button data-action="open-quick-actions" class="btn-ghost" style="flex:1">⚡ Quick Menu (Ctrl+K)</button>
            </div>
          </div>

          <div class="arc-card" style="display:flex;flex-direction:column;gap:12px;background:var(--accSoft);border-color:var(--acc)">
            <div>
              <div style="font-size:11.5px;font-weight:800;color:var(--acc);letter-spacing:.06em">GTASK v${WEB_APP_VERSION} · SAFE UPDATES</div>
              <div style="font-size:16px;font-weight:800;margin-top:2px">Update App Without Losing Any Data</div>
              <div id="web-update-status" style="font-size:12.5px;color:var(--mute);margin-top:3px;line-height:1.45">${esc(UI.updateStatus || 'Refreshing updates only app code — your tasks, plans & streaks stay 100% untouched.')}</div>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap">
              <button data-action="check-web-update" class="btn-pri" style="flex:1">↻ Check for Update</button>
              <a href="${APK_DIRECT_URL}" class="btn-ghost" style="flex:1;justify-content:center">${IC.dl}<span>Android APK (v${ANDROID_APK_VERSION})</span></a>
            </div>
            <a href="${REPO_URL}" target="_blank" rel="noopener noreferrer" style="font-size:12px;font-weight:700;color:var(--acc)">View Open-Source Code on GitHub ↗</a>
          </div>
        </div>
      ` : `
        <div class="grid-2" style="align-items:start">
          <div class="arc-card" style="display:flex;flex-direction:column;gap:12px">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px">
              <div>
                <div style="font-size:15.5px;font-weight:800">🔒 100% Offline &amp; Private</div>
                <div style="font-size:12px;color:var(--mute)">Zero accounts · Zero analytics · Everything stays on your device</div>
              </div>
              <span class="pill" style="background:var(--okSoft);color:var(--ok);font-weight:800">Active</span>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap">
              <button data-action="open-diagnostics" class="btn-soft" style="flex:1">🩺 Local Error Log &amp; Report Bug</button>
              <a href="${PRIVACY_POLICY_URL}" target="_blank" rel="noopener noreferrer" class="btn-ghost" style="flex:1;justify-content:center;text-decoration:none">📜 Privacy Policy ↗</a>
            </div>
            <div style="padding-top:10px;border-top:1px solid var(--line)">
              <button data-action="confirm-clear" class="btn-ghost" style="width:100%;color:var(--warn)">🗑 Erase All Local Data on This Browser</button>
            </div>
          </div>

          <div class="arc-card" style="display:flex;flex-direction:column;gap:10px">
            <div>
              <div style="font-size:15.5px;font-weight:800">🤖 Optional AI Syllabus Formatter (Advanced)</div>
              <div style="font-size:12px;color:var(--mute);margin-top:2px;line-height:1.45">
                ${s.hasEncryptedKey ? 'Encrypted API key saved locally in AES-256-GCM vault.' : 'You do NOT need this for normal syllabus imports — GTask already parses files offline. Only add an API key if you want optional AI text cleanup.'}
              </div>
            </div>
            <input id="set-ai-url" class="inp" value="${esc(s.aiEndpoint)}" placeholder="https://api.openai.com/v1/chat/completions" />
            <input id="set-ai-model" class="inp" value="${esc(s.aiModel)}" placeholder="Model (e.g. gpt-4o-mini)" />
            <input id="set-ai-key" type="password" class="inp" placeholder="${s.hasEncryptedKey ? 'Replace encrypted API key' : 'Optional API key (encrypted on device)'}" />
            <div style="display:flex;gap:8px">
              <button data-action="save-ai-vault" class="btn-pri" style="flex:1">Save Key Locally</button>
              ${s.hasEncryptedKey ? `<button data-action="clear-ai-vault" class="btn-ghost">Remove Key</button>` : ''}
            </div>
          </div>
        </div>
      `}
    `;
  }

  /* ==================== MODALS & ALARM OVERLAY ==================== */
  function renderModalLayer(streakDays) {
    const layer = $('modal-layer');
    if (!layer) return;
    if (!((UI.modal === 'qrBeam' && UI.qrTab === 'scan') || (UI.modal === 'studyBuddy' && UI.buddyTab === 'scan'))) {
      stopWebQrCameraScan(false);
    }
    if (!UI.modal) {
      layer.classList.add('hidden');
      layer.innerHTML = '';
      return;
    }
    layer.classList.remove('hidden');

    if (UI.modal === 'quickAdd') {
      const today = toDayKey();
      layer.innerHTML = `
        <div class="modal-sheet">
          <div style="font-size:19px;font-weight:800;margin-bottom:12px">New task</div>
          <div style="display:flex;flex-direction:column;gap:10px">
            <input id="qa-title" class="inp" placeholder="What needs to get done?" autofocus />
            <div class="form-grid-2">
              <input type="date" id="qa-date" class="inp" value="${today}" />
              <input type="time" id="qa-time" class="inp" />
            </div>
            <div class="form-grid-2">
              <input id="qa-subject" class="inp" value="Personal" placeholder="Subject" />
              <input type="number" id="qa-mins" class="inp" placeholder="Focus mins (e.g. 45)" min="0" max="480" />
            </div>
            <textarea id="qa-notes" class="textarea" style="min-height:68px" placeholder="Notes (optional)"></textarea>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span style="font-size:14px;font-weight:600">Ring alarm at task time</span>
              <span id="qa-alarm" data-action="toggle-switch" class="switch"></span>
            </div>
            <div style="display:flex;gap:8px;margin-top:4px">
              <button data-action="close-modal" class="btn-ghost" style="flex:1">Cancel</button>
              <button data-action="submit-quick-add" class="btn-pri" style="flex:2">Add task</button>
            </div>
          </div>
        </div>
      `;
    } else if (UI.modal === 'logTime') {
      layer.innerHTML = `
        <div class="modal-sheet">
          <div style="font-size:19px;font-weight:800;margin-bottom:12px">Log study time</div>
          <div style="display:flex;flex-direction:column;gap:10px">
            <input id="lt-title" class="inp" placeholder="What did you work on?" />
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px">
              <input id="lt-subject" class="inp" value="Study" placeholder="Subject" />
              <input type="number" id="lt-mins" class="inp" value="45" min="1" max="720" placeholder="Minutes" />
            </div>
            <div style="display:flex;gap:8px;margin-top:4px">
              <button data-action="close-modal" class="btn-ghost" style="flex:1">Cancel</button>
              <button data-action="submit-log-time" class="btn-pri" style="flex:2">Save session</button>
            </div>
          </div>
        </div>
      `;
    } else if (UI.modal === 'sharePass') {
      const m = MILESTONES[UI.selectedMilestoneIdx] || MILESTONES[0];
      const slot = UI.cardSlot % 3;
      const info = getPassStatsForSlot(m, slot);
      const isUnlocked = streakDays >= m.days;
      const dayWord = streakDays === 1 ? 'day' : 'days';
      const captions = isUnlocked ? [
        `Unlocked ${m.badge} (${m.label}) on GTask! ${streakDays} unbroken ${dayWord} — ${info.s1V} (${info.s1S}) & ${info.s2V}. #GTask #DeepWork`,
        `${streakDays} quiet ${dayWord} in a row. Earned ${m.badge} · ${m.label}. “${info.quote}”`,
        `${m.badge} · ${m.label} · ${streakDays} ${dayWord} unbroken.`
      ] : [
        `Chasing ${m.badge} (${m.label}) on GTask! ${streakDays}/${m.days} unbroken ${dayWord} — ${info.s1V} (${info.s1S}) & ${info.s2V}. #GTask #DeepWork`,
        `${streakDays} quiet ${dayWord} in a row toward ${m.badge} (${m.days}d). “${info.quote}”`,
        `Road to ${m.badge} (${m.label}) · ${streakDays}/${m.days} ${dayWord} on GTask.`
      ];
      const cap = captions[UI.shareVibe % 3];
      layer.innerHTML = `
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px">
            <span style="font-size:19px;font-weight:800">Share your pass</span>
            <button data-action="close-modal" class="btn-ghost" style="padding:6px 12px;font-size:12.5px">Close</button>
          </div>

          <div style="padding:2px;border-radius:16px;background:${gradCss(m.cards[slot])};margin-bottom:12px">
            <div style="background:var(--card);border-radius:14px;padding:14px;display:flex;flex-direction:column;gap:10px">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap">
                <div style="display:flex;gap:6px">
                  ${['Hype', 'Chill', 'Minimal'].map((lbl, idx) => `
                    <button data-action="set-vibe" data-vibe="${idx}" class="chip ${UI.shareVibe === idx ? 'on' : ''}" style="padding:4px 11px;font-size:12px">${lbl}</button>
                  `).join('')}
                </div>
                <button data-action="copy-share-caption" data-caption="${esc(cap)}" style="background:var(--ink);color:var(--bg);padding:5px 12px;border-radius:999px;font-size:12px;font-weight:700">Copy text</button>
              </div>
              <div style="font-size:13.5px;line-height:1.45;color:var(--ink)">${esc(cap)}</div>
            </div>
          </div>

          <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px">
            <button data-action="web-share-pass" data-caption="${esc(cap)}" class="btn-pri">Share Pass + Image</button>
            <button data-action="download-pass-png" class="btn-soft">${IC.dl}<span>Download PNG</span></button>
          </div>
        </div>
      `;
    } else if (UI.modal === 'liveCity') {
      layer.innerHTML = `
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <span style="font-size:18px;font-weight:800">🌍 Set Your City for Live Theme</span>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>
          <p style="font-size:12.5px;color:var(--mute);line-height:1.45;margin-bottom:10px">
            Type your city once so <b>Live Theme</b> automatically switches to <b>Rain</b> when it rains outside, <b>Snow</b> when it snows, and matches your local season — with <b>zero GPS permission</b>.
          </p>
          <input id="live-city-inp" class="inp" value="${esc(DB.settings.liveCityName || '')}" placeholder="e.g. Bhubaneswar, Kolkata, Bengaluru, Delhi..." />
          <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:8px">
            ${['Bhubaneswar', 'Kolkata', 'Bengaluru', 'Delhi'].map(c => `
              <button data-action="pick-sample-city" data-city="${c}" class="chip">${c}</button>
            `).join('')}
          </div>
          <div style="display:flex;gap:8px;margin-top:12px">
            <button data-action="skip-live-city" class="btn-ghost" style="flex:1">Skip (Season &amp; Clock only)</button>
            <button data-action="save-live-city" class="btn-pri" style="flex:1.2">Save City</button>
          </div>
        </div>
      `;
    } else if (UI.modal === 'qrBeam') {
      const isShow = UI.qrTab !== 'scan';
      const isLink = UI.qrMode !== 'raw';
      layer.innerHTML = `
        <div class="modal-sheet" style="max-width:460px">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px">
            <span style="font-size:18px;font-weight:800">📷 Phone ↔ Laptop Quick-Beam QR</span>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>

          <div style="display:grid;grid-template-columns:1fr 1fr;gap:6px;background:rgba(0,0,0,.22);padding:4px;border-radius:12px;border:1px solid var(--line);margin-bottom:12px">
            <button data-action="set-qr-tab" data-tab="show" class="${isShow ? 'btn-soft' : 'btn-ghost'}" style="padding:8px 10px;font-size:12.5px;font-weight:700;border:${isShow ? '1px solid var(--acc)' : 'none'}">📱 Show QR for Phone</button>
            <button data-action="set-qr-tab" data-tab="scan" class="${!isShow ? 'btn-soft' : 'btn-ghost'}" style="padding:8px 10px;font-size:12.5px;font-weight:700;border:${!isShow ? '1px solid var(--acc)' : 'none'}">📷 Scan / Paste</button>
          </div>

          ${isShow ? `
            <div style="background:rgba(255,255,255,.02);border:1px solid var(--line);border-radius:16px;padding:14px;display:flex;flex-direction:column;align-items:center;gap:10px">
              <div style="display:flex;gap:6px;flex-wrap:wrap;justify-content:center">
                <button data-action="set-qr-mode" data-mode="link" class="chip ${isLink ? 'on' : ''}" style="font-size:11.5px;padding:4px 11px">✨ 1-Tap Phone Camera Link</button>
                <button data-action="set-qr-mode" data-mode="raw" class="chip ${!isLink ? 'on' : ''}" style="font-size:11.5px;padding:4px 11px">🔒 Raw GTASK1 Code</button>
              </div>

              <div style="background:#FFFFFF;padding:11px;border-radius:15px;box-shadow:0 10px 28px rgba(0,0,0,.35);display:inline-flex">
                <canvas id="web-qr-canvas" width="448" height="448" style="width:212px;height:212px;display:block;border-radius:4px;image-rendering:pixelated"></canvas>
              </div>

              <div style="font-size:12px;color:var(--mute);text-align:center;line-height:1.45">
                ${isLink
                  ? 'Point your <b>Android phone\'s regular Camera / Google Lens</b> at this QR and tap the link to merge straight into <b>GTask Android</b> (or Mobile Web)!'
                  : 'Encodes raw offline <code>GTASK1:...</code> deflated bundle for air-gapped QR scanners &amp; direct paste.'}
              </div>
              <div id="web-qr-stats" style="font-size:11px;font-weight:700;color:var(--ok)">Generating offline QR…</div>
            </div>

            <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:10px">
              <button data-action="copy-quick-beam" class="btn-soft" style="font-weight:700">📋 Copy Sync Code</button>
              <button data-action="download-qr-png" class="btn-ghost" style="font-weight:700">💾 Save QR PNG</button>
            </div>
          ` : `
            <div style="background:rgba(0,0,0,.18);border:1px dashed var(--line);border-radius:15px;padding:14px;display:flex;flex-direction:column;align-items:center;gap:10px;margin-bottom:10px">
              <div style="width:186px;height:186px;border-radius:14px;border:2px solid var(--acc);overflow:hidden;background:#080b12;display:flex;flex-direction:column;align-items:center;justify-content:center;position:relative">
                <video id="qr-scan-video" autoplay playsinline muted style="width:100%;height:100%;object-fit:cover;display:${UI.qrCameraActive ? 'block' : 'none'}"></video>
                ${UI.qrCameraActive ? '' : `<span style="font-size:28px">📱</span><span style="font-size:11.5px;color:var(--mute);margin-top:4px">Hold Phone QR Here</span>`}
              </div>
              <div id="qr-scan-hint" style="font-size:12px;color:var(--mute);text-align:center;line-height:1.4">
                Scan the QR displayed on <b>GTask Android (Settings → Quick-Beam QR)</b> via webcam, or select a QR screenshot:
              </div>
              <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;width:100%">
                <button data-action="toggle-qr-camera" class="btn-pri" style="font-size:12.5px">${UI.qrCameraActive ? '⏹ Stop Camera' : '📷 Start Camera Scan'}</button>
                <button data-action="pick-qr-image" class="btn-soft" style="font-size:12.5px">🖼️ Scan QR Image</button>
              </div>
            </div>

            <textarea id="qr-beam-input" class="textarea" style="min-height:72px" placeholder="Or paste GTASK1:... code, #beam=... link, or .gtask JSON from your Android phone here..."></textarea>
            <div style="display:flex;gap:8px;margin-top:10px">
              <button data-action="close-modal" class="btn-ghost" style="flex:1">Cancel</button>
              <button data-action="import-quick-beam" class="btn-pri" style="flex:2">⚡ Merge Synced Data</button>
            </div>
          `}
        </div>
      `;
      if (isShow) {
        setTimeout(() => paintWebQuickBeamQr(), 0);
      }
    } else if (UI.modal === 'incomingBeam') {
      const deepHref = `gtask://beam?code=${encodeURIComponent(UI.incomingBeamCode || '')}`;
      layer.innerHTML = `
        <div class="modal-sheet" style="max-width:430px">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <span style="font-size:18px;font-weight:800">📲 Quick-Beam Sync Bundle</span>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>
          <p style="font-size:13px;color:var(--mute);line-height:1.45;margin-bottom:10px">
            ${esc(UI.incomingBeamSummary || 'Scanned offline study tasks & focus streak bundle ready to merge.')}
          </p>
          <div style="display:flex;flex-direction:column;gap:8px">
            <a href="${esc(deepHref)}" class="btn-pri" style="text-decoration:none;text-align:center;justify-content:center;padding:11px 14px;font-weight:800">📲 Open &amp; Merge in GTask Android App</a>
            <button data-action="accept-incoming-beam" class="btn-soft" style="padding:10px 14px;font-weight:700">🌐 Merge into This Web Browser Instead</button>
            <button data-action="close-modal" class="btn-ghost" style="padding:8px 14px">Dismiss</button>
          </div>
        </div>
      `;
    } else if (UI.modal === 'confirmClear') {
      layer.innerHTML = `
        <div class="modal-sheet">
          <div style="font-size:19px;font-weight:800">Clear all local data?</div>
          <p style="font-size:14px;color:var(--mute);line-height:1.5">This permanently removes your tasks, plans, focus history, and encrypted API key from this browser.</p>
          <div style="display:flex;gap:8px">
            <button data-action="close-modal" class="btn-ghost" style="flex:1">Cancel</button>
            <button data-action="execute-clear-all" class="btn-pri" style="flex:1;background:#DC2626;color:#FFFFFF">Clear everything</button>
          </div>
        </div>
      `;
    } else if (UI.modal === 'morningRitual') {
      const today = toDayKey();
      const overdue = DB.tasks.filter(t => !t.done && t.dueDay < today);
      const activeBlocks = (DB.routineBlocks || []).filter(b => b.enabled);
      const preview = previewOrApplyRoutineAutoSchedule({
        apply: false,
        includeOverdue: UI.ritualLeftoverMode === 'autofit',
        capPerDayToGoal: true
      });
      const todayPlacements = preview.placements.filter(p => p.dueDay === today);
      const futurePlacements = preview.placements.filter(p => p.dueDay > today);
      const freeHrs = (preview.todayFreeMins / 60).toFixed(1);
      const goalHrs = ((DB.settings.dailyGoalMins || 180) / 60).toFixed(1).replace(/\.0$/, '');

      layer.innerHTML = `
        <div class="modal-sheet" style="max-width:500px;max-height:88vh;overflow-y:auto">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <div>
              <div style="font-size:11px;font-weight:800;letter-spacing:.08em;color:var(--acc)">SMART DAILY SCHEDULER</div>
              <div style="font-size:19px;font-weight:800">☀️ Auto-Schedule Today's Tasks</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>

          <div style="display:flex;flex-direction:column;gap:12px">
            <!-- Step 1: Yesterday's Leftovers -->
            <div style="padding:12px;border-radius:14px;background:var(--bg);border:1px solid var(--line)">
              <div style="font-size:12.5px;font-weight:800;margin-bottom:6px">1. Yesterday's Leftovers (${overdue.length} missed)</div>
              ${overdue.length ? `
                <div style="font-size:12px;color:var(--mute);margin-bottom:8px">Choose how to handle unfinished tasks without overwhelming today:</div>
                <div style="display:flex;gap:6px;flex-wrap:wrap">
                  <button data-action="set-ritual-leftover" data-mode="autofit" class="chip ${UI.ritualLeftoverMode === 'autofit' ? 'on' : ''}" style="font-size:11.5px">⚡ Auto-fit into free slots</button>
                  <button data-action="set-ritual-leftover" data-mode="spread" class="chip ${UI.ritualLeftoverMode === 'spread' ? 'on' : ''}" style="font-size:11.5px">⚖ Spread over 3 days</button>
                  <button data-action="set-ritual-leftover" data-mode="keep" class="chip ${UI.ritualLeftoverMode === 'keep' ? 'on' : ''}" style="font-size:11.5px">Leave untouched</button>
                </div>
              ` : `
                <div style="font-size:12.5px;color:var(--ok);font-weight:700">✓ Clean slate — zero overdue leftovers from yesterday!</div>
              `}
            </div>

            <!-- Step 2: Fixed Life Blocks & Free Capacity -->
            <div style="padding:12px;border-radius:14px;background:var(--bg);border:1px solid var(--line)">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:6px">
                <span style="font-size:12.5px;font-weight:800">2. Today's Life Blocks &amp; Free Capacity</span>
                <button data-action="open-routine-editor" style="font-size:11.5px;font-weight:800;color:var(--acc)">Edit Blocks ›</button>
              </div>
              ${activeBlocks.length ? `
                <div style="display:flex;gap:5px;flex-wrap:wrap;margin-bottom:8px">
                  ${activeBlocks.map(b => `
                    <span class="pill" style="background:var(--card);border:1px solid var(--line);color:var(--ink);font-size:11px;padding:3px 8px">
                      ${b.category === 'sleep' ? '😴' : b.category === 'meal' ? '🍽️' : '🎬'} ${esc(b.title)} · ${fmtClock12(b.startMins)}–${fmtClock12(b.endMins)}
                    </span>
                  `).join('')}
                </div>
              ` : `
                <div style="font-size:12px;color:var(--mute);margin-bottom:8px">
                  No life blocks saved yet. Load the 1-tap preset (Sleep, Meals, Night Writing, 2–4 AM YouTube) so GTask never schedules over your real life:
                  <button data-action="load-routine-preset" class="pill" style="margin-top:6px;background:var(--accSoft);color:var(--acc);padding:4px 10px;font-weight:800">✨ Load Human Routine Preset</button>
                </div>
              `}
              <div style="font-size:12px;color:var(--ok);font-weight:700">
                🕒 ${freeHrs}h free today across ${preview.todayWindows.length} open window${preview.todayWindows.length === 1 ? '' : 's'} (Daily goal: ${goalHrs}h)
              </div>
            </div>

            <!-- Step 3: Suggested Auto-Scheduled Study Load -->
            <div style="padding:12px;border-radius:14px;background:var(--bg);border:1px solid var(--line)">
              <div style="font-size:12.5px;font-weight:800;margin-bottom:6px">3. Suggested Today Study Load (${todayPlacements.length} block${todayPlacements.length === 1 ? '' : 's'} fitted)</div>
              ${todayPlacements.length ? `
                <div style="display:flex;flex-direction:column;gap:6px">
                  ${todayPlacements.slice(0, 6).map(p => `
                    <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;font-size:12.5px;padding:6px 9px;border-radius:9px;background:var(--card);border:1px solid var(--line)">
                      <span style="font-weight:600;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${esc(p.task.title)}</span>
                      <span style="font-weight:800;color:var(--acc);flex-shrink:0;white-space:nowrap">${p.time12} (${p.dur}m)</span>
                    </div>
                  `).join('')}
                  ${futurePlacements.length ? `<div style="font-size:11.5px;color:var(--mute);margin-top:3px">+ ${futurePlacements.length} extra task${futurePlacements.length === 1 ? '' : 's'} cleanly spilled to upcoming days so today stays realistic.</div>` : ''}
                </div>
              ` : `
                <div style="font-size:12px;color:var(--mute)">All today's tasks already fit cleanly or no unscheduled tasks are waiting.</div>
              `}
            </div>

            <div style="display:flex;gap:8px;margin-top:2px">
              <button data-action="dismiss-morning-ritual" class="btn-ghost" style="flex:1">Skip today</button>
              <button data-action="commit-morning-ritual" class="btn-pri" style="flex:1.6">✨ Lock In Today's Plan</button>
            </div>
          </div>
        </div>
      `;
    } else if (UI.modal === 'routineEditor') {
      const blocks = Array.isArray(DB.routineBlocks) ? DB.routineBlocks : [];
      const todayWins = computeFreeStudyWindows(toDayKey(), { respectClockNow: false, fixedTasks: [] });
      layer.innerHTML = `
        <div class="modal-sheet" style="max-width:510px;max-height:88vh;overflow-y:auto">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <div>
              <div style="font-size:18.5px;font-weight:800">🕒 My Daily Routine (Sleep, Meals &amp; Work)</div>
              <div style="font-size:12px;color:var(--mute)">GTask will never schedule study tasks during these hours</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Done</button>
          </div>

          <div style="display:flex;gap:8px;flex-wrap:wrap;margin-bottom:10px">
            <button data-action="load-routine-preset" class="btn-soft" style="flex:1;font-size:12px;padding:8px 11px">✨ Load Creator/Student Preset</button>
            <button data-action="auto-fit-routine-now" class="btn-pri" style="flex:1;font-size:12px;padding:8px 11px">⚡ Auto-Fit Free Slots Now</button>
          </div>

          <div style="font-size:11.5px;color:var(--ok);font-weight:700;margin-bottom:8px">
            Daily Free Study Windows: ${todayWins.length ? todayWins.map(w => `${fmtClock12(w.startMins)}–${fmtClock12(w.endMins)}`).join(' · ') : 'None (adjust blocks below)'}
          </div>

          <div style="display:flex;flex-direction:column;gap:7px;margin-bottom:12px">
            ${blocks.length ? blocks.map(b => `
              <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;padding:9px 11px;border-radius:12px;background:var(--bg);border:1px solid var(--line)">
                <div style="min-width:0;flex:1">
                  <div style="font-size:13.5px;font-weight:700">${b.category === 'sleep' ? '😴' : b.category === 'meal' ? '🍽️' : b.category === 'break' ? '🌿' : '🎬'} ${esc(b.title)}</div>
                  <div style="font-size:11.5px;color:var(--mute)">${fmtClock12(b.startMins)} – ${fmtClock12(b.endMins)} · ${esc(formatDaysMaskLabel(b.daysMask))}</div>
                </div>
                <span data-action="toggle-routine-block" data-id="${b.id}" class="switch ${b.enabled ? 'on' : ''}"></span>
                <button data-action="delete-routine-block" data-id="${b.id}" class="icon-btn" style="width:28px;height:28px;font-size:12px" aria-label="Remove block">✕</button>
              </div>
            `).join('') : `
              <div style="padding:16px 10px;text-align:center;color:var(--mute);font-size:12.5px;border:1px dashed var(--line);border-radius:12px">
                No fixed life blocks saved yet. Click <b>Load Creator/Student Preset</b> above or add your custom block below.
              </div>
            `}
          </div>

          <div style="padding:12px;border-radius:14px;background:var(--bg);border:1px solid var(--line);display:flex;flex-direction:column;gap:8px">
            <div style="font-size:12px;font-weight:800;color:var(--mute)">ADD FIXED LIFE BLOCK</div>
            <div class="form-grid-2">
              <input id="rb-title" class="inp" placeholder="e.g. Lunch, Gym, Editing" />
              <select id="rb-cat" class="inp">
                <option value="meal">🍽️ Meal</option>
                <option value="sleep">😴 Sleep</option>
                <option value="work">🎬 Work / Creator</option>
                <option value="break">🌿 Break / Chores</option>
              </select>
            </div>
            <div class="form-grid-2">
              <div>
                <label style="font-size:11px;color:var(--mute)">Start time</label>
                <input type="time" id="rb-start" class="inp" value="13:00" style="margin-top:2px" />
              </div>
              <div>
                <label style="font-size:11px;color:var(--mute)">End time</label>
                <input type="time" id="rb-end" class="inp" value="15:00" style="margin-top:2px" />
              </div>
            </div>
            <div style="display:flex;gap:8px;align-items:center">
              <select id="rb-days" class="inp" style="flex:1">
                <option value="127">Every day (Mon–Sun)</option>
                <option value="31">Weekdays (Mon–Fri)</option>
                <option value="63">Mon–Sat</option>
                <option value="96">Weekends (Sat–Sun)</option>
              </select>
              <button data-action="add-routine-block" class="btn-pri" style="white-space:nowrap">+ Save Block</button>
            </div>
          </div>
        </div>
      `;
    } else if (UI.modal === 'postFocus' && UI.postFocus) {
      const pf = UI.postFocus;
      layer.innerHTML = `
        <div class="modal-sheet" style="max-width:460px">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px">
            <div>
              <div style="font-size:11px;font-weight:800;letter-spacing:.08em;color:var(--ok)">SESSION SAVED · ${esc(fmtDur(pf.secs).toUpperCase())}</div>
              <div style="font-size:18.5px;font-weight:800">📝 Quick Focus Reflection</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Skip</button>
          </div>
          <div style="font-size:12.5px;color:var(--mute);margin-bottom:10px">
            <b>${esc(pf.title)}</b> (${esc(pf.subject)})${pf.distractions ? ` · ⚡ ${pf.distractions} distraction${pf.distractions === 1 ? '' : 's'} logged` : ' · ✦ Zero distractions'}
          </div>
          <div style="display:flex;flex-direction:column;gap:10px">
            <div>
              <label style="font-size:12px;font-weight:700;color:var(--ink)">What did you cover?</label>
              <textarea id="pf-note" class="textarea" style="min-height:64px;margin-top:4px" placeholder="e.g. Finished Lecture 15 + dry-ran 3 sliding window problems"></textarea>
            </div>
            <div>
              <label style="font-size:12px;font-weight:700;color:var(--ink)">Any doubts to revisit later? <span style="font-weight:400;color:var(--mute)">(goes to Doubts Inbox, one per line)</span></label>
              <textarea id="pf-doubts" class="textarea" style="min-height:64px;margin-top:4px" placeholder="e.g. Why does negative edge break Dijkstra?"></textarea>
            </div>
            <div style="display:flex;gap:8px;margin-top:2px">
              <button data-action="close-modal" class="btn-ghost" style="flex:1">Skip</button>
              <button data-action="save-post-focus" class="btn-pri" style="flex:1.6">Save Notes &amp; Doubts</button>
            </div>
          </div>
        </div>
      `;
    } else if (UI.modal === 'quickActions') {
      const sh = computeStreakShieldStatus();
      const openDoubts = (DB.doubts || []).filter(d => !d.resolved).length;
      const items = [
        { id: 'focus', icon: '🎯', title: 'Start Focus Session', sub: 'Open Focus Dial, Ambient/YouTube Music Island & Distraction Log' },
        { id: 'add', icon: '➕', title: 'Add New Task', sub: 'Schedule a timestamped task or alarm for today' },
        { id: 'ritual', icon: '☀️', title: '2-Min Morning Planning Ritual', sub: 'Handle carryovers & fit study blocks around your daily routine' },
        { id: 'routine', icon: '🕒', title: 'Routine Life Blocks & Auto-Fit', sub: 'Edit Sleep, Meals, Writing & Editing windows + 1-tap slot fit' },
        { id: 'doubts', icon: '❓', title: `Doubts Inbox${openDoubts ? ` (${openDoubts} open)` : ''}`, sub: 'Review parked study questions or turn one into a 25m task' },
        { id: 'qr', icon: '📷', title: 'Quick-Beam Offline QR Sync', sub: 'Beam tasks, plans & streaks between Phone and Laptop offline' },
        { id: 'buddy', icon: '🤝', title: `Study Buddy QR (${(DB.buddies || []).length})`, sub: 'Swap streak, crest & weekly hours with friends offline (zero tasks shared)' },
        { id: 'story', icon: '📸', title: 'Day X of Course Story Card (9:16)', sub: 'Export a crisp 1080×1920 vertical progress card for Instagram/WhatsApp' },
        { id: 'pdf', icon: '📄', title: 'Export Study Accountability Report (PDF)', sub: 'Download multi-section vector PDF summary for mentors or parents' },
        { id: 'shields', icon: '🛡️', title: `Streak Freeze Shields (${sh.available}/${sh.maxHeld})`, sub: 'Check shield progress, auto-protect slips, or export collector pass' },
        { id: 'tour', icon: '✨', title: '30-Sec Interactive Feature Tour', sub: 'Walk through Focus, Course Forecasting, Routine Auto-Fit & Sync' }
      ];
      layer.innerHTML = `
        <div class="modal-sheet" style="max-width:480px">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:10px">
            <div>
              <div style="font-size:11px;font-weight:800;letter-spacing:.08em;color:var(--acc)">QUICK LAUNCHER · CTRL+K</div>
              <div style="font-size:18.5px;font-weight:800">⚡ Jump anywhere in 1 tap</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>
          <div style="display:flex;flex-direction:column;gap:7px">
            ${items.map(it => `
              <button data-action="qa-run" data-qa="${it.id}" style="width:100%;text-align:left;padding:10px 12px;border-radius:13px;background:var(--bg);border:1px solid var(--line);display:flex;align-items:center;gap:11px">
                <span style="font-size:19px;width:34px;height:34px;border-radius:10px;background:var(--accSoft);display:flex;align-items:center;justify-content:center;flex-shrink:0">${it.icon}</span>
                <span style="min-width:0;flex:1">
                  <span style="display:block;font-size:13.5px;font-weight:800;color:var(--ink)">${esc(it.title)}</span>
                  <span style="display:block;font-size:11.5px;color:var(--mute);margin-top:1px">${esc(it.sub)}</span>
                </span>
                <span style="color:var(--mute);font-weight:800">›</span>
              </button>
            `).join('')}
          </div>
          <div style="margin-top:10px;font-size:11.5px;color:var(--mute);text-align:center">
            Tip: Installed PWA &amp; Android home-screen icons also support long-press shortcuts · Press <b>Ctrl+Z</b> to undo bulk edits
          </div>
        </div>
      `;
    } else if (UI.modal === 'onboardingTour') {
      const step = Math.max(0, Math.min(2, UI.tourStep || 0));
      const slides = [
        {
          tag: 'STEP 1 OF 3 · DEEP FOCUS & FLOW',
          icon: '🎯',
          title: 'Flip to Focus, Music Island & Doubts Inbox',
          desc: 'Start any study block in the distraction-free Focus Dial. Flip face-down on Android (or hit Spacebar on Web) to start the clock automatically.',
          bullets: [
            '🎵 Built-in draggable Dynamic Music Island (Ambient soundscapes + YouTube)',
            '⚡ 1-tap "Got distracted" logger tracks your Focus Purity & worst hours',
            '📝 Post-Focus reflection parks tough questions straight into your Doubts Inbox'
          ]
        },
        {
          tag: 'STEP 2 OF 3 · SMART COURSE & HUMAN SCHEDULING',
          icon: '☀️',
          title: 'Course Expiry Forecast & Routine Auto-Fit',
          desc: 'Import any Markdown/.docx syllabus or course plan and pin its expiry deadline — GTask forecasts your exact finish date and daily lecture pace.',
          bullets: [
            '🕒 Save fixed Life Blocks (Sleep, Meals, Night Writing, YouTube Editing) once',
            '☀️ 2-Minute Morning Ritual places study blocks strictly into your real free windows',
            '🧠 Smart Habit Nudge reminds you 5m before your usual focus time & stays silent in Quiet Hours'
          ]
        },
        {
          tag: 'STEP 3 OF 3 · OFFLINE PRIVACY, SHIELDS & WIDGETS',
          icon: '🛡️',
          title: '100% Local-First, QR Sync & Streak Shields',
          desc: 'Zero accounts, zero cloud servers, zero tracking. Everything lives privately on your device with instant Undo on every bulk or delete action.',
          bullets: [
            '📷 Quick-Beam QR Sync transfers plans, tasks & streaks between Phone ↔ Laptop offline',
            '🛡️ Earn 1 Streak Freeze Shield every 7 active days to protect 1-day real-life slips',
            '⚡ Press Ctrl+K (or long-press the app icon) anytime for instant Quick Actions'
          ]
        }
      ];
      const cur = slides[step];
      layer.innerHTML = `
        <div class="modal-sheet" style="max-width:490px">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:10px">
            <span class="pill" style="background:var(--accSoft);color:var(--acc);font-size:11px;font-weight:800">${esc(cur.tag)}</span>
            <button data-action="finish-onboarding-tour" class="btn-ghost" style="padding:5px 11px;font-size:12px">Skip tour</button>
          </div>
          <div style="padding:16px;border-radius:16px;background:var(--bg);border:1px solid var(--line)">
            <div style="width:48px;height:48px;border-radius:15px;background:var(--accSoft);display:flex;align-items:center;justify-content:center;font-size:24px;margin-bottom:10px">${cur.icon}</div>
            <div style="font-size:19px;font-weight:900;line-height:1.25">${esc(cur.title)}</div>
            <div style="font-size:13px;color:var(--mute);margin-top:6px;line-height:1.45">${esc(cur.desc)}</div>
            <div style="display:flex;flex-direction:column;gap:8px;margin-top:12px;padding-top:12px;border-top:1px solid var(--line)">
              ${cur.bullets.map(b => `<div style="font-size:12.5px;font-weight:600;line-height:1.4">${esc(b)}</div>`).join('')}
            </div>
          </div>
          <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;margin-top:14px">
            <div style="display:flex;gap:6px;align-items:center">
              ${[0, 1, 2].map(i => `<button data-action="tour-step" data-step="${i}" aria-label="Slide ${i + 1}" style="height:8px;width:${i === step ? '24px' : '8px'};border-radius:999px;background:${i === step ? 'var(--acc)' : 'var(--line)'};transition:all .2s"></button>`).join('')}
            </div>
            <div style="display:flex;gap:8px">
              ${step > 0 ? `<button data-action="tour-step" data-step="${step - 1}" class="btn-ghost" style="padding:8px 14px">Back</button>` : ''}
              ${step < 2
                ? `<button data-action="tour-step" data-step="${step + 1}" class="btn-pri" style="padding:8px 16px">Next →</button>`
                : `<button data-action="finish-onboarding-tour" class="btn-pri" style="padding:8px 16px">Start Using GTask ✨</button>`}
            </div>
          </div>
        </div>
      `;
    } else if (UI.modal === 'studyBuddy') {
      const isShow = UI.buddyTab !== 'scan';
      const isLink = UI.buddyMode !== 'raw';
      const me = buildMyBuddySnapshot();
      layer.innerHTML = `
        <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="Study Buddy Offline QR" style="max-width:470px;max-height:88vh;overflow-y:auto">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <div>
              <div style="font-size:11px;font-weight:800;letter-spacing:.08em;color:var(--acc)">ZERO-SERVER ACCOUNTABILITY</div>
              <div style="font-size:18.5px;font-weight:800">🤝 Study Buddy via QR</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>

          <div style="padding:10px 12px;border-radius:13px;background:var(--bg);border:1px solid var(--line);margin-bottom:10px;display:flex;flex-direction:column;gap:8px">
            <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
              <input id="buddy-nick-inp" class="inp" maxlength="28" value="${esc(DB.settings.buddyNickname || '')}" placeholder="Your display nickname (e.g. Bibhas)" style="flex:1;min-width:150px;padding:8px 11px" />
              <button data-action="save-buddy-profile" class="btn-soft" style="padding:8px 12px;font-size:12px;font-weight:700">Update Card</button>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px">
              <span style="font-size:12px;color:var(--mute)">Include active course/subject name (<b>${esc(me.sb || 'Hidden')}</b>)</span>
              <button data-action="toggle-buddy-share-subj" role="switch" aria-checked="${DB.settings.buddyShareSubject !== false ? 'true' : 'false'}" class="switch ${DB.settings.buddyShareSubject !== false ? 'on' : ''}" aria-label="Toggle sharing active subject"></button>
            </div>
            <div style="font-size:11px;color:var(--ok);font-weight:700">🔒 Shares ONLY nickname, ${me.st}d streak, ${esc(me.cr)} crest &amp; study hours — zero tasks, notes, or doubts.</div>
          </div>

          <div style="display:grid;grid-template-columns:1fr 1fr;gap:6px;background:rgba(0,0,0,.18);padding:4px;border-radius:12px;border:1px solid var(--line);margin-bottom:10px">
            <button data-action="set-buddy-tab" data-tab="show" class="${isShow ? 'btn-soft' : 'btn-ghost'}" style="padding:8px 10px;font-size:12.5px;font-weight:700;border:${isShow ? '1px solid var(--acc)' : 'none'}">🪪 My Buddy QR</button>
            <button data-action="set-buddy-tab" data-tab="scan" class="${!isShow ? 'btn-soft' : 'btn-ghost'}" style="padding:8px 10px;font-size:12.5px;font-weight:700;border:${!isShow ? '1px solid var(--acc)' : 'none'}">📷 Scan Friend's QR</button>
          </div>

          ${isShow ? `
            <div style="background:rgba(255,255,255,.02);border:1px solid var(--line);border-radius:16px;padding:13px;display:flex;flex-direction:column;align-items:center;gap:9px">
              <div style="display:flex;gap:6px;flex-wrap:wrap;justify-content:center">
                <button data-action="set-buddy-mode" data-mode="link" class="chip ${isLink ? 'on' : ''}" style="font-size:11.5px;padding:4px 11px">✨ 1-Tap Phone Camera Link</button>
                <button data-action="set-buddy-mode" data-mode="raw" class="chip ${!isLink ? 'on' : ''}" style="font-size:11.5px;padding:4px 11px">🔒 Raw GBUDDY1 Code</button>
              </div>
              <div style="background:#FFFFFF;padding:11px;border-radius:15px;box-shadow:0 10px 28px rgba(0,0,0,.35);display:inline-flex">
                <canvas id="web-buddy-qr-canvas" width="448" height="448" style="width:206px;height:206px;display:block;border-radius:4px;image-rendering:pixelated"></canvas>
              </div>
              <div id="web-buddy-qr-stats" style="font-size:11px;font-weight:700;color:var(--ok);text-align:center">Generating Study Buddy QR…</div>
            </div>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:10px">
              <button data-action="copy-buddy-code" class="btn-soft" style="font-weight:700">📋 Copy Buddy Link</button>
              <button data-action="download-buddy-qr-png" class="btn-ghost" style="font-weight:700">💾 Save QR PNG</button>
            </div>
          ` : `
            <div style="background:rgba(0,0,0,.16);border:1px dashed var(--line);border-radius:15px;padding:12px;display:flex;flex-direction:column;align-items:center;gap:9px;margin-bottom:10px">
              <div style="width:176px;height:176px;border-radius:14px;border:2px solid var(--acc);overflow:hidden;background:#080b12;display:flex;flex-direction:column;align-items:center;justify-content:center">
                <video id="qr-scan-video" autoplay playsinline muted style="width:100%;height:100%;object-fit:cover;display:${UI.qrCameraActive ? 'block' : 'none'}"></video>
                ${UI.qrCameraActive ? '' : `<span style="font-size:28px">🤝</span><span style="font-size:11.5px;color:var(--mute);margin-top:4px">Hold Friend's QR Here</span>`}
              </div>
              <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;width:100%">
                <button data-action="toggle-qr-camera" class="btn-pri" style="font-size:12.5px">${UI.qrCameraActive ? '⏹ Stop Camera' : '📷 Start Camera'}</button>
                <button data-action="pick-qr-image" class="btn-soft" style="font-size:12.5px">🖼️ Scan QR Image</button>
              </div>
            </div>
            <textarea id="buddy-code-input" class="textarea" style="min-height:68px" placeholder="Or paste friend's GBUDDY1:... code or #buddy=... link here..."></textarea>
            <div style="display:flex;gap:8px;margin-top:10px">
              <button data-action="close-modal" class="btn-ghost" style="flex:1">Cancel</button>
              <button data-action="import-buddy-code" class="btn-pri" style="flex:2">🤝 Add / Update Study Buddy</button>
            </div>
          `}
        </div>
      `;
      if (isShow) setTimeout(() => paintWebBuddyQr(), 0);
    } else if (UI.modal === 'incomingBuddy' && UI.incomingBuddyPreview) {
      const b = UI.incomingBuddyPreview;
      const deepHref = `gtask://buddy?code=${encodeURIComponent(UI.incomingBuddyCode || '')}`;
      const fmtH = m => m >= 60 ? `${(m / 60).toFixed(1).replace(/\.0$/, '')}h` : `${m}m`;
      layer.innerHTML = `
        <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="Incoming Study Buddy Card" style="max-width:430px">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <span style="font-size:18px;font-weight:800">🤝 Study Buddy Card</span>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>
          <div style="padding:13px;border-radius:14px;background:var(--bg);border:1px solid var(--acc);margin-bottom:12px">
            <div style="font-size:16.5px;font-weight:900">${esc(b.name)}</div>
            <div style="font-size:12.5px;color:var(--acc);font-weight:700;margin-top:3px">🔥 ${b.streakDays}-day streak (Best ${b.bestStreak}d) · ✦ ${esc(b.crest)}</div>
            <div style="font-size:12px;color:var(--mute);margin-top:4px">7-day focus: <b>${fmtH(b.weekMins)}</b> · Today: <b>${fmtH(b.todayMins)}</b> · ${b.purityPct}% Pure${b.subject ? ` · ${esc(b.subject)}` : ''}</div>
          </div>
          <div style="display:flex;flex-direction:column;gap:8px">
            <a href="${esc(deepHref)}" class="btn-pri" style="text-decoration:none;text-align:center;justify-content:center;padding:11px 14px;font-weight:800">📲 Add Buddy in GTask Android App</a>
            <button data-action="accept-incoming-buddy" class="btn-soft" style="padding:10px 14px;font-weight:700">🌐 Add Study Buddy in This Browser</button>
            <button data-action="close-modal" class="btn-ghost" style="padding:8px 14px">Dismiss</button>
          </div>
        </div>
      `;
    } else if (UI.modal === 'storyCard') {
      const sd = UI.storyDraft;
      const cap = `Day ${sd.dayNum} of ${sd.courseTitle}${sd.milestoneLine ? ` — ${sd.milestoneLine}` : ''}. Tracked 100% offline on GTask! #GTask #100DaysOfCode #StudyWithMe`;
      layer.innerHTML = `
        <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="9:16 Progress Story Card" style="max-width:490px;max-height:90vh;overflow-y:auto">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <div>
              <div style="font-size:11px;font-weight:800;letter-spacing:.08em;color:var(--acc)">1080×1920 · 9:16 STORY CARD</div>
              <div style="font-size:18.5px;font-weight:800">📸 “Day X of Course” Progress Card</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>

          <div style="display:flex;justify-content:center;margin-bottom:10px">
            <canvas id="story-preview-canvas" width="1080" height="1920" style="width:189px;height:336px;border-radius:16px;border:1px solid var(--line);box-shadow:0 12px 30px rgba(0,0,0,.36)"></canvas>
          </div>

          <div style="display:flex;flex-direction:column;gap:8px">
            <div class="form-grid-2">
              <div>
                <label style="font-size:11.5px;font-weight:700;color:var(--mute)">DAY NUMBER</label>
                <input type="number" id="story-day-inp" class="inp" min="1" max="9999" value="${sd.dayNum}" style="margin-top:3px;padding:8px 10px" />
              </div>
              <div>
                <label style="font-size:11.5px;font-weight:700;color:var(--mute)">COURSE / SUBJECT</label>
                <input id="story-course-inp" class="inp" maxlength="44" value="${esc(sd.courseTitle)}" placeholder="e.g. Sigma 5.0 DSA" style="margin-top:3px;padding:8px 10px" />
              </div>
            </div>
            <div>
              <label style="font-size:11.5px;font-weight:700;color:var(--mute)">TODAY'S MILESTONE / HIGHLIGHT</label>
              <input id="story-mile-inp" class="inp" maxlength="72" value="${esc(sd.milestoneLine)}" placeholder="e.g. Finished Graphs & Dijkstra + 3h Pure Flow" style="margin-top:3px;padding:8px 10px" />
            </div>
            <div style="display:flex;gap:6px;flex-wrap:wrap">
              ${[['0', '✨ Theme Glow'], ['1', '🖤 Obsidian Gold'], ['2', '🌌 Aurora Night']].map(([v, lbl]) => `
                <button data-action="set-story-vibe" data-vibe="${v}" class="chip ${String(sd.vibe) === v ? 'on' : ''}" style="flex:1;text-align:center;font-size:12px">${lbl}</button>
              `).join('')}
            </div>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:4px">
              <button data-action="share-story-png" data-caption="${esc(cap)}" class="btn-pri">📤 Share 9:16 Story</button>
              <button data-action="download-story-png" class="btn-soft">💾 Save 1080×1920 PNG</button>
            </div>
            <button data-action="copy-share-caption" data-caption="${esc(cap)}" class="btn-ghost" style="width:100%;font-size:12px">📋 Copy Story Caption</button>
          </div>
        </div>
      `;
      setTimeout(() => paintStoryCardPreview(), 0);
    } else if (UI.modal === 'diagnostics') {
      const logs = getLocalDiagnostics();
      const reportMd = buildBugReportMarkdown();
      layer.innerHTML = `
        <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="Local Diagnostics and Bug Report" style="max-width:510px;max-height:88vh;overflow-y:auto">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
            <div>
              <div style="font-size:11px;font-weight:800;letter-spacing:.08em;color:var(--ok)">ZERO TELEMETRY · 100% LOCAL RING BUFFER</div>
              <div style="font-size:18.5px;font-weight:800">🩺 Local Diagnostics &amp; Report a Bug</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>

          <div style="font-size:12.5px;color:var(--mute);line-height:1.45;margin-bottom:10px">
            GTask never sends background crash reports or analytics. Up to 40 sanitized runtime events are kept strictly on your device so you can inspect them or attach them when reporting a bug.
          </div>

          <div style="max-height:185px;overflow-y:auto;padding:10px;border-radius:12px;background:var(--bg);border:1px solid var(--line);font-family:ui-monospace,Consolas,monospace;font-size:11.5px;margin-bottom:10px">
            ${logs.length ? logs.map(l => `
              <div style="padding:6px 0;border-bottom:1px solid var(--line);overflow-wrap:anywhere">
                <div style="font-weight:800;color:var(--acc)">[${esc(l.iso)}] ${esc(l.kind.toUpperCase())}${l.src ? ' · ' + esc(l.src) : ''}</div>
                <div style="color:var(--ink);margin-top:2px">${esc(l.msg)}</div>
              </div>
            `).join('') : `<div style="color:var(--ok);font-weight:700;padding:10px 4px">✓ Zero runtime errors recorded on this device!</div>`}
          </div>

          <div style="display:flex;gap:8px;flex-wrap:wrap">
            <button data-action="copy-bug-report" class="btn-pri" style="flex:1">📋 Copy Sanitized Bug Report</button>
            <a href="${esc(buildGitHubBugIssueUrl(reportMd))}" target="_blank" rel="noopener noreferrer" class="btn-soft" style="flex:1;justify-content:center;text-decoration:none">🐞 Open GitHub Issue ↗</a>
          </div>
          ${logs.length ? `<button data-action="clear-diagnostics" class="btn-ghost" style="width:100%;margin-top:8px;color:var(--warn);font-size:12px">Clear Local Error Log (${logs.length})</button>` : ''}
        </div>
      `;
    } else if (UI.modal === 'featureGuide') {
      const gTab = ['today', 'plans', 'focus', 'stats', 'streak', 'sync'].includes(UI.guideTab) ? UI.guideTab : 'today';
      const sections = {
        today: {
          title: 'Today Tab — Your Daily Checklist',
          intro: 'Everything you need to study today, without clutter.',
          rows: [
            ['+ Add Task', 'Create a one-off or repeating task with an optional time and alarm chime.', 'add'],
            ['☀️ Auto-Schedule Day', 'Automatically places your unscheduled tasks into free hours around your sleep, meals & work.', 'ritual'],
            ['🕒 My Daily Routine', 'Set your fixed sleep, meal, writing, or YouTube hours once so GTask never books over them.', 'routine'],
            ['▶ Focus (on any task)', 'Opens the distraction-free study timer pre-loaded with that exact task.', 'focus'],
            ['↻ Revise (on completed tasks)', 'Schedules two quick 15-minute revision tasks 3 days and 7 days later so you don’t forget.', null]
          ]
        },
        plans: {
          title: 'Courses & Plans — Turn Syllabi into Daily Tasks',
          intro: 'Have a long course (like DSA, Web Dev, or exam syllabus)? Import it here instead of typing 100 tasks manually.',
          rows: [
            ['+ New Plan', 'Upload a .docx/.md/.txt syllabus, paste a list of topics, or type your own outline.', 'newPlan'],
            ['🎓 Video Lecture Tracker', 'Enter watched vs. total lectures inside a course to see if you will finish before course access expires.', null],
            ['Fell Behind? Catch Up', 'Push unfinished tasks forward by 1 day, or spread missed tasks evenly over the next 3 days.', null]
          ]
        },
        focus: {
          title: 'Focus Timer — Study Clock, Music & Doubts',
          intro: 'A calm count-up timer (no stressful countdown!) paired with background music and a scratchpad for questions.',
          rows: [
            ['▶ Start Focus Timer', 'Counts up while you study. On Android, flip your phone face-down to start; on laptop, press Space.', 'focus'],
            ['🎵 Study Music', 'Play offline Rain / Brown Noise / Lo-Fi or paste a YouTube link into a draggable mini-player.', 'focusMusic'],
            ['❓ Saved Doubts', 'Jot down tricky questions during study so you don’t get sidetracked on Google, then clear them later.', 'doubts'],
            ['⚡ Got Distracted', 'Inside the live timer, tap once if your mind wanders so Progress can show your most distracting hours.', null]
          ]
        },
        stats: {
          title: 'Progress — Study Hours, Charts & Reports',
          intro: 'See how consistently you are studying and export clean visuals or printable PDFs.',
          rows: [
            ['📸 Daily Story Image (9:16)', 'Creates a "Day X of Course" vertical image ready for WhatsApp or Instagram Stories.', 'story'],
            ['🖼️ Weekly Summary Card', 'Downloads a single image summarizing your last 7 days of study hours and streak.', 'wrapped'],
            ['📄 30-Day Printable Report (PDF)', 'Generates a clean multi-section A4 PDF report for yourself, parents, or mentors.', 'pdf'],
            ['+ Log Past Study', 'Studied away from your device? Add those minutes manually so your stats stay accurate.', 'logTime']
          ]
        },
        streak: {
          title: 'Streaks, Badges & Friends',
          intro: 'Stay consistent without losing everything over one busy day.',
          rows: [
            ['🛡️ Streak Protection Shields', 'You earn 1 free shield every 7 days you study. If you miss 1 day, a shield automatically saves your streak.', 'shields'],
            ['🤝 Compare Streaks with Friends', 'Scan a friend’s QR code to compare streaks and weekly hours. Your personal tasks & notes are NEVER shared.', 'buddy'],
            ['🏆 Unlockable Logos & Themes', 'Hitting 7, 14, 30, 60, 100, 180 & 365 days unlocks exclusive app icons and themes.', 'shields']
          ]
        },
        sync: {
          title: 'Sync Devices, Themes & Privacy',
          intro: 'GTask has zero cloud servers or accounts — your data lives privately on your devices.',
          rows: [
            ['📱 ↔ 💻 Sync My Phone & Laptop', 'Moves YOUR tasks, courses & streaks between your phone and laptop via QR code or a .gtask backup file.', 'qr'],
            ['🎨 21 Themes & Text Size', 'Switch between Live Weather Theme, OLED Black, Warm Paper, or bigger 115%/130% text in Settings.', 'settingsApp'],
            ['↩️ 5-Second Undo (Ctrl+Z)', 'Accidentally deleted or shifted tasks? Tap Undo on the popup message (or press Ctrl+Z) within 5.5 seconds.', null]
          ]
        }
      };
      const cur = sections[gTab];
      layer.innerHTML = `
        <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="How GTask Works Guide" style="max-width:540px;max-height:88vh;overflow-y:auto">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:10px">
            <div>
              <div style="font-size:11px;font-weight:800;letter-spacing:.08em;color:var(--acc)">PLAIN-ENGLISH GUIDE</div>
              <div style="font-size:19px;font-weight:800">❓ What Does What in GTask</div>
            </div>
            <button data-action="close-modal" class="btn-ghost" style="padding:5px 11px;font-size:12px">Close</button>
          </div>

          <div class="seg-tabs" style="margin-bottom:12px">
            ${[['today', 'Today'], ['plans', 'Plans'], ['focus', 'Focus'], ['stats', 'Progress'], ['streak', 'Streaks'], ['sync', 'Sync']].map(([k, lbl]) => `
              <button data-action="set-guide-tab" data-guide="${k}" class="seg-btn ${gTab === k ? 'on' : ''}">${lbl}</button>
            `).join('')}
          </div>

          <div style="padding:13px 14px;border-radius:15px;background:var(--bg);border:1px solid var(--line);margin-bottom:10px">
            <div style="font-size:15.5px;font-weight:800">${esc(cur.title)}</div>
            <div style="font-size:12.5px;color:var(--mute);margin-top:3px">${esc(cur.intro)}</div>
            <div style="display:flex;flex-direction:column;gap:9px;margin-top:12px">
              ${cur.rows.map(([name, desc, act]) => `
                <div style="padding:10px 12px;border-radius:12px;background:var(--card);border:1px solid var(--line);display:flex;justify-content:space-between;align-items:center;gap:10px">
                  <div style="min-width:0;flex:1">
                    <div style="font-size:13.5px;font-weight:800;color:var(--ink)">${esc(name)}</div>
                    <div style="font-size:12px;color:var(--mute);margin-top:2px;line-height:1.4">${esc(desc)}</div>
                  </div>
                  ${act ? `<button data-action="guide-jump" data-jump="${act}" class="pill" style="background:var(--accSoft);color:var(--acc);padding:6px 11px;font-size:11.5px;font-weight:800;flex-shrink:0">Open ›</button>` : ''}
                </div>
              `).join('')}
            </div>
          </div>

          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap">
            <span style="font-size:11.5px;color:var(--mute)">Tip: Tap <b>? Guide</b> on any screen to open help for that tab.</span>
            <button data-action="close-modal" class="btn-pri" style="padding:8px 16px;font-size:13px">Got it!</button>
          </div>
        </div>
      `;
    }
  }

  function renderAlarmOverlay() {
    const layer = $('alarm-layer');
    if (!layer) return;
    if (!UI.ringingTask) {
      layer.classList.add('hidden');
      layer.innerHTML = '';
      return;
    }
    layer.classList.remove('hidden');
    const rt = UI.ringingTask;
    layer.innerHTML = `
      <div style="font-size:12px;font-weight:800;letter-spacing:.2em;color:#F59E0B">GTASK ALARM</div>
      <div style="max-width:460px">
        <div style="font-size:32px;font-weight:900">${esc(rt.title)}</div>
        ${rt.notes ? `<div style="font-size:15px;color:#CBD5E1;margin-top:10px">${esc(rt.notes)}</div>` : ''}
      </div>
      <div style="width:100%;max-width:360px;display:flex;flex-direction:column;gap:10px">
        ${rt.id ? `<button data-action="alarm-start-focus" data-id="${rt.id}" class="btn-pri" style="width:100%;padding:15px;background:#6366F1">Start Focus Now</button>` : ''}
        <button data-action="dismiss-alarm" class="btn-ghost" style="width:100%;padding:14px;background:#27272A;color:#FFFFFF;border-color:#3F3F46">Dismiss Alarm</button>
      </div>
    `;
  }

  /* ==================== MASTER RENDER ==================== */
  function render() {
    applyThemeVars();
    const streakDays = computeCurrentStreak();
    const bestStreak = computeBestStreak();

    const sidebar = $('sidebar');
    if (sidebar) sidebar.innerHTML = renderSidebar(streakDays);

    const main = $('main-view');
    if (main) {
      if (UI.sub === 'taskDetail') main.innerHTML = renderTaskDetailView();
      else if (UI.sub === 'planDetail') main.innerHTML = renderPlanDetailView();
      else if (UI.sub === 'newPlan') main.innerHTML = renderNewPlanWizard();
      else if (UI.sub === 'dayBreakdown') main.innerHTML = renderDayBreakdownView();
      else if (UI.sub === 'streak') main.innerHTML = renderStreakView(streakDays);
      else if (UI.sub === 'settings') main.innerHTML = renderSettingsView();
      else if (UI.tab === 'today') main.innerHTML = renderTodayView(streakDays);
      else if (UI.tab === 'plans') main.innerHTML = renderPlansView();
      else if (UI.tab === 'focus') main.innerHTML = renderFocusSetupView();
      else main.innerHTML = renderStatsView(streakDays, bestStreak);
    }

    const mob = $('mobile-tabbar');
    if (mob) {
      mob.style.display = UI.sub ? 'none' : '';
      mob.innerHTML = [['today', 'Today'], ['plans', 'Plans'], ['focus', 'Focus'], ['stats', 'Progress']].map(([k, lbl]) => {
        const active = !UI.sub && UI.tab === k;
        return `
          <button data-action="nav-tab" data-tab="${k}" style="flex:1;display:flex;flex-direction:column;align-items:center;gap:3px;padding:6px 0;font-size:11.5px;font-weight:${active ? '700' : '500'};color:${active ? 'var(--acc)' : 'var(--mute)'}">
            ${IC[k]}<span>${lbl}</span>
          </button>
        `;
      }).join('');
    }

    renderFocusOverlayOnly();
    renderModalLayer(streakDays);
    renderAlarmOverlay();
    renderNotifPopover();
    renderMusicIsland();
    syncChristmasCanvas();
    bindSwipeGestures();
  }

  /* ==================== SWIPE / DRAG GESTURES ==================== */
  function bindSwipeGestures() {
    const passFront = $('pass-front-card');
    if (passFront) {
      passFront.onpointerdown = e => {
        const startX = e.clientX;
        let dx = 0;
        passFront.style.transition = 'none';
        try { passFront.setPointerCapture(e.pointerId); } catch {}
        const move = ev => {
          dx = ev.clientX - startX;
          passFront.style.transform = `translateX(${dx}px) rotate(${(dx * 0.045).toFixed(2)}deg)`;
        };
        const end = () => {
          passFront.removeEventListener('pointermove', move);
          passFront.removeEventListener('pointerup', end);
          passFront.removeEventListener('pointercancel', end);
          passFront.style.transition = '';
          if (Math.abs(dx) > 48) {
            UI.cardSlot = (UI.cardSlot + (dx < 0 ? 1 : 2)) % 3;
            render();
          } else {
            passFront.style.transform = '';
          }
        };
        passFront.addEventListener('pointermove', move);
        passFront.addEventListener('pointerup', end);
        passFront.addEventListener('pointercancel', end);
      };
    }

    const swipeCard = $('stats-swipe-card');
    const swipeTrack = $('stats-swipe-track');
    if (swipeCard && swipeTrack) {
      swipeCard.onpointerdown = e => {
        if (e.target.closest('button') || e.target.closest('g')) return;
        const w = swipeCard.clientWidth || 320;
        const startX = e.clientX;
        const base = UI.actSlide === 0 ? 0 : -w;
        let dx = 0, moved = false;
        const move = ev => {
          dx = ev.clientX - startX;
          if (!moved && Math.abs(dx) > 8) {
            moved = true;
            swipeTrack.style.transition = 'none';
          }
          if (moved) {
            const x = Math.max(-w - 20, Math.min(20, base + dx));
            swipeTrack.style.transform = `translateX(${x}px)`;
          }
        };
        const end = () => {
          window.removeEventListener('pointermove', move);
          window.removeEventListener('pointerup', end);
          if (!moved) return;
          swipeTrack.style.transition = '';
          if (dx < -42 && UI.actSlide === 0) UI.actSlide = 1;
          else if (dx > 42 && UI.actSlide === 1) UI.actSlide = 0;
          render();
        };
        window.addEventListener('pointermove', move);
        window.addEventListener('pointerup', end);
      };
    }
  }

  /* ==================== GLOBAL EVENT DELEGATION ==================== */
  document.addEventListener('click', async e => {
    const modalLayer = $('modal-layer');
    if (e.target === modalLayer) {
      UI.modal = null;
      render();
      return;
    }

    const notifLayer = $('notif-popover-layer');
    if (e.target === notifLayer) {
      UI.notif.open = false;
      render();
      return;
    }

    const el = e.target.closest('[data-action]');
    if (!el) return;
    const act = el.dataset.action;

    switch (act) {
      case 'trigger-toast-undo':
        executeLastUndo();
        break;

      case 'open-quick-actions':
        UI.modal = 'quickActions';
        render();
        break;

      case 'open-feature-guide': {
        const g = String(el.dataset.guide || '').trim();
        UI.guideTab = ['today', 'plans', 'focus', 'stats', 'streak', 'sync'].includes(g)
          ? g
          : (UI.sub === 'streak' ? 'streak' : UI.sub === 'settings' ? 'sync' : UI.tab);
        UI.modal = 'featureGuide';
        render();
        break;
      }

      case 'set-guide-tab':
        UI.guideTab = el.dataset.guide || 'today';
        render();
        break;

      case 'guide-jump': {
        const j = el.dataset.jump;
        UI.modal = null;
        if (j === 'add') {
          UI.sub = null; UI.tab = 'today'; UI.modal = 'quickAdd';
        } else if (j === 'ritual') {
          UI.sub = null; UI.tab = 'today'; UI.modal = 'morningRitual';
        } else if (j === 'routine') {
          UI.modal = 'routineEditor';
        } else if (j === 'focus') {
          UI.sub = null; UI.tab = 'focus';
        } else if (j === 'focusMusic') {
          UI.sub = null; UI.tab = 'focus'; UI.focusPanel = 'music';
        } else if (j === 'doubts') {
          UI.sub = null; UI.tab = 'focus'; UI.focusPanel = 'doubts';
        } else if (j === 'newPlan') {
          UI.wiz.step = 1; UI.wiz.draft = null; UI.wiz.startDay = toDayKey(); UI.sub = 'newPlan';
        } else if (j === 'story') {
          openStoryCardModal(null);
          break;
        } else if (j === 'wrapped') {
          render();
          downloadWeeklyWrappedPng(computeCurrentStreak(), computeBestStreak());
          break;
        } else if (j === 'pdf') {
          render();
          downloadStudyReportPdf(30);
          break;
        } else if (j === 'logTime') {
          UI.sub = null; UI.tab = 'stats'; UI.modal = 'logTime';
        } else if (j === 'shields') {
          UI.sub = 'streak';
        } else if (j === 'buddy') {
          UI.buddyTab = 'show'; UI.modal = 'studyBuddy';
        } else if (j === 'qr') {
          UI.qrTab = 'show'; UI.modal = 'qrBeam';
        } else if (j === 'settingsApp') {
          UI.settingsTab = 'appearance'; UI.sub = 'settings';
        }
        render();
        break;
      }

      case 'set-focus-panel':
        UI.focusPanel = ['music', 'doubts', 'sessions'].includes(el.dataset.panel) ? el.dataset.panel : 'music';
        render();
        break;

      case 'set-settings-tab':
        UI.settingsTab = ['appearance', 'schedule', 'sync', 'help', 'privacy'].includes(el.dataset.stab) ? el.dataset.stab : 'appearance';
        render();
        break;

      case 'set-act-slide':
        UI.actSlide = Number(el.dataset.slide) === 1 ? 1 : 0;
        render();
        break;

      case 'qa-run': {
        const qa = el.dataset.qa;
        UI.modal = null;
        if (qa === 'focus') {
          UI.sub = null;
          UI.tab = 'focus';
        } else if (qa === 'add') {
          UI.sub = null;
          UI.tab = 'today';
          UI.modal = 'quickAdd';
          render();
          setTimeout(() => $('qa-title')?.focus(), 40);
          break;
        } else if (qa === 'ritual') {
          UI.sub = null;
          UI.tab = 'today';
          UI.modal = 'morningRitual';
        } else if (qa === 'routine') {
          UI.modal = 'routineEditor';
        } else if (qa === 'doubts') {
          UI.sub = null;
          UI.tab = 'focus';
          UI.focusPanel = 'doubts';
          UI.doubtFilter = 'open';
          render();
          break;
        } else if (qa === 'qr') {
          UI.qrTab = 'show';
          UI.modal = 'qrBeam';
        } else if (qa === 'buddy') {
          UI.buddyTab = 'show';
          UI.modal = 'studyBuddy';
        } else if (qa === 'story') {
          openStoryCardModal(null);
          break;
        } else if (qa === 'pdf') {
          render();
          downloadStudyReportPdf(30);
          break;
        } else if (qa === 'shields') {
          UI.sub = 'streak';
        } else if (qa === 'tour') {
          UI.tourStep = 0;
          UI.modal = 'onboardingTour';
        }
        render();
        break;
      }

      case 'open-onboarding-tour':
        UI.tourStep = 0;
        UI.modal = 'onboardingTour';
        render();
        break;

      case 'tour-step':
        UI.tourStep = Math.max(0, Math.min(2, Number(el.dataset.step) || 0));
        render();
        break;

      case 'finish-onboarding-tour':
        DB.settings.onboardingDone = true;
        saveState();
        UI.modal = null;
        render();
        break;

      case 'toggle-auto-freeze':
        DB.settings.autoStreakFreeze = !(DB.settings.autoStreakFreeze !== false);
        saveState();
        render();
        toast(DB.settings.autoStreakFreeze ? 'Auto Streak Shield enabled' : 'Auto Streak Shield paused');
        break;

      case 'repair-streak-day': {
        const day = String(el.dataset.day || '');
        const sh = computeStreakShieldStatus();
        if (!/^\d{4}-\d{2}-\d{2}$/.test(day) || sh.available <= 0) {
          toast('No Streak Shield available right now');
          break;
        }
        const snap = captureUndoSnapshot();
        DB.freezeDays = Array.from(new Set([...(DB.freezeDays || []), day]));
        saveState();
        paperPop(e.clientX, e.clientY);
        render();
        toastWithUndo(`🛡️ Streak Shield protected ${formatHumanDate(day)}!`, snap);
        break;
      }

      case 'toggle-smart-nudge':
        DB.settings.smartHabitNudge = !(DB.settings.smartHabitNudge !== false);
        saveState();
        render();
        toast(DB.settings.smartHabitNudge ? 'Smart Habit Nudge & Quiet Hours enabled' : 'Smart Habit Nudge turned off');
        break;

      case 'clear-done-tasks': {
        const doneCount = DB.tasks.filter(t => t.done).length;
        if (!doneCount) { toast('No completed tasks to clear'); break; }
        const snap = captureUndoSnapshot();
        DB.tasks = DB.tasks.filter(t => !t.done);
        saveState();
        render();
        toastWithUndo(`Cleared ${doneCount} completed task${doneCount === 1 ? '' : 's'}`, snap);
        break;
      }

      case 'toggle-notif':
        UI.notif.open = !UI.notif.open;
        render();
        break;

      case 'bump-plan-lecture': {
        e.stopPropagation();
        const pl = DB.plans.find(p => p.id === Number(el.dataset.id));
        if (!pl) break;
        const delta = Number(el.dataset.delta) || 1;
        const tot = Math.max(0, Number(pl.totalLectures) || 0);
        const cur = Math.max(0, Number(pl.completedLectures) || 0);
        pl.completedLectures = tot > 0 ? Math.max(0, Math.min(tot, cur + delta)) : Math.max(0, cur + delta);
        if (delta > 0) paperPop(e.clientX, e.clientY);
        saveState();
        render();
        toast(`Lecture ${pl.completedLectures}${tot ? ' of ' + tot : ''} logged`);
        break;
      }

      case 'save-plan-lectures': {
        const pl = DB.plans.find(p => p.id === Number(el.dataset.id));
        if (!pl) break;
        const tot = Math.max(0, Math.min(5000, Math.round(Number($('plan-lec-total')?.value || 0))));
        const dn = Math.max(0, Math.min(tot > 0 ? tot : 5000, Math.round(Number($('plan-lec-done')?.value || 0))));
        pl.totalLectures = tot;
        pl.completedLectures = dn;
        saveState();
        render();
        toast(tot > 0 ? `Tracking ${dn} / ${tot} lectures with live expiry forecast` : 'Lecture counter cleared');
        break;
      }

      case 'open-morning-ritual':
        UI.modal = 'morningRitual';
        render();
        break;

      case 'dismiss-morning-ritual':
        DB.settings.lastMorningRitualDay = toDayKey();
        saveState();
        UI.modal = null;
        render();
        break;

      case 'set-ritual-leftover':
        UI.ritualLeftoverMode = el.dataset.mode || 'autofit';
        render();
        break;

      case 'commit-morning-ritual': {
        const snap = captureUndoSnapshot();
        const today = toDayKey();
        if (UI.ritualLeftoverMode === 'spread') {
          const missed = DB.tasks.filter(t => !t.done && t.dueDay < today).sort((a, b) => a.dueDay.localeCompare(b.dueDay));
          const planSkipSun = new Map(DB.plans.map(p => [p.id, p.keepSundaysFree !== false]));
          const buildSlots = skipSun => {
            const slots = [];
            let cur = today;
            while (slots.length < 3) {
              if (!(skipSun && parseDayKey(cur).getDay() === 0)) slots.push(cur);
              cur = addDays(cur, 1);
            }
            return slots;
          };
          const sunFreeSlots = buildSlots(true);
          const allDaySlots = buildSlots(false);
          missed.forEach((t, idx) => {
            const skip = t.planId ? (planSkipSun.get(t.planId) ?? false) : false;
            t.dueDay = (skip ? sunFreeSlots : allDaySlots)[idx % 3];
          });
        }
        const res = previewOrApplyRoutineAutoSchedule({
          apply: true,
          includeOverdue: UI.ritualLeftoverMode === 'autofit',
          capPerDayToGoal: true
        });
        DB.settings.lastMorningRitualDay = today;
        saveState();
        UI.modal = null;
        paperPop(e.clientX, e.clientY);
        render();
        const todayCnt = res.placements.filter(p => p.dueDay === today).length;
        toastWithUndo(`Locked in today's plan (${todayCnt} study block${todayCnt === 1 ? '' : 's'} fitted to free slots)!`, snap);
        break;
      }

      case 'open-routine-editor':
        UI.modal = 'routineEditor';
        render();
        break;

      case 'load-routine-preset':
        DB.routineBlocks = buildCreatorStudentPreset();
        saveState();
        render();
        toast('Loaded Sleep, Meals, Writing & 2–4 AM YouTube routine blocks!');
        break;

      case 'add-routine-block': {
        const title = ($('rb-title')?.value || '').trim();
        if (!title) { toast('Enter a block name (e.g. Lunch, Gym, Editing)'); break; }
        const st = parseClockToMins($('rb-start')?.value || '13:00');
        const en = parseClockToMins($('rb-end')?.value || '15:00');
        if (st === null || en === null || st === en) { toast('Choose valid start and end times'); break; }
        const cat = $('rb-cat')?.value || 'work';
        const daysMask = (Number($('rb-days')?.value) || 127) & 127;
        DB.routineBlocks = Array.isArray(DB.routineBlocks) ? DB.routineBlocks : [];
        DB.routineBlocks.push({
          id: Date.now(),
          title: title.slice(0, 80),
          category: ['sleep', 'meal', 'work', 'break'].includes(cat) ? cat : 'work',
          startMins: st,
          endMins: en,
          daysMask: daysMask || 127,
          enabled: true
        });
        saveState();
        render();
        toast(`Saved fixed block: ${title}`);
        break;
      }

      case 'toggle-routine-block': {
        const rb = (DB.routineBlocks || []).find(b => b.id === Number(el.dataset.id));
        if (rb) {
          rb.enabled = !rb.enabled;
          saveState();
          render();
        }
        break;
      }

      case 'delete-routine-block': {
        const snap = captureUndoSnapshot();
        DB.routineBlocks = (DB.routineBlocks || []).filter(b => b.id !== Number(el.dataset.id));
        saveState();
        render();
        toastWithUndo('Routine block removed', snap);
        break;
      }

      case 'auto-fit-routine-now': {
        const snap = captureUndoSnapshot();
        const res = previewOrApplyRoutineAutoSchedule({ apply: true, includeOverdue: true, capPerDayToGoal: true });
        if (UI.modal === 'routineEditor') UI.modal = null;
        render();
        if (res.placements.length) {
          toastWithUndo(`Auto-scheduled ${res.placements.length} task${res.placements.length === 1 ? '' : 's'} into free study slots!`, snap);
        } else {
          toast('All pending tasks are already fitted cleanly!');
        }
        break;
      }

      case 'jump-doubts-inbox':
        UI.sub = null;
        UI.tab = 'focus';
        UI.focusPanel = 'doubts';
        UI.doubtFilter = 'open';
        render();
        break;

      case 'set-doubt-filter':
        UI.doubtFilter = el.dataset.filter === 'resolved' ? 'resolved' : 'open';
        render();
        break;

      case 'add-doubt-inline': {
        const q = ($('doubt-new-q')?.value || '').trim();
        if (!q) { toast('Type your doubt or question first'); break; }
        const subj = ($('doubt-new-subj')?.value || '').trim() || 'Study';
        DB.doubts = Array.isArray(DB.doubts) ? DB.doubts : [];
        DB.doubts.unshift({
          id: Date.now(),
          question: q.slice(0, 400),
          subject: subj.slice(0, 80),
          sessionId: null,
          dayKey: toDayKey(),
          resolved: false
        });
        UI.doubtFilter = 'open';
        saveState();
        render();
        toast('Parked in Doubts Inbox');
        break;
      }

      case 'toggle-doubt': {
        const d = (DB.doubts || []).find(x => x.id === Number(el.dataset.id));
        if (d) {
          d.resolved = !d.resolved;
          if (d.resolved) paperPop(e.clientX, e.clientY);
          saveState();
          render();
        }
        break;
      }

      case 'doubt-to-task': {
        const d = (DB.doubts || []).find(x => x.id === Number(el.dataset.id));
        if (!d) break;
        const today = toDayKey();
        const fixedToday = DB.tasks.filter(t => !t.done && t.dueDay === today && t.time);
        const wins = computeFreeStudyWindows(today, { respectClockNow: true, fixedTasks: fixedToday });
        const slot = wins.find(w => w.durationMins >= 25);
        const slotTime = slot ? fmtClock24(slot.startMins) : '';
        DB.tasks.push({
          id: Date.now(),
          title: `[Clear Doubt] ${d.question}`.slice(0, 220),
          subject: d.subject || 'Study',
          planId: null,
          planName: null,
          kindLabel: 'Doubt Review',
          dueDay: today,
          time: slotTime,
          done: false,
          plannedMins: 25,
          focusedMins: 0,
          recur: 'Never',
          alarm: Boolean(slotTime),
          notes: `Created from Doubts Inbox (${d.dayKey})`,
          origin: ''
        });
        saveState();
        render();
        toast(slotTime ? `Scheduled 25m doubt review today at ${slotTime}` : 'Added 25m doubt review task to Today');
        break;
      }

      case 'delete-doubt': {
        const snap = captureUndoSnapshot();
        DB.doubts = (DB.doubts || []).filter(x => x.id !== Number(el.dataset.id));
        saveState();
        render();
        toastWithUndo('Doubt deleted', snap);
        break;
      }

      case 'save-post-focus': {
        const pf = UI.postFocus;
        const note = ($('pf-note')?.value || '').trim().slice(0, 600);
        const rawDoubts = ($('pf-doubts')?.value || '').split('\n').map(x => x.trim()).filter(Boolean);
        if (pf && note) {
          const sess = DB.sessions.find(s => s.id === pf.sessionId);
          if (sess) sess.note = note;
        }
        if (rawDoubts.length) {
          DB.doubts = Array.isArray(DB.doubts) ? DB.doubts : [];
          rawDoubts.slice(0, 20).forEach((q, idx) => {
            DB.doubts.unshift({
              id: Date.now() + idx,
              question: q.slice(0, 400),
              subject: (pf && pf.subject) || 'Study',
              sessionId: pf ? pf.sessionId : null,
              dayKey: toDayKey(),
              resolved: false
            });
          });
        }
        saveState();
        UI.modal = null;
        UI.postFocus = null;
        render();
        toast(rawDoubts.length
          ? `Saved reflection & added ${rawDoubts.length} doubt${rawDoubts.length === 1 ? '' : 's'} to Inbox!`
          : (note ? 'Session reflection note saved!' : 'Session logged'));
        break;
      }

      case 'toggle-distract-picker':
        UI.focus.showDistractPicker = !UI.focus.showDistractPicker;
        renderFocusOverlayOnly();
        break;

      case 'log-focus-distraction': {
        const trig = String(el.dataset.trigger || 'Phone / Social').slice(0, 60);
        UI.focus.distractions = (UI.focus.distractions || 0) + 1;
        UI.focus.distractionTags = [...(UI.focus.distractionTags || []), trig];
        UI.focus.showDistractPicker = false;
        DB.distractions = Array.isArray(DB.distractions) ? DB.distractions : [];
        DB.distractions.unshift({
          id: Date.now(),
          ts: Date.now(),
          dayKey: toDayKey(),
          hour: new Date().getHours(),
          trigger: trig,
          sessionTitle: (UI.focus.title || 'Focus').slice(0, 140)
        });
        saveState();
        renderFocusOverlayOnly();
        toast(`Logged (${trig}) · Eyes back on flow`);
        break;
      }

      case 'set-notif-filter':
        UI.notif.filter = el.dataset.filter || 'all';
        renderNotifPopover();
        break;

      case 'read-notif': {
        const nid = String(el.dataset.id || '');
        if (nid) {
          const seen = getSeenUpdateSet();
          seen.add(nid);
          DB.settings.seenUpdateIds = Array.from(seen);
          saveState();
          render();
        }
        break;
      }

      case 'mark-all-notifs-read':
        DB.settings.seenUpdateIds = APP_UPDATES.map(u => u.id);
        saveState();
        render();
        toast('All update notes marked read');
        break;

      case 'nav-tab':
        UI.notif.open = false;
        UI.tab = el.dataset.tab;
        UI.sub = null;
        render();
        window.scrollTo({ top: 0, behavior: 'smooth' });
        break;

      case 'open-sub':
        UI.sub = el.dataset.sub;
        if (UI.sub === 'streak') {
          const st = computeCurrentStreak();
          UI.selectedMilestoneIdx = MILESTONES.reduce((acc, m, i) => (st >= m.days ? i : acc), 0);
        }
        render();
        window.scrollTo({ top: 0, behavior: 'smooth' });
        break;

      case 'close-sub':
        UI.sub = null;
        render();
        break;

      case 'set-filter':
        UI.filter = el.dataset.filter;
        UI.taskLimit = 80;
        render();
        break;

      case 'show-more-tasks':
        UI.taskLimit = (UI.taskLimit || 80) + 120;
        render();
        break;

      case 'toggle-task':
        toggleTaskDoneById(Number(el.dataset.id), e);
        render();
        break;

      case 'open-task':
        UI.selectedTaskId = Number(el.dataset.id);
        UI.sub = 'taskDetail';
        render();
        break;

      case 'toggle-switch':
        el.classList.toggle('on');
        break;

      case 'save-task-detail': {
        const t = DB.tasks.find(x => x.id === Number(el.dataset.id));
        if (t) {
          t.title = ($('td-title')?.value || '').trim() || t.title;
          t.notes = ($('td-notes')?.value || '').trim();
          t.dueDay = $('td-date')?.value || t.dueDay;
          t.time = $('td-time')?.value || '';
          t.subject = ($('td-subject')?.value || '').trim() || 'Personal';
          t.recur = $('td-repeat')?.value || 'Never';
          delete t.repeat;
          t.plannedMins = Math.max(0, Math.min(1440, Math.round(Number($('td-planned-mins')?.value || 0))));
          t.alarm = !!$('td-alarm')?.classList.contains('on');
          saveState();
          toast('Task updated');
        }
        UI.sub = null;
        render();
        break;
      }

      case 'toggle-task-and-back':
        toggleTaskDoneById(Number(el.dataset.id), e);
        UI.sub = null;
        render();
        break;

      case 'delete-task': {
        const snap = captureUndoSnapshot();
        DB.tasks = DB.tasks.filter(x => x.id !== Number(el.dataset.id));
        saveState();
        UI.sub = null;
        render();
        toastWithUndo('Task deleted', snap);
        break;
      }

      case 'move-overdue': {
        const snap = captureUndoSnapshot();
        const today = toDayKey();
        DB.tasks.forEach(t => { if (t.dueDay < today && !t.done) t.dueDay = today; });
        saveState();
        render();
        toastWithUndo('Overdue tasks moved to today', snap);
        break;
      }

      case 'shift-schedule-1d':
      case 'shift-plan-1d': {
        const today = toDayKey();
        const pid = el.dataset.id ? Number(el.dataset.id) : null;
        const cands = DB.tasks.filter(t => !t.done && (pid === null || t.planId === pid));
        if (!cands.length) { toast('No pending blocks to shift'); break; }
        const snap = captureUndoSnapshot();
        const planSkipSun = new Map(DB.plans.map(p => [p.id, p.keepSundaysFree !== false]));
        const skipSundayIfNeeded = (dayStr, taskPlanId) => {
          const skip = taskPlanId ? (planSkipSun.get(taskPlanId) ?? false) : false;
          return (skip && parseDayKey(dayStr).getDay() === 0) ? addDays(dayStr, 1) : dayStr;
        };
        const addStudyDays = (dayStr, steps, skipSun) => {
          let cur = dayStr;
          for (let i = 0; i < steps; i++) {
            cur = addDays(cur, 1);
            if (skipSun && parseDayKey(cur).getDay() === 0) cur = addDays(cur, 1);
          }
          return cur;
        };
        const overdueDays = cands.filter(t => t.dueDay < today).map(t => t.dueDay).sort();
        if (overdueDays.length) {
          const baseDelta = Math.max(1, Math.round((parseDayKey(today) - parseDayKey(overdueDays[0])) / 86400000));
          cands.forEach(t => {
            t.dueDay = skipSundayIfNeeded(addDays(t.dueDay, baseDelta), t.planId);
          });
          if (pid) {
            const pl = DB.plans.find(p => p.id === pid);
            if (pl) pl.startDay = skipSundayIfNeeded(addDays(pl.startDay, baseDelta), pid);
          }
        } else {
          cands.forEach(t => {
            const skip = t.planId ? (planSkipSun.get(t.planId) ?? false) : false;
            t.dueDay = addStudyDays(t.dueDay, 1, skip);
          });
          if (pid) {
            const pl = DB.plans.find(p => p.id === pid);
            if (pl) pl.startDay = addStudyDays(pl.startDay, 1, pl.keepSundaysFree !== false);
          }
        }
        saveState();
        render();
        toastWithUndo(`Shifted ${cands.length} pending study blocks forward cleanly`, snap);
        break;
      }

      case 'spread-overdue-3d':
      case 'spread-plan-3d': {
        const today = toDayKey();
        const pid = el.dataset.id ? Number(el.dataset.id) : null;
        const missed = DB.tasks
          .filter(t => !t.done && t.dueDay < today && (pid === null || t.planId === pid))
          .sort((a, b) => a.dueDay.localeCompare(b.dueDay));
        if (!missed.length) { toast('No overdue tasks to spread'); break; }
        const snap = captureUndoSnapshot();
        const planSkipSun = new Map(DB.plans.map(p => [p.id, p.keepSundaysFree !== false]));
        const buildSlots = skipSun => {
          const slots = [];
          let cur = today;
          while (slots.length < 3) {
            if (!(skipSun && parseDayKey(cur).getDay() === 0)) slots.push(cur);
            cur = addDays(cur, 1);
          }
          return slots;
        };
        const sunFreeSlots = buildSlots(true);
        const allDaySlots = buildSlots(false);
        missed.forEach((t, idx) => {
          const skip = t.planId ? (planSkipSun.get(t.planId) ?? false) : false;
          const slots = skip ? sunFreeSlots : allDaySlots;
          t.dueDay = slots[idx % slots.length];
        });
        saveState();
        render();
        toastWithUndo(`Balanced ${missed.length} overdue blocks across the next 3 study days`, snap);
        break;
      }

      case 'queue-spaced-rep': {
        const src = DB.tasks.find(x => x.id === Number(el.dataset.id));
        if (!src) break;
        const today = toDayKey();
        const baseTitle = src.title.replace(/^\[Revise \+\dd\]\s*/i, '').trim();
        [[3, '+3d'], [7, '+7d']].forEach(([off, tag], idx) => {
          DB.tasks.push({
            id: Date.now() + idx * 17 + Math.floor(Math.random() * 500),
            title: `[Revise ${tag}] ${baseTitle}`,
            subject: src.subject || 'Study',
            planId: src.planId || null,
            planName: src.planName || null,
            kindLabel: 'Spaced Recall',
            notes: `15-minute spaced repetition recall from ${today}`,
            dueDay: addDays(today, off),
            time: src.time || '',
            done: false,
            plannedMins: 15,
            focusedMins: 0,
            recur: 'Never',
            alarm: Boolean(src.alarm && src.time)
          });
        });
        saveState();
        render();
        toast('Queued 15m spaced recall for +3d & +7d');
        break;
      }

      case 'set-plan-target-offset': {
        const pl = DB.plans.find(p => p.id === Number(el.dataset.id));
        if (pl) {
          pl.targetDay = addDays(toDayKey(), Number(el.dataset.days) || 30);
          saveState();
          render();
          toast('Target deadline pinned');
        }
        break;
      }

      case 'adjust-plan-target': {
        const pl = DB.plans.find(p => p.id === Number(el.dataset.id));
        if (pl && pl.targetDay) {
          pl.targetDay = addDays(pl.targetDay, Number(el.dataset.delta) || 7);
          saveState();
          render();
        }
        break;
      }

      case 'clear-plan-target': {
        const pl = DB.plans.find(p => p.id === Number(el.dataset.id));
        if (pl) {
          pl.targetDay = '';
          saveState();
          render();
          toast('Target deadline cleared');
        }
        break;
      }

      case 'set-focus-interval': {
        DB.settings.focusIntervalMins = Number(el.dataset.mins) || 0;
        saveState();
        render();
        break;
      }

      case 'download-weekly-wrapped': {
        downloadWeeklyWrappedPng(computeCurrentStreak(), computeBestStreak());
        break;
      }

      case 'open-story-card': {
        const pid = el.dataset.plan ? Number(el.dataset.plan) : null;
        openStoryCardModal(pid);
        break;
      }

      case 'set-story-vibe': {
        syncStoryDraftInputs();
        UI.storyDraft.vibe = Number(el.dataset.vibe) || 0;
        render();
        break;
      }

      case 'download-story-png': {
        syncStoryDraftInputs();
        exportStoryCardPng(false, '');
        break;
      }

      case 'share-story-png': {
        syncStoryDraftInputs();
        exportStoryCardPng(true, el.dataset.caption || '');
        break;
      }

      case 'download-study-pdf': {
        downloadStudyReportPdf(30);
        break;
      }

      case 'open-study-buddy':
        UI.buddyTab = 'show';
        UI.modal = 'studyBuddy';
        render();
        break;

      case 'set-buddy-tab':
        UI.buddyTab = el.dataset.tab === 'scan' ? 'scan' : 'show';
        if (UI.buddyTab !== 'scan') stopWebQrCameraScan(false);
        render();
        break;

      case 'set-buddy-mode':
        UI.buddyMode = el.dataset.mode === 'raw' ? 'raw' : 'link';
        render();
        break;

      case 'save-buddy-profile': {
        const nick = ($('buddy-nick-inp')?.value || '').trim().slice(0, 28);
        DB.settings.buddyNickname = nick;
        saveState();
        render();
        toast(nick ? `Study Buddy card updated as "${nick}"` : 'Using default Study Scholar nickname');
        break;
      }

      case 'toggle-buddy-share-subj':
        DB.settings.buddyShareSubject = !(DB.settings.buddyShareSubject !== false);
        saveState();
        render();
        break;

      case 'copy-buddy-code': {
        const nickInp = $('buddy-nick-inp');
        if (nickInp) {
          DB.settings.buddyNickname = nickInp.value.trim().slice(0, 28);
          saveState();
        }
        const code = buildStudyBuddyCode();
        const payload = UI.buddyMode === 'raw' ? code : buildSmartBuddyUrl(code);
        navigator.clipboard.writeText(payload).then(() => toast('Study Buddy QR link copied!')).catch(() => toast('Could not access clipboard'));
        break;
      }

      case 'download-buddy-qr-png': {
        const cv = $('web-buddy-qr-canvas');
        if (!cv) { toast('Open My Buddy QR tab first'); break; }
        const a = document.createElement('a');
        a.href = cv.toDataURL('image/png');
        a.download = `gtask-study-buddy-qr-${toDayKey()}.png`;
        a.click();
        toast('Saved Study Buddy QR PNG!');
        break;
      }

      case 'import-buddy-code': {
        const raw = ($('buddy-code-input')?.value || '').trim();
        if (!raw) { toast('Paste a friend\'s GBUDDY1 code or #buddy link first'); break; }
        try {
          const snap = captureUndoSnapshot();
          const res = mergeStudyBuddyFromCode(raw);
          UI.modal = null;
          UI.sub = 'streak';
          paperPop(e.clientX, e.clientY);
          render();
          toastWithUndo(`🤝 ${res.isUpdate ? 'Updated' : 'Added'} Study Buddy: ${res.buddy.name} (${res.buddy.streakDays}d streak)!`, snap);
        } catch (err) {
          toast(err.message || 'Invalid Study Buddy code');
        }
        break;
      }

      case 'accept-incoming-buddy': {
        if (!UI.incomingBuddyCode) { UI.modal = null; render(); break; }
        try {
          const snap = captureUndoSnapshot();
          const res = mergeStudyBuddyFromCode(UI.incomingBuddyCode);
          UI.incomingBuddyCode = '';
          UI.incomingBuddyPreview = null;
          UI.modal = null;
          UI.sub = 'streak';
          paperPop(e.clientX, e.clientY);
          render();
          toastWithUndo(`🤝 ${res.isUpdate ? 'Updated' : 'Added'} Study Buddy: ${res.buddy.name} (${res.buddy.streakDays}d streak)!`, snap);
        } catch (err) {
          toast(err.message || 'Invalid Study Buddy link');
        }
        break;
      }

      case 'remove-study-buddy': {
        const bid = String(el.dataset.id || '');
        const found = (DB.buddies || []).find(b => b.id === bid);
        if (!found) break;
        const snap = captureUndoSnapshot();
        DB.buddies = (DB.buddies || []).filter(b => b.id !== bid);
        saveState();
        render();
        toastWithUndo(`Removed Study Buddy ${found.name}`, snap);
        break;
      }

      case 'set-font-scale': {
        const sc = Number(el.dataset.scale);
        DB.settings.fontScale = [100, 115, 130].includes(sc) ? sc : 100;
        saveState();
        render();
        toast(`Display text size set to ${DB.settings.fontScale}%`);
        break;
      }

      case 'toggle-reduce-motion':
        DB.settings.reduceMotion = !DB.settings.reduceMotion;
        saveState();
        render();
        toast(DB.settings.reduceMotion ? 'Reduced motion enabled' : 'Ambient animations enabled');
        break;

      case 'open-diagnostics':
        UI.modal = 'diagnostics';
        render();
        break;

      case 'copy-bug-report': {
        const md = buildBugReportMarkdown();
        navigator.clipboard.writeText(md).then(() => toast('Sanitized bug report copied to clipboard!')).catch(() => toast('Could not access clipboard'));
        break;
      }

      case 'clear-diagnostics':
        clearLocalDiagnostics();
        render();
        toast('Local diagnostic log cleared');
        break;

      case 'open-qr-beam':
        UI.qrTab = 'show';
        UI.modal = 'qrBeam';
        render();
        break;

      case 'set-qr-tab':
        UI.qrTab = el.dataset.tab === 'scan' ? 'scan' : 'show';
        if (UI.qrTab !== 'scan') stopWebQrCameraScan(false);
        render();
        break;

      case 'set-qr-mode':
        UI.qrMode = el.dataset.mode === 'raw' ? 'raw' : 'link';
        render();
        break;

      case 'copy-quick-beam': {
        buildQuickBeamCode().then(code => {
          const payload = UI.qrMode === 'raw' ? code : buildSmartBeamUrl(code);
          navigator.clipboard.writeText(payload).then(() => toast('Quick-Beam sync payload copied!')).catch(() => toast('Could not access clipboard'));
        });
        break;
      }

      case 'download-qr-png': {
        const cv = $('web-qr-canvas');
        if (!cv) { toast('Open the QR tab first'); break; }
        const a = document.createElement('a');
        a.href = cv.toDataURL('image/png');
        a.download = `gtask-quick-beam-qr-${toDayKey()}.png`;
        a.click();
        toast('Saved Quick-Beam QR PNG!');
        break;
      }

      case 'toggle-qr-camera': {
        if (UI.qrCameraActive) {
          stopWebQrCameraScan(true);
        } else {
          startWebQrCameraScan();
        }
        break;
      }

      case 'pick-qr-image':
        $('qr-image-input')?.click();
        break;

      case 'accept-incoming-beam': {
        if (!UI.incomingBeamCode) { UI.modal = null; render(); break; }
        const snap = captureUndoSnapshot();
        importQuickBeamOrJsonWeb(UI.incomingBeamCode).then(msg => {
          UI.incomingBeamCode = '';
          UI.modal = null;
          render();
          toastWithUndo(msg, snap);
        }).catch(err => toast(err.message || 'Invalid sync bundle'));
        break;
      }

      case 'import-quick-beam': {
        const raw = ($('qr-beam-input')?.value || '').trim();
        if (!raw) { toast('Paste a GTASK1 code, #beam link, or .gtask JSON first'); break; }
        const snap = captureUndoSnapshot();
        importQuickBeamOrJsonWeb(raw).then(msg => {
          UI.modal = null;
          render();
          toastWithUndo(msg, snap);
        }).catch(err => toast(err.message || 'Invalid sync code'));
        break;
      }

      case 'focus-task': {
        const t = DB.tasks.find(x => x.id === Number(el.dataset.id));
        if (t) {
          UI.focus.title = t.title;
          UI.focus.subject = t.subject || 'Focus';
          UI.focus.taskId = t.id;
          UI.sub = null;
          UI.tab = 'focus';
          render();
        }
        break;
      }

      case 'pick-focus-task': {
        const t = DB.tasks.find(x => x.id === Number(el.dataset.id));
        if (t) {
          UI.focus.title = t.title;
          UI.focus.subject = t.subject || 'Focus';
          UI.focus.taskId = t.id;
          render();
        }
        break;
      }

      case 'toggle-focus-silence':
        UI.focus.silence = !UI.focus.silence;
        render();
        break;

      case 'toggle-focus-vibrate':
        UI.focus.vibrate = !UI.focus.vibrate;
        render();
        break;

      case 'play-yt-music': {
        const raw = ($('focus-yt-url')?.value || '').trim();
        UI.music.ytUrlInput = raw;
        const parsed = parseYouTubeUrl(raw);
        if (!parsed) {
          toast('Paste a valid YouTube or YouTube Music video/playlist URL');
          break;
        }
        playYouTubeInIsland(parsed.videoId, parsed.listId);
        toast('Playing in Focus Island — drag anywhere or click − to minimize');
        break;
      }

      case 'play-ambient':
        playAmbientInIsland(Number(el.dataset.idx) || 0);
        render();
        break;

      case 'music-minimize':
        UI.music.minimized = !UI.music.minimized;
        renderMusicIsland();
        break;

      case 'music-toggle':
        if (UI.music.mode === 'youtube' && ytPlayer) {
          try {
            if (UI.music.playing) {
              UI.music.userPaused = true;
              ytPlayer.pauseVideo();
              UI.music.playing = false;
            } else {
              UI.music.userPaused = false;
              ytPlayer.unMute();
              ytPlayer.playVideo();
              UI.music.playing = true;
            }
          } catch {}
        } else if (UI.music.mode === 'ambient') {
          if (UI.music.playing) {
            stopAmbientAudio();
            UI.music.playing = false;
          } else {
            const tr = AMBIENT_TRACKS[UI.music.trackIdx] || AMBIENT_TRACKS[0];
            startAmbientAudio(tr.id, 35);
            UI.music.playing = true;
          }
        }
        renderMusicIsland();
        break;

      case 'music-prev':
        if (UI.music.mode === 'youtube' && ytPlayer && typeof ytPlayer.previousVideo === 'function') {
          try { ytPlayer.previousVideo(); } catch {}
        } else {
          playAmbientInIsland(UI.music.trackIdx - 1);
        }
        break;

      case 'music-next':
        if (UI.music.mode === 'youtube' && ytPlayer && typeof ytPlayer.nextVideo === 'function') {
          try { ytPlayer.nextVideo(); } catch {}
        } else {
          playAmbientInIsland(UI.music.trackIdx + 1);
        }
        break;

      case 'music-close':
        stopAmbientAudio();
        if (ytPlayer && typeof ytPlayer.pauseVideo === 'function') {
          try { ytPlayer.pauseVideo(); } catch {}
        }
        UI.music.userPaused = true;
        UI.music.visible = false;
        UI.music.playing = false;
        renderMusicIsland();
        break;

      case 'arm-focus':
        UI.focus.title = ($('focus-what-input')?.value || UI.focus.title).trim();
        if (!UI.focus.title) { toast('Enter what you are going to work on first'); break; }
        armFocus();
        break;

      case 'flip-down':
        flipFaceDown();
        break;

      case 'pick-up':
        pickPhoneUp();
        break;

      case 'cancel-focus':
        cancelActiveFocus();
        break;

      case 'finish-focus-done':
        finishActiveFocus(true, e);
        break;

      case 'finish-focus-save':
        finishActiveFocus(false, e);
        break;

      case 'open-quick-add':
        UI.modal = 'quickAdd';
        render();
        setTimeout(() => $('qa-title')?.focus(), 40);
        break;

      case 'submit-quick-add': {
        const title = ($('qa-title')?.value || '').trim();
        if (!title) { toast('Enter a task title'); break; }
        DB.tasks.push({
          id: Date.now(),
          title,
          subject: ($('qa-subject')?.value || '').trim() || 'Personal',
          planId: null,
          planName: null,
          kindLabel: null,
          dueDay: $('qa-date')?.value || toDayKey(),
          time: $('qa-time')?.value || '',
          done: false,
          plannedMins: Math.max(0, Number($('qa-mins')?.value || 0)),
          focusedMins: 0,
          recur: 'Never',
          alarm: !!$('qa-alarm')?.classList.contains('on'),
          notes: ($('qa-notes')?.value || '').trim(),
          origin: ''
        });
        saveState();
        UI.modal = null;
        render();
        toast('Task added');
        break;
      }

      case 'open-log-time':
        UI.modal = 'logTime';
        render();
        break;

      case 'submit-log-time': {
        const mins = Math.max(1, Math.min(720, Number($('lt-mins')?.value || 30)));
        const subj = ($('lt-subject')?.value || '').trim() || 'Focus';
        const title = ($('lt-title')?.value || '').trim() || `${subj} study`;
        DB.sessions.unshift({
          id: Date.now(),
          title,
          subject: subj,
          dayKey: toDayKey(),
          startMs: Date.now(),
          secs: mins * 60
        });
        saveState();
        UI.modal = null;
        render();
        toast(`Logged ${mins}m of ${subj}`);
        break;
      }

      case 'close-modal':
        UI.modal = null;
        render();
        break;

      case 'open-plan':
        UI.selectedPlanId = Number(el.dataset.id);
        UI.sub = 'planDetail';
        render();
        break;

      case 'set-active-plan':
        DB.plans.forEach(p => { p.active = p.id === Number(el.dataset.id); });
        saveState();
        render();
        toast('Set as active plan');
        break;

      case 'delete-plan': {
        const snap = captureUndoSnapshot();
        const pid = Number(el.dataset.id);
        DB.plans = DB.plans.filter(p => p.id !== pid);
        DB.tasks = DB.tasks.filter(t => t.planId !== pid);
        saveState();
        UI.sub = null;
        render();
        toastWithUndo('Plan deleted', snap);
        break;
      }

      case 'toggle-plan-day': {
        const plan = DB.plans.find(p => p.id === Number(el.dataset.plan));
        const did = Number(el.dataset.day);
        if (plan) {
          plan.months.forEach(m => m.weeks.forEach(w => w.days.forEach(d => {
            if (d.id === did) {
              d.done = !d.done;
              if (d.done) paperPop(e.clientX, e.clientY);
            }
          })));
          saveState();
          render();
        }
        break;
      }

      case 'toggle-plan-goal': {
        const plan = DB.plans.find(p => p.id === Number(el.dataset.plan));
        const gid = Number(el.dataset.goal);
        if (plan) {
          plan.months.forEach(m => (m.goals || []).forEach(g => {
            if (g.id === gid) {
              g.done = !g.done;
              if (g.done) paperPop(e.clientX, e.clientY);
            }
          }));
          saveState();
          render();
        }
        break;
      }

      case 'toggle-plan-check': {
        const plan = DB.plans.find(p => p.id === Number(el.dataset.plan));
        const cid = Number(el.dataset.check);
        if (plan) {
          plan.months.forEach(m => (m.checks || []).forEach(c => {
            if (c.id === cid) {
              c.done = !c.done;
              if (c.done) paperPop(e.clientX, e.clientY);
            }
          }));
          saveState();
          render();
        }
        break;
      }

      case 'open-new-plan':
        UI.wiz.step = 1;
        UI.wiz.draft = null;
        UI.wiz.startDay = toDayKey();
        UI.sub = 'newPlan';
        render();
        break;

      case 'wiz-mode':
        UI.wiz.mode = el.dataset.mode;
        render();
        break;

      case 'pick-roadmap-file':
        $('roadmap-file-input')?.click();
        break;

      case 'wiz-fill-sample':
        UI.wiz.pasteText = `Month 1 · Distributed Systems & Backend\nWeek 1 · Storage & Indexing\nDay 1: B-Trees vs LSM-Trees | Benchmark read/write workloads\nDay 2: WAL & Crash Recovery | Implement mini append-only log\nDay 3: Replication & Consensus | Raft state transitions\nGoals:\n- Build key-value store prototype\n- Summarize DDIA chapters 3–5\nSelf-Check:\n- When does an LSM-tree outperform a B-tree?\nhttps://dataintensive.net/`;
        render();
        break;

      case 'wiz-parse-paste': {
        const txt = ($('wiz-paste-area')?.value || '').trim();
        if (!txt) { toast('Paste your syllabus text first (or click Insert sample)'); break; }
        UI.wiz.pasteText = txt;
        UI.wiz.draft = parseRoadmapText('Pasted Roadmap', txt);
        UI.wiz.step = 2;
        render();
        break;
      }

      case 'wiz-parse-blank': {
        UI.wiz.blankTitle = ($('wiz-blank-title')?.value || '').trim() || 'Custom Study Plan';
        UI.wiz.blankMonth = ($('wiz-blank-month')?.value || '').trim() || 'Month 1';
        UI.wiz.blankTopics = ($('wiz-blank-topics')?.value || '').trim();
        UI.wiz.draft = parseRoadmapText(UI.wiz.blankTitle, `${UI.wiz.blankMonth}\nWeek 1\n${UI.wiz.blankTopics}`);
        UI.wiz.step = 2;
        render();
        break;
      }

      case 'wiz-back-step':
        UI.wiz.step = Math.max(1, UI.wiz.step - 1);
        render();
        break;

      case 'wiz-to-step3':
        if (UI.wiz.draft) UI.wiz.draft.title = ($('wiz-draft-title')?.value || '').trim() || UI.wiz.draft.title;
        UI.wiz.step = 3;
        render();
        break;

      case 'wiz-toggle-onetask':
        UI.wiz.oneTaskPerDay = !UI.wiz.oneTaskPerDay;
        render();
        break;

      case 'wiz-toggle-sundays':
        UI.wiz.keepSundaysFree = !UI.wiz.keepSundaysFree;
        render();
        break;

      case 'wiz-commit': {
        const d = UI.wiz.draft;
        if (!d) break;
        const startDay = $('wiz-start-date')?.value || UI.wiz.startDay || toDayKey();
        const planId = Date.now();
        let cursor = startDay;
        let seq = 1;
        let hasAnyAlarm = false;

        DB.plans.forEach(p => { p.active = false; });
        const newPlan = {
          id: planId,
          title: d.title,
          sourceLabel: d.sourceLabel,
          startDay,
          active: true,
          keepSundaysFree: UI.wiz.keepSundaysFree,
          months: d.months.map(m => ({
            id: planId + (seq++),
            title: m.title,
            objective: m.objective || '',
            goals: (m.goals || []).map(g => ({ id: planId + (seq++), title: g, done: false })),
            checks: (m.checks || []).map(c => ({ id: planId + (seq++), question: c, done: false })),
            resources: m.resources || [],
            weeks: m.weeks.map(wk => ({
              id: planId + (seq++),
              title: wk.title,
              days: wk.days.map(dy => {
                if (UI.wiz.keepSundaysFree && parseDayKey(cursor).getDay() === 0) {
                  cursor = addDays(cursor, 1);
                }
                const origin = `${m.title} · ${wk.title} · Day ${dy.dayIndex}`;
                const tSpec = parseLeadingTimeSpec(dy.topic, 45);
                const pSpec = parseLeadingTimeSpec(dy.practice, 30);
                if (tSpec.alarm || pSpec.alarm) hasAnyAlarm = true;
                if (UI.wiz.oneTaskPerDay || !dy.practice) {
                  DB.tasks.push({
                    id: planId + (seq++),
                    title: tSpec.cleanTitle,
                    subject: d.title.slice(0, 18),
                    planId,
                    planName: d.title,
                    kindLabel: 'Topic',
                    dueDay: cursor,
                    time: tSpec.time,
                    done: false,
                    plannedMins: tSpec.plannedMins,
                    focusedMins: 0,
                    recur: 'Never',
                    alarm: tSpec.alarm,
                    notes: [tSpec.rangeNote ? `Window: ${tSpec.rangeNote}` : '', dy.practice ? `Practice: ${dy.practice}` : ''].filter(Boolean).join(' · '),
                    origin
                  });
                } else {
                  DB.tasks.push(
                    { id: planId + (seq++), title: tSpec.cleanTitle, subject: d.title.slice(0, 18), planId, planName: d.title, kindLabel: 'Topic', dueDay: cursor, time: tSpec.time, done: false, plannedMins: tSpec.plannedMins, focusedMins: 0, recur: 'Never', alarm: tSpec.alarm, notes: tSpec.rangeNote ? `Window: ${tSpec.rangeNote}` : '', origin },
                    { id: planId + (seq++), title: pSpec.cleanTitle, subject: d.title.slice(0, 18), planId, planName: d.title, kindLabel: 'Practice', dueDay: cursor, time: pSpec.time, done: false, plannedMins: pSpec.plannedMins, focusedMins: 0, recur: 'Never', alarm: pSpec.alarm, notes: pSpec.rangeNote ? `Window: ${pSpec.rangeNote}` : '', origin }
                  );
                }
                cursor = addDays(cursor, 1);
                return { id: planId + (seq++), dayIndex: dy.dayIndex, topic: dy.topic, practice: dy.practice || '', done: false };
              })
            }))
          }))
        };
        DB.plans.unshift(newPlan);
        saveState();
        if (hasAnyAlarm && 'Notification' in window && Notification.permission === 'default') {
          try { Notification.requestPermission().catch(() => {}); } catch {}
        }
        UI.sub = null;
        UI.tab = 'today';
        paperPop(e.clientX, e.clientY);
        render();
        toast(hasAnyAlarm ? 'Study plan & timestamped alarms scheduled' : 'Study plan created & scheduled');
        break;
      }

      case 'open-day':
        UI.breakdownDay = el.dataset.day;
        UI.sub = 'dayBreakdown';
        render();
        break;

      case 'shift-breakdown-day':
        UI.breakdownDay = addDays(UI.breakdownDay, Number(el.dataset.delta));
        render();
        break;

      case 'select-hour':
        UI.selectedHour = Number(el.dataset.hour);
        render();
        break;

      case 'toggle-act-slide':
        UI.actSlide = 1 - UI.actSlide;
        render();
        break;

      case 'select-month':
        UI.selectedMonthIdx = Number(el.dataset.idx);
        render();
        break;

      case 'set-card-slot':
        UI.cardSlot = Number(el.dataset.slot) % 3;
        render();
        break;

      case 'select-milestone':
        UI.selectedMilestoneIdx = Number(el.dataset.idx);
        render();
        break;

      case 'download-pass-png': {
        const m = MILESTONES[UI.selectedMilestoneIdx] || MILESTONES[0];
        const canvas = renderPassCanvas(m, UI.cardSlot % 3);
        canvas.toBlob(blob => {
          if (!blob) return;
          const url = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = `GTask_${m.days}d_Pass_${(UI.cardSlot % 3) + 1}.png`;
          a.click();
          setTimeout(() => URL.revokeObjectURL(url), 3000);
          toast('Downloaded collector pass PNG');
        }, 'image/png');
        break;
      }

      case 'open-share-pass':
        UI.modal = 'sharePass';
        render();
        break;

      case 'set-vibe':
        UI.shareVibe = Number(el.dataset.vibe);
        render();
        break;

      case 'copy-share-caption':
        try {
          await navigator.clipboard.writeText(el.dataset.caption || '');
          toast('Caption copied to clipboard');
        } catch {
          toast('Could not access clipboard');
        }
        break;

      case 'web-share-pass': {
        const m = MILESTONES[UI.selectedMilestoneIdx] || MILESTONES[0];
        const cap = el.dataset.caption || '';
        const canvas = renderPassCanvas(m, UI.cardSlot % 3);
        canvas.toBlob(async blob => {
          if (!blob) return;
          const file = new File([blob], `GTask_${m.days}d_Pass.png`, { type: 'image/png' });
          if (navigator.canShare && navigator.canShare({ files: [file] })) {
            try {
              await navigator.share({ title: 'GTask Streak Pass', text: cap, files: [file] });
              return;
            } catch {}
          }
          const url = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = file.name;
          a.click();
          setTimeout(() => URL.revokeObjectURL(url), 3000);
          toast('Saved PNG pass (attach it to your post)');
        }, 'image/png');
        break;
      }

      case 'check-web-update': {
        UI.notif.open = false;
        UI.updateStatus = 'Checking for latest GTask update (your local data will stay untouched)...';
        render();
        (async () => {
          try {
            // 1. Check latest GitHub release tag (non-blocking if offline)
            let latestTag = '';
            try {
              const res = await fetch(LATEST_RELEASE_API, { headers: { Accept: 'application/vnd.github+json' }, cache: 'no-store' });
              if (res.ok) {
                const rel = await res.json();
                latestTag = String(rel.tag_name || '').trim();
              }
            } catch {}

            // 2. Refresh Service Worker & clear HTTP asset caches ONLY (never touches localStorage or IndexedDB!)
            if ('serviceWorker' in navigator) {
              const reg = await navigator.serviceWorker.getRegistration();
              if (reg) {
                await reg.update().catch(() => {});
                if (reg.waiting) reg.waiting.postMessage({ type: 'SKIP_WAITING' });
              }
            }
            if ('caches' in window) {
              const keys = await caches.keys();
              await Promise.all(keys.map(k => caches.delete(k)));
            }

            // Ensure current user state is saved before refreshing assets
            saveState();
            UI.updateStatus = latestTag
              ? `Refreshed to latest (${latestTag}) — reloading with all your data preserved...`
              : 'Refreshed app assets — reloading with all your data preserved...';
            render();
            toast('Updating GTask Web App (all data preserved)...');
            setTimeout(() => {
              const url = new URL(window.location.href);
              url.searchParams.set('v', String(Date.now()));
              window.location.replace(url.toString());
            }, 650);
          } catch {
            UI.updateStatus = 'Could not reach update server — you are still safe offline.';
            render();
            toast('Update check failed — check your internet connection');
          }
        })();
        break;
      }

      case 'set-theme': {
        const themeName = el.dataset.theme;
        const meta = THEMES[themeName];
        const req = (meta && meta.reqDays) || 0;
        const best = Math.max(computeBestStreak(), computeCurrentStreak());
        if (best < req) {
          toast(`Complete a ${req}-day streak to unlock ${themeName} theme`);
          break;
        }
        DB.settings.theme = themeName;
        if (themeName === 'Live Theme' && !DB.settings.liveCityName) {
          UI.modal = 'liveCity';
        }
        saveState();
        render();
        refreshLiveWeatherQuietlyIfDue();
        break;
      }

      case 'open-live-city':
        UI.modal = 'liveCity';
        render();
        break;

      case 'pick-sample-city': {
        const inp = $('live-city-inp');
        if (inp) inp.value = el.dataset.city || '';
        break;
      }

      case 'skip-live-city':
        UI.modal = null;
        render();
        break;

      case 'save-live-city': {
        const q = ($('live-city-inp')?.value || '').trim();
        if (!q) { toast('Enter a city name or click Skip'); break; }
        toast('Checking live weather...');
        geocodeAndFetchLiveCity(q).then(() => {
          UI.modal = null;
          render();
          toast(`Live weather synced for ${DB.settings.liveCityName} (${Math.round(DB.settings.liveTempC)}°C)`);
        }).catch(err => toast(err.message || 'Could not look up city'));
        break;
      }

      case 'set-app-icon': {
        const opt = APP_ICONS.find(x => x.id === el.dataset.icon) || APP_ICONS[0];
        const best = Math.max(computeBestStreak(), computeCurrentStreak());
        if (best < opt.reqDays) {
          toast(`Complete a ${opt.reqDays}-day streak to unlock ${opt.title}`);
          break;
        }
        DB.settings.appIcon = opt.id;
        if (opt.pairedTheme && THEMES[opt.pairedTheme]) {
          DB.settings.theme = opt.pairedTheme;
        }
        saveState();
        render();
        toast(`Applied ${opt.title} logo${opt.pairedTheme ? ` + ${opt.pairedTheme} theme` : ''}`);
        break;
      }

      case 'reset-sim-hour':
        DB.settings.simHour = null;
        saveState();
        render();
        break;

      case 'set-goal':
        DB.settings.dailyGoalMins = Number(el.dataset.mins);
        saveState();
        render();
        break;

      case 'set-tone':
        DB.settings.alarmTone = el.dataset.tone;
        saveState();
        playChimeBurst(DB.settings.alarmTone);
        render();
        break;

      case 'test-alarm':
        UI.ringingTask = { id: null, title: 'Alarm Sound Preview', notes: 'Your GTask web alarm chime is working.' };
        startAlarmSound();
        renderAlarmOverlay();
        break;

      case 'dismiss-alarm':
        stopAlarmSound();
        UI.ringingTask = null;
        renderAlarmOverlay();
        break;

      case 'alarm-start-focus': {
        stopAlarmSound();
        const tid = Number(el.dataset.id);
        UI.ringingTask = null;
        const t = DB.tasks.find(x => x.id === tid);
        if (t) {
          UI.focus.title = t.title;
          UI.focus.subject = t.subject || 'Focus';
          UI.focus.taskId = t.id;
          UI.sub = null;
          UI.tab = 'focus';
        }
        render();
        break;
      }

      case 'request-notif-perm':
        if (!('Notification' in window)) { toast('Browser notifications not supported'); break; }
        Notification.requestPermission().then(p => toast(p === 'granted' ? 'Notifications enabled' : 'Notification permission not granted'));
        break;

      case 'export-json': {
        const blob = new Blob([JSON.stringify(DB, null, 2)], { type: 'application/json' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `gtask-sync-${toDayKey()}.gtask.json`;
        a.click();
        setTimeout(() => URL.revokeObjectURL(url), 3000);
        toast('Exported .gtask sync bundle (ready for Android or Web)');
        break;
      }

      case 'import-json':
        $('backup-file-input')?.click();
        break;

      case 'restore-starter':
        DB = createSeedState();
        saveState();
        render();
        toast('Sample roadmap & history restored');
        break;

      case 'confirm-clear':
        UI.modal = 'confirmClear';
        render();
        break;

      case 'execute-clear-all':
        await CryptoVault.clearSecret();
        DB = {
          settings: { ...createSeedState().settings, onboardingDone: true },
          plans: [],
          tasks: [],
          sessions: [],
          routineBlocks: [],
          doubts: [],
          distractions: [],
          freezeDays: [],
          buddies: []
        };
        clearLocalDiagnostics();
        saveState();
        UI.modal = null;
        UI.sub = null;
        render();
        toast('All local data cleared');
        break;

      case 'save-ai-vault': {
        const url = ($('set-ai-url')?.value || '').trim();
        const model = ($('set-ai-model')?.value || '').trim() || 'gpt-4o-mini';
        const key = ($('set-ai-key')?.value || '').trim();
        if (!isSafeHttpsAiEndpoint(url)) {
          toast('Endpoint must be a public https:// URL');
          break;
        }
        DB.settings.aiEndpoint = url;
        DB.settings.aiModel = model;
        if (key) await CryptoVault.saveSecret(key);
        saveState();
        render();
        toast('Saved securely in AES-256-GCM vault');
        break;
      }

      case 'clear-ai-vault':
        await CryptoVault.clearSecret();
        render();
        toast('Encrypted API key cleared');
        break;

      case 'install-pwa':
        if (UI.deferredInstallPrompt) {
          UI.deferredInstallPrompt.prompt();
          UI.deferredInstallPrompt = null;
          render();
        }
        break;
    }
  });

  document.addEventListener('input', e => {
    const el = e.target;
    if (el.id === 'focus-what-input') {
      UI.focus.title = el.value;
      UI.focus.taskId = null;
    } else if (el.dataset.action === 'sim-hour-range') {
      DB.settings.simHour = Number(el.value);
      saveState();
      render();
    } else if (el.dataset.action === 'pick-plan-target-date') {
      const pl = DB.plans.find(p => p.id === Number(el.dataset.id));
      if (pl && /^\d{4}-\d{2}-\d{2}$/.test(el.value)) {
        pl.targetDay = el.value;
        saveState();
        render();
        toast('Target deadline pinned');
      }
    } else if (el.id === 'story-day-inp' || el.id === 'story-course-inp' || el.id === 'story-mile-inp') {
      syncStoryDraftInputs();
      paintStoryCardPreview();
    } else if (el.id === 'buddy-nick-inp') {
      DB.settings.buddyNickname = el.value.trim().slice(0, 28);
      saveState();
      paintWebBuddyQr();
    }
  });

  // Keyboard shortcuts (Ctrl+K Quick Actions, Ctrl+Z Undo, Spacebar Focus flip, Escape closes modal/popover)
  document.addEventListener('keydown', e => {
    const activeTag = (document.activeElement && document.activeElement.tagName) || '';
    const isTyping = activeTag === 'INPUT' || activeTag === 'TEXTAREA' || activeTag === 'SELECT';
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
      e.preventDefault();
      UI.modal = UI.modal === 'quickActions' ? null : 'quickActions';
      render();
      return;
    }
    if ((e.ctrlKey || e.metaKey) && !e.shiftKey && e.key.toLowerCase() === 'z' && !isTyping) {
      if (executeLastUndo()) {
        e.preventDefault();
        return;
      }
    }
    if (e.key === 'Enter' && document.activeElement && document.activeElement.id === 'doubt-new-q') {
      e.preventDefault();
      document.querySelector('[data-action="add-doubt-inline"]')?.click();
    } else if (e.key === 'Escape' && UI.notif.open) {
      UI.notif.open = false;
      render();
    } else if (e.key === 'Escape' && UI.modal) {
      if (UI.modal === 'onboardingTour') {
        DB.settings.onboardingDone = true;
        saveState();
      }
      UI.modal = null;
      render();
    } else if (e.code === 'Space' && !isTyping && !UI.modal && UI.focus.phase !== 'setup') {
      e.preventDefault();
      if (UI.focus.phase === 'waiting' || UI.focus.phase === 'paused') flipFaceDown();
      else if (UI.focus.phase === 'running') pickPhoneUp();
    }
  });

  // File upload handlers (.docx / .md / .txt roadmap & .json backup)
  $('roadmap-file-input')?.addEventListener('change', async e => {
    const file = e.target.files && e.target.files[0];
    e.target.value = '';
    if (!file) return;
    try {
      let text = '';
      if (/\.docx$/i.test(file.name)) {
        text = await extractDocxText(file);
      } else {
        if (file.size > 2 * 1024 * 1024) throw new Error('Text file exceeds safe 2 MB limit.');
        text = await file.text();
      }
      UI.wiz.draft = parseRoadmapText(file.name, text);
      UI.wiz.step = 2;
      render();
      toast(`Parsed ${file.name}`);
    } catch (err) {
      toast(err.message || 'Could not parse file');
    }
  });

  $('backup-file-input')?.addEventListener('change', async e => {
    const file = e.target.files && e.target.files[0];
    e.target.value = '';
    if (!file) return;
    try {
      if (file.size > 5 * 1024 * 1024) throw new Error('Backup exceeds 5 MB limit.');
      const parsed = safeJsonParse(await file.text());
      if (!parsed || !Array.isArray(parsed.tasks) || !Array.isArray(parsed.sessions)) throw new Error('Invalid backup format.');
      DB = sanitizeImportedState(parsed, DB.settings.hasEncryptedKey);
      saveState();
      render();
      toast('Backup verified & imported safely');
    } catch (err) {
      toast(err.message || 'Could not import backup');
    }
  });

  $('qr-image-input')?.addEventListener('change', async e => {
    const file = e.target.files && e.target.files[0];
    e.target.value = '';
    if (!file) return;
    decodeWebQrImageFile(file);
  });

  // Scheduled task alarm checker & Living Sky clock sync
  setInterval(() => {
    applyThemeVars();
    if (UI.focus.phase === 'running' && UI.focus.silence) return;
    const now = new Date();
    const today = toDayKey(now);
    const hhmm = `${pad2(now.getHours())}:${pad2(now.getMinutes())}`;
    DB.tasks.forEach(t => {
      const key = `${t.id}:${today}:${hhmm}`;
      if (t.alarm && !t.done && t.dueDay === today && t.time === hhmm && !UI.firedAlarms.has(key)) {
        UI.firedAlarms.add(key);
        UI.ringingTask = { id: t.id, title: t.title, notes: t.notes || t.subject };
        startAlarmSound();
        renderAlarmOverlay();
        if ('Notification' in window && Notification.permission === 'granted') {
          try { new Notification(`GTask Alarm · ${t.title}`, { body: t.notes || 'Time to focus' }); } catch {}
        }
      }
    });

    // Feature #8: Smart Habit-Learned Study Nudge (quiet during Sleep & Work/Creator blocks)
    if (DB.settings.smartHabitNudge !== false && DB.settings.lastSmartNudgeDay !== today && UI.focus.phase === 'setup') {
      const nudge = computeSmartStudyNudge(now);
      const nowMins = now.getHours() * 60 + now.getMinutes();
      const pendingToday = DB.tasks.filter(t => !t.done && t.dueDay <= today);
      if (!nudge.isQuietNow && pendingToday.length > 0 && nowMins === nudge.safeNudgeMins) {
        DB.settings.lastSmartNudgeDay = today;
        saveState();
        const topTask = pendingToday[0];
        toast(`🎯 Smart Study Nudge: Ready for "${topTask.title}"?`);
        if ('Notification' in window && Notification.permission === 'granted') {
          try {
            new Notification('GTask Smart Study Nudge', {
              body: `5m before your usual focus slot — up next: ${topTask.title} (${pendingToday.length} pending today)`
            });
          } catch {}
        }
      }
    }
  }, 15000);

  // PWA Install Prompt & Service Worker Registration
  window.addEventListener('beforeinstallprompt', e => {
    e.preventDefault();
    UI.deferredInstallPrompt = e;
    render();
  });

  if ('serviceWorker' in navigator && (location.protocol === 'https:' || location.hostname === 'localhost')) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').catch(() => {});
    });
  }

  /* ==================== WEEKLY STUDY WRAPPED PNG & QUICK-BEAM SYNC ==================== */
  function downloadWeeklyWrappedPng(streakDays, bestStreak) {
    const pal = getActivePalette();
    const today = toDayKey();
    const last7 = Array.from({ length: 7 }, (_, i) => {
      const dk = addDays(today, -(6 - i));
      const secs = DB.sessions.filter(s => s.dayKey === dk).reduce((a, s) => a + (s.secs || 0), 0);
      const dt = parseDayKey(dk);
      return { lbl: dt.toLocaleDateString('en-US', { weekday: 'short' }).slice(0, 3), mins: Math.round(secs / 60) };
    });
    const totalMins = last7.reduce((a, x) => a + x.mins, 0);
    const cut7 = addDays(today, -6);
    const wkSess = DB.sessions.filter(s => s.dayKey >= cut7);
    const longestMins = Math.round(DB.sessions.reduce((a, s) => Math.max(a, s.longestSecs || s.secs || 0), 0) / 60);
    const avgPickups = wkSess.length ? (wkSess.reduce((a, s) => a + (s.pickups || 0), 0) / wkSess.length).toFixed(1) : '0.0';
    const subjMap = new Map();
    wkSess.forEach(s => subjMap.set(s.subject || 'Focus', (subjMap.get(s.subject || 'Focus') || 0) + (s.secs || 0)));
    const topEntry = Array.from(subjMap.entries()).sort((a, b) => b[1] - a[1])[0] || ['Deep Focus', totalMins * 60];
    const crest = [...MILESTONES].reverse().find(m => Math.max(streakDays, bestStreak) >= m.days);
    const crestName = crest ? crest.badge : 'Spark Starter';

    const cvs = document.createElement('canvas');
    cvs.width = 1080; cvs.height = 1350;
    const ctx = cvs.getContext('2d');
    const rRect = (x, y, w, h, r) => {
      ctx.beginPath();
      ctx.roundRect(x, y, w, h, r);
    };
    const fmtM = m => m >= 60 ? (m % 60 ? `${Math.floor(m / 60)}h ${m % 60}m` : `${Math.floor(m / 60)}h`) : `${m}m`;

    ctx.fillStyle = pal.bg;
    ctx.fillRect(0, 0, 1080, 1350);
    rRect(64, 68, 952, 1214, 54);
    ctx.fillStyle = pal.card; ctx.fill();
    ctx.lineWidth = 3.5; ctx.strokeStyle = pal.acc; ctx.stroke();

    ctx.fillStyle = pal.acc;
    ctx.font = '800 25px Inter, system-ui, sans-serif';
    ctx.fillText('GTASK · WEEKLY STUDY WRAPPED', 122, 154);

    ctx.fillStyle = pal.ink;
    ctx.font = '900 94px Inter, system-ui, sans-serif';
    ctx.fillText(fmtM(totalMins), 122, 276);

    ctx.fillStyle = pal.mute;
    ctx.font = '600 29px Inter, system-ui, sans-serif';
    ctx.fillText(`Focused this week · ${(totalMins / 60 / 7).toFixed(1)}h / day avg`, 122, 326);

    rRect(122, 362, 620, 62, 31);
    ctx.fillStyle = pal.okSoft; ctx.fill();
    ctx.fillStyle = pal.ok;
    ctx.font = '800 27px Inter, system-ui, sans-serif';
    ctx.fillText(`🔥 ${streakDays}-Day Streak  ·  ✦ ${crestName}`, 150, 402);

    rRect(122, 466, 836, 394, 36);
    ctx.fillStyle = pal.dark ? 'rgba(255,255,255,0.05)' : 'rgba(0,0,0,0.04)'; ctx.fill();
    ctx.fillStyle = pal.mute;
    ctx.font = '800 23px Inter, system-ui, sans-serif';
    ctx.fillText(`7-DAY RHYTHM (GOAL ${Math.round(DB.settings.dailyGoalMins / 60)}H/DAY)`, 158, 518);

    const maxM = Math.max(DB.settings.dailyGoalMins, 120, ...last7.map(x => x.mins + 20));
    const colW = (836 - 72) / 7;
    last7.forEach((d, idx) => {
      const cx = 158 + colW * (idx + 0.5);
      rRect(cx - 23, 558, 46, 234, 23);
      ctx.fillStyle = pal.dark ? 'rgba(255,255,255,0.07)' : 'rgba(0,0,0,0.06)'; ctx.fill();
      if (d.mins > 0) {
        const fh = Math.max(46, 234 * Math.min(1, d.mins / maxM));
        rRect(cx - 23, 792 - fh, 46, fh, 23);
        const g = ctx.createLinearGradient(0, 792 - fh, 0, 792);
        g.addColorStop(0, pal.ok); g.addColorStop(1, pal.acc);
        ctx.fillStyle = g; ctx.fill();
      }
      ctx.fillStyle = idx === 6 ? pal.acc : pal.mute;
      ctx.font = `${idx === 6 ? '800' : '600'} 24px Inter, system-ui, sans-serif`;
      ctx.textAlign = 'center';
      ctx.fillText(d.lbl, cx, 836);
    });
    ctx.textAlign = 'left';

    [[122, 'TOP SUBJECT', String(topEntry[0]).slice(0, 18), `${fmtM(Math.round(topEntry[1] / 60))} logged`, pal.acc],
     [554, 'UNBROKEN FLOW', fmtM(longestMins), `${avgPickups} avg pickups / session`, pal.ok]].forEach(([x, k, v, sub, kc]) => {
      rRect(x, 898, 404, 238, 32);
      ctx.fillStyle = pal.accSoft; ctx.fill();
      ctx.fillStyle = kc; ctx.font = '800 22px Inter, system-ui, sans-serif'; ctx.fillText(k, x + 32, 952);
      ctx.fillStyle = pal.ink; ctx.font = '800 36px Inter, system-ui, sans-serif'; ctx.fillText(v, x + 32, 1014);
      ctx.fillStyle = pal.mute; ctx.font = '600 25px Inter, system-ui, sans-serif'; ctx.fillText(sub, x + 32, 1066);
    });

    ctx.fillStyle = pal.mute;
    ctx.font = '700 24px Inter, system-ui, sans-serif';
    ctx.fillText('GTask · Calm Offline-First Study Planner & Flip-to-Focus', 122, 1236);

    cvs.toBlob(blob => {
      if (!blob) return;
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `gtask-weekly-wrapped-${today}.png`;
      a.click();
      setTimeout(() => URL.revokeObjectURL(url), 3000);
      toast('Downloaded Weekly Study Wrapped PNG!');
    }, 'image/png');
  }

  /* ==================== PURE-JS OFFLINE QR MATRIX & 2-WAY QUICK-BEAM ==================== */
  const WebQrMatrix = (() => {
    const SPECS = [
      { ver: 1,  dataBytes: 19,  ec: 7,  b1c: 1, b1d: 19,  b2c: 0, b2d: 0, align: [] },
      { ver: 2,  dataBytes: 34,  ec: 10, b1c: 1, b1d: 34,  b2c: 0, b2d: 0, align: [6, 18] },
      { ver: 3,  dataBytes: 55,  ec: 15, b1c: 1, b1d: 55,  b2c: 0, b2d: 0, align: [6, 22] },
      { ver: 4,  dataBytes: 80,  ec: 20, b1c: 1, b1d: 80,  b2c: 0, b2d: 0, align: [6, 26] },
      { ver: 5,  dataBytes: 108, ec: 26, b1c: 1, b1d: 108, b2c: 0, b2d: 0, align: [6, 30] },
      { ver: 6,  dataBytes: 136, ec: 18, b1c: 2, b1d: 68,  b2c: 0, b2d: 0, align: [6, 34] },
      { ver: 7,  dataBytes: 156, ec: 20, b1c: 2, b1d: 78,  b2c: 0, b2d: 0, align: [6, 22, 38] },
      { ver: 8,  dataBytes: 194, ec: 24, b1c: 2, b1d: 97,  b2c: 0, b2d: 0, align: [6, 24, 42] },
      { ver: 9,  dataBytes: 232, ec: 30, b1c: 2, b1d: 116, b2c: 0, b2d: 0, align: [6, 26, 46] },
      { ver: 10, dataBytes: 274, ec: 18, b1c: 2, b1d: 68,  b2c: 2, b2d: 69, align: [6, 28, 50] },
      { ver: 11, dataBytes: 324, ec: 20, b1c: 4, b1d: 81,  b2c: 0, b2d: 0, align: [6, 30, 54] },
      { ver: 12, dataBytes: 370, ec: 24, b1c: 2, b1d: 92,  b2c: 2, b2d: 93, align: [6, 32, 58] },
      { ver: 13, dataBytes: 428, ec: 26, b1c: 4, b1d: 107, b2c: 0, b2d: 0, align: [6, 34, 62] },
      { ver: 14, dataBytes: 461, ec: 30, b1c: 3, b1d: 115, b2c: 1, b2d: 116, align: [6, 26, 46, 66] },
      { ver: 15, dataBytes: 523, ec: 22, b1c: 5, b1d: 87,  b2c: 1, b2d: 88, align: [6, 26, 48, 70] },
      { ver: 16, dataBytes: 589, ec: 24, b1c: 5, b1d: 98,  b2c: 1, b2d: 99, align: [6, 26, 50, 74] },
      { ver: 17, dataBytes: 647, ec: 28, b1c: 1, b1d: 107, b2c: 5, b2d: 108, align: [6, 30, 54, 78] },
      { ver: 18, dataBytes: 721, ec: 30, b1c: 5, b1d: 120, b2c: 1, b2d: 121, align: [6, 30, 56, 82] },
      { ver: 19, dataBytes: 795, ec: 28, b1c: 3, b1d: 113, b2c: 4, b2d: 114, align: [6, 30, 58, 86] },
      { ver: 20, dataBytes: 861, ec: 28, b1c: 3, b1d: 107, b2c: 5, b2d: 108, align: [6, 34, 62, 90] }
    ];

    function gfMul(x, y) {
      let res = 0;
      for (let i = 7; i >= 0; i--) {
        res = ((res << 1) ^ ((res >>> 7) * 0x11D)) & 0xFF;
        if ((y >>> i) & 1) res ^= x;
      }
      return res;
    }

    function rsRemainder(data, degree) {
      const gen = new Uint8Array(degree);
      gen[degree - 1] = 1;
      let root = 1;
      for (let i = 0; i < degree; i++) {
        for (let j = 0; j < degree; j++) {
          gen[j] = gfMul(gen[j], root) ^ (j + 1 < degree ? gen[j + 1] : 0);
        }
        root = gfMul(root, 0x02);
      }
      const res = new Uint8Array(degree);
      for (let k = 0; k < data.length; k++) {
        const factor = data[k] ^ res[0];
        res.copyWithin(0, 1);
        res[degree - 1] = 0;
        for (let j = 0; j < degree; j++) res[j] ^= gfMul(gen[j], factor);
      }
      return res;
    }

    function encodeMatrix(str) {
      const raw = new TextEncoder().encode(str);
      const maxCap = SPECS[SPECS.length - 1].dataBytes - 3;
      if (raw.length > maxCap) {
        throw new Error(`Sync bundle (${raw.length} bytes) exceeds offline QR limit (${maxCap} bytes) — use Export .gtask Bundle`);
      }
      const data = raw;
      const spec = SPECS.find(s => data.length + 3 <= s.dataBytes);
      const ver = spec.ver;
      const size = ver * 4 + 17;

      const bits = [];
      const pushBits = (val, cnt) => { for (let i = cnt - 1; i >= 0; i--) bits.push((val >>> i) & 1); };
      pushBits(0b0100, 4);
      pushBits(data.length, ver <= 9 ? 8 : 16);
      for (let i = 0; i < data.length; i++) pushBits(data[i], 8);
      const capBits = spec.dataBytes * 8;
      pushBits(0, Math.min(4, capBits - bits.length));
      while (bits.length % 8 !== 0) bits.push(0);
      const pads = [0xEC, 0x11];
      let pIdx = 0;
      while (bits.length < capBits) pushBits(pads[pIdx++ % 2], 8);

      const dataCw = new Uint8Array(spec.dataBytes);
      for (let i = 0; i < spec.dataBytes; i++) {
        let v = 0;
        for (let b = 0; b < 8; b++) v = (v << 1) | bits[i * 8 + b];
        dataCw[i] = v;
      }

      const blocksD = [], blocksE = [];
      let off = 0;
      for (let i = 0; i < spec.b1c; i++) {
        const blk = dataCw.slice(off, off + spec.b1d); off += spec.b1d;
        blocksD.push(blk); blocksE.push(rsRemainder(blk, spec.ec));
      }
      for (let i = 0; i < spec.b2c; i++) {
        const blk = dataCw.slice(off, off + spec.b2d); off += spec.b2d;
        blocksD.push(blk); blocksE.push(rsRemainder(blk, spec.ec));
      }

      const inter = [];
      const maxD = Math.max(spec.b1d, spec.b2d);
      for (let i = 0; i < maxD; i++) for (let b = 0; b < blocksD.length; b++) if (i < blocksD[b].length) inter.push(blocksD[b][i]);
      for (let i = 0; i < spec.ec; i++) for (let e = 0; e < blocksE.length; e++) inter.push(blocksE[e][i]);

      const mod = Array.from({ length: size }, () => new Uint8Array(size));
      const fn = Array.from({ length: size }, () => new Uint8Array(size));
      const setFn = (x, y, dark) => {
        if (x >= 0 && x < size && y >= 0 && y < size) { mod[y][x] = dark ? 1 : 0; fn[y][x] = 1; }
      };
      const finder = (cx, cy) => {
        for (let dy = -4; dy <= 4; dy++) {
          for (let dx = -4; dx <= 4; dx++) {
            const d = Math.max(Math.abs(dx), Math.abs(dy));
            setFn(cx + dx, cy + dy, d !== 2 && d !== 4);
          }
        }
      };
      finder(3, 3); finder(size - 4, 3); finder(3, size - 4);
      for (let i = 0; i < size; i++) {
        if (!fn[6][i]) setFn(i, 6, i % 2 === 0);
        if (!fn[i][6]) setFn(6, i, i % 2 === 0);
      }
      for (let ai = 0; ai < spec.align.length; ai++) {
        for (let aj = 0; aj < spec.align.length; aj++) {
          const cy = spec.align[ai], cx = spec.align[aj];
          if ((cx === 6 && cy === 6) || (cx === 6 && cy === size - 7) || (cx === size - 7 && cy === 6)) continue;
          for (let dy = -2; dy <= 2; dy++)
            for (let dx = -2; dx <= 2; dx++)
              setFn(cx + dx, cy + dy, Math.max(Math.abs(dx), Math.abs(dy)) !== 1);
        }
      }
      for (let i = 0; i <= 8; i++) if (i !== 6) { setFn(8, i, false); setFn(i, 8, false); }
      for (let i = 0; i <= 7; i++) { setFn(size - 1 - i, 8, false); setFn(8, size - 1 - i, false); }
      setFn(8, size - 8, true);

      if (ver >= 7) {
        let rem = ver;
        for (let i = 0; i < 12; i++) rem = (rem << 1) ^ ((rem >>> 11) * 0x1F25);
        const vBits = (ver << 12) | rem;
        for (let i = 0; i < 18; i++) {
          const bit = ((vBits >>> i) & 1) !== 0;
          const a = size - 11 + (i % 3), b = Math.floor(i / 3);
          setFn(a, b, bit); setFn(b, a, bit);
        }
      }

      let bitIdx = 0, totalBits = inter.length * 8, right = size - 1, up = true;
      while (right >= 1) {
        if (right === 6) right = 5;
        for (let v = 0; v < size; v++) {
          const y = up ? size - 1 - v : v;
          for (let j = 0; j < 2; j++) {
            const x = right - j;
            if (!fn[y][x]) {
              const dark = bitIdx < totalBits ? ((inter[bitIdx >>> 3] >>> (7 - (bitIdx & 7))) & 1) : 0;
              mod[y][x] = dark;
              bitIdx++;
            }
          }
        }
        up = !up; right -= 2;
      }

      for (let y = 0; y < size; y++)
        for (let x = 0; x < size; x++)
          if (!fn[y][x] && (x + y) % 2 === 0) mod[y][x] ^= 1;

      const fmtData = (0b01 << 3) | 0;
      let fRem = fmtData;
      for (let i = 0; i < 10; i++) fRem = (fRem << 1) ^ ((fRem >>> 9) * 0x537);
      const fBits = ((fmtData << 10) | fRem) ^ 0x5412;
      for (let i = 0; i <= 5; i++) setFn(8, i, ((fBits >>> i) & 1) !== 0);
      setFn(8, 7, ((fBits >>> 6) & 1) !== 0);
      setFn(8, 8, ((fBits >>> 7) & 1) !== 0);
      setFn(7, 8, ((fBits >>> 8) & 1) !== 0);
      for (let i = 9; i <= 14; i++) setFn(14 - i, 8, ((fBits >>> i) & 1) !== 0);
      for (let i = 0; i <= 7; i++) setFn(size - 1 - i, 8, ((fBits >>> i) & 1) !== 0);
      for (let i = 8; i <= 14; i++) setFn(8, size - 15 + i, ((fBits >>> i) & 1) !== 0);
      setFn(8, size - 8, true);

      return { mod, ver, size };
    }

    function drawToCanvas(canvas, payload) {
      const { mod, ver, size } = encodeMatrix(payload);
      const quiet = 3;
      const total = size + quiet * 2;
      const ctx = canvas.getContext('2d');
      const W = canvas.width;
      ctx.fillStyle = '#FFFFFF';
      ctx.fillRect(0, 0, W, W);
      const cell = W / total;
      ctx.fillStyle = '#0D1322';
      for (let y = 0; y < size; y++) {
        for (let x = 0; x < size; x++) {
          if (mod[y][x]) {
            ctx.fillRect((x + quiet) * cell, (y + quiet) * cell, cell + 0.35, cell + 0.35);
          }
        }
      }
      return { ver, size, bytes: payload.length };
    }

    return { drawToCanvas };
  })();

  function buildSmartBeamUrl(gtaskCode) {
    const base = 'https://bibhasmahata.github.io/GTask/';
    return `${base}#beam=${gtaskCode}`;
  }

  function extractQuickBeamPayload(rawInput) {
    const s = String(rawInput || '').trim();
    if (!s) return '';
    if (s.startsWith('{')) return s;
    let candidate = s;
    try {
      if (candidate.includes('%3A') || candidate.includes('%3a')) {
        candidate = decodeURIComponent(candidate);
      }
    } catch {}
    const m = candidate.match(/GTASK1:[A-Za-z0-9_-]+/);
    return m ? m[0] : s;
  }

  async function paintWebQuickBeamQr() {
    const cv = $('web-qr-canvas');
    if (!cv) return;
    try {
      const today = toDayKey();
      const taskCnt = DB.tasks.filter(t => !t.done && t.dueDay >= addDays(today, -2)).slice(0, 6).length;
      const sessCnt = DB.sessions.slice(0, 7).length;
      const code = await buildQuickBeamCode();
      if (!code.startsWith('GTASK1:')) {
        const st = $('web-qr-stats');
        if (st) st.textContent = 'Browser lacks CompressionStream — use Export .gtask Bundle';
        return;
      }
      const payload = UI.qrMode === 'raw' ? code : buildSmartBeamUrl(code);
      UI.qrPayloadCache = payload;
      const info = WebQrMatrix.drawToCanvas(cv, payload);
      const st = $('web-qr-stats');
      if (st) {
        st.textContent = `QR v${info.ver} (${info.size}×${info.size}) · ${taskCnt} tasks & ${sessCnt} focus sessions · 100% offline`;
      }
    } catch (err) {
      const st = $('web-qr-stats');
      if (st) st.textContent = err.message || 'Could not generate QR';
    }
  }

  let qrScanStream = null;
  let qrScanTimer = null;

  function stopWebQrCameraScan(rerender = false) {
    if (qrScanTimer) {
      clearInterval(qrScanTimer);
      qrScanTimer = null;
    }
    if (qrScanStream) {
      try { qrScanStream.getTracks().forEach(t => t.stop()); } catch {}
      qrScanStream = null;
    }
    const wasActive = UI.qrCameraActive;
    UI.qrCameraActive = false;
    if (rerender && wasActive) render();
  }

  async function startWebQrCameraScan() {
    if (typeof window.BarcodeDetector !== 'function') {
      toast('Live camera QR scan needs Chrome/Edge — or scan your phone\'s Smart Link QR with any phone/tablet, or paste code below!');
      return;
    }
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      toast('Camera access unavailable in this browser');
      return;
    }
    try {
      stopWebQrCameraScan(false);
      qrScanStream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: { ideal: 'environment' } },
        audio: false
      });
      UI.qrCameraActive = true;
      render();
      const vid = $('qr-scan-video');
      if (!vid) { stopWebQrCameraScan(false); return; }
      vid.srcObject = qrScanStream;
      await vid.play().catch(() => {});
      const detector = new window.BarcodeDetector({ formats: ['qr_code'] });
      qrScanTimer = setInterval(async () => {
        if (!UI.qrCameraActive || !vid || vid.readyState < 2) return;
        try {
          const codes = await detector.detect(vid);
          if (codes && codes.length) {
            const rawVal = codes[0].rawValue || '';
            const buddyTok = extractStudyBuddyPayload(rawVal);
            if (buddyTok.startsWith('GBUDDY1:')) {
              stopWebQrCameraScan(false);
              const snap = captureUndoSnapshot();
              const res = mergeStudyBuddyFromCode(buddyTok);
              UI.modal = null;
              UI.sub = 'streak';
              render();
              toastWithUndo(`🤝 ${res.isUpdate ? 'Updated' : 'Added'} Study Buddy: ${res.buddy.name} (${res.buddy.streakDays}d streak)!`, snap);
              return;
            }
            const token = extractQuickBeamPayload(rawVal);
            if (token.startsWith('GTASK1:') || token.startsWith('{')) {
              stopWebQrCameraScan(false);
              const msg = await importQuickBeamOrJsonWeb(token);
              UI.modal = null;
              render();
              toast(msg);
            }
          }
        } catch {}
      }, 320);
    } catch {
      stopWebQrCameraScan(false);
      render();
      toast('Camera permission denied or no webcam found');
    }
  }

  async function decodeWebQrImageFile(file) {
    if (typeof window.BarcodeDetector !== 'function') {
      toast('QR image decoding requires Chrome/Edge — or paste the GTASK1 code directly below');
      return;
    }
    try {
      const bmp = await createImageBitmap(file);
      const detector = new window.BarcodeDetector({ formats: ['qr_code'] });
      const codes = await detector.detect(bmp);
      if (bmp.close) bmp.close();
      if (!codes || !codes.length) {
        toast('No QR code detected in that image');
        return;
      }
      const rawDetected = codes[0].rawValue || '';
      const buddyTok = extractStudyBuddyPayload(rawDetected);
      if (buddyTok.startsWith('GBUDDY1:')) {
        const snap = captureUndoSnapshot();
        const res = mergeStudyBuddyFromCode(buddyTok);
        UI.modal = null;
        UI.sub = 'streak';
        render();
        toastWithUndo(`🤝 ${res.isUpdate ? 'Updated' : 'Added'} Study Buddy: ${res.buddy.name} (${res.buddy.streakDays}d streak)!`, snap);
        return;
      }
      const token = extractQuickBeamPayload(rawDetected);
      const msg = await importQuickBeamOrJsonWeb(token);
      UI.modal = null;
      render();
      toast(msg);
    } catch (err) {
      toast(err.message || 'Could not decode QR image');
    }
  }

  async function checkIncomingBeamHash() {
    const h = String(window.location.hash || '');
    if (!h.includes('beam=')) return;
    const token = extractQuickBeamPayload(h);
    if (!token.startsWith('GTASK1:')) return;
    try {
      history.replaceState(null, '', window.location.pathname + window.location.search);
    } catch {}
    UI.incomingBeamCode = token;
    UI.incomingBeamSummary = 'Scanned Quick-Beam bundle ready — merge directly into GTask Android App (1 tap) or into this browser!';
    if (typeof DecompressionStream === 'function') {
      try {
        let b64 = token.slice(7).trim().replace(/-/g, '+').replace(/_/g, '/');
        while (b64.length % 4) b64 += '=';
        const bin = atob(b64);
        const arr = new Uint8Array(bin.length);
        for (let i = 0; i < bin.length; i++) arr[i] = bin.charCodeAt(i);
        const ds = new DecompressionStream('deflate-raw');
        const w = ds.writable.getWriter();
        w.write(arr); w.close();
        const compact = safeJsonParse(await new Response(ds.readable).text());
        const tc = (compact.t || []).length;
        const sc = (compact.s || []).length;
        UI.incomingBeamSummary = `Contains ${tc} study task${tc === 1 ? '' : 's'} & ${sc} focus session${sc === 1 ? '' : 's'} ready to merge.`;
      } catch {
        UI.incomingBeamCode = '';
        toast('Invalid or corrupted #beam Quick-Beam sync link');
        return;
      }
    }
    UI.modal = 'incomingBeam';
    render();
  }

  function sliceUtf8Safe(str, maxBytes) {
    const s = String(str || '');
    const enc = new TextEncoder();
    if (enc.encode(s).length <= maxBytes) return s;
    let out = '';
    for (const ch of s) {
      if (enc.encode(out + ch).length > maxBytes) break;
      out += ch;
    }
    return out;
  }

  async function deflateToGtask1(obj) {
    const bytes = new TextEncoder().encode(JSON.stringify(obj));
    const cs = new CompressionStream('deflate-raw');
    const writer = cs.writable.getWriter();
    writer.write(bytes);
    writer.close();
    const buf = await new Response(cs.readable).arrayBuffer();
    const arr = new Uint8Array(buf);
    let bin = '';
    arr.forEach(b => { bin += String.fromCharCode(b); });
    const b64 = btoa(bin).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
    return `GTASK1:${b64}`;
  }

  async function buildQuickBeamCode() {
    const today = toDayKey();
    const allTasks = DB.tasks.filter(t => !t.done && t.dueDay >= addDays(today, -2))
      .sort((a, b) => (a.dueDay + (a.time || '99')).localeCompare(b.dueDay + (b.time || '99')));
    const allSess = DB.sessions.slice(0, 7);
    if (typeof CompressionStream === 'function') {
      // Adaptively fit within QR Version 20 (858 bytes incl. 43-byte Smart Link URL prefix) so multi-byte UTF-8 never truncates!
      const budgets = [
        [6, 7, 48, 20],
        [5, 6, 40, 18],
        [4, 5, 34, 16],
        [3, 4, 28, 14],
        [2, 3, 24, 12]
      ];
      let lastCode = '';
      for (const [maxT, maxS, titleBytes, subjBytes] of budgets) {
        const obj = {
          g: DB.settings.dailyGoalMins,
          t: allTasks.slice(0, maxT).map(t => [
            sliceUtf8Safe(t.title, titleBytes),
            sliceUtf8Safe(t.subject || 'Study', subjBytes),
            t.dueDay,
            t.time || ''
          ]),
          s: allSess.slice(0, maxS).map(s => [
            s.dayKey,
            s.secs || 60,
            sliceUtf8Safe(s.subject || 'Focus', 16)
          ])
        };
        lastCode = await deflateToGtask1(obj);
        if (buildSmartBeamUrl(lastCode).length <= 845) return lastCode;
      }
      return lastCode;
    }
    return JSON.stringify(DB);
  }

  async function importQuickBeamOrJsonWeb(rawInput) {
    const raw = extractQuickBeamPayload(rawInput);
    let parsedObj = null;
    if (raw.startsWith('{')) {
      parsedObj = safeJsonParse(raw);
    } else if (raw.startsWith('GTASK1:')) {
      if (typeof DecompressionStream !== 'function') throw new Error('Use .gtask JSON file on this browser');
      let compact = null;
      try {
        let b64 = raw.slice(7).trim().replace(/-/g, '+').replace(/_/g, '/');
        while (b64.length % 4) b64 += '=';
        const bin = atob(b64);
        const arr = new Uint8Array(bin.length);
        for (let i = 0; i < bin.length; i++) arr[i] = bin.charCodeAt(i);
        const ds = new DecompressionStream('deflate-raw');
        const writer = ds.writable.getWriter();
        writer.write(arr);
        writer.close();
        const jsonStr = await new Response(ds.readable).text();
        compact = safeJsonParse(jsonStr);
      } catch {
        throw new Error('Invalid or corrupted GTASK1 sync code');
      }
      if (!compact || typeof compact !== 'object') {
        throw new Error('Invalid or corrupted GTASK1 sync code');
      }
      parsedObj = {
        plans: [],
        tasks: (compact.t || []).map((r, i) => ({
          id: Date.now() + i,
          title: r[0] || 'Study task',
          subject: r[1] || 'Study',
          dueDay: r[2] || toDayKey(),
          time: r[3] || '',
          alarm: Boolean(r[3]),
          done: false
        })),
        sessions: (compact.s || []).map((r, i) => ({
          id: Date.now() + 500 + i,
          title: 'Synced Focus',
          subject: r[2] || 'Focus',
          dayKey: r[0] || toDayKey(),
          startMs: Date.now() - i * 1000,
          secs: Number(r[1]) || 60
        }))
      };
    } else {
      throw new Error('Expected GTASK1:... code or .gtask JSON');
    }

    const clean = sanitizeImportedState(parsedObj, DB.settings.hasEncryptedKey);
    const existingKeys = new Set(DB.tasks.map(t => `${t.dueDay}|${t.title.toLowerCase()}`));
    let tAdd = 0, pAdd = 0, sAdd = 0;
    clean.plans.forEach(pl => {
      if (!DB.plans.some(x => x.title.toLowerCase() === pl.title.toLowerCase())) {
        DB.plans.push(pl); pAdd++;
      }
    });
    clean.tasks.forEach(tk => {
      const k = `${tk.dueDay}|${tk.title.toLowerCase()}`;
      if (!existingKeys.has(k)) {
        DB.tasks.push(tk); existingKeys.add(k); tAdd++;
      }
    });
    const existStarts = new Set(DB.sessions.map(s => s.startMs));
    clean.sessions.forEach(ss => {
      if (!existStarts.has(ss.startMs)) {
        DB.sessions.push(ss); existStarts.add(ss.startMs); sAdd++;
      }
    });
    if (Array.isArray(clean.routineBlocks) && clean.routineBlocks.length) {
      const existRb = new Set((DB.routineBlocks || []).map(b => `${b.title.toLowerCase()}|${b.startMins}|${b.endMins}`));
      DB.routineBlocks = Array.isArray(DB.routineBlocks) ? DB.routineBlocks : [];
      clean.routineBlocks.forEach(rb => {
        const k = `${rb.title.toLowerCase()}|${rb.startMins}|${rb.endMins}`;
        if (!existRb.has(k)) { DB.routineBlocks.push(rb); existRb.add(k); }
      });
    }
    if (Array.isArray(clean.doubts) && clean.doubts.length) {
      const existDq = new Set((DB.doubts || []).map(d => d.question.toLowerCase()));
      DB.doubts = Array.isArray(DB.doubts) ? DB.doubts : [];
      clean.doubts.forEach(d => {
        if (!existDq.has(d.question.toLowerCase())) { DB.doubts.push(d); existDq.add(d.question.toLowerCase()); }
      });
    }
    if (Array.isArray(clean.distractions) && clean.distractions.length) {
      const existTs = new Set((DB.distractions || []).map(x => x.ts));
      DB.distractions = Array.isArray(DB.distractions) ? DB.distractions : [];
      clean.distractions.forEach(x => {
        if (!existTs.has(x.ts)) { DB.distractions.push(x); existTs.add(x.ts); }
      });
    }
    if (Array.isArray(clean.buddies) && clean.buddies.length) {
      DB.buddies = Array.isArray(DB.buddies) ? DB.buddies : [];
      clean.buddies.forEach(nb => {
        const idx = DB.buddies.findIndex(x => x.id === nb.id);
        if (idx >= 0) {
          if ((nb.updatedMs || 0) >= (DB.buddies[idx].updatedMs || 0)) DB.buddies[idx] = nb;
        } else {
          DB.buddies.push(nb);
        }
      });
      DB.buddies = DB.buddies.slice(0, 25);
    }
    saveState();
    return `Synced +${pAdd} plans, +${tAdd} tasks, +${sAdd} sessions!`;
  }

  /* ==================== FEATURE #11: STUDY BUDDY OFFLINE QR CODEC (GBUDDY1:) ==================== */
  function utf8ToBase64Url(str) {
    const bytes = new TextEncoder().encode(String(str || ''));
    let bin = '';
    for (let i = 0; i < bytes.length; i++) bin += String.fromCharCode(bytes[i]);
    return btoa(bin).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  }

  function base64UrlToUtf8(b64Url) {
    let b64 = String(b64Url || '').trim().replace(/-/g, '+').replace(/_/g, '/');
    while (b64.length % 4) b64 += '=';
    const bin = atob(b64);
    const arr = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) arr[i] = bin.charCodeAt(i);
    return new TextDecoder().decode(arr);
  }

  function buildMyBuddySnapshot() {
    const today = toDayKey();
    const streakDays = computeCurrentStreak();
    const bestStreak = Math.max(streakDays, computeBestStreak());
    const crestObj = [...MILESTONES].reverse().find(m => bestStreak >= m.days);
    const crest = crestObj ? crestObj.badge : 'Spark Starter';
    const d7 = Array.from({ length: 7 }, (_, i) => {
      const dk = addDays(today, -(6 - i));
      const secs = DB.sessions.filter(s => s.dayKey === dk).reduce((a, s) => a + (s.secs || 0), 0);
      return Math.min(1440, Math.round(secs / 60));
    });
    const todayMins = d7[6] || 0;
    const weekMins = d7.reduce((a, x) => a + x, 0);
    const ins = computeDistractionInsights();
    const activePlan = DB.plans.find(p => p.active) || DB.plans[0];
    let topSubj = activePlan ? activePlan.title : '';
    if (!topSubj && DB.sessions.length) {
      const sm = new Map();
      DB.sessions.slice(0, 30).forEach(s => {
        const k = s.subject || 'Focus';
        sm.set(k, (sm.get(k) || 0) + (s.secs || 0));
      });
      const best = Array.from(sm.entries()).sort((a, b) => b[1] - a[1])[0];
      if (best) topSubj = best[0];
    }
    if (!DB.settings.buddyId || !/^[A-Za-z0-9_-]{4,28}$/.test(DB.settings.buddyId)) {
      DB.settings.buddyId = `bd_${Math.random().toString(36).slice(2, 10)}`;
      saveState();
    }
    const nick = (DB.settings.buddyNickname || '').trim() || 'Study Scholar';
    return {
      v: 1,
      id: DB.settings.buddyId,
      n: sliceUtf8Safe(nick, 28),
      st: streakDays,
      bs: bestStreak,
      cr: sliceUtf8Safe(crest, 32),
      tm: todayMins,
      wm: weekMins,
      d7,
      pu: ins.purityPct,
      sb: DB.settings.buddyShareSubject !== false ? sliceUtf8Safe(topSubj, 28) : '',
      ts: Date.now()
    };
  }

  function buildStudyBuddyCode() {
    return `GBUDDY1:${utf8ToBase64Url(JSON.stringify(buildMyBuddySnapshot()))}`;
  }

  function buildSmartBuddyUrl(buddyCode) {
    return `https://bibhasmahata.github.io/GTask/#buddy=${buddyCode}`;
  }

  function extractStudyBuddyPayload(rawInput) {
    let s = String(rawInput || '').trim();
    if (!s) return '';
    try {
      if (s.includes('%3A') || s.includes('%3a')) s = decodeURIComponent(s);
    } catch {}
    const m = s.match(/GBUDDY1:[A-Za-z0-9_-]+/);
    return m ? m[0] : '';
  }

  function parseStudyBuddyCode(rawInput) {
    const tok = extractStudyBuddyPayload(rawInput);
    if (!tok.startsWith('GBUDDY1:')) throw new Error('Expected a GBUDDY1:... Study Buddy QR code or link');
    let obj = null;
    try {
      obj = safeJsonParse(base64UrlToUtf8(tok.slice(8)));
    } catch {
      throw new Error('Invalid or corrupted Study Buddy QR code');
    }
    if (!obj || typeof obj !== 'object' || Number(obj.v) !== 1) {
      throw new Error('Unsupported Study Buddy QR format');
    }
    const name = sanitizeStr(obj.n, 28, '').trim();
    if (!name) throw new Error('Study Buddy card has no nickname');
    const d7Raw = Array.isArray(obj.d7) ? obj.d7 : [];
    const d7 = Array.from({ length: 7 }, (_, i) => Math.max(0, Math.min(1440, Math.round(Number(d7Raw[i]) || 0))));
    const idRaw = String(obj.id || '').trim();
    return {
      id: /^[A-Za-z0-9_-]{4,28}$/.test(idRaw) ? idRaw : `bd_${utf8ToBase64Url(name.toLowerCase()).slice(0, 12)}`,
      name,
      streakDays: Math.max(0, Math.min(9999, Math.round(Number(obj.st) || 0))),
      bestStreak: Math.max(0, Math.min(9999, Math.round(Number(obj.bs) || 0))),
      crest: sanitizeStr(obj.cr, 36, 'Spark Starter').trim() || 'Spark Starter',
      todayMins: Math.max(0, Math.min(1440, Math.round(Number(obj.tm) || 0))),
      weekMins: Math.max(0, Math.min(10080, Math.round(Number(obj.wm) || d7.reduce((a, x) => a + x, 0)))),
      d7,
      purityPct: Math.max(0, Math.min(100, Math.round(Number(obj.pu ?? 100)))),
      subject: sanitizeStr(obj.sb, 32, '').trim(),
      updatedMs: Date.now()
    };
  }

  function mergeStudyBuddyFromCode(rawInput) {
    const buddy = parseStudyBuddyCode(rawInput);
    if (buddy.id === DB.settings.buddyId) {
      throw new Error('That is your own Study Buddy QR card — scan a friend\'s card!');
    }
    DB.buddies = Array.isArray(DB.buddies) ? DB.buddies : [];
    const idx = DB.buddies.findIndex(x => x.id === buddy.id || x.name.toLowerCase() === buddy.name.toLowerCase());
    const isUpdate = idx >= 0;
    if (isUpdate) {
      DB.buddies[idx] = buddy;
    } else {
      DB.buddies.unshift(buddy);
    }
    DB.buddies = DB.buddies.sort((a, b) => (b.updatedMs || 0) - (a.updatedMs || 0)).slice(0, 25);
    saveState();
    return { buddy, isUpdate };
  }

  function paintWebBuddyQr() {
    const cv = $('web-buddy-qr-canvas');
    if (!cv) return;
    try {
      const code = buildStudyBuddyCode();
      const payload = UI.buddyMode === 'raw' ? code : buildSmartBuddyUrl(code);
      const info = WebQrMatrix.drawToCanvas(cv, payload);
      const st = $('web-buddy-qr-stats');
      if (st) st.textContent = `QR v${info.ver} (${info.size}×${info.size}) · Zero tasks/notes inside · 100% offline`;
    } catch (err) {
      const st = $('web-buddy-qr-stats');
      if (st) st.textContent = err.message || 'Could not generate Buddy QR';
    }
  }

  function checkIncomingBuddyHash() {
    const h = String(window.location.hash || '');
    if (!h.includes('buddy=')) return false;
    const tok = extractStudyBuddyPayload(h);
    if (!tok.startsWith('GBUDDY1:')) return false;
    try {
      history.replaceState(null, '', window.location.pathname + window.location.search);
    } catch {}
    try {
      const preview = parseStudyBuddyCode(tok);
      UI.incomingBuddyCode = tok;
      UI.incomingBuddyPreview = preview;
      UI.modal = 'incomingBuddy';
      render();
      return true;
    } catch {
      toast('Invalid or corrupted #buddy Study Buddy link');
      return false;
    }
  }

  /* ==================== FEATURE #12: 1080×1920 (9:16) SHAREABLE STORY CARDS ==================== */
  function openStoryCardModal(planId = null) {
    const today = toDayKey();
    const plan = (planId ? DB.plans.find(p => p.id === planId) : null) || DB.plans.find(p => p.active) || DB.plans[0] || null;
    const activeSet = getRealActiveDaySet();
    let dayNum = Math.max(1, activeSet.size || computeCurrentStreak() || 1);
    let courseTitle = 'Deep Focus';
    let milestoneLine = '';

    if (plan) {
      courseTitle = plan.title.slice(0, 44);
      const prog = computePlanProgress(plan);
      const lec = computeLectureForecast(plan);
      if (prog.done > 0) dayNum = prog.done;
      else if (plan.startDay && plan.startDay <= today) {
        dayNum = Math.max(1, Math.round((parseDayKey(today) - parseDayKey(plan.startDay)) / 86400000) + 1);
      }
      if (lec) {
        milestoneLine = `Lecture ${lec.done} of ${lec.total} (${lec.pct}%) completed`;
      } else {
        milestoneLine = `${prog.done}/${prog.total} roadmap blocks (${prog.pct}%)`;
      }
    } else {
      const sm = new Map();
      DB.sessions.forEach(s => sm.set(s.subject || 'Focus', (sm.get(s.subject || 'Focus') || 0) + (s.secs || 0)));
      const top = Array.from(sm.entries()).sort((a, b) => b[1] - a[1])[0];
      if (top) courseTitle = top[0].slice(0, 44);
      const doneToday = DB.tasks.filter(t => t.dueDay === today && t.done);
      if (doneToday.length) milestoneLine = doneToday[0].title.slice(0, 68);
      else milestoneLine = `${computeCurrentStreak()}-day streak · Consistent daily deep work`;
    }

    UI.storyDraft = {
      dayNum,
      courseTitle,
      milestoneLine,
      vibe: UI.storyDraft ? (UI.storyDraft.vibe || 0) : 0
    };
    UI.modal = 'storyCard';
    render();
  }

  function syncStoryDraftInputs() {
    const dInp = $('story-day-inp');
    const cInp = $('story-course-inp');
    const mInp = $('story-mile-inp');
    if (dInp) UI.storyDraft.dayNum = Math.max(1, Math.min(9999, Math.round(Number(dInp.value) || 1)));
    if (cInp) UI.storyDraft.courseTitle = (cInp.value || '').trim().slice(0, 44) || 'Deep Work';
    if (mInp) UI.storyDraft.milestoneLine = (mInp.value || '').trim().slice(0, 72);
  }

  function renderStoryCardCanvas(targetCanvas = null) {
    const cvs = targetCanvas || document.createElement('canvas');
    cvs.width = 1080;
    cvs.height = 1920;
    const ctx = cvs.getContext('2d');
    const sd = UI.storyDraft || { dayNum: 1, courseTitle: 'Deep Work', milestoneLine: '', vibe: 0 };
    const activePal = getActivePalette();

    const vibes = [
      { bg1: activePal.dark ? activePal.bg : '#0F172A', bg2: activePal.dark ? activePal.card : '#1E293B', card: 'rgba(255,255,255,0.06)', line: 'rgba(255,255,255,0.16)', ink: '#F8FAFC', mute: '#94A3B8', acc: activePal.acc, ok: activePal.ok },
      { bg1: '#050505', bg2: '#17130B', card: 'rgba(217,182,107,0.08)', line: 'rgba(217,182,107,0.32)', ink: '#FAF6EC', mute: '#B6AC99', acc: '#EAB308', ok: '#4ADE80' },
      { bg1: '#070D1F', bg2: '#1A1136', card: 'rgba(56,189,248,0.08)', line: 'rgba(56,189,248,0.28)', ink: '#F0F9FF', mute: '#93B4D4', acc: '#38BDF8', ok: '#2DD4BF' }
    ];
    const pal = vibes[(Number(sd.vibe) || 0) % vibes.length];

    const today = toDayKey();
    const streakDays = computeCurrentStreak();
    const bestStreak = Math.max(streakDays, computeBestStreak());
    const crestObj = [...MILESTONES].reverse().find(m => bestStreak >= m.days);
    const crestName = crestObj ? crestObj.badge : 'Spark Starter';
    const last7 = Array.from({ length: 7 }, (_, i) => {
      const dk = addDays(today, -(6 - i));
      const secs = DB.sessions.filter(s => s.dayKey === dk).reduce((a, s) => a + (s.secs || 0), 0);
      const dt = parseDayKey(dk);
      return { lbl: dt.toLocaleDateString('en-US', { weekday: 'short' }).slice(0, 3), mins: Math.round(secs / 60) };
    });
    const weekMins = last7.reduce((a, x) => a + x.mins, 0);
    const todayMins = last7[6].mins;
    const fmtM = m => m >= 60 ? (m % 60 ? `${Math.floor(m / 60)}h ${m % 60}m` : `${Math.floor(m / 60)}h`) : `${m}m`;
    const rRect = (x, y, w, h, r) => { ctx.beginPath(); ctx.roundRect(x, y, w, h, r); };

    // Background gradient + ambient radial glow
    const bgG = ctx.createLinearGradient(0, 0, 1080, 1920);
    bgG.addColorStop(0, pal.bg1);
    bgG.addColorStop(1, pal.bg2);
    ctx.fillStyle = bgG;
    ctx.fillRect(0, 0, 1080, 1920);

    const glow = ctx.createRadialGradient(840, 340, 40, 840, 340, 620);
    glow.addColorStop(0, `${pal.acc}44`);
    glow.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = glow;
    ctx.fillRect(0, 0, 1080, 1920);

    // Outer Story Frame
    rRect(56, 72, 968, 1776, 56);
    ctx.fillStyle = 'rgba(10,14,24,0.42)';
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = pal.line;
    ctx.stroke();

    // Top Pill & Date
    rRect(112, 136, 438, 56, 28);
    ctx.fillStyle = pal.card;
    ctx.fill();
    ctx.strokeStyle = pal.line;
    ctx.lineWidth = 1.5;
    ctx.stroke();
    ctx.fillStyle = pal.acc;
    ctx.font = '800 23px Inter, system-ui, sans-serif';
    ctx.fillText('✦ GTASK · DAILY PROOF OF WORK', 142, 172);

    ctx.fillStyle = pal.mute;
    ctx.font = '700 25px Inter, system-ui, sans-serif';
    ctx.textAlign = 'right';
    ctx.fillText(formatLongDate(today), 968, 173);
    ctx.textAlign = 'left';

    // Giant "DAY X" Hero
    ctx.fillStyle = pal.acc;
    ctx.font = '900 44px Inter, system-ui, sans-serif';
    ctx.fillText('CONSISTENCY LOG', 116, 304);

    ctx.fillStyle = pal.ink;
    ctx.font = '900 168px Inter, system-ui, sans-serif';
    ctx.fillText(`Day ${sd.dayNum}`, 110, 466);

    // Wrapped "of [Course/Subject]"
    ctx.fillStyle = pal.acc;
    ctx.font = '800 60px Inter, system-ui, sans-serif';
    const words = `of ${sd.courseTitle}`.split(/\s+/);
    let line = '', ty = 556, lineCnt = 0;
    for (const w of words) {
      const test = line ? `${line} ${w}` : w;
      if (ctx.measureText(test).width > 840 && line) {
        ctx.fillText(line, 116, ty);
        line = w;
        ty += 72;
        lineCnt++;
        if (lineCnt >= 2) break;
      } else {
        line = test;
      }
    }
    if (line && lineCnt < 2) {
      ctx.fillText(line, 116, ty);
      ty += 72;
    }

    // Highlight Milestone Card
    const mileY = Math.max(664, ty + 16);
    rRect(112, mileY, 856, 146, 30);
    ctx.fillStyle = pal.card;
    ctx.fill();
    ctx.strokeStyle = pal.line;
    ctx.lineWidth = 2;
    ctx.stroke();
    ctx.fillStyle = pal.ok;
    ctx.font = '800 22px Inter, system-ui, sans-serif';
    ctx.fillText('TODAY’S HIGHLIGHT', 148, mileY + 48);
    ctx.fillStyle = pal.ink;
    ctx.font = '700 32px Inter, system-ui, sans-serif';
    const hl = (sd.milestoneLine || `${fmtM(todayMins)} focused today · Zero shortcuts`).slice(0, 52);
    ctx.fillText(hl, 148, mileY + 102);

    // 7-Day Rhythm Chart Box
    const chartY = mileY + 184;
    rRect(112, chartY, 856, 470, 36);
    ctx.fillStyle = pal.card;
    ctx.fill();
    ctx.fillStyle = pal.mute;
    ctx.font = '800 24px Inter, system-ui, sans-serif';
    ctx.fillText(`LAST 7 DAYS RHYTHM · ${fmtM(weekMins).toUpperCase()} TOTAL`, 152, chartY + 58);

    const maxM = Math.max(DB.settings.dailyGoalMins || 180, 90, ...last7.map(x => x.mins + 15));
    const colW = (856 - 80) / 7;
    last7.forEach((d, idx) => {
      const cx = 152 + colW * (idx + 0.5);
      const barTop = chartY + 108;
      const barH = 268;
      rRect(cx - 25, barTop, 50, barH, 25);
      ctx.fillStyle = 'rgba(255,255,255,0.07)';
      ctx.fill();
      if (d.mins > 0) {
        const fh = Math.max(50, barH * Math.min(1, d.mins / maxM));
        rRect(cx - 25, barTop + barH - fh, 50, fh, 25);
        const g = ctx.createLinearGradient(0, barTop + barH - fh, 0, barTop + barH);
        g.addColorStop(0, pal.ok);
        g.addColorStop(1, pal.acc);
        ctx.fillStyle = g;
        ctx.fill();
      }
      ctx.fillStyle = idx === 6 ? pal.acc : pal.mute;
      ctx.font = `${idx === 6 ? '800' : '600'} 25px Inter, system-ui, sans-serif`;
      ctx.textAlign = 'center';
      ctx.fillText(d.lbl, cx, barTop + barH + 48);
    });
    ctx.textAlign = 'left';

    // 3 Bottom KPI Tiles
    const kpiY = chartY + 508;
    const tiles = [
      ['STREAK', `${streakDays}d`, `Best ${bestStreak}d`, pal.acc],
      ['TODAY FLOW', fmtM(todayMins), `Goal ${Math.round((DB.settings.dailyGoalMins || 180) / 60)}h`, pal.ok],
      ['CREST TIER', crestName.slice(0, 13), `${computeDistractionInsights().purityPct}% Pure Flow`, pal.acc]
    ];
    tiles.forEach(([k, v, sub, col], idx) => {
      const tx = 112 + idx * 294;
      rRect(tx, kpiY, 268, 224, 30);
      ctx.fillStyle = pal.card;
      ctx.fill();
      ctx.strokeStyle = pal.line;
      ctx.lineWidth = 1.5;
      ctx.stroke();
      ctx.fillStyle = col;
      ctx.font = '800 21px Inter, system-ui, sans-serif';
      ctx.fillText(k, tx + 26, kpiY + 50);
      ctx.fillStyle = pal.ink;
      ctx.font = '900 40px Inter, system-ui, sans-serif';
      ctx.fillText(v, tx + 26, kpiY + 118);
      ctx.fillStyle = pal.mute;
      ctx.font = '600 23px Inter, system-ui, sans-serif';
      ctx.fillText(sub, tx + 26, kpiY + 168);
    });

    // Organic Brand Watermark Footer
    ctx.fillStyle = pal.ink;
    ctx.font = '800 28px Inter, system-ui, sans-serif';
    ctx.fillText('GTask · Offline Study Planner & Flip-to-Focus', 112, 1756);
    ctx.fillStyle = pal.mute;
    ctx.font = '600 23px Inter, system-ui, sans-serif';
    ctx.fillText('bibhasmahata.github.io/GTask  ·  Zero ads · Zero cloud tracking', 112, 1796);

    return cvs;
  }

  function paintStoryCardPreview() {
    const cv = $('story-preview-canvas');
    if (cv) renderStoryCardCanvas(cv);
  }

  function exportStoryCardPng(tryWebShare = false, caption = '') {
    const cvs = renderStoryCardCanvas(null);
    const sd = UI.storyDraft || { dayNum: 1, courseTitle: 'Study' };
    const slug = sd.courseTitle.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '').slice(0, 24) || 'study';
    const fname = `gtask-day-${sd.dayNum}-${slug}-story.png`;
    cvs.toBlob(async blob => {
      if (!blob) return;
      if (tryWebShare && navigator.canShare) {
        try {
          const file = new File([blob], fname, { type: 'image/png' });
          if (navigator.canShare({ files: [file] })) {
            await navigator.share({ title: `Day ${sd.dayNum} of ${sd.courseTitle}`, text: caption, files: [file] });
            return;
          }
        } catch {}
      }
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = fname;
      a.click();
      setTimeout(() => URL.revokeObjectURL(url), 3000);
      toast(`Downloaded 1080×1920 Story Card (Day ${sd.dayNum})!`);
    }, 'image/png');
  }

  /* ==================== FEATURE #13: PURE-JS VECTOR STUDY REPORT PDF GENERATOR ==================== */
  function toPdfSafeAscii(str) {
    return String(str ?? '')
      .replace(/[•✦·]/g, '-')
      .replace(/[—–]/g, '-')
      .replace(/[“”]/g, '"')
      .replace(/[‘’]/g, "'")
      .replace(/→/g, '->')
      .replace(/[^\x20-\x7E]/g, '')
      .replace(/\\/g, '\\\\')
      .replace(/\(/g, '\\(')
      .replace(/\)/g, '\\)')
      .trim();
  }

  function generateStudyReportPdfBytes(periodDays = 30) {
    const today = toDayKey();
    const cutKey = addDays(today, -(Math.max(7, periodDays) - 1));
    const streakDays = computeCurrentStreak();
    const bestStreak = Math.max(streakDays, computeBestStreak());
    const sh = computeStreakShieldStatus();
    const ins = computeDistractionInsights();

    const periodSess = DB.sessions.filter(s => s.dayKey >= cutKey).sort((a, b) => (b.startMs || 0) - (a.startMs || 0));
    const totalSecs = periodSess.reduce((a, s) => a + (s.secs || 0), 0);
    const totalHrs = (totalSecs / 3600).toFixed(1);
    const activeDaysInPeriod = new Set(periodSess.filter(s => (s.secs || 0) >= 60).map(s => s.dayKey)).size;
    const doneTasksPeriod = DB.tasks.filter(t => t.done && t.dueDay >= cutKey && t.dueDay <= today).length;
    const pendingTasksTotal = DB.tasks.filter(t => !t.done).length;
    const crestObj = [...MILESTONES].reverse().find(m => bestStreak >= m.days);
    const crestName = crestObj ? crestObj.badge : 'Spark Starter';

    const last14 = Array.from({ length: 14 }, (_, i) => {
      const dk = addDays(today, -(13 - i));
      const mins = Math.round(DB.sessions.filter(s => s.dayKey === dk).reduce((a, s) => a + (s.secs || 0), 0) / 60);
      return { dk, lbl: dk.slice(5), mins };
    });

    const subjMap = new Map();
    periodSess.forEach(s => {
      const k = s.subject || 'Focus';
      subjMap.set(k, (subjMap.get(k) || 0) + (s.secs || 0));
    });
    const subjRows = Array.from(subjMap.entries()).sort((a, b) => b[1] - a[1]).slice(0, 6);

    const PW = 595.28, PH = 841.89;
    const pages = [];
    let cmds = [];
    let curY = PH - 48;

    const pushPage = () => {
      if (cmds.length) pages.push(cmds);
      cmds = [];
      curY = PH - 54;
    };
    const ensureSpace = needed => {
      if (curY - needed < 62) pushPage();
    };
    const rectFill = (x, yTop, w, h, r, g, b) => {
      const pdfY = (yTop - h).toFixed(2);
      cmds.push(`${r.toFixed(3)} ${g.toFixed(3)} ${b.toFixed(3)} rg ${x.toFixed(2)} ${pdfY} ${w.toFixed(2)} ${h.toFixed(2)} re f`);
    };
    const rectStroke = (x, yTop, w, h, r, g, b, lw = 0.8) => {
      const pdfY = (yTop - h).toFixed(2);
      cmds.push(`${lw.toFixed(2)} w ${r.toFixed(3)} ${g.toFixed(3)} ${b.toFixed(3)} RG ${x.toFixed(2)} ${pdfY} ${w.toFixed(2)} ${h.toFixed(2)} re S`);
    };
    const textAt = (x, yBaseline, size, bold, r, g, b, rawStr) => {
      const safe = toPdfSafeAscii(rawStr);
      if (!safe) return;
      cmds.push(`BT /${bold ? 'F2' : 'F1'} ${size} Tf ${r.toFixed(3)} ${g.toFixed(3)} ${b.toFixed(3)} rg 1 0 0 1 ${x.toFixed(2)} ${yBaseline.toFixed(2)} Tm (${safe}) Tj ET`);
    };

    // Page 1 Header Banner
    rectFill(38, PH - 34, PW - 76, 76, 0.071, 0.106, 0.184);
    textAt(56, PH - 62, 18, true, 0.98, 0.98, 1.0, 'GTask Study Accountability Report');
    const studentName = (DB.settings.buddyNickname || '').trim();
    const subHdr = `${studentName ? `Student: ${studentName}  |  ` : ''}Window: ${cutKey} to ${today} (${periodDays}d)  |  Generated offline v${WEB_APP_VERSION}`;
    textAt(56, PH - 82, 9.5, false, 0.72, 0.80, 0.92, subHdr);
    textAt(56, PH - 97, 8.5, false, 0.34, 0.83, 0.60, 'Verified Local-First Log (Focus Timer, Tasks, Roadmaps & Streak Shields)');
    curY = PH - 126;

    // 4 KPI Boxes
    const kpis = [
      ['FOCUS LOGGED (30D)', `${totalHrs} hrs`, `${periodSess.length} sessions / ${activeDaysInPeriod} active days`],
      ['UNBROKEN STREAK', `${streakDays} days`, `Best ${bestStreak}d | Crest: ${crestName}`],
      ['TASKS COMPLETED', `${doneTasksPeriod} done`, `${pendingTasksTotal} open tasks | Shields: ${sh.available}/${sh.maxHeld}`],
      ['FOCUS PURITY', `${ins.purityPct}% pure`, `${ins.total7d} distractions (7d) | Goal ${Math.round((DB.settings.dailyGoalMins || 180) / 60)}h/d`]
    ];
    const boxW = (PW - 76 - 24) / 4;
    kpis.forEach(([k, v, sub], idx) => {
      const bx = 38 + idx * (boxW + 8);
      rectFill(bx, curY, boxW, 64, 0.965, 0.973, 0.988);
      rectStroke(bx, curY, boxW, 64, 0.84, 0.87, 0.92, 0.8);
      textAt(bx + 10, curY - 17, 7.5, true, 0.02, 0.45, 0.70, k);
      textAt(bx + 10, curY - 37, 15, true, 0.08, 0.11, 0.18, v);
      textAt(bx + 10, curY - 52, 7.2, false, 0.36, 0.42, 0.50, sub.slice(0, 32));
    });
    curY -= 82;

    // 14-Day Focus Bar Chart
    ensureSpace(135);
    textAt(38, curY, 12, true, 0.08, 0.11, 0.18, '1. Daily Focus Rhythm (Last 14 Days)');
    curY -= 10;
    rectFill(38, curY, PW - 76, 108, 0.98, 0.985, 0.995);
    rectStroke(38, curY, PW - 76, 108, 0.85, 0.88, 0.93, 0.8);
    const max14 = Math.max(DB.settings.dailyGoalMins || 180, 60, ...last14.map(d => d.mins));
    const slotW = (PW - 108) / 14;
    last14.forEach((d, i) => {
      const cx = 54 + i * slotW;
      const bh = d.mins > 0 ? Math.max(4, (d.mins / max14) * 66) : 2;
      const baseTop = curY - 84 + bh;
      if (d.mins > 0) rectFill(cx + 4, baseTop, slotW - 10, bh, 0.02, 0.45, 0.70);
      else rectFill(cx + 4, curY - 82, slotW - 10, 2, 0.82, 0.85, 0.90);
      if (d.mins > 0) textAt(cx + 3, baseTop + 4, 6.8, true, 0.15, 0.22, 0.32, `${d.mins}m`);
      textAt(cx + 2, curY - 97, 6.8, false, 0.38, 0.43, 0.52, d.lbl);
    });
    curY -= 126;

    // Section 2: Active Study Plans & Course Expiry Forecasts
    ensureSpace(70);
    textAt(38, curY, 12, true, 0.08, 0.11, 0.18, '2. Study Roadmaps & Course Lecture Forecasts');
    curY -= 14;
    if (DB.plans.length) {
      DB.plans.slice(0, 5).forEach(pl => {
        ensureSpace(44);
        const prog = computePlanProgress(pl);
        const lec = computeLectureForecast(pl);
        rectFill(38, curY, PW - 76, 38, 0.97, 0.975, 0.99);
        rectStroke(38, curY, PW - 76, 38, 0.85, 0.88, 0.93, 0.7);
        textAt(48, curY - 14, 10, true, 0.08, 0.11, 0.18, `${pl.title.slice(0, 48)} (${prog.pct}% roadmap${pl.active ? ' - Active' : ''})`);
        const detail = lec
          ? `Lectures: ${lec.done}/${lec.total} (${lec.pct}%) | ${lec.headline.slice(0, 62)}`
          : `Days completed: ${prog.done}/${prog.total}${pl.targetDay ? ` | Target deadline: ${pl.targetDay}` : ''}`;
        textAt(48, curY - 28, 8.2, false, 0.30, 0.36, 0.45, detail.slice(0, 92));
        curY -= 44;
      });
    } else {
      textAt(44, curY - 8, 9.5, false, 0.40, 0.45, 0.53, 'No structured study roadmaps imported yet.');
      curY -= 24;
    }
    curY -= 8;

    // Section 3: Subject Time Breakdown
    ensureSpace(70);
    textAt(38, curY, 12, true, 0.08, 0.11, 0.18, `3. Time by Subject (Last ${periodDays} Days)`);
    curY -= 14;
    if (subjRows.length) {
      const maxS = Math.max(60, subjRows[0][1]);
      subjRows.forEach(([subj, secs]) => {
        ensureSpace(22);
        textAt(44, curY - 11, 9.5, true, 0.12, 0.16, 0.24, subj.slice(0, 28));
        rectFill(205, curY - 3, 270, 10, 0.90, 0.92, 0.96);
        const fw = Math.max(6, (secs / maxS) * 270);
        rectFill(205, curY - 3, fw, 10, 0.0, 0.62, 0.45);
        textAt(486, curY - 11, 9, true, 0.20, 0.26, 0.35, fmtDur(secs));
        curY -= 19;
      });
    } else {
      textAt(44, curY - 8, 9.5, false, 0.40, 0.45, 0.53, 'No focus sessions recorded in this reporting window.');
      curY -= 22;
    }
    curY -= 10;

    // Section 4: Study Buddies Snapshot (if any)
    if (Array.isArray(DB.buddies) && DB.buddies.length) {
      ensureSpace(56);
      textAt(38, curY, 12, true, 0.08, 0.11, 0.18, '4. Offline Study Buddies Accountability');
      curY -= 14;
      DB.buddies.slice(0, 5).forEach(b => {
        ensureSpace(19);
        const line = `${b.name}: ${b.streakDays}d streak (Best ${b.bestStreak}d) | Crest: ${b.crest} | 7d Focus: ${(b.weekMins / 60).toFixed(1)}h | ${b.purityPct}% Pure`;
        textAt(44, curY - 10, 9, false, 0.16, 0.22, 0.30, line.slice(0, 98));
        curY -= 17;
      });
      curY -= 8;
    }

    // Section 5: Recent Focus Sessions & Reflections Log
    ensureSpace(64);
    const secNum = (Array.isArray(DB.buddies) && DB.buddies.length) ? '5' : '4';
    textAt(38, curY, 12, true, 0.08, 0.11, 0.18, `${secNum}. Recent Focus Sessions & Reflection Notes`);
    curY -= 16;
    if (periodSess.length) {
      periodSess.slice(0, 24).forEach(s => {
        const hasNote = Boolean(s.note && s.note.trim());
        ensureSpace(hasNote ? 30 : 18);
        const dt = new Date(s.startMs || Date.now());
        const hm = `${pad2(dt.getHours())}:${pad2(dt.getMinutes())}`;
        const row = `${s.dayKey} ${hm}  |  ${fmtDur(s.secs).padEnd(7, ' ')}  |  [${(s.subject || 'Focus').slice(0, 16)}] ${s.title.slice(0, 44)}${s.distractions ? ` (${s.distractions}x distracted)` : ''}`;
        textAt(44, curY - 10, 8.6, false, 0.12, 0.16, 0.24, row.slice(0, 102));
        curY -= 15;
        if (hasNote) {
          textAt(58, curY - 8, 8.0, false, 0.35, 0.42, 0.52, `Note: ${s.note.trim().slice(0, 90)}`);
          curY -= 14;
        }
      });
    } else {
      textAt(44, curY - 8, 9.5, false, 0.40, 0.45, 0.53, 'Complete a Flip-to-Focus session or log study time to populate the session table.');
      curY -= 20;
    }

    pushPage();

    // Add page footers
    pages.forEach((pCmds, idx) => {
      pCmds.push(`0.85 0.88 0.92 RG 0.6 w 38 42 m ${(PW - 38).toFixed(2)} 42 l S`);
      const foot = toPdfSafeAscii(`Page ${idx + 1} of ${pages.length}  |  GTask v${WEB_APP_VERSION} Offline-First Study Report  |  https://bibhasmahata.github.io/GTask/`);
      pCmds.push(`BT /F1 8 Tf 0.42 0.47 0.55 rg 1 0 0 1 38 28 Tm (${foot}) Tj ET`);
    });

    // Assemble valid ISO PDF-1.4 binary with exact byte-offset xref table
    const objects = [];
    // 1: Catalog, 2: Pages, 3: Helvetica, 4: Helvetica-Bold
    const pageObjIds = [];
    let nextId = 5;
    const contentPairs = pages.map(pCmds => {
      const pId = nextId++;
      const cId = nextId++;
      pageObjIds.push(pId);
      return { pId, cId, stream: pCmds.join('\n') };
    });

    objects[1] = `1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n`;
    objects[2] = `2 0 obj\n<< /Type /Pages /Kids [${pageObjIds.map(id => `${id} 0 R`).join(' ')}] /Count ${pageObjIds.length} >>\nendobj\n`;
    objects[3] = `3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n`;
    objects[4] = `4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n`;

    const enc = new TextEncoder();
    contentPairs.forEach(({ pId, cId, stream }) => {
      const streamBytes = enc.encode(stream).length;
      objects[pId] = `${pId} 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ${PW.toFixed(2)} ${PH.toFixed(2)}] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents ${cId} 0 R >>\nendobj\n`;
      objects[cId] = `${cId} 0 obj\n<< /Length ${streamBytes} >>\nstream\n${stream}\nendstream\nendobj\n`;
    });

    const chunks = [];
    let offset = 0;
    const pushStr = s => {
      const b = enc.encode(s);
      chunks.push(b);
      offset += b.length;
    };

    pushStr('%PDF-1.4\n%\xE2\xE3\xCF\xD3\n');
    const offsets = [0];
    for (let id = 1; id < nextId; id++) {
      offsets[id] = offset;
      pushStr(objects[id]);
    }
    const xrefStart = offset;
    pushStr(`xref\n0 ${nextId}\n0000000000 65535 f \n`);
    for (let id = 1; id < nextId; id++) {
      pushStr(`${String(offsets[id]).padStart(10, '0')} 00000 n \n`);
    }
    pushStr(`trailer\n<< /Size ${nextId} /Root 1 0 R >>\nstartxref\n${xrefStart}\n%%EOF\n`);

    const out = new Uint8Array(offset);
    let ptr = 0;
    chunks.forEach(c => { out.set(c, ptr); ptr += c.length; });
    return out;
  }

  function downloadStudyReportPdf(periodDays = 30) {
    try {
      const bytes = generateStudyReportPdfBytes(periodDays);
      const blob = new Blob([bytes], { type: 'application/pdf' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `GTask_Study_Report_${toDayKey()}.pdf`;
      a.click();
      setTimeout(() => URL.revokeObjectURL(url), 4000);
      toast('📄 Downloaded Study Accountability Report (PDF)!');
    } catch (err) {
      recordLocalDiagnostic('pdf', err && err.message ? err.message : 'PDF export failed', 'downloadStudyReportPdf');
      toast('Could not generate PDF report');
    }
  }

  /* ==================== FEATURE #15: SANITIZED BUG REPORT BUILDER ==================== */
  function buildBugReportMarkdown() {
    const logs = getLocalDiagnostics().slice(0, 15);
    const lines = [
      '### Describe what happened',
      '_(Briefly describe what you expected vs. what occurred)_',
      '',
      '### Sanitized Local Environment (Zero personal tasks/notes included)',
      `- **GTask Web Version:** v${WEB_APP_VERSION}`,
      `- **Theme / Font Scale / Reduce Motion:** ${DB.settings.theme} / ${DB.settings.fontScale || 100}% / ${Boolean(DB.settings.reduceMotion)}`,
      `- **Aggregate Counts:** ${DB.plans.length} plans, ${DB.tasks.length} tasks, ${DB.sessions.length} sessions, ${(DB.buddies || []).length} buddies`,
      `- **Viewport:** ${window.innerWidth}×${window.innerHeight}`,
      '',
      '### Local Diagnostic Ring Buffer (Last 15 sanitized events)',
      '```text',
      ...(logs.length
        ? logs.map(l => `[${l.iso}] ${l.kind.toUpperCase()} (${l.src || 'app'}): ${l.msg}${l.stack ? '\n  ' + l.stack : ''}`)
        : ['No runtime errors recorded in local ring buffer.']),
      '```'
    ];
    return lines.join('\n');
  }

  function buildGitHubBugIssueUrl(reportMd) {
    const title = encodeURIComponent(`[Bug Report v${WEB_APP_VERSION}] `);
    const body = encodeURIComponent(String(reportMd || '').slice(0, 3600));
    return `${BUG_REPORT_BASE_URL}?title=${title}&body=${body}`;
  }

  /* ==================== SEASONAL AMBIENT CANVAS (WINTER NOEL, MONSOON RAIN, AUTUMN STUDY) ==================== */
  let xmasRaf = null;
  let xmasFlakes = null;
  let xmasDrift = 0.35;
  let xmasSantaActive = false;
  let xmasSantaProg = 0;
  let xmasLastSantaMs = 0;
  let xmasLastCheckMs = 0;

  function syncChristmasCanvas() {
    const isXmas = DB.settings.theme === 'Winter Noel';
    const ambientKind = resolveLiveAmbientKind();
    const hasAmbient = ambientKind !== 'none';
    document.body.classList.toggle('theme-christmas', isXmas);
    const forest = $('christmas-forest-bg');
    if (forest) forest.classList.toggle('hidden', !isXmas);
    const canvas = $('christmas-canvas');
    if (!canvas) return;
    if (!hasAmbient || isReducedMotionPreferred()) {
      canvas.classList.add('hidden');
      if (xmasRaf) { cancelAnimationFrame(xmasRaf); xmasRaf = null; }
      return;
    }
    canvas.classList.remove('hidden');
    if (xmasRaf) return;

    if (!xmasFlakes) {
      xmasFlakes = Array.from({ length: 48 }, (_, idx) => ({
        x: Math.random(),
        y: Math.random(),
        r: 1.4 + Math.random() * 2.8,
        sy: 0.025 + Math.random() * 0.048,
        amp: 0.006 + Math.random() * 0.015,
        freq: 0.7 + Math.random() * 1.3,
        ph: Math.random() * Math.PI * 2,
        a: 0.32 + Math.random() * 0.55,
        ci: idx % 3
      }));
    }

    let lastTs = 0;
    const step = ts => {
      const kind = resolveLiveAmbientKind();
      if (kind === 'none') { xmasRaf = null; return; }
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const rect = canvas.getBoundingClientRect();
      const w = Math.max(1, rect.width || window.innerWidth);
      const h = Math.max(1, rect.height || window.innerHeight);
      if (canvas.width !== Math.round(w * dpr) || canvas.height !== Math.round(h * dpr)) {
        canvas.width = Math.round(w * dpr);
        canvas.height = Math.round(h * dpr);
      }
      const ctx = canvas.getContext('2d');
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      ctx.clearRect(0, 0, w, h);

      const dt = lastTs ? Math.min(0.05, (ts - lastTs) / 1000) : 0.016;
      lastTs = ts;
      const tSec = ts / 1000;

      if (kind === 'rain') {
        ctx.strokeStyle = 'rgba(56,189,248,0.24)';
        ctx.lineWidth = 1.4;
        ctx.lineCap = 'round';
        for (const f of xmasFlakes) {
          f.y += (0.55 + f.sy * 8) * dt;
          f.x -= 0.07 * dt;
          if (f.y > 1.05) { f.y = -0.05; f.x = Math.random() * 1.08; }
          const sx = f.x * w, sy = f.y * h;
          ctx.beginPath();
          ctx.moveTo(sx, sy);
          ctx.lineTo(sx - 5, sy + 16 + f.r * 3);
          ctx.stroke();
        }
        xmasRaf = requestAnimationFrame(step);
        return;
      }

      if (kind === 'petals') {
        const petalCols = ['rgba(244,114,182,0.34)', 'rgba(251,207,232,0.44)', 'rgba(236,72,153,0.28)'];
        for (let i = 0; i < 26; i++) {
          const f = xmasFlakes[i];
          f.y += (0.032 + f.sy * 0.75) * dt;
          if (f.y > 1.04) { f.y = -0.04; f.x = Math.random(); }
          const sx = (f.x + Math.sin(tSec * f.freq + f.ph) * f.amp * 2.2) * w;
          const sy = f.y * h;
          ctx.save();
          ctx.translate(sx, sy);
          ctx.rotate(tSec * 0.7 + f.ph);
          ctx.fillStyle = petalCols[f.ci || 0];
          ctx.beginPath();
          ctx.ellipse(0, 0, 4.2 + f.r * 1.3, 2.7 + f.r * 0.8, 0, 0, Math.PI * 2);
          ctx.fill();
          ctx.restore();
        }
        xmasRaf = requestAnimationFrame(step);
        return;
      }

      if (kind === 'fireflies') {
        for (let i = 0; i < 20; i++) {
          const f = xmasFlakes[i];
          f.y -= (0.008 + f.sy * 0.2) * dt;
          if (f.y < 0.05) f.y = 0.95;
          const sx = (f.x + Math.sin(tSec * 0.5 + f.ph) * 0.025) * w;
          const sy = f.y * h;
          const al = 0.14 + (Math.sin(tSec * 2.1 + f.ph) + 1) * 0.20;
          ctx.fillStyle = `rgba(253,224,71,${al.toFixed(2)})`;
          ctx.beginPath();
          ctx.arc(sx, sy, 1.8 + f.r * 0.7, 0, Math.PI * 2);
          ctx.fill();
        }
        xmasRaf = requestAnimationFrame(step);
        return;
      }

      if (kind === 'leaves') {
        const leafCols = ['rgba(234,88,12,0.34)', 'rgba(245,158,11,0.30)', 'rgba(180,83,9,0.34)'];
        for (let i = 0; i < 26; i++) {
          const f = xmasFlakes[i];
          f.y += (0.035 + f.sy * 0.8) * dt;
          if (f.y > 1.04) { f.y = -0.04; f.x = Math.random(); }
          const sx = (f.x + Math.sin(tSec * f.freq + f.ph) * f.amp * 2.2) * w;
          const sy = f.y * h;
          ctx.save();
          ctx.translate(sx, sy);
          ctx.rotate(tSec * 0.6 + f.ph);
          ctx.fillStyle = leafCols[f.ci || 0];
          ctx.beginPath();
          ctx.ellipse(0, 0, 4.5 + f.r * 1.4, 2.5 + f.r * 0.7, 0, 0, Math.PI * 2);
          ctx.fill();
          ctx.restore();
        }
        xmasRaf = requestAnimationFrame(step);
        return;
      }

      // 1. Falling snowflakes (crisp white on dark skies, icy sky-blue on daytime winter frost)
      const isDarkSky = getActivePalette().dark;
      for (const f of xmasFlakes) {
        f.y += f.sy * dt;
        if (f.y > 1.03) {
          f.y = -0.03;
          f.x = Math.random();
          if (xmasDrift < 1) xmasDrift = Math.min(1, xmasDrift + 0.002);
        }
        const sx = (f.x + Math.sin(tSec * f.freq + f.ph) * f.amp) * w;
        const sy = f.y * h;
        ctx.beginPath();
        ctx.arc(sx, sy, f.r, 0, Math.PI * 2);
        ctx.fillStyle = isDarkSky ? `rgba(255,255,255,${f.a.toFixed(2)})` : `rgba(2,132,199,${(f.a * 0.55).toFixed(2)})`;
        ctx.fill();
      }

      if (DB.settings.theme !== 'Winter Noel') {
        xmasRaf = requestAnimationFrame(step);
        return;
      }

      // 2. Soft settled snowdrifts along the bottom edge (Winter Noel exclusive)
      const maxD = 20 * xmasDrift;
      ctx.beginPath();
      ctx.moveTo(0, h);
      ctx.lineTo(0, h - maxD * 0.6);
      ctx.bezierCurveTo(w * 0.22, h - maxD * 1.25, w * 0.44, h - maxD * 0.2, w * 0.66, h - maxD * 0.95);
      ctx.bezierCurveTo(w * 0.82, h - maxD * 1.35, w * 0.92, h - maxD * 0.45, w, h - maxD * 0.8);
      ctx.lineTo(w, h);
      ctx.closePath();
      const grad = ctx.createLinearGradient(0, h - maxD * 1.4, 0, h);
      grad.addColorStop(0, 'rgba(232,244,248,0.28)');
      grad.addColorStop(1, 'rgba(255,255,255,0.10)');
      ctx.fillStyle = grad;
      ctx.fill();

      // 3. Rare midnight Santa sleigh flyby (only 23:00–02:59, ~4% chance per minute, 45-min cooldown)
      const nowMs = Date.now();
      if (nowMs - xmasLastCheckMs > 60000) {
        xmasLastCheckMs = nowMs;
        const hr = new Date().getHours();
        const isMidnight = (hr >= 23 || hr <= 2);
        if (isMidnight && !xmasSantaActive && (nowMs - xmasLastSantaMs) > 45 * 60 * 1000 && Math.random() < 0.04) {
          xmasLastSantaMs = nowMs;
          xmasSantaProg = 0;
          xmasSantaActive = true;
        }
      }

      if (xmasSantaActive) {
        xmasSantaProg += dt / 9.5;
        if (xmasSantaProg >= 1.15) {
          xmasSantaActive = false;
        } else {
          const sx = -90 + (w + 220) * xmasSantaProg;
          const sy = h * 0.13 + Math.sin(xmasSantaProg * Math.PI * 2) * 16;
          // Golden stardust trail
          for (let i = 1; i <= 6; i++) {
            ctx.beginPath();
            ctx.arc(sx - i * 15, sy + Math.sin(xmasSantaProg * 12 - i) * 3.5, Math.max(1, 3 - i * 0.35), 0, Math.PI * 2);
            ctx.fillStyle = `rgba(253,230,138,${Math.max(0, 0.55 - i * 0.08).toFixed(2)})`;
            ctx.fill();
          }
          ctx.strokeStyle = 'rgba(226,232,240,0.85)';
          ctx.fillStyle = 'rgba(226,232,240,0.85)';
          ctx.lineCap = 'round';
          // Sleigh + Santa
          ctx.lineWidth = 2.2;
          ctx.beginPath(); ctx.moveTo(sx - 18, sy + 9); ctx.lineTo(sx + 14, sy + 9); ctx.stroke();
          ctx.lineWidth = 4.6;
          ctx.beginPath(); ctx.moveTo(sx - 12, sy + 4); ctx.lineTo(sx + 10, sy + 4); ctx.stroke();
          ctx.beginPath(); ctx.arc(sx - 2, sy - 4, 4.2, 0, Math.PI * 2); ctx.fill();
          // Reins & 2 Reindeer
          ctx.lineWidth = 1.1;
          ctx.beginPath(); ctx.moveTo(sx + 12, sy + 3); ctx.lineTo(sx + 54, sy - 1); ctx.stroke();
          [34, 52].forEach(off => {
            const rx = sx + off, ry = sy - 1 + Math.sin(tSec * 9 + off) * 2;
            ctx.lineWidth = 3;
            ctx.beginPath(); ctx.moveTo(rx - 5, ry); ctx.lineTo(rx + 5, ry - 2); ctx.stroke();
            ctx.beginPath(); ctx.arc(rx + 6, ry - 5, 2.4, 0, Math.PI * 2); ctx.fill();
          });
          // Rudolph's tiny glowing red nose
          ctx.beginPath(); ctx.arc(sx + 61, sy - 6, 2.4, 0, Math.PI * 2); ctx.fillStyle = '#EF4444'; ctx.fill();
          ctx.beginPath(); ctx.arc(sx + 61, sy - 6, 5.5, 0, Math.PI * 2); ctx.fillStyle = 'rgba(239,68,68,0.35)'; ctx.fill();
        }
      }

      xmasRaf = requestAnimationFrame(step);
    };
    xmasRaf = requestAnimationFrame(step);
  }

  function handleLaunchShortcutAction() {
    try {
      const url = new URL(window.location.href);
      const act = (url.searchParams.get('action') || '').trim().toLowerCase();
      if (!act) return false;
      url.searchParams.delete('action');
      window.history.replaceState(null, '', url.pathname + url.search + url.hash);
      UI.sub = null;
      if (act === 'focus') {
        UI.tab = 'focus';
        return true;
      }
      if (act === 'add') {
        UI.tab = 'today';
        UI.modal = 'quickAdd';
        return true;
      }
      if (act === 'ritual') {
        UI.tab = 'today';
        UI.modal = 'morningRitual';
        return true;
      }
      if (act === 'today') {
        UI.tab = 'today';
        return true;
      }
    } catch {}
    return false;
  }

  // Boot
  UI.focus.silence = DB.settings.focusSilence;
  UI.focus.vibrate = DB.settings.focusVibrate;
  const autoShieldedOnBoot = autoProtectStreakWithFreezeIfNeeded();
  const openedByShortcut = handleLaunchShortcutAction();
  checkIncomingBeamHash();
  checkIncomingBuddyHash();
  if (!openedByShortcut && !UI.modal && !DB.settings.onboardingDone && !DB.tasks.length && !DB.plans.length && !DB.sessions.length) {
    UI.tourStep = 0;
    UI.modal = 'onboardingTour';
  }
  render();
  if (autoShieldedOnBoot) {
    toast('🛡️ Auto Streak Shield protected yesterday’s missed day!');
  }
  window.addEventListener('hashchange', () => { checkIncomingBeamHash(); checkIncomingBuddyHash(); });
  window.addEventListener('popstate', () => { checkIncomingBeamHash(); checkIncomingBuddyHash(); });
  syncChristmasCanvas();
  refreshLiveWeatherQuietlyIfDue();
  setInterval(refreshLiveWeatherQuietlyIfDue, 15 * 60 * 1000);
  announceWebUpgradeIfNeeded();
  checkLatestReleaseQuietly();
  setInterval(() => checkLatestReleaseQuietly(true), 10 * 60 * 1000);

  // Feature #14: Conditional Automated Test Hook (only exposed when explicitly requested by test runner)
  if (window.__GTASK_ENABLE_TEST_HOOK__ === true) {
    window.__GTASK_TEST__ = {
      WEB_APP_VERSION,
      getDB: () => DB,
      setDB: next => { DB = next; saveState(); render(); },
      parseLeadingTimeSpec,
      computeLectureForecast,
      computeFreeStudyWindows,
      previewOrApplyRoutineAutoSchedule,
      computeSmartStudyNudge,
      computeStreakShieldStatus,
      autoProtectStreakWithFreezeIfNeeded,
      computeCurrentStreak,
      computeBestStreak,
      captureUndoSnapshot,
      restoreUndoSnapshot,
      buildStudyBuddyCode,
      parseStudyBuddyCode,
      mergeStudyBuddyFromCode,
      renderStoryCardCanvas,
      generateStudyReportPdfBytes,
      recordLocalDiagnostic,
      getLocalDiagnostics,
      clearLocalDiagnostics,
      buildBugReportMarkdown
    };
  }
})();
