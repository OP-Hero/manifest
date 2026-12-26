package ro.ophe.manifest.stuff.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.jspecify.annotations.Nullable;
import ro.ophe.manifest.enums.TripleBlockThird;
import ro.ophe.manifest.registry.ManifestStuff;
import ro.ophe.manifest.stuff.block.entity.ObeliskBlockEntity;

public class ObeliskBlock extends BlockWithEntity {
    public static final MapCodec<ObeliskBlock> CODEC = createCodec(ObeliskBlock::new);

    public static final EnumProperty<TripleBlockThird> THIRD = EnumProperty.of("third", TripleBlockThird.class);

    public ObeliskBlock(Settings settings) {
        super(settings);
        this.setDefaultState(
                this.stateManager
                        .getDefaultState()
                        .with(THIRD, TripleBlockThird.LOWER)
        );
    }

    //this function is a by google's ass ai modified copy of the door code (all the multiblock thingies are copied from the door but this one is ai code because i cbfa to figure this boring thing out instead of doing something fun like literally anything else in this mod so i left a mark on it)
    @Override
    protected BlockState getStateForNeighborUpdate(
            BlockState state,
            WorldView world,
            ScheduledTickView tickView,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            Random random
    ) {
        TripleBlockThird tripleBlockThird = state.get(THIRD);

        if (direction.getAxis() == Direction.Axis.Y) {
            boolean isInternalConnection =
                    (tripleBlockThird == TripleBlockThird.LOWER && direction == Direction.UP) ||
                            (tripleBlockThird == TripleBlockThird.CENTER) ||
                            (tripleBlockThird == TripleBlockThird.UPPER && direction == Direction.DOWN);

            if (isInternalConnection) {
                TripleBlockThird expectedNeighborThird = switch (tripleBlockThird) {
                    case LOWER -> TripleBlockThird.CENTER;
                    case CENTER -> direction == Direction.UP ? TripleBlockThird.UPPER : TripleBlockThird.LOWER;
                    case UPPER -> TripleBlockThird.CENTER;
                };

                return neighborState.isOf(this) && neighborState.get(THIRD) == expectedNeighborThird
                        ? neighborState.with(THIRD, tripleBlockThird)
                        : Blocks.AIR.getDefaultState();
            }
        }

        return tripleBlockThird == TripleBlockThird.LOWER && direction == Direction.DOWN && !state.canPlaceAt(world, pos)
                ? Blocks.AIR.getDefaultState()
                : super.getStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random);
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
        if (state.get(THIRD) != TripleBlockThird.UPPER) {
            return null;
        }

        return validateTicker(type, ManifestStuff.OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE,
                world.isClient() ? ObeliskBlockEntity::clientTick : ObeliskBlockEntity::tick);
    }

    @Override
    public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos blockPos = ctx.getBlockPos();
        World world = ctx.getWorld();
        if (blockPos.getY() < world.getTopYInclusive() && world.getBlockState(blockPos.up()).canReplace(ctx)) {
            return this.getDefaultState()
                    .with(THIRD, TripleBlockThird.LOWER);
        } else {
            return null;
        }
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(THIRD);
    }
}
