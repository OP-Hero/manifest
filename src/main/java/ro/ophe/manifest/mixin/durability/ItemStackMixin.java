package ro.ophe.manifest.mixin.durability;

import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ro.ophe.manifest.util.DurabilityUtil;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    public abstract int getDamage();

    @Inject(method = "calculateDamage", at = @At("HEAD"))
    private void manifest$disableDurability(int baseDamage, ServerWorld world, ServerPlayerEntity player, CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (player != null && DurabilityUtil.isUnbreakable(stack)) {
            Criteria.ITEM_DURABILITY_CHANGED.trigger(player, stack, getDamage());
        }
    }

    @Inject(method = "isDamageable", at = @At("HEAD"), cancellable = true)
    private void manifest$disableDurability(CallbackInfoReturnable<Boolean> cir) {
        if (DurabilityUtil.isUnbreakable((ItemStack) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
