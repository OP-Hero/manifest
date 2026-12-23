package ro.ophe.manifest.registry;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import ro.ophe.manifest.stuff.block.entity.renderer.ObeliskBlockEntityRenderer;

public class ManifestStuffClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(ManifestStuff.OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE, context -> new ObeliskBlockEntityRenderer());
    }
}
