package ro.ophe.manifest.stuff.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;
import ro.ophe.manifest.registry.ManifestStuff;
import ro.ophe.manifest.stuff.block.entity.ObeliskBlockEntity;

public class ObeliskBlock extends BlockWithEntity {
    public static final MapCodec<ObeliskBlock> CODEC = createCodec(ObeliskBlock::new);

    public ObeliskBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }


    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ObeliskBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(type, ManifestStuff.OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE, ObeliskBlockEntity::tick);
    }
}
