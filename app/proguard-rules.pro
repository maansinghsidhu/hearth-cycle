# Kotlinx Serialization (R8 full mode safe)
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Exceptions, Signature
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
-keep class com.northfield.hearthcycle.domain.model.** { *; }
-keep class com.northfield.hearthcycle.data.ai.** { *; }

# Room Database & Entities (R8 full mode safe)
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.northfield.hearthcycle.data.local.** {
    <init>(...);
}
-dontwarn androidx.room.paging.**

# WorkManager & Notification Receivers
-keep class com.northfield.hearthcycle.notifications.** { *; }
-keep class com.northfield.hearthcycle.notifications.ReminderCheckWorker {
    <init>(...);
}

# Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Jetpack Glance
-keep class com.northfield.hearthcycle.widget.** { *; }
