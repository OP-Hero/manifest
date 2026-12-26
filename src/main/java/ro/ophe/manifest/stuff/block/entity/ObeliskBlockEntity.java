package ro.ophe.manifest.stuff.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.particle.DustColorTransitionParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import ro.ophe.manifest.enums.TripleBlockThird;
import ro.ophe.manifest.registry.ManifestStuff;
import ro.ophe.manifest.stuff.block.ObeliskBlock;

public class ObeliskBlockEntity extends BlockEntity {
    private static final DustColorTransitionParticleEffect SPIRAL_DUST =
            new DustColorTransitionParticleEffect(0xFF1A3C, 0x9B1CFF, 1.4F);
    private static final DustParticleEffect MIST_DUST = new DustParticleEffect(0x3A0A4A, 2.5F);
    private static final DustParticleEffect PUFF_DUST = new DustParticleEffect(0xC8142E, 4.0F);

    public static final float BEAM_BASE_Y = 1.0F;
    public static final float VORTEX_HEIGHT = 64.0F;

    public ObeliskBlockEntity(BlockPos pos, BlockState state) {
        super(ManifestStuff.OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE, pos, state);
    }

    public static void clientTick(World world, BlockPos pos, BlockState state, ObeliskBlockEntity blockEntity) {
        Random random = world.random;
        long time = world.getTime();
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        double baseY = pos.getY() + BEAM_BASE_Y;

        int arm = (int) (time & 1L);
        double height = random.nextDouble() * 20.0;
        double angle = time * 0.35 + arm * Math.PI + height * 0.6;
        double radius = 0.55 + random.nextDouble() * 0.35;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        world.addParticleClient(SPIRAL_DUST,
                cx + cos * radius, baseY + height, cz + sin * radius,
                -sin * 0.6, 0.8, cos * 0.6);

        if (random.nextInt(6) == 0) {
            double a = random.nextDouble() * MathHelper.TAU;
            world.addParticleClient(ParticleTypes.END_ROD,
                    cx + Math.cos(a) * 0.25, baseY + random.nextDouble() * 2.0, cz + Math.sin(a) * 0.25,
                    0.0, 0.35 + random.nextDouble() * 0.25, 0.0);
        }

        if (random.nextInt(5) == 0) {
            double a = random.nextDouble() * MathHelper.TAU;
            double r = 0.4 + random.nextDouble() * 0.3;
            world.addParticleClient(ParticleTypes.ELECTRIC_SPARK,
                    cx + Math.cos(a) * r, baseY + random.nextDouble() * 6.0, cz + Math.sin(a) * r,
                    Math.cos(a) * 0.05, 0.05, Math.sin(a) * 0.05);
        }

        if (random.nextInt(4) == 0) {
            double a = random.nextDouble() * MathHelper.TAU;
            double r = 0.8 + random.nextDouble() * 1.8;
            world.addParticleClient(MIST_DUST,
                    cx + Math.cos(a) * r, pos.getY() + 0.2 + random.nextDouble() * 0.6, cz + Math.sin(a) * r,
                    0.0, 0.0, 0.0);
        }
        if (random.nextInt(3) == 0) {
            double a = random.nextDouble() * MathHelper.TAU;
            double r = 0.6 + random.nextDouble() * 1.2;
            world.addParticleClient(ParticleTypes.REVERSE_PORTAL,
                    cx + Math.cos(a) * r, pos.getY() + 0.3, cz + Math.sin(a) * r,
                    0.0, 0.02, 0.0);
        }

        double vortexY = Math.min(pos.getY() + VORTEX_HEIGHT, world.getTopYInclusive() - 2.0);
        if (vortexY - pos.getY() > 6.0 && random.nextInt(3) == 0) {
            double a = random.nextDouble() * MathHelper.TAU;
            double r = 4.0 + random.nextDouble() * 11.0;
            double px = cx + Math.cos(a) * r;
            double pz = cz + Math.sin(a) * r;
            double py = vortexY - 1.5 - random.nextDouble() * 3.0;
            for (int i = 0; i < 4; i++) {
                world.addImportantParticleClient(PUFF_DUST,
                        px + random.nextGaussian() * 0.6, py + random.nextGaussian() * 0.4, pz + random.nextGaussian() * 0.6,
                        -Math.sin(a) * 1.5, -0.1, Math.cos(a) * 1.5);
            }
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, ObeliskBlockEntity blockEntity) {
         if (!world.isClient()) {
             if (state.get(ObeliskBlock.THIRD) == TripleBlockThird.UPPER) {
                 BlockPos curry = pos.up();

                 while (world.isInHeightLimit(curry.getY())) {
                     world.setBlockState(curry, Blocks.AIR.getDefaultState());
                     curry = curry.up();
                 }
             }
         }
    }
}
