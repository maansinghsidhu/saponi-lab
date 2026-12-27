# Kotlinx Serialization & Enums (R8 Full Mode)
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.saponilab.**$$serializer { *; }
-keepclassmembers class com.northfield.saponilab.** { *** Companion; }
-keepclasseswithmembers class com.northfield.saponilab.** { kotlinx.serialization.KSerializer serializer(...); }
-keep enum com.northfield.saponilab.** { *; }
-keepclassmembers enum com.northfield.saponilab.** { *; }

# Room Database
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Auth, Firestore & App Check
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.appcheck.** { *; }

# Jetpack Glance Widgets & Quick Settings Tile
-keep class com.northfield.saponilab.widget.** { *; }
-keep class com.northfield.saponilab.tile.** { *; }
-keep class androidx.glance.** { *; }

# Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
