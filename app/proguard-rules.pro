# Keep Kotlinx Serialization
-keepclassmembers class **$Companion { *; }
-keepclasseswithmembers class kotlinx.serialization.** { *; }
-keep class kotlinx.serialization.** { *; }

# Retrofit (optional)
-dontwarn okhttp3.**
-dontwarn retrofit2.**
