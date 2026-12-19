# Preserve Gson DTO models from R8 shrinking/renaming
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.mya.attendance.data.model.** { *; }
-keep class com.google.gson.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
