# TensorFlow Lite
-keep class org.tensorflow.lite.** { *; }
-keep class org.tensorflow.** { *; }
-dontwarn org.tensorflow.**

# MediaPipe
-keep class com.google.mediapipe.** { *; }
-dontwarn com.google.mediapipe.**

# Protobuf (used by MediaPipe)
-keep class com.google.protobuf.** { *; }
-dontwarn com.google.protobuf.**

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Suppress R8 missing-class warnings for optional annotation processors
-dontwarn javax.annotation.**
-dontwarn javax.annotation.processing.**
-dontwarn com.google.auto.value.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.lang.model.**