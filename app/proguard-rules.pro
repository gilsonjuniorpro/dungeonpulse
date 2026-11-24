# Keep Room entities, DAOs, and generated implementations.
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-keepclassmembers class * {
    @androidx.room.Query <methods>;
    @androidx.room.Insert <methods>;
    @androidx.room.Update <methods>;
    @androidx.room.Delete <methods>;
}

# Keep Parcelable models and CREATOR fields.
-keepnames class * implements android.os.Parcelable
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Keep Pulse GL renderer and Dungeon enums used by wire IDs.
-keepclassmembers enum dungeonpulse.ca.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Kotlin metadata used by Room and Compose.
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

# Readable crash stacks without leaking full source paths.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
