package ro.ophe.manifest.mixin;

import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ro.ophe.manifest.stuff.block.entity.renderer.ObeliskBeamQueue;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/FrameGraphBuilder;run(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/FrameGraphBuilder$Profiler;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void manifest$renderObeliskBeams(CallbackInfo ci) {
        ObeliskBeamQueue.renderAfterClouds();
    }
}
