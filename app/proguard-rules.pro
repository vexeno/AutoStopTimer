# AutoStop Timer ProGuard / R8 rules

# ---- Shizuku ----
# Shizuku SDK uses a hidden API on Shizuku's binder; we reflectively call
# Shizuku.newProcess(String[], String[], String). Keep the class and the method.
-keep class rikka.shizuku.Shizuku { *; }
-keep class rikka.shizuku.Shizuku$* { *; }
# Keep the provider (referenced from AndroidManifest).
-keep class rikka.shizuku.ShizukuProvider { *; }
# Aidl/IBinder related shizuku internals.
-keep class rikka.shizuku.** { *; }

# ---- Reflection-sensitive app classes ----
# StopTask / ExecutionLog are read via cursor mapping (not reflection), but
# keep their names stable in case any future serialization depends on them.
-keep class com.vexeno.autostoptimer.domain.model.** { *; }

# SQLiteOpenHelper subclass is instantiated by name? Not here (instantiated
# directly), but keep it safe against constructor stripping.
-keep class com.vexeno.autostoptimer.data.local.AutoStopDatabaseHelper { <init>(android.content.Context); }

# BroadcastReceiver / Application / Activity referenced from manifest must keep
# their default constructors.
-keep class com.vexeno.autostoptimer.AutoStopTimerApp { <init>(); }
-keep class com.vexeno.autostoptimer.MainActivity { <init>(); }
-keep class com.vexeno.autostoptimer.receiver.TaskTriggerReceiver { <init>(); }
-keep class com.vexeno.autostoptimer.receiver.BootReceiver { <init>(); }
-keep class com.vexeno.autostoptimer.executor.ShizukuExecutor { <init>(com.vexeno.autostoptimer.app.AppDebugLogStore); }

# ---- Kotlin ----
# Keep Kotlin metadata so reflection / coroutine internals resolve correctly.
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod

# ---- Coroutines ----
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
-keepclassmembers class kotlinx.coroutines.android.AndroidExceptionPreHandler { <init>(...); }

# ---- Compose / AndroidX ----
# Compose 1.3 / Material3 ships with consumer rules, but be defensive about
# runtime-looked-up composables and the Material theme.
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.material3.** { *; }
-dontwarn androidx.compose.**

# Keep enum methods used at runtime by name.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
