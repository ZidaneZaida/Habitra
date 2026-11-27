# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-dontwarn java.lang.invoke.**
-keepclassmembers class * {
    @androidx.room.Entity *;
}
