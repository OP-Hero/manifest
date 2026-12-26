package ro.ophe.manifest.registry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import ro.ophe.manifest.stuff.block.entity.renderer.ObeliskBeamQueue;
import ro.ophe.manifest.stuff.block.entity.renderer.ObeliskBlockEntityRenderer;

public class ManifestStuffClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(ManifestStuff.OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE, context -> new ObeliskBlockEntityRenderer());
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(context -> {
            ObeliskBeamQueue.submitDistantBeams();
            ObeliskBeamQueue.saveSolidDepth();
        });
        WorldRenderEvents.END_MAIN.register(context -> ObeliskBeamQueue.renderBeforeClouds());
    }
}
