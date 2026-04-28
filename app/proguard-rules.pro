# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*

# Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

# Gson
-keep class com.sudarshan.foodwasteapp.data.model.** { *; }

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
