package ro.ophe.manifest.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.*;
import ro.ophe.manifest.Manifest;
import ro.ophe.manifest.stuff.item.ChiselItem;

import java.util.function.Function;

public class ManifestItems {

    public static final ChiselItem CHISEL = register("chisel", ChiselItem::new, new Item.Settings());


    public static <T extends Item> T register(String name, Function<Item.Settings, T> itemFactory, Item.Settings settings) {
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Manifest.id(name));

        T item = itemFactory.apply(settings.registryKey(itemKey));

        Registry.register(Registries.ITEM, itemKey, item);

        return item;
    }

    public static void init() {}
}
