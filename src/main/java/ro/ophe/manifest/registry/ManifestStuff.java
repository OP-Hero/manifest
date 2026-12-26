package ro.ophe.manifest.registry;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import ro.ophe.manifest.Manifest;
import ro.ophe.manifest.stuff.block.entity.ObeliskBlockEntity;

import java.util.List;

public class ManifestStuff {
    public static final BlockEntityType<ObeliskBlockEntity> OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE = register("obelisk",
            FabricBlockEntityTypeBuilder.create(ObeliskBlockEntity::new, ManifestBlocks.OBELISK).build());

    public static final AttachmentType<List<BlockPos>> OBELISKS = AttachmentRegistry.create(Manifest.id("obelisks"), builder -> builder
            .persistent(BlockPos.CODEC.listOf())
            .syncWith(BlockPos.PACKET_CODEC.collect(PacketCodecs.toList()), AttachmentSyncPredicate.all()));

    private static <T extends BlockEntityType<?>> T register(String path, T blockEntityType) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, Manifest.id(path), blockEntityType);
    }

    public static void init() {}
}
