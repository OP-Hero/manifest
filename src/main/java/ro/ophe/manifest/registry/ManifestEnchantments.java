package ro.ophe.manifest.registry;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import ro.ophe.manifest.Manifest;

public class ManifestEnchantments {

    public static final RegistryKey<Enchantment> BEHEADING = register("beheading");

    private static RegistryKey<Enchantment> register(String path) {
        Identifier id = Manifest.id(path);
        return RegistryKey.of(RegistryKeys.ENCHANTMENT, id);
    }
}
