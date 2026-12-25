package ro.ophe.manifest.registry;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import ro.ophe.manifest.Manifest;
import ro.ophe.manifest.stuff.block.ObeliskBlock;

import java.util.function.Function;

public class ManifestBlocks {
    public static final Block OBELISK = register("obelisk", ObeliskBlock::new, AbstractBlock.Settings.copy(Blocks.OBSIDIAN).strength(-1.0F, 3600000.0F).dropsNothing(), false);

    private static Block register(String path, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings, boolean hasItem) {
        final Identifier identifier = Manifest.id(path);
        final RegistryKey<Block> registryKey = RegistryKey.of(RegistryKeys.BLOCK, identifier);

        final Block block = Blocks.register(registryKey, factory, settings);
        if (hasItem) {
            Items.register(block);
        }
        return block;
    }

    public static void init() {}
}
