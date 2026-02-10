# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Retrofit & OkHttp
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-dontwarn okio.**
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }

# Gson
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class kz.aitu.bookly.data.remote.model.** { *; }

# Keep DTOs and Domain Models
-keepclassmembers class kz.aitu.bookly.data.remote.model.** { *; }
-keep class kz.aitu.bookly.domain.model.** { *; }

# Firebase
-keep class com.google.firebase.** { *; }
