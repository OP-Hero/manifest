package ro.ophe.manifest.stuff.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import ro.ophe.manifest.enums.TripleBlockThird;
import ro.ophe.manifest.registry.ManifestBlocks;
import ro.ophe.manifest.stuff.block.ObeliskBlock;

public class ChiselItem extends Item {
    public ChiselItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (!world.isClient()) {

            BlockPos clicked = context.getBlockPos();

            if (world.getBlockState(clicked).isOf(Blocks.OBSIDIAN)) {

                BlockPos bottom = clicked;

                while (bottom.getY() > clicked.getY() - 2 && world.getBlockState(bottom.down()).isOf(Blocks.OBSIDIAN)) {
                    bottom = bottom.down();
                }

                BlockPos middle = bottom.up();
                BlockPos top = middle.up();

                if (world.getBlockState(bottom).isOf(Blocks.OBSIDIAN) && world.getBlockState(middle).isOf(Blocks.OBSIDIAN) && world.getBlockState(top).isOf(Blocks.OBSIDIAN)) {
                    world.setBlockState(bottom, ManifestBlocks.OBELISK.getDefaultState(), Block.NOTIFY_ALL);
                    world.setBlockState(middle, ManifestBlocks.OBELISK.getDefaultState().with(ObeliskBlock.THIRD, TripleBlockThird.CENTER), Block.NOTIFY_ALL);
                    world.setBlockState(top, ManifestBlocks.OBELISK.getDefaultState().with(ObeliskBlock.THIRD, TripleBlockThird.UPPER), Block.NOTIFY_ALL);
                }
            }
        }

        return ActionResult.SUCCESS;
    }
}
