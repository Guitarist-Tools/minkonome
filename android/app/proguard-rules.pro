# Keep Kotlinx Serialization generated serializers for Minkonome models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mgechev.minkonome.model.**$$serializer { *; }
-keepclassmembers class com.mgechev.minkonome.model.** {
    *** Companion;
}
