# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class androidx.datastore.** { *; }
-keep class kotlinx.coroutines.** { *; }
-keep class com.efe.alarm.data.** { *; }
-keep class com.efe.alarm.domain.missions.** { *; }
