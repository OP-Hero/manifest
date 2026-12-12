package ro.ophe.manifest.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.boss.dragon.EnderDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ro.ophe.manifest.Manifest;
import ro.ophe.manifest.config.ManifestConfig;
import ro.ophe.manifest.config.ServerConfig;

@Mixin(EnderDragonFight.class)
public abstract class EnderDragonFightMixin {

    @Definition(id = "previouslyKilled", field = "Lnet/minecraft/entity/boss/dragon/EnderDragonFight;previouslyKilled:Z")
    @Expression("this.previouslyKilled")
    @ModifyExpressionValue(method = "dragonKilled", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean manifest$dragonEgg(boolean original) {
        if (ManifestConfig.get().alwaysDragonEgg) {
            return false;
        }
        return original;
    }

}
