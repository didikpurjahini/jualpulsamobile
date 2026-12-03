# Jual Pulsa - R8 / ProGuard rules
#
# Keep generic signatures and runtime annotations used by Gson and libraries.
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Gson maps API JSON into Kotlin model classes using reflection.
# Preserve model class names and members to avoid breaking JSON field mapping.
-keep class com.didik.jualpulsa.model.** { *; }

# Preserve enum members used in JSON conversion or persisted values.
-keepclassmembers enum com.didik.jualpulsa.** {
    <fields>;
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Firebase Cloud Messaging discovers this service through the manifest.
# Keep the service implementation and its members as an extra safety measure.
-keep class com.didik.jualpulsa.MyFirebaseMessagingService { *; }

# Keep custom Parcelable implementations/CREATOR fields if present.
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

# Firebase, Google Play services, AndroidX, Glide and other dependencies
# provide their own consumer shrinker rules. Avoid broad keep rules for
# those libraries so R8 can still optimize them.

-dontwarn java.beans.ConstructorProperties
-dontwarn java.beans.Transient
