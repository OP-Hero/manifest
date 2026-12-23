package ro.ophe.manifest.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import ro.ophe.manifest.Manifest;

public class ManifestTags {
    public static final TagKey<Item> BLADED_WEAPONS = TagKey.of(RegistryKeys.ITEM, Manifest.id("bladed_weapons")
    );
}
