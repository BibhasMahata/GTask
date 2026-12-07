# Keep all GTask app classes & enums intact while R8 shrinks unused library bloat (Compose icons, PDFBox, etc.)
-keep class com.arc.app.** { *; }
-keepclassmembers enum com.arc.app.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# CRITICAL: Keep Kotlin Coroutines MainDispatcherFactory & ServiceLoader providers intact
# (Fixes ServiceConfigurationError: Provider AndroidDispatcherFactory could not be instantiated on launch)
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keep class * implements kotlinx.coroutines.internal.MainDispatcherFactory {
    public <init>();
    *;
}
-keep class kotlinx.coroutines.android.** {
    public <init>();
    *;
}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keep class * implements kotlinx.coroutines.CoroutineExceptionHandler {
    public <init>();
    *;
}

# Keep AndroidX Startup, WorkManager, and Room internal database implementations
-keep class androidx.startup.** { *; }
-keep class * implements androidx.startup.Initializer {
    public <init>();
    *;
}
-keep class androidx.work.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl {
    public <init>();
    *;
}

# Keep PDFBox Android runtime classes
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn org.bouncycastle.**
-dontwarn com.tom_roush.**

# Security: Strip verbose/debug/info Log calls in release builds so zero secrets can leak to logcat
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
