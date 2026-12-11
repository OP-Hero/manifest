package ro.ophe.manifest.mixin.durability;

import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.function.SetDamageLootFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ro.ophe.manifest.util.DurabilityUtil;

@Mixin(SetDamageLootFunction.class)
public class SetDamageLootFunctionMixin {
    @Inject(method = "process", at = @At("HEAD"), cancellable = true)
    private void manifest$disableDurability(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        if (DurabilityUtil.isUnbreakable(stack)) {
            cir.setReturnValue(stack);
        }
    }
}
