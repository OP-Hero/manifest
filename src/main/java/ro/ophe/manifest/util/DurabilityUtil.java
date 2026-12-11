package ro.ophe.manifest.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import ro.ophe.manifest.ManifestItemTags;

public class DurabilityUtil {

    public static boolean isUnbreakable(ItemStack stack) {
        return !stack.isEmpty() && stack.contains(DataComponentTypes.MAX_DAMAGE) && !stack.isIn(ManifestItemTags.BREAKABLE);
    }
}
