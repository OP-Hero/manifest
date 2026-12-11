package ro.ophe.manifest.mixin.durability;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.AnvilScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ro.ophe.manifest.ManifestItemTags;
import ro.ophe.manifest.util.DurabilityUtil;

@Mixin(AnvilScreenHandler.class)
public class AnvilScreenHandlerMixin {
    @ModifyExpressionValue(method = "method_24922", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/random/Random;nextFloat()F"))
    private static float manifest$disableDurability(float original) {
        if (!Items.ANVIL.getDefaultStack().isIn(ManifestItemTags.BREAKABLE)) {
            return 1;
        }
        return original;
    }

    @WrapOperation(method = "updateResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isDamageable()Z"))
    private boolean manifest$disableDurability(ItemStack instance, Operation<Boolean> original) {
        return original.call(instance) || DurabilityUtil.isUnbreakable(instance);
    }
}
