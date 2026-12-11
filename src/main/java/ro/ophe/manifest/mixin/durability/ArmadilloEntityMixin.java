package ro.ophe.manifest.mixin.durability;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.passive.ArmadilloEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ro.ophe.manifest.util.DurabilityUtil;

@Mixin(ArmadilloEntity.class)
public class ArmadilloEntityMixin {
    @Inject(method = "interactMob", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damage(ILnet/minecraft/entity/LivingEntity;Lnet/minecraft/entity/EquipmentSlot;)V"))
    private void manifest$disableDurability(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir, @Local ItemStack stack) {
        if (DurabilityUtil.isUnbreakable(stack)) {
            player.getItemCooldownManager().set(stack, 20);
        }
    }

    @ModifyExpressionValue(method = "interactMob", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
    private boolean manifest$disableDurability(boolean original, PlayerEntity player, @Local ItemStack stack) {
        if (DurabilityUtil.isUnbreakable(stack) && player.getItemCooldownManager().isCoolingDown(stack)) {
            return false;
        }
        return original;
    }
}
