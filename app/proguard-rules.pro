# Retrofit, OkHttp, kotlinx.serialization, Room and Hilt ship their own consumer rules.
# The rules below cover this app's own serializable DTOs.

-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-dontnote kotlinx.serialization.**

# Keep generated serializers for the network DTOs.
-keep,includedescriptorclasses class com.sahil.portfolioanalyzer.data.remote.dto.**$$serializer { *; }
-keepclassmembers class com.sahil.portfolioanalyzer.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.sahil.portfolioanalyzer.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Type-safe navigation routes are serialized by name.
-keep @kotlinx.serialization.Serializable class com.sahil.portfolioanalyzer.ui.navigation.** { *; }

# Retrofit service interface (suspend functions keep their generic signatures).
-keep,allowobfuscation,allowshrinking interface com.sahil.portfolioanalyzer.data.remote.GeminiApi
