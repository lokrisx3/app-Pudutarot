# Keep kotlinx.serialization serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.pudutarot.app.data.model.**$$serializer { *; }
-keepclassmembers class com.pudutarot.app.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.pudutarot.app.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
