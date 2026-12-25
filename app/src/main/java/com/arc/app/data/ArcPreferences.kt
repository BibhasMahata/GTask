package com.arc.app.data

import android.content.Context
import com.arc.app.domain.AppIconOption
import com.arc.app.domain.ThemePreference
import com.arc.app.domain.UserSettings
import com.arc.app.security.SecureKeyStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ArcPreferences(context: Context, private val keyStore: SecureKeyStore) {
    private val prefs = context.applicationContext.getSharedPreferences("arc_settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    init {
        // Migrate & scrub any legacy plaintext api key if upgrading from v1
        val legacyKey = prefs.getString("ai_api_key", null)
        if (!legacyKey.isNullOrBlank()) {
            keyStore.saveApiKey(legacyKey)
            prefs.edit().remove("ai_api_key").apply()
            _settings.value = load()
        }
    }

    private fun load(): UserSettings {
        val theme = runCatching {
            ThemePreference.valueOf(prefs.getString("theme_pref", ThemePreference.LIVING_SKY.name) ?: ThemePreference.LIVING_SKY.name)
        }.getOrDefault(ThemePreference.LIVING_SKY)
        val appIcon = runCatching {
            AppIconOption.valueOf(prefs.getString("app_icon_pref", AppIconOption.OLED_DEFAULT.name) ?: AppIconOption.OLED_DEFAULT.name)
        }.getOrDefault(AppIconOption.OLED_DEFAULT)

        var buddyId = prefs.getString("buddy_id", "") ?: ""
        if (!Regex("^[A-Za-z0-9_-]{4,28}$").matches(buddyId)) {
            buddyId = "bd_" + java.util.UUID.randomUUID().toString().replace("-", "").take(8)
            prefs.edit().putString("buddy_id", buddyId).apply()
        }
        val rawScale = prefs.getInt("font_scale_percent", 100)
        val safeScale = if (rawScale in listOf(100, 115, 130)) rawScale else 100

        return UserSettings(
            theme = theme,
            appIcon = appIcon,
            combineTopicAndAssignment = prefs.getBoolean("combine_topic_assignment", true),
            morningReminderEnabled = prefs.getBoolean("morning_reminder", true),
            morningHour = prefs.getInt("morning_hour", 8),
            morningMinute = prefs.getInt("morning_minute", 0),
            eveningNudgeEnabled = prefs.getBoolean("evening_nudge", true),
            eveningHour = prefs.getInt("evening_hour", 21),
            eveningMinute = prefs.getInt("evening_minute", 0),
            ringUpForDailyDigests = prefs.getBoolean("ring_up_daily_reminders", false),
            defaultRingtoneUri = prefs.getString("default_ringtone_uri", "") ?: "",
            defaultRingtoneTitle = prefs.getString("default_ringtone_title", "System Alarm") ?: "System Alarm",
            dailyStudyGoalMinutes = prefs.getInt("daily_study_goal_minutes", 180).coerceIn(30, 960),
            focusSilenceNotifications = prefs.getBoolean("focus_silence_dnd", true),
            focusVibrateOnFlip = prefs.getBoolean("focus_vibrate_flip", true),
            focusCapVolume = prefs.getBoolean("focus_cap_volume", true),
            focusVolumeCapPercent = prefs.getInt("focus_volume_cap_pct", 35).coerceIn(20, 50),
            focusIntervalMinutes = prefs.getInt("focus_interval_minutes", 0).coerceIn(0, 180),
            secureScreenRecents = prefs.getBoolean("secure_screen_recents", false),
            privateLockScreenNotifications = prefs.getBoolean("private_lockscreen_notifs", true),
            aiEndpointUrl = prefs.getString("ai_endpoint", "https://api.openai.com/v1/chat/completions")
                ?: "https://api.openai.com/v1/chat/completions",
            aiModelName = prefs.getString("ai_model", "gpt-4o-mini") ?: "gpt-4o-mini",
            hasEncryptedApiKey = keyStore.hasApiKey(),
            seenUpdateIds = prefs.getStringSet("seen_update_ids", setOf("2.8", "2.7"))?.toSet() ?: setOf("2.8", "2.7"),
            liveCityName = prefs.getString("live_city_name", "") ?: "",
            liveCityLat = prefs.getString("live_city_lat", null)?.toDoubleOrNull() ?: Double.NaN,
            liveCityLon = prefs.getString("live_city_lon", null)?.toDoubleOrNull() ?: Double.NaN,
            liveCityPromptDismissed = prefs.getBoolean("live_city_prompt_dismissed", false),
            liveWeatherCode = prefs.getInt("live_weather_code", -1),
            liveTempC = prefs.getString("live_temp_c", null)?.toFloatOrNull() ?: Float.NaN,
            liveWeatherUpdatedMillis = prefs.getLong("live_weather_updated_ms", 0L),
            lastMorningRitualEpochDay = prefs.getLong("last_morning_ritual_epoch_day", 0L),
            autoStreakFreezeEnabled = prefs.getBoolean("auto_streak_freeze", true),
            smartHabitNudgeEnabled = prefs.getBoolean("smart_habit_nudge", true),
            lastSmartNudgeEpochDay = prefs.getLong("last_smart_nudge_epoch_day", 0L),
            onboardingCompleted = prefs.getBoolean("onboarding_completed", prefs.contains("theme_pref")),
            fontScalePercent = safeScale,
            reduceMotion = prefs.getBoolean("reduce_motion", false),
            buddyId = buddyId,
            buddyNickname = prefs.getString("buddy_nickname", "") ?: "",
            buddyShareSubject = prefs.getBoolean("buddy_share_subject", true)
        )
    }

    fun update(transform: (UserSettings) -> UserSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putString("theme_pref", next.theme.name)
            .putString("app_icon_pref", next.appIcon.name)
            .putBoolean("combine_topic_assignment", next.combineTopicAndAssignment)
            .putBoolean("morning_reminder", next.morningReminderEnabled)
            .putInt("morning_hour", next.morningHour)
            .putInt("morning_minute", next.morningMinute)
            .putBoolean("evening_nudge", next.eveningNudgeEnabled)
            .putInt("evening_hour", next.eveningHour)
            .putInt("evening_minute", next.eveningMinute)
            .putBoolean("ring_up_daily_reminders", next.ringUpForDailyDigests)
            .putString("default_ringtone_uri", next.defaultRingtoneUri)
            .putString("default_ringtone_title", next.defaultRingtoneTitle)
            .putInt("daily_study_goal_minutes", next.dailyStudyGoalMinutes.coerceIn(30, 960))
            .putBoolean("focus_silence_dnd", next.focusSilenceNotifications)
            .putBoolean("focus_vibrate_flip", next.focusVibrateOnFlip)
            .putBoolean("focus_cap_volume", next.focusCapVolume)
            .putInt("focus_volume_cap_pct", next.focusVolumeCapPercent.coerceIn(20, 50))
            .putInt("focus_interval_minutes", next.focusIntervalMinutes.coerceIn(0, 180))
            .putBoolean("secure_screen_recents", next.secureScreenRecents)
            .putBoolean("private_lockscreen_notifs", next.privateLockScreenNotifications)
            .putString("ai_endpoint", next.aiEndpointUrl.trim())
            .putString("ai_model", next.aiModelName.trim())
            .putStringSet("seen_update_ids", HashSet(next.seenUpdateIds))
            .putString("live_city_name", next.liveCityName.trim())
            .putString("live_city_lat", if (next.liveCityLat.isNaN()) "" else next.liveCityLat.toString())
            .putString("live_city_lon", if (next.liveCityLon.isNaN()) "" else next.liveCityLon.toString())
            .putBoolean("live_city_prompt_dismissed", next.liveCityPromptDismissed)
            .putInt("live_weather_code", next.liveWeatherCode)
            .putString("live_temp_c", if (next.liveTempC.isNaN()) "" else next.liveTempC.toString())
            .putLong("live_weather_updated_ms", next.liveWeatherUpdatedMillis)
            .putLong("last_morning_ritual_epoch_day", next.lastMorningRitualEpochDay)
            .putBoolean("auto_streak_freeze", next.autoStreakFreezeEnabled)
            .putBoolean("smart_habit_nudge", next.smartHabitNudgeEnabled)
            .putLong("last_smart_nudge_epoch_day", next.lastSmartNudgeEpochDay)
            .putBoolean("onboarding_completed", next.onboardingCompleted)
            .putInt("font_scale_percent", if (next.fontScalePercent in listOf(100, 115, 130)) next.fontScalePercent else 100)
            .putBoolean("reduce_motion", next.reduceMotion)
            .putString("buddy_id", next.buddyId.ifBlank { _settings.value.buddyId })
            .putString("buddy_nickname", next.buddyNickname.trim().take(28))
            .putBoolean("buddy_share_subject", next.buddyShareSubject)
            .apply()
        _settings.value = next.copy(hasEncryptedApiKey = keyStore.hasApiKey())
    }

    fun saveEncryptedApiKey(plainKey: String) {
        keyStore.saveApiKey(plainKey)
        _settings.value = _settings.value.copy(hasEncryptedApiKey = keyStore.hasApiKey())
    }

    fun loadEncryptedApiKey(): String = keyStore.loadApiKey()

    fun clearEncryptedApiKey() {
        keyStore.clearApiKey()
        _settings.value = _settings.value.copy(hasEncryptedApiKey = false)
    }
}
