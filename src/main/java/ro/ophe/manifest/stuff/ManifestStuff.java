package ro.ophe.manifest.stuff;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ro.ophe.manifest.Manifest;
import ro.ophe.manifest.registry.ManifestBlocks;
import ro.ophe.manifest.stuff.block.entity.ObeliskBlockEntity;

public class ManifestStuff {
    public static final BlockEntityType<ObeliskBlockEntity> OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE = register("obelisk",
            FabricBlockEntityTypeBuilder.create(ObeliskBlockEntity::new, ManifestBlocks.OBELISK).build());

    private static <T extends BlockEntityType<?>> T register(String path, T blockEntityType) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, Manifest.id(path), blockEntityType);
    }

    public static void init() {}
}
