package com.arc.app

import android.app.Application
import com.arc.app.data.AndroidDocumentExtractor
import com.arc.app.data.ArcPreferences
import com.arc.app.data.ArcRepository
import com.arc.app.data.RoadmapStructureParser
import com.arc.app.data.Tier2AiParserClient
import com.arc.app.security.LocalDiagnosticsLogger
import com.arc.app.security.SecureKeyStore
import com.arc.app.security.StreakCardExporter
import com.arc.app.service.AppUpdater
import com.arc.app.service.FocusSessionManager
import com.arc.app.service.ReminderScheduler
import com.arc.app.service.TaskRingScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ArcApplication : Application() {
    lateinit var keyStore: SecureKeyStore private set
    lateinit var preferences: ArcPreferences private set
    lateinit var repository: ArcRepository private set
    lateinit var alarmScheduler: TaskRingScheduler private set
    lateinit var focusManager: FocusSessionManager private set
    lateinit var documentExtractor: AndroidDocumentExtractor private set
    lateinit var structureParser: RoadmapStructureParser private set
    lateinit var aiParserClient: Tier2AiParserClient private set
    lateinit var reminderScheduler: ReminderScheduler private set

    override fun onCreate() {
        super.onCreate()
        LocalDiagnosticsLogger.installCrashHandler(this)
        keyStore = SecureKeyStore(this)
        preferences = ArcPreferences(this, keyStore)
        repository = ArcRepository(this)
        alarmScheduler = TaskRingScheduler(this)
        focusManager = FocusSessionManager(this)
        documentExtractor = AndroidDocumentExtractor(this)
        structureParser = RoadmapStructureParser()
        aiParserClient = Tier2AiParserClient()
        reminderScheduler = ReminderScheduler(this)

        runCatching { reminderScheduler.syncSchedule() }
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { alarmScheduler.rescheduleAll(repository.getAllActiveAlarmTasksSync()) }
        }
        StreakCardExporter.cleanupStaleExports(this)
        AppUpdater.cleanupStaleUpdates(this)
    }
}
