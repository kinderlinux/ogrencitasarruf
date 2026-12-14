# Keep Room entities & Kotlinx Serialization models
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <fields>;
}
-keep class com.ogrencitasarruf.app.data.seed.** { *; }
