-keep class net.zetetic.** { *; }
-keep class net.zetetic.database.** { *; }
-keep class net.zetetic.database.sqlcipher.** { *; }
-keep class com.salarytracker.pro.data.db.entities.** { *; }
-keep class com.salarytracker.pro.domain.model.** { *; }

-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes Exceptions

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.salarytracker.pro.**$$serializer { *; }
-keepclassmembers class com.salarytracker.pro.** { *** Companion; }
-keepclasseswithmembers class com.salarytracker.pro.** { kotlinx.serialization.KSerializer serializer(...); }

# iText PDF
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**

-dontwarn java.awt.**
-dontwarn javax.swing.**
-dontwarn sun.misc.**
