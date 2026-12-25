# ==============================================================================
# ProGuard / R8 Rules for Flowtechai Ledger Release APK
# ==============================================================================

# Preserve generic type signatures, annotations, and enclosing methods (required by Gson & Room)
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses, EnclosingMethod
-keepattributes Exceptions

# Keep @Keep annotated classes and members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Room Database, Entities, DAOs, and generated *_Impl classes
-keep class com.flowtechai.app.data.db.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep @androidx.room.Database class * { *; }
-dontwarn androidx.room.paging.**

# Gson backup models and @SerializedName fields
-keep class com.flowtechai.app.data.backup.** { *; }
-keep class com.google.gson.** { *; }
-keep class * extends com.google.gson.TypeAdapter
-keep class * extends com.google.gson.TypeAdapterFactory
-keep class * extends com.google.gson.JsonSerializer
-keep class * extends com.google.gson.JsonDeserializer
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Domain models & ViewModels
-keep class com.flowtechai.app.domain.** { *; }
-keep class com.flowtechai.app.util.CrashLogger { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep class * implements androidx.lifecycle.ViewModelProvider$Factory { *; }

# Keep Kotlin Metadata & Coroutines internals safe under R8
-keep class kotlin.Metadata { *; }
-dontwarn kotlinx.coroutines.**
-dontwarn org.jetbrains.annotations.**
