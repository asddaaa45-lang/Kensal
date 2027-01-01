# Keep app models, Room entities, and reflective DTOs safe under R8 shrinking.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Room Database
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# App core data models (JSON / Firestore mapping)
-keep class com.example.core.** { *; }
-keep class com.example.data.local.** { *; }

# Firebase / Firestore / AppCheck / Credential Manager
-keep class com.google.firebase.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.firebase.**
-dontwarn io.grpc.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Media3 / ExoPlayer
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Coil
-dontwarn coil.**

# libtorrent4j (JNI bindings)
-keep class org.libtorrent4j.** { *; }
-keep class org.libtorrent4j.swig.libtorrent_jni { *; }
-dontwarn org.libtorrent4j.**
