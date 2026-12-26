package ro.ophe.manifest.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @ModifyReturnValue(method = "getFarPlaneDistance", at = @At("RETURN"))
    private float manifest$extendFarPlane(float original) {
        return Math.max(original, 8192.0F);
    }
}
