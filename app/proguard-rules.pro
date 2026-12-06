# Keep PDFBox Android runtime classes
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn org.bouncycastle.**
-dontwarn com.tom_roush.**

# Keep WorkManager worker
-keep class com.arc.app.service.ReminderWorker { *; }

# Keep Android components
-keep class com.arc.app.widget.** { *; }
-keep class com.arc.app.service.** { *; }
