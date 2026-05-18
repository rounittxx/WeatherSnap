# Proguard rules for WeatherSnap

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Keep Retrofit interfaces
-keepattributes Signature
-keepattributes Exceptions
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Keep Gson models
-keepattributes *Annotation*
-keep class com.weathersnap.data.remote.dto.** { *; }

# Keep Room entities
-keep class com.weathersnap.data.local.entity.** { *; }

# CameraX
-keep class androidx.camera.** { *; }

# OkHttp
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
