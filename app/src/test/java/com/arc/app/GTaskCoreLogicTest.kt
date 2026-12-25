package com.arc.app

import com.arc.app.data.RoadmapStructureParser
import com.arc.app.domain.RawDocumentBlock
import com.arc.app.domain.RoadmapPlan
import com.arc.app.domain.RoutineBlock
import com.arc.app.domain.StudyBuddy
import com.arc.app.domain.ThemePreference
import com.arc.app.security.LocalDiagnosticsLogger
import com.arc.app.security.QrMatrixGenerator
import com.arc.app.security.SafeUriLauncher
import com.arc.app.security.StudyBuddyCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GTaskCoreLogicTest {

    @Test
    fun lectureForecast_detectsAheadBehindAndDoneAccurately() {
        val start = LocalDate.of(2026, 12, 1).toEpochDay()
        val today = LocalDate.of(2026, 12, 10).toEpochDay() // 10 days elapsed
        val expiry = LocalDate.of(2027, 1, 10).toEpochDay()

        // 30 lectures in 10 days = 3.0/day -> remaining 60 lectures need 20 days -> finishes Dec 30 (11d before Jan 10 expiry)
        val aheadPlan = RoadmapPlan(
            id = 1L,
            title = "Sigma 5.0 DSA",
            startEpochDay = start,
            targetEndEpochDay = expiry,
            totalLectures = 90,
            completedLectures = 30
        )
        val ahead = aheadPlan.computeLectureForecast(today)
        assertNotNull(ahead)
        assertEquals("ahead", ahead!!.statusKind)
        assertEquals(33, ahead.pct)
        assertEquals(60, ahead.remaining)
        assertTrue(ahead.headline.contains("before access expires"))

        // Slow pace: 5 lectures in 10 days = 0.5/day -> 85 remaining needs 170 days -> behind Jan 10 expiry
        val behindPlan = aheadPlan.copy(completedLectures = 5)
        val behind = behindPlan.computeLectureForecast(today)
        assertNotNull(behind)
        assertEquals("behind", behind!!.statusKind)

        // 100% done
        val donePlan = aheadPlan.copy(completedLectures = 90)
        val done = donePlan.computeLectureForecast(today)
        assertNotNull(done)
        assertEquals("done", done!!.statusKind)
        assertEquals(100, done.pct)
        assertEquals(0, done.remaining)
    }

    @Test
    fun routineBlocks_overnightQuietHoursAndFreeSlotMath() {
        val preset = RoutineBlock.creatorStudentPreset()
        assertEquals(6, preset.size)
        assertEquals("11:30 PM – 2:00 AM", preset.first { it.title == "Night Writing" }.formatTimeRange12h())
        assertEquals("2:00 AM – 4:00 AM", preset.first { it.title == "YouTube Recording / Editing" }.formatTimeRange12h())

        // Verify overnight quiet mask blocks 23:30..23:59 and 00:00..09:59, shifting a 01:30 AM raw nudge to 10:05 AM
        val quiet = BooleanArray(1440)
        for (rb in preset) {
            if (!rb.enabled || (rb.category != "sleep" && rb.category != "work")) continue
            val st = rb.startMinutes
            val en = rb.endMinutes
            if (st < en) {
                for (m in st until en) quiet[m] = true
            } else {
                for (m in st until 1440) quiet[m] = true
                for (m in 0 until en) quiet[m] = true
            }
        }
        assertTrue("2:30 AM YouTube block must be quiet", quiet[150])
        assertTrue("7:00 AM Sleep block must be quiet", quiet[420])
        assertFalse("10:30 AM study block must be open", quiet[630])

        var safeNudge = 90 // 1:30 AM inside Night Writing
        while (quiet[safeNudge]) safeNudge = (safeNudge + 1) % 1440
        val padded = (safeNudge + 5) % 1440
        if (!quiet[padded]) safeNudge = padded
        assertEquals(605, safeNudge) // 10:05 AM right after Sleep ends at 10:00 AM!
    }

    @Test
    fun streakAndFreezeShieldMath_bridgesSingleDaySlipWithoutFakeHours() {
        val today = LocalDate.of(2026, 12, 23).toEpochDay()
        // 14 real active days earlier + active 2 days ago & today, with yesterday missed
        val realDays = buildSet {
            for (d in 2L..15L) add(today - d)
            add(today)
        }
        assertEquals(15, realDays.size)
        val earnedShields = realDays.size / 7 // 2 shields earned
        assertEquals(2, earnedShields)

        // Without freeze on (today - 1), current streak stops at 1 (today only)
        fun calcStreak(active: Set<Long>): Int {
            var cur = today
            if (cur !in active) cur -= 1L
            var st = 0
            while (cur in active) {
                st++
                cur -= 1L
            }
            return st
        }
        assertEquals(1, calcStreak(realDays))

        // Spending 1 shield on yesterday bridges the entire 16-day unbroken chain!
        val freezes = setOf(today - 1L)
        val availableAfter = (earnedShields - freezes.size).coerceIn(0, 3)
        assertEquals(1, availableAfter)
        assertEquals(16, calcStreak(realDays + freezes))
    }

    @Test
    fun qrMatrixGenerator_encodesVersions1To20AndEnforcesCapacity() {
        val v1 = QrMatrixGenerator.encode("GTASK".toByteArray(Charsets.UTF_8))
        assertEquals(21, v1.size) // Version 1 = 21x21
        // Top-left 7x7 finder corner & center must be dark
        assertTrue(v1[0][0])
        assertTrue(v1[3][3])
        assertFalse(v1[1][1])

        val payload300 = "A".repeat(280).toByteArray(Charsets.UTF_8)
        val v11 = QrMatrixGenerator.encode(payload300)
        assertEquals(11 * 4 + 17, v11.size)

        val payload820 = "B".repeat(820).toByteArray(Charsets.UTF_8)
        val v20 = QrMatrixGenerator.encode(payload820)
        assertEquals(20 * 4 + 17, v20.size)

        var threwOnOverflow = false
        try {
            QrMatrixGenerator.encode("C".repeat(900).toByteArray(Charsets.UTF_8))
        } catch (_: IllegalArgumentException) {
            threwOnOverflow = true
        }
        assertTrue("Payloads above Version 20 (858 bytes) must fail cleanly", threwOnOverflow)
    }

    @Test
    fun studyBuddyCodec_roundTripsUnicodeAndSmartLinksWithZeroTaskLeakage() {
        val original = StudyBuddy(
            id = "bd_friend01",
            name = "आरव · Aarav 🚀",
            streakDays = 28,
            bestStreak = 42,
            crest = "Iron Habit",
            todayMinutes = 115,
            weekMinutes = 890,
            last7Minutes = listOf(120, 140, 95, 130, 150, 140, 115),
            purityPct = 94,
            subject = "Sigma 5.0 DSA",
            updatedMillis = 1798000000000L
        )
        val code = StudyBuddyCodec.encodeBuddyCode(original)
        assertTrue(code.startsWith("GBUDDY1:"))

        val smartUrl = StudyBuddyCodec.buildSmartBuddyUrl(code)
        // Must fit comfortably inside QR Version 11..13 (<= 380 bytes)
        assertTrue("Smart Buddy URL (${smartUrl.toByteArray().size}B) fits compact QR", smartUrl.toByteArray().size <= 380)

        // Decode from Smart URL and from URL-encoded Android deep link
        val fromUrl = StudyBuddyCodec.decodeBuddyCode(smartUrl)
        val fromDeepLink = StudyBuddyCodec.decodeBuddyCode("gtask://buddy?code=" + java.net.URLEncoder.encode(code, "UTF-8"))

        assertEquals(original.id, fromUrl.id)
        assertEquals(original.name, fromUrl.name)
        assertEquals(28, fromUrl.streakDays)
        assertEquals(42, fromUrl.bestStreak)
        assertEquals("Iron Habit", fromUrl.crest)
        assertEquals(listOf(120, 140, 95, 130, 150, 140, 115), fromUrl.last7Minutes)
        assertEquals(94, fromUrl.purityPct)
        assertEquals("Sigma 5.0 DSA", fromDeepLink.subject)
    }

    @Test
    fun diagnosticsAndAccessibility_scrubsSecretsAndIncludesOkabeThemes() {
        val dirty = "Auth failed for user@example.com with Bearer eyJhbGciOiJIUzI1NiJ9.secret and key sk-proj-1234567890abcdefXYZ"
        val clean = LocalDiagnosticsLogger.sanitizeText(dirty)
        assertFalse(clean.contains("user@example.com"))
        assertFalse(clean.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertFalse(clean.contains("1234567890abcdefXYZ"))
        assertTrue(clean.contains("[EMAIL]"))
        assertTrue(clean.contains("Bearer [REDACTED]"))
        assertTrue(clean.contains("sk-[REDACTED]"))

        // Verify 21 total themes including 2 Okabe-Ito color-blind-safe themes
        assertEquals(21, ThemePreference.entries.size)
        assertEquals(2, ThemePreference.entries.count { it.isColorBlindSafe })

        // Verify SafeUriLauncher blocks unsafe schemes and credentials
        assertTrue(SafeUriLauncher.isSafeWebUrl("https://bibhasmahata.github.io/GTask/privacy.html"))
        assertFalse(SafeUriLauncher.isSafeWebUrl("javascript:alert(1)"))
        assertFalse(SafeUriLauncher.isSafeWebUrl("https://user:pass@example.com/"))

        // Verify RoadmapStructureParser parses structured syllabus offline
        val parser = RoadmapStructureParser()
        val parsed = parser.parse(
            "Backend Roadmap.md",
            listOf(
                RawDocumentBlock.Paragraph("Month 1: Core Backend", isHeading = true),
                RawDocumentBlock.Paragraph("Week 1: Indexing", isHeading = true),
                RawDocumentBlock.Paragraph("Day 1: B-Trees — Benchmark queries"),
                RawDocumentBlock.Paragraph("Day 2: Transactions — Isolation levels")
            )
        )
        assertEquals(1, parsed.months.size)
        assertEquals(2, parsed.months.first().weeks.first().days.size)
    }
}
