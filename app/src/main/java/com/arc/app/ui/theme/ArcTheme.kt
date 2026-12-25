package com.arc.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.arc.app.domain.ThemePreference
import com.arc.app.domain.UserSettings
import com.arc.app.service.LiveSeason
import com.arc.app.service.LiveWeatherService
import java.time.LocalDate

@Immutable
data class ArcPalette(
    val bg: Color,
    val card: Color,
    val ink: Color,
    val mute: Color,
    val line: Color,
    val acc: Color,
    val accSoft: Color,
    val ok: Color,
    val okSoft: Color,
    val warn: Color,
    val warnSoft: Color,
    val isDark: Boolean,
    val isColorBlindSafe: Boolean = false
) {
    /** Transparent in Winter Noel so the pine forest backdrop shines cleanly behind cards. */
    val screenBg: Color
        get() = if (bg == Color(0xFF0E1B18)) Color.Transparent else bg
}

val LocalArcPalette = staticCompositionLocalOf { warmPaperPalette() }

fun warmPaperPalette() = ArcPalette(
    bg = Color(0xFFFBF7F0), card = Color(0xFFFFFFFF), ink = Color(0xFF2B2520), mute = Color(0xFF7A6F66),
    line = Color(0xFFECE4D8), acc = Color(0xFFC2562F), accSoft = Color(0xFFF6E3DA),
    ok = Color(0xFF3E7C59), okSoft = Color(0xFFE2F0E6), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFBEFD9), isDark = false
)

fun skyPaletteForHour(hour: Int): ArcPalette = when {
    hour in 5..6 -> ArcPalette( // Dawn
        bg = Color(0xFFFFF3EA), card = Color(0xFFFFFFFF), ink = Color(0xFF32211A), mute = Color(0xFF8C6A5C),
        line = Color(0xFFF2DDD0), acc = Color(0xFFD96B27), accSoft = Color(0xFFFDE3D2),
        ok = Color(0xFF3E7C59), okSoft = Color(0xFFE2F0E6), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFBEFD9), isDark = false
    )
    hour in 7..11 -> ArcPalette( // Morning
        bg = Color(0xFFFFFDF4), card = Color(0xFFFFFFFF), ink = Color(0xFF2B251A), mute = Color(0xFF7D725D),
        line = Color(0xFFEFE7D1), acc = Color(0xFFD97706), accSoft = Color(0xFFFEF0C7),
        ok = Color(0xFF3E7C59), okSoft = Color(0xFFE2F0E6), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFBEFD9), isDark = false
    )
    hour in 12..16 -> ArcPalette( // Afternoon
        bg = Color(0xFFFFF8EC), card = Color(0xFFFFFFFF), ink = Color(0xFF2E2218), mute = Color(0xFF826B58),
        line = Color(0xFFF0DFC8), acc = Color(0xFFEA580C), accSoft = Color(0xFFFFEDD5),
        ok = Color(0xFF3E7C59), okSoft = Color(0xFFE2F0E6), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFBEFD9), isDark = false
    )
    hour in 17..19 -> ArcPalette( // Evening
        bg = Color(0xFF241E33), card = Color(0xFF312845), ink = Color(0xFFF8EFEA), mute = Color(0xFFB8A8C9),
        line = Color(0xFF43375C), acc = Color(0xFFFF7B54), accSoft = Color(0xFF4A2B36),
        ok = Color(0xFF65C48D), okSoft = Color(0xFF213B33), warn = Color(0xFFF6C162), warnSoft = Color(0xFF453424), isDark = true
    )
    hour >= 20 -> ArcPalette( // Night
        bg = Color(0xFF151A2C), card = Color(0xFF1E253D), ink = Color(0xFFF1F4FA), mute = Color(0xFF96A2BF),
        line = Color(0xFF2C3654), acc = Color(0xFFE08A1E), accSoft = Color(0xFF362B1D),
        ok = Color(0xFF5CC98C), okSoft = Color(0xFF1B362D), warn = Color(0xFFF5C451), warnSoft = Color(0xFF362F24), isDark = true
    )
    else -> ArcPalette( // Midnight (0..4)
        bg = Color(0xFF0B0E18), card = Color(0xFF131829), ink = Color(0xFFE8EEFF), mute = Color(0xFF8290B3),
        line = Color(0xFF202842), acc = Color(0xFF6366F1), accSoft = Color(0xFF1F2547),
        ok = Color(0xFF5CC98C), okSoft = Color(0xFF142E26), warn = Color(0xFFF2C14E), warnSoft = Color(0xFF2E2718), isDark = true
    )
}

fun resolvePalette(pref: ThemePreference, hour: Int, systemDark: Boolean): ArcPalette = when (pref) {
    ThemePreference.LIVING_SKY -> skyPaletteForHour(hour)
    ThemePreference.LIGHT -> warmPaperPalette()
    ThemePreference.SYSTEM -> if (systemDark) resolvePalette(ThemePreference.DARK, hour, true) else warmPaperPalette()
    ThemePreference.DARK -> ArcPalette(
        bg = Color(0xFF1E1A17), card = Color(0xFF2A2420), ink = Color(0xFFF5EFE6), mute = Color(0xFFA89F96),
        line = Color(0xFF3B332D), acc = Color(0xFFE0A04A), accSoft = Color(0xFF3D2F1D),
        ok = Color(0xFF58A87A), okSoft = Color(0xFF1F3528), warn = Color(0xFFE5B55C), warnSoft = Color(0xFF3A2F1B), isDark = true
    )
    ThemePreference.SAGE_LIGHT -> ArcPalette(
        bg = Color(0xFFF3F1E7), card = Color(0xFFFCFBF7), ink = Color(0xFF222B24), mute = Color(0xFF68736A),
        line = Color(0xFFE2DFD3), acc = Color(0xFF2F6B4F), accSoft = Color(0xFFDFECE5),
        ok = Color(0xFF2F6B4F), okSoft = Color(0xFFDFECE5), warn = Color(0xFFB7791F), warnSoft = Color(0xFFF7EED8), isDark = false
    )
    ThemePreference.SKY_FROST -> ArcPalette(
        bg = Color(0xFFF2F6FA), card = Color(0xFFFFFFFF), ink = Color(0xFF1B2433), mute = Color(0xFF64748B),
        line = Color(0xFFE2E8F0), acc = Color(0xFF2F5BD3), accSoft = Color(0xFFE0E8FB),
        ok = Color(0xFF2F7D57), okSoft = Color(0xFFDCF2E7), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFEF3C7), isDark = false
    )
    ThemePreference.BLOSSOM_CREAM -> ArcPalette(
        bg = Color(0xFFFBF2F2), card = Color(0xFFFFFFFF), ink = Color(0xFF2E1F27), mute = Color(0xFF826874),
        line = Color(0xFFEEDCE0), acc = Color(0xFF8E3B6B), accSoft = Color(0xFFF5E1EC),
        ok = Color(0xFF3E7C59), okSoft = Color(0xFFE2F0E6), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFBEFD9), isDark = false
    )
    ThemePreference.MIDNIGHT_INDIGO -> ArcPalette(
        bg = Color(0xFF141827), card = Color(0xFF1E2338), ink = Color(0xFFEEF0FF), mute = Color(0xFF9AA2C2),
        line = Color(0xFF2D3452), acc = Color(0xFF8E9BFF), accSoft = Color(0xFF282F54),
        ok = Color(0xFF5CC98C), okSoft = Color(0xFF1D362B), warn = Color(0xFFF2C14E), warnSoft = Color(0xFF362E1B), isDark = true
    )
    ThemePreference.AMOLED_OBSIDIAN -> ArcPalette(
        bg = Color(0xFF000000), card = Color(0xFF121212), ink = Color(0xFFF5F1E8), mute = Color(0xFF9A948A),
        line = Color(0xFF242424), acc = Color(0xFFD9B66B), accSoft = Color(0xFF2B2415),
        ok = Color(0xFF58B37D), okSoft = Color(0xFF162B1F), warn = Color(0xFFE5B55C), warnSoft = Color(0xFF2E2514), isDark = true
    )
    ThemePreference.CYBER_NEON -> ArcPalette(
        bg = Color(0xFF05070C), card = Color(0xFF0E1320), ink = Color(0xFFE8FDFF), mute = Color(0xFF7EA2B0),
        line = Color(0xFF1C293B), acc = Color(0xFF06B6D4), accSoft = Color(0xFF102C36),
        ok = Color(0xFF39E58C), okSoft = Color(0xFF103022), warn = Color(0xFFFFD166), warnSoft = Color(0xFF332A14), isDark = true
    )
    ThemePreference.SYNTHWAVE_NEON -> ArcPalette(
        bg = Color(0xFF170B26), card = Color(0xFF231238), ink = Color(0xFFFCEEFF), mute = Color(0xFFB394C9),
        line = Color(0xFF3A2159), acc = Color(0xFFFF3DBB), accSoft = Color(0xFF3D1640),
        ok = Color(0xFF4ADE80), okSoft = Color(0xFF173324), warn = Color(0xFFFBBF24), warnSoft = Color(0xFF3B2C16), isDark = true
    )
    ThemePreference.CHRISTMAS_NOEL -> ArcPalette(
        bg = Color(0xFF0E1B18), card = Color(0xFF162723), ink = Color(0xFFF8FAFC), mute = Color(0xFF9FB6AF),
        line = Color(0xFF243D36), acc = Color(0xFFD94646), accSoft = Color(0xFF3A1B20),
        ok = Color(0xFF4ADE80), okSoft = Color(0xFF153425), warn = Color(0xFFF5C451), warnSoft = Color(0xFF382F16), isDark = true
    )
    ThemePreference.SPRING_BLOSSOM -> ArcPalette(
        bg = Color(0xFFFFF5F9), card = Color(0xFFFFFFFF), ink = Color(0xFF2D1B24), mute = Color(0xFF856574),
        line = Color(0xFFF5D8E6), acc = Color(0xFFDB2777), accSoft = Color(0xFFFCE7F3),
        ok = Color(0xFF2E8B57), okSoft = Color(0xFFE2F2E8), warn = Color(0xFFD97706), warnSoft = Color(0xFFFEF3C7), isDark = false
    )
    ThemePreference.MONSOON_RAIN -> ArcPalette(
        bg = Color(0xFF0D171E), card = Color(0xFF152632), ink = Color(0xFFECF6FA), mute = Color(0xFF8AA9BA),
        line = Color(0xFF223B4B), acc = Color(0xFF38BDF8), accSoft = Color(0xFF123247),
        ok = Color(0xFF2DD4BF), okSoft = Color(0xFF123535), warn = Color(0xFFFBBF24), warnSoft = Color(0xFF362D16), isDark = true
    )
    ThemePreference.AUTUMN_STUDY -> ArcPalette(
        bg = Color(0xFF1A110D), card = Color(0xFF281A14), ink = Color(0xFFFFF5EC), mute = Color(0xFFC2A08B),
        line = Color(0xFF3E281E), acc = Color(0xFFEA580C), accSoft = Color(0xFF422012),
        ok = Color(0xFF84CC16), okSoft = Color(0xFF233314), warn = Color(0xFFF59E0B), warnSoft = Color(0xFF3D2812), isDark = true
    )
    ThemePreference.OKABE_DAYLIGHT -> ArcPalette(
        bg = Color(0xFFFAF9F5), card = Color(0xFFFFFFFF), ink = Color(0xFF111827), mute = Color(0xFF4B5563),
        line = Color(0xFFD1D5DB), acc = Color(0xFF0072B2), accSoft = Color(0xFFDBEAFE),
        ok = Color(0xFF009E73), okSoft = Color(0xFFD1FAE5), warn = Color(0xFFD55E00), warnSoft = Color(0xFFFFEDD5),
        isDark = false, isColorBlindSafe = true
    )
    ThemePreference.OKABE_MIDNIGHT -> ArcPalette(
        bg = Color(0xFF0B101B), card = Color(0xFF141C2B), ink = Color(0xFFF9FAFB), mute = Color(0xFF9CA3AF),
        line = Color(0xFF293548), acc = Color(0xFF56B4E9), accSoft = Color(0xFF15324B),
        ok = Color(0xFF009E73), okSoft = Color(0xFF10352C), warn = Color(0xFFE69F00), warnSoft = Color(0xFF3B2A10),
        isDark = true, isColorBlindSafe = true
    )
    ThemePreference.CRIMSON_EMBER -> ArcPalette(
        bg = Color(0xFF14090C), card = Color(0xFF211015), ink = Color(0xFFFFEEF1), mute = Color(0xFFC2959F),
        line = Color(0xFF3A1D26), acc = Color(0xFFF43F5E), accSoft = Color(0xFF3F1522),
        ok = Color(0xFF4ADE80), okSoft = Color(0xFF173124), warn = Color(0xFFFB923C), warnSoft = Color(0xFF3D2214), isDark = true
    )
    ThemePreference.SOLSTICE_GOLD -> ArcPalette(
        bg = Color(0xFF110F0A), card = Color(0xFF1D1911), ink = Color(0xFFFFFAEB), mute = Color(0xFFB8AD92),
        line = Color(0xFF332C1D), acc = Color(0xFFEAB308), accSoft = Color(0xFF382D11),
        ok = Color(0xFF52C483), okSoft = Color(0xFF193224), warn = Color(0xFFF59E0B), warnSoft = Color(0xFF3A2912), isDark = true
    )
    ThemePreference.AURORA_PRISM -> ArcPalette(
        bg = Color(0xFF0A0F1A), card = Color(0xFF121B2E), ink = Color(0xFFEEF7FF), mute = Color(0xFF8CA3C0),
        line = Color(0xFF21314F), acc = Color(0xFF2DD4BF), accSoft = Color(0xFF12363A),
        ok = Color(0xFF34D399), okSoft = Color(0xFF133329), warn = Color(0xFFA855F7), warnSoft = Color(0xFF2B1C45), isDark = true
    )
    ThemePreference.ETERNAL_DIAMOND -> ArcPalette(
        bg = Color(0xFF070D1C), card = Color(0xFF101A33), ink = Color(0xFFF0F9FF), mute = Color(0xFF8EA9CC),
        line = Color(0xFF20335A), acc = Color(0xFF38BDF8), accSoft = Color(0xFF12324F),
        ok = Color(0xFF4ADE80), okSoft = Color(0xFF133126), warn = Color(0xFF818CF8), warnSoft = Color(0xFF212654), isDark = true
    )
}

fun resolveLiveThemePalette(settings: UserSettings, hour: Int): ArcPalette {
    val isNight = hour >= 19 || hour < 6
    val fresh = LiveWeatherService.hasFreshWeather(settings)
    val code = if (fresh) settings.liveWeatherCode else -1

    // 1. Live Weather Override: Active Rain / Drizzle / Thunderstorm
    if (LiveWeatherService.isRainingWmo(code)) {
        return if (isNight || LiveWeatherService.isThunderstormWmo(code)) {
            ArcPalette(
                bg = Color(0xFF0D171E), card = Color(0xFF152632), ink = Color(0xFFECF6FA), mute = Color(0xFF8AA9BA),
                line = Color(0xFF223B4B), acc = Color(0xFF38BDF8), accSoft = Color(0xFF123247),
                ok = Color(0xFF2DD4BF), okSoft = Color(0xFF123535), warn = Color(0xFFFBBF24), warnSoft = Color(0xFF362D16), isDark = true
            )
        } else {
            ArcPalette(
                bg = Color(0xFFEAF2F7), card = Color(0xFFFFFFFF), ink = Color(0xFF172836), mute = Color(0xFF5B768A),
                line = Color(0xFFD3E2EC), acc = Color(0xFF0284C7), accSoft = Color(0xFFDFF0FA),
                ok = Color(0xFF0F766E), okSoft = Color(0xFFD9F2EE), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFEF3C7), isDark = false
            )
        }
    }

    // 2. Live Weather Override: Active Snowfall
    if (LiveWeatherService.isSnowingWmo(code)) {
        return if (isNight) {
            ArcPalette(
                bg = Color(0xFF0E1B18), card = Color(0xFF162723), ink = Color(0xFFF8FAFC), mute = Color(0xFF9FB6AF),
                line = Color(0xFF243D36), acc = Color(0xFF38BDF8), accSoft = Color(0xFF143342),
                ok = Color(0xFF4ADE80), okSoft = Color(0xFF153425), warn = Color(0xFFF5C451), warnSoft = Color(0xFF382F16), isDark = true
            )
        } else {
            ArcPalette(
                bg = Color(0xFFF0F6FA), card = Color(0xFFFFFFFF), ink = Color(0xFF182635), mute = Color(0xFF60768C),
                line = Color(0xFFDCE7F2), acc = Color(0xFF2563EB), accSoft = Color(0xFFE0ECFF),
                ok = Color(0xFF059669), okSoft = Color(0xFFDCF5EC), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFEF3C7), isDark = false
            )
        }
    }

    // 3. Calendar Season × Day/Night Clock
    return when (LiveWeatherService.detectSeason(LocalDate.now(), settings.liveCityLat)) {
        LiveSeason.SPRING -> if (isNight) {
            ArcPalette(
                bg = Color(0xFF1A1321), card = Color(0xFF261B30), ink = Color(0xFFFDF2F8), mute = Color(0xFFC4A4B8),
                line = Color(0xFF3B2A4A), acc = Color(0xFFF472B6), accSoft = Color(0xFF421E36),
                ok = Color(0xFF4ADE80), okSoft = Color(0xFF183626), warn = Color(0xFFFBBF24), warnSoft = Color(0xFF3B2E16), isDark = true
            )
        } else {
            ArcPalette(
                bg = Color(0xFFFFF6F9), card = Color(0xFFFFFFFF), ink = Color(0xFF2D1B24), mute = Color(0xFF856574),
                line = Color(0xFFF5D8E6), acc = Color(0xFFDB2777), accSoft = Color(0xFFFCE7F3),
                ok = Color(0xFF2E8B57), okSoft = Color(0xFFE2F2E8), warn = Color(0xFFD97706), warnSoft = Color(0xFFFEF3C7), isDark = false
            )
        }
        LiveSeason.MONSOON -> if (isNight) {
            ArcPalette(
                bg = Color(0xFF0D171E), card = Color(0xFF152632), ink = Color(0xFFECF6FA), mute = Color(0xFF8AA9BA),
                line = Color(0xFF223B4B), acc = Color(0xFF38BDF8), accSoft = Color(0xFF123247),
                ok = Color(0xFF2DD4BF), okSoft = Color(0xFF123535), warn = Color(0xFFFBBF24), warnSoft = Color(0xFF362D16), isDark = true
            )
        } else {
            ArcPalette(
                bg = Color(0xFFEAF2F7), card = Color(0xFFFFFFFF), ink = Color(0xFF172836), mute = Color(0xFF5B768A),
                line = Color(0xFFD3E2EC), acc = Color(0xFF0284C7), accSoft = Color(0xFFDFF0FA),
                ok = Color(0xFF0F766E), okSoft = Color(0xFFD9F2EE), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFEF3C7), isDark = false
            )
        }
        LiveSeason.AUTUMN -> if (isNight) {
            ArcPalette(
                bg = Color(0xFF1A110D), card = Color(0xFF281A14), ink = Color(0xFFFFF5EC), mute = Color(0xFFC2A08B),
                line = Color(0xFF3E281E), acc = Color(0xFFEA580C), accSoft = Color(0xFF422012),
                ok = Color(0xFF84CC16), okSoft = Color(0xFF233314), warn = Color(0xFFF59E0B), warnSoft = Color(0xFF3D2812), isDark = true
            )
        } else {
            ArcPalette(
                bg = Color(0xFFFDF6EE), card = Color(0xFFFFFFFF), ink = Color(0xFF2B1C14), mute = Color(0xFF856756),
                line = Color(0xFFF0DFCE), acc = Color(0xFFC2410C), accSoft = Color(0xFFFDE8D7),
                ok = Color(0xFF3F7D20), okSoft = Color(0xFFE5F2DC), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFEF3C7), isDark = false
            )
        }
        LiveSeason.WINTER -> if (isNight) {
            skyPaletteForHour(hour)
        } else {
            ArcPalette(
                bg = Color(0xFFF2F7FB), card = Color(0xFFFFFFFF), ink = Color(0xFF1B2534), mute = Color(0xFF63748A),
                line = Color(0xFFE1EAF2), acc = Color(0xFF2563EB), accSoft = Color(0xFFE1ECFE),
                ok = Color(0xFF2F7D57), okSoft = Color(0xFFDCF2E7), warn = Color(0xFFB7791F), warnSoft = Color(0xFFFEF3C7), isDark = false
            )
        }
        LiveSeason.SUMMER -> skyPaletteForHour(hour)
    }
}

fun resolvePalette(settings: UserSettings, hour: Int, systemDark: Boolean): ArcPalette =
    if (settings.theme == ThemePreference.LIVING_SKY) resolveLiveThemePalette(settings, hour)
    else resolvePalette(settings.theme, hour, systemDark)

@Composable
fun GTaskTheme(
    preference: ThemePreference,
    currentHour: Int,
    settings: UserSettings? = null,
    content: @Composable () -> Unit
) {
    val sysDark = isSystemInDarkTheme()
    val target = if (settings != null) {
        resolvePalette(settings, currentHour, sysDark)
    } else {
        resolvePalette(preference, currentHour, sysDark)
    }
    val anim = tween<Color>(if (settings?.reduceMotion == true) 0 else 380)
    val animated = ArcPalette(
        bg = animateColorAsState(target.bg, anim, label = "bg").value,
        card = animateColorAsState(target.card, anim, label = "card").value,
        ink = animateColorAsState(target.ink, anim, label = "ink").value,
        mute = animateColorAsState(target.mute, anim, label = "mute").value,
        line = animateColorAsState(target.line, anim, label = "line").value,
        acc = animateColorAsState(target.acc, anim, label = "acc").value,
        accSoft = animateColorAsState(target.accSoft, anim, label = "accSoft").value,
        ok = animateColorAsState(target.ok, anim, label = "ok").value,
        okSoft = animateColorAsState(target.okSoft, anim, label = "okSoft").value,
        warn = animateColorAsState(target.warn, anim, label = "warn").value,
        warnSoft = animateColorAsState(target.warnSoft, anim, label = "warnSoft").value,
        isDark = target.isDark,
        isColorBlindSafe = target.isColorBlindSafe
    )
    val scheme = if (animated.isDark) {
        darkColorScheme(
            primary = animated.acc,
            onPrimary = Color.White,
            background = animated.bg,
            onBackground = animated.ink,
            surface = animated.card,
            onSurface = animated.ink,
            outline = animated.line
        )
    } else {
        lightColorScheme(
            primary = animated.acc,
            onPrimary = Color.White,
            background = animated.bg,
            onBackground = animated.ink,
            surface = animated.card,
            onSurface = animated.ink,
            outline = animated.line
        )
    }
    val baseDensity = LocalDensity.current
    val scaleMult = ((settings?.fontScalePercent ?: 100).coerceIn(100, 130)) / 100f
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * scaleMult
    )
    CompositionLocalProvider(
        LocalArcPalette provides animated,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
