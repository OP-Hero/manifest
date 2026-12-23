package ro.ophe.manifest.registry;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import ro.ophe.manifest.Manifest;

public class ManifestDimensions {
    public static RegistryKey<World> PENALTY = RegistryKey.of(
            RegistryKeys.WORLD,
            Manifest.id("penalty")
    );

    public static RegistryKey<DimensionType> PENALTY_TYPE = RegistryKey.of(
            RegistryKeys.DIMENSION_TYPE,
            Manifest.id("penalty")
    );
}
