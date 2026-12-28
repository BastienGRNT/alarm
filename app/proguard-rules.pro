# Navigation type-safe routes are @Serializable objects: keep their serializers.
-keepclassmembers @kotlinx.serialization.Serializable class com.crystal.alarm.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}

# WorkManager (pulled in by Glance) and Room create these classes by reflection, but the rules
# shipped with these versions don't keep the constructors: without this, the release build
# crashes at launch and the widget never loads.
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public <init>();
}
-keepclassmembers class * extends androidx.work.InputMerger {
    public <init>();
}
-keepclassmembers class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}
