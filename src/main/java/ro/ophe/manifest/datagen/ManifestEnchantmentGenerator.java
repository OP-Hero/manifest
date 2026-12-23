package ro.ophe.manifest.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.*;
import ro.ophe.manifest.registry.ManifestEnchantments;
import ro.ophe.manifest.registry.ManifestTags;

import java.util.concurrent.CompletableFuture;

public class ManifestEnchantmentGenerator extends FabricDynamicRegistryProvider {
    public ManifestEnchantmentGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup registries, Entries entries) {
        entries.addAll(registries.getOrThrow(RegistryKeys.ENCHANTMENT));
    }

    @Override
    public String getName() {
        return "Enchantments";
    }

    private static void register(Registerable<Enchantment> context, RegistryKey<Enchantment> key, Enchantment.Builder builder) {
        context.register(key, builder.build(key.getValue()));
    }

    public static void bootstrap(Registerable<Enchantment> context) {
        register(context, ManifestEnchantments.BEHEADING,
                Enchantment.builder(Enchantment.definition(
                        context.getRegistryLookup(RegistryKeys.ITEM).getOrThrow(ManifestTags.BLADED_WEAPONS),
                        10,
                        1,
                        Enchantment.constantCost(100),
                        Enchantment.constantCost(100),
                        5,
                        AttributeModifierSlot.HAND
                )));
    }
}
