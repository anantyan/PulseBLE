# Targeted R8 keep rules for PulseBLE release builds.
# Consumer ProGuard rules for Hilt, Room, DataStore, and Compose are bundled in their respective AARs.

# Preserve Room Entity & enum names referenced across persistence/mapping
-keep class com.anantyan.pulseble.core.database.entity.DeviceEntity {
    *;
}
-keep enum com.anantyan.pulseble.core.model.ProximityZone {
    *;
}
-keep enum com.anantyan.pulseble.core.model.PulseThemeMode {
    *;
}
