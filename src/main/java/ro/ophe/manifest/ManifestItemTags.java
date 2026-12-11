package ro.ophe.manifest;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public class ManifestItemTags {
    public static final TagKey<Item> BREAKABLE = TagKey.of(RegistryKeys.ITEM, Manifest.id("breakable"));
}
