# ---------------------------------------------------------------------------
# R8 / ProGuard rules for the release build.
# ---------------------------------------------------------------------------

# WorkManager instantiates the worker by class name via reflection.
-keep class com.bikeprice.tracker.work.PriceCheckWorker { *; }

# --- kotlinx.serialization --------------------------------------------------
# Keep generated serializers and the Companion.serializer() entry points so R8
# full-mode doesn't strip them. (Official kotlinx.serialization rules.)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault

-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class ** {
    public static ** INSTANCE;
}
-keepclassmembers class <1> {
    public static <1> INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

# Our @Serializable DTOs — keep names so the generated serializers resolve.
-keep,includedescriptorclasses class com.bikeprice.tracker.data.**$$serializer { *; }
-keepclassmembers class com.bikeprice.tracker.data.** {
    *** Companion;
}

# --- Libraries with their own consumer rules (just silence warnings) --------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
