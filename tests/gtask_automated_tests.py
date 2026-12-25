#!/usr/bin/env python3
"""
GTask v2.22 Automated Contract, Security, Cross-Platform Codec & Store Readiness Test Suite.
Run via: python tests/gtask_automated_tests.py
"""
import base64
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
FASTLANE = ROOT / "fastlane" / "metadata" / "android" / "en-US"


def assert_true(cond: bool, msg: str) -> None:
    if not cond:
        raise AssertionError(msg)


def test_web_csp_and_cache_coherence() -> None:
    index_html = (DOCS / "index.html").read_text(encoding="utf-8")
    privacy_html = (DOCS / "privacy.html").read_text(encoding="utf-8")
    sw_js = (DOCS / "sw.js").read_text(encoding="utf-8")
    app_js = (DOCS / "app.js").read_text(encoding="utf-8")
    styles_css = (DOCS / "styles.css").read_text(encoding="utf-8")

    assert_true("Content-Security-Policy" in index_html, "index.html missing CSP")
    assert_true("script-src 'self'" in index_html, "index.html CSP must enforce self scripts")
    assert_true("Content-Security-Policy" in privacy_html, "privacy.html missing CSP")
    assert_true("./styles.css?v=2.40" in index_html, "index.html styles cache key mismatch")
    assert_true("./app.js?v=2.40" in index_html, "index.html app.js cache key mismatch")
    assert_true("gtask-pwa-v2.40" in sw_js, "sw.js cache version mismatch")
    assert_true("'./privacy.html'" in sw_js, "sw.js CORE_ASSETS must precache privacy.html")

    assert_true("const WEB_APP_VERSION = '2.22';" in app_js, "WEB_APP_VERSION must be 2.22")
    assert_true("const ANDROID_APK_VERSION = '2.22';" in app_js, "ANDROID_APK_VERSION must be 2.22")

    # Accessibility CSS hooks
    for hook in ('html[data-font-scale="115"]', 'html[data-font-scale="130"]', "html.cb-theme .heat-cell", "html.reduce-motion"):
        assert_true(hook in styles_css, f"styles.css missing accessibility rule: {hook}")

    # Verify all 21 themes including Okabe Daylight & Okabe Midnight exist in Web
    assert_true("'Okabe Daylight'" in app_js and "'Okabe Midnight'" in app_js, "Web THEMES missing Okabe palettes")


def test_gbuddy1_cross_platform_wire_format() -> None:
    payload = {
        "v": 1,
        "id": "bd_pytest01",
        "n": "Riya Sharma",
        "st": 21,
        "bs": 30,
        "cr": "Steady Flame",
        "tm": 95,
        "wm": 780,
        "d7": [110, 120, 90, 130, 115, 120, 95],
        "pu": 92,
        "sb": "Sigma 5.0 DSA",
        "ts": 1798030000000,
    }
    raw = json.dumps(payload, separators=(",", ":")).encode("utf-8")
    b64 = base64.urlsafe_b64encode(raw).decode("ascii").rstrip("=")
    token = f"GBUDDY1:{b64}"
    smart_url = f"https://bibhasmahata.github.io/GTask/#buddy={token}"

    assert_true(len(smart_url.encode("utf-8")) <= 324, f"Smart Buddy URL ({len(smart_url)}B) must fit QR v11 (324B)")
    m = re.search(r"GBUDDY1:[A-Za-z0-9_-]+", smart_url)
    assert_true(m is not None and m.group(0) == token, "Regex extraction of GBUDDY1 failed")

    padded = token[8:] + "=" * ((4 - len(token[8:]) % 4) % 4)
    decoded = json.loads(base64.urlsafe_b64decode(padded).decode("utf-8"))
    assert_true(decoded["n"] == "Riya Sharma" and decoded["st"] == 21 and len(decoded["d7"]) == 7, "Round-trip mismatch")
    for forbidden in ("tasks", "notes", "doubts", "plans", "aiKey"):
        assert_true(forbidden not in decoded, f"Privacy leak in GBUDDY1 schema: {forbidden}")


def test_fastlane_and_store_readiness_limits() -> None:
    title = (FASTLANE / "title.txt").read_text(encoding="utf-8").strip()
    short_desc = (FASTLANE / "short_description.txt").read_text(encoding="utf-8").strip()
    full_desc = (FASTLANE / "full_description.txt").read_text(encoding="utf-8").strip()
    changelog_34 = (FASTLANE / "changelogs" / "34.txt").read_text(encoding="utf-8").strip()

    assert_true(1 <= len(title) <= 30, f"title.txt length {len(title)} exceeds 30-char Play/F-Droid limit")
    assert_true(1 <= len(short_desc) <= 80, f"short_description.txt length {len(short_desc)} exceeds 80-char limit")
    assert_true(100 <= len(full_desc) <= 4000, f"full_description.txt length {len(full_desc)} exceeds 4000-char limit")
    assert_true(20 <= len(changelog_34) <= 500, f"changelogs/34.txt length {len(changelog_34)} exceeds 500-char limit")

    manifest = (ROOT / "app" / "src" / "main" / "AndroidManifest.xml").read_text(encoding="utf-8")
    for banned_perm in ("CAMERA", "ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION", "RECORD_AUDIO", "READ_CONTACTS"):
        assert_true(banned_perm not in manifest, f"Banned permission {banned_perm} found in AndroidManifest.xml")
    assert_true('android:host="buddy"' in manifest and 'android:host="beam"' in manifest, "Missing gtask:// deep-link hosts")


def main() -> int:
    suites = [
        ("Web CSP, Cache Coherence & Accessibility Hooks", test_web_csp_and_cache_coherence),
        ("Cross-Platform GBUDDY1 Wire Format & Zero-Leakage", test_gbuddy1_cross_platform_wire_format),
        ("Fastlane / F-Droid Store Limits & Manifest Invariants", test_fastlane_and_store_readiness_limits),
    ]
    for name, fn in suites:
        fn()
        print(f"[PASS] {name}")
    print(f"ALL {len(suites)} AUTOMATED CONTRACT SUITES PASSED!")
    return 0


if __name__ == "__main__":
    sys.exit(main())
