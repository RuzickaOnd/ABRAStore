# kotlinx.serialization: the library ships consumer rules; keep serializers of our DTOs explicitly
# so R8 full mode never strips generated $$serializer classes used reflectively by Retrofit's converter.
-keepclassmembers @kotlinx.serialization.Serializable class eu.demo.abrastore.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class eu.demo.abrastore.**$$serializer { *; }

# Retrofit service interfaces are created via java.lang.reflect.Proxy (Retrofit ships consumer rules too).
-keep,allowobfuscation interface eu.demo.abrastore.**.data.remote.*Api
-keep,allowobfuscation interface eu.demo.abrastore.core.network.*Api

# Tink references optional classes that are not present on Android.
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
