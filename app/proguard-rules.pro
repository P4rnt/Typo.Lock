# TYPO·LOCK release rules (Phase 13).
# The app is mostly reflection-free (Compose + Room codegen), so these
# rules stay narrow: manifest entry points, Room, kotlinx.serialization,
# and enum valueOf() (Settings persistence stores enum names).

# Manifest entry points must survive shrinking (no direct code refs).
-keep class com.typolock.app.MainActivity { *; }
-keep class com.typolock.app.SplashActivity { *; }
-keep class com.typolock.app.TypoLockApplication { *; }
-keep class com.typolock.app.BootReceiver { *; }
-keep class com.typolock.feature.blocker.LockActivity { *; }
-keep class com.typolock.platform.TypoLockAccessibilityService { *; }
-keep class com.typolock.platform.SessionForegroundService { *; }
-keep class com.typolock.data.planner.AutoBlockReceiver { *; }
-keep class com.typolock.data.widget.FocusWidgetReceiver { *; }
-keep class com.typolock.data.widget.HabitsWidgetReceiver { *; }
-keep class com.typolock.data.widget.StreakWidgetReceiver { *; }
-keep class com.typolock.data.widget.QuoteWidgetReceiver { *; }
-keep class com.typolock.data.widget.ToggleHabitAction { *; }
-keep class com.typolock.data.widget.StartFocusAction { *; }
-keep class com.typolock.data.widget.NewNoteAction { *; }

# Room: generated implementations + entities.
-keep class com.typolock.database.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# kotlinx.serialization: serializers are looked up by reflection.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keep class kotlinx.serialization.** { *; }
-keep,includedescriptorclasses class com.typolock.**$$serializer { *; }
-keepclassmembers class com.typolock.** {
    *** Companion;
}
-keepclasseswithmembers class com.typolock.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Enums persisted by name (WidgetStyle, ThemeMode, SoundPack, ...).
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# WorkManager workers are instantiated by name.
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }
