# Kotlinx Serialization (R8 full mode safe)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.hearthcycle.**$$serializer { *; }
-keepclassmembers class com.northfield.hearthcycle.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.hearthcycle.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities (R8 full mode safe)
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.northfield.hearthcycle.data.local.** {
    <init>(...);
}
-dontwarn androidx.room.paging.**

# Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Jetpack Glance
-keep class com.northfield.hearthcycle.widget.** { *; }
