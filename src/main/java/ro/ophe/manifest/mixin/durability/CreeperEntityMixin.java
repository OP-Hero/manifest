package ro.ophe.manifest.mixin.durability;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ro.ophe.manifest.util.DurabilityUtil;

@Mixin(CreeperEntity.class)
public class CreeperEntityMixin {
    @ModifyExpressionValue(method = "interactMob", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isDamageable()Z"))
    private boolean manifest$disableDurability(boolean original, @Local ItemStack stack) {
        return original || DurabilityUtil.isUnbreakable(stack);
    }
}
