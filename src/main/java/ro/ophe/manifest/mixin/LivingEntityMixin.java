package ro.ophe.manifest.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ro.ophe.manifest.registry.ManifestEnchantments;

import java.util.Map;


@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "onDeath", at = @At("TAIL"))
    private void manifest$onMobDeath(DamageSource damageSource, CallbackInfo ci) {
        boolean cont = false;
        if (damageSource.getAttacker() instanceof LivingEntity attacker) {
            for (var entry : attacker.getMainHandStack().getEnchantments().getEnchantmentEntries()) {
                if (entry.getKey().matchesKey(ManifestEnchantments.BEHEADING)) {
                    cont = true;
                }
            }

            World world = attacker.getEntityWorld();

            if (cont) {
                if (!world.isClient()) {
                    Map<EntityType<?>, Item> HEADS = Map.of(
                            EntityType.SKELETON, Items.SKELETON_SKULL,
                            EntityType.WITHER_SKELETON, Items.WITHER_SKELETON_SKULL,
                            EntityType.ZOMBIE, Items.ZOMBIE_HEAD,
                            EntityType.CREEPER, Items.CREEPER_HEAD,
                            EntityType.PIGLIN, Items.PIGLIN_HEAD,
                            EntityType.ENDER_DRAGON, Items.DRAGON_HEAD
                    );

                    LivingEntity entity = (LivingEntity) (Object) this;
                    EntityType<?> type = entity.getType();
                    Vec3d pos = entity.getEntityPos();
                    ItemStack stack = new ItemStack(HEADS.getOrDefault(type, Items.AIR), 1);
                    ItemEntity item = new ItemEntity(world, pos.x, pos.y, pos.z, stack);

                    world.spawnEntity(item);
                }
            }
        }
    }
}
