# Str3ky ProGuard / R8 Rules

# Keep line numbers & source file names for Play Console stack trace deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Required by Gson for generic TypeToken deserialization
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Keep Room entities & Gson-serialized data models/enums so R8 does not rename JSON fields
-keep class com.toby1907.str3ky.data.Goal { *; }
-keep class com.toby1907.str3ky.data.User { *; }
-keep class com.toby1907.str3ky.data.DayProgress { *; }
-keep class com.toby1907.str3ky.data.Achievement { *; }
-keep class com.toby1907.str3ky.data.Duration { *; }
-keep class com.toby1907.str3ky.data.OccurrenceSelection { *; }
-keep enum com.toby1907.str3ky.data.Occurrence { *; }
-keep enum com.toby1907.str3ky.data.DayOfWeek { *; }
-keep enum com.toby1907.str3ky.ui.components.IconKey { *; }
-keep enum com.toby1907.str3ky.data.CountdownTimerManager$Phase { *; }

# Keep Gson TypeToken subclasses
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Strip verbose/debug/info logs from release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}