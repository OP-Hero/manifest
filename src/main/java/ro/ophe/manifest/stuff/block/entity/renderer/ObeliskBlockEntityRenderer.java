package ro.ophe.manifest.stuff.block.entity.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;
import ro.ophe.manifest.enums.TripleBlockThird;
import ro.ophe.manifest.stuff.block.ObeliskBlock;
import ro.ophe.manifest.stuff.block.entity.ObeliskBlockEntity;
import ro.ophe.manifest.stuff.block.entity.renderer.state.ObeliskBlockEntityRenderState;

@Environment(EnvType.CLIENT)
public class ObeliskBlockEntityRenderer implements BlockEntityRenderer<ObeliskBlockEntity, ObeliskBlockEntityRenderState> {
    private static final Identifier CLOUD_TEXTURE = Identifier.ofVanilla("textures/environment/clouds.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float TAU = MathHelper.TAU;

    private static final int CORE_COLOR = 0xE6FFE6F4;
    private static final int BEAM_COLOR = 0xB4FF2E9A;
    private static final int SHELL_COLOR = 0xFFB0103A;
    private static final int RIBBON_COLOR = 0xFFFF4FB8;
    private static final int SPLASH_COLOR = 0xFFFF5AB4;
    private static final int VORTEX_BACK_COLOR = 0xA0200830;
    private static final int VORTEX_EYE_COLOR = 0xE00A0210;
    private static final int[] CLOUD_COLORS = {0xD05A1470, 0xA0B01E78, 0x70FF2A55};
    private static final float[] CLOUD_SPIN = {0.0035F, -0.0055F, 0.008F};

    private static final float CORE_RADIUS = 0.12F;
    private static final float BEAM_RADIUS = 0.28F;
    private static final float SHELL_RADIUS = 0.48F;
    private static final float FUNNEL_LENGTH = 7.0F;
    private static final int FUNNEL_STEPS = 8;

    private static final int RIBBON_COUNT = 3;
    private static final float RIBBON_MAX_HEIGHT = 72.0F;
    private static final float RIBBON_STEP = 0.5F;

    private static final float VORTEX_RADIUS = 18.0F;
    private static final float VORTEX_DIP = 4.0F;
    private static final int VORTEX_RINGS = 24;
    private static final int VORTEX_SEGMENTS = 36;

    private static final float SPLASH_RADIUS = 9.0F;
    private static final int SPLASH_RINGS = 6;
    private static final int SPLASH_SEGMENTS = 32;

    public ObeliskBlockEntityRenderState createRenderState() {
        return new ObeliskBlockEntityRenderState();
    }

    public void updateRenderState(
            ObeliskBlockEntity obelisk,
            ObeliskBlockEntityRenderState state,
            float tickDelta,
            Vec3d cameraPos,
            ModelCommandRenderer.@Nullable CrumblingOverlayCommand crumblingOverlay
    ) {
        BlockEntityRenderer.super.updateRenderState(obelisk, state, tickDelta, cameraPos, crumblingOverlay);
        state.hasBeam = obelisk.getCachedState().get(ObeliskBlock.THIRD) == TripleBlockThird.UPPER;
        World world = obelisk.getWorld();
        long worldTime = world != null ? world.getTime() : 0L;
        state.time = Math.floorMod(worldTime, 72000L) + tickDelta;
        state.beamHeight = world != null
                ? Math.max(1, world.getTopYInclusive() + 1 - obelisk.getPos().getY())
                : BeaconBlockEntityRenderer.MAX_BEAM_HEIGHT;
    }

    public void render(
            ObeliskBlockEntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState
    ) {
        if (!state.hasBeam) {
            return;
        }

        final float t = state.time;
        final int height = state.beamHeight;
        final float pulse = 1.0F + 0.12F * MathHelper.sin(t * 0.25F) + 0.05F * MathHelper.sin(t * 1.3F);

        final float vortexY = Math.min(ObeliskBlockEntity.VORTEX_HEIGHT, height - 2.0F);
        final boolean vortex = vortexY > 6.0F;
        final float beamTop = vortex ? vortexY - VORTEX_DIP + 0.5F : height;
        final float funnelStart = vortex ? Math.max(0.0F, beamTop - FUNNEL_LENGTH) : beamTop;
        final float[] rings = rings(beamTop, funnelStart);

        matrices.push();
        matrices.translate(0.5, 0.0, 0.5);

        final float beamRadius = BEAM_RADIUS * pulse;
        final float coreRadius = CORE_RADIUS * pulse;
        final float beamV0 = -MathHelper.fractionalPart(t * 0.06F);
        final float coreV0 = -MathHelper.fractionalPart(t * 0.1F);
        final float beamRot = t * 0.05F;
        queue.submitCustom(matrices, RenderLayers.beaconBeam(BeaconBlockEntityRenderer.BEAM_TEXTURE, true), (entry, vc) -> {
            tube(entry, vc, 8, rings, funnelStart, beamTop, beamRadius, 5.0F, BEAM_COLOR, beamV0, 0.35F, beamRot, true);
            tube(entry, vc, 6, rings, funnelStart, beamTop, coreRadius, 3.0F, CORE_COLOR, coreV0, 0.5F, -beamRot, true);
            tube(entry, vc, 6, rings, funnelStart, beamTop, coreRadius, 3.0F, CORE_COLOR, coreV0, 0.5F, -beamRot, false);
            tube(entry, vc, 8, rings, funnelStart, beamTop, beamRadius, 5.0F, BEAM_COLOR, beamV0, 0.35F, beamRot, false);
        });

        queue.getBatchingQueue(1).submitCustom(matrices, RenderLayers.dragonRaysDepth(),
                (entry, vc) -> depthTube(entry, vc, 8, beamRadius, 0.0F, funnelStart, beamRot));

        final float shellRadius = SHELL_RADIUS * (1.0F + 0.06F * MathHelper.sin(t * 0.4F + 1.0F));
        queue.submitCustom(matrices, ObeliskRenderLayers.OBELISK_SWIRL,
                (entry, vc) -> tube(entry, vc, 12, rings, funnelStart, beamTop, shellRadius, 4.0F, SHELL_COLOR, 0.0F, 0.25F, -t * 0.02F, false));

        final float baseY = ObeliskBlockEntity.BEAM_BASE_Y;
        final float ribbonHeight = Math.min(beamTop - baseY, RIBBON_MAX_HEIGHT);
        queue.submitCustom(matrices, RenderLayers.dragonRays(), (entry, vc) -> {
            for (int i = 0; i < RIBBON_COUNT; i++) {
                ribbon(entry, vc, t, i, baseY, ribbonHeight);
            }

            if (vortex) {
                splash(entry, vc, beamTop - 0.4F, SPLASH_RADIUS * (0.9F + 0.1F * pulse), pulse);
            }
        });

        if (vortex) {
            queue.submitCustom(matrices, RenderLayers.beaconBeam(BeaconBlockEntityRenderer.BEAM_TEXTURE, true), (entry, vc) -> {
                vortexDisk(entry, vc, vortexY + 1.2F, VORTEX_RADIUS * 1.1F, VORTEX_BACK_COLOR, 0.0F, 0.0F, 0.0F, false);
                vortexDisk(entry, vc, vortexY - VORTEX_DIP + 1.0F, 3.0F, VORTEX_EYE_COLOR, 0.0F, 0.0F, 0.0F, true);
            });
            queue.submitCustom(matrices, RenderLayers.beaconBeam(CLOUD_TEXTURE, true), (entry, vc) -> {
                for (int i = 0; i < CLOUD_COLORS.length; i++) {
                    float layerY = vortexY + 0.6F - i * 0.6F;
                    float radius = VORTEX_RADIUS * (1.0F - i * 0.12F);
                    float spin = t * CLOUD_SPIN[i];
                    float drift = -t * 0.0015F * (i + 1);
                    vortexDisk(entry, vc, layerY, radius, CLOUD_COLORS[i], spin, drift, 1.4F + i * 0.5F, false);
                }
            });
        }

        matrices.pop();
    }

    private static void ribbon(MatrixStack.Entry entry, VertexConsumer vc, float t, int index, float baseY, float length) {
        float phase = index * TAU / RIBBON_COUNT;
        float spin = t * (0.12F + 0.035F * index) * (index % 2 == 0 ? 1.0F : -1.0F);
        float flicker = 0.75F + 0.25F * MathHelper.sin(t * 0.9F + index * 2.1F);
        float bandHeight = 0.35F + 0.1F * index;

        float prevAngle = 0, prevRadius = 0, prevY = 0;
        int prevAlpha = 0;
        for (float d = 0.0F; d <= length; d += RIBBON_STEP) {
            float progress = d / length;
            float y = baseY + d;
            float angle = phase + spin + d * (0.9F - 0.5F * progress);
            float radius = 0.38F + 0.12F * MathHelper.sin(d * 0.45F - t * 0.3F + phase) + 0.15F * progress
                    + 2.5F * progress * progress * progress;
            float fade = Math.min(d, 1.0F) * (1.0F - progress) * (1.0F - progress);
            int alpha = (int) (200 * fade * flicker);

            if (d > 0.0F) {
                int c0 = withAlpha(RIBBON_COLOR, prevAlpha);
                int c1 = withAlpha(RIBBON_COLOR, alpha);
                float x0 = MathHelper.cos(prevAngle) * prevRadius, z0 = MathHelper.sin(prevAngle) * prevRadius;
                float x1 = MathHelper.cos(angle) * radius, z1 = MathHelper.sin(angle) * radius;
                doubleSidedQuad(entry, vc,
                        x0, prevY, z0, c0,
                        x1, y, z1, c1,
                        x1, y + bandHeight, z1, withAlpha(RIBBON_COLOR, alpha / 4),
                        x0, prevY + bandHeight, z0, withAlpha(RIBBON_COLOR, prevAlpha / 4));
            }
            prevAngle = angle;
            prevRadius = radius;
            prevY = y;
            prevAlpha = alpha;
        }
    }

    private static void vortexDisk(MatrixStack.Entry entry, VertexConsumer vc, float y, float radius, int color,
                                   float spin, float drift, float twist, boolean solidCentre) {
        int baseAlpha = color >>> 24;
        for (int ring = 0; ring < VORTEX_RINGS; ring++) {
            float f0 = (float) ring / VORTEX_RINGS;
            float f1 = (float) (ring + 1) / VORTEX_RINGS;
            float r0 = f0 * radius, r1 = f1 * radius;
            float y0 = y - VORTEX_DIP * (1.0F - f0) * (1.0F - f0);
            float y1 = y - VORTEX_DIP * (1.0F - f1) * (1.0F - f1);
            int c0 = withAlpha(color, (int) (baseAlpha * diskFade(f0, solidCentre)));
            int c1 = withAlpha(color, (int) (baseAlpha * diskFade(f1, solidCentre)));
            float v0 = f0 * 0.35F + drift, v1 = f1 * 0.35F + drift;

            for (int seg = 0; seg < VORTEX_SEGMENTS; seg++) {
                float s0 = (float) seg / VORTEX_SEGMENTS, s1 = (float) (seg + 1) / VORTEX_SEGMENTS;
                float a0 = s0 * TAU, a1 = s1 * TAU;
                float cos0 = MathHelper.cos(a0), sin0 = MathHelper.sin(a0);
                float cos1 = MathHelper.cos(a1), sin1 = MathHelper.sin(a1);
                float u00 = s0 + spin + f0 * twist, u10 = s1 + spin + f0 * twist;
                float u01 = s0 + spin + f1 * twist, u11 = s1 + spin + f1 * twist;

                diskVertex(entry, vc, cos0 * r0, y0, sin0 * r0, c0, u00, v0, 1.0F);
                diskVertex(entry, vc, cos0 * r1, y1, sin0 * r1, c1, u01, v1, 1.0F);
                diskVertex(entry, vc, cos1 * r1, y1, sin1 * r1, c1, u11, v1, 1.0F);
                diskVertex(entry, vc, cos1 * r0, y0, sin1 * r0, c0, u10, v0, 1.0F);

                diskVertex(entry, vc, cos1 * r0, y0, sin1 * r0, c0, u10, v0, -1.0F);
                diskVertex(entry, vc, cos1 * r1, y1, sin1 * r1, c1, u11, v1, -1.0F);
                diskVertex(entry, vc, cos0 * r1, y1, sin0 * r1, c1, u01, v1, -1.0F);
                diskVertex(entry, vc, cos0 * r0, y0, sin0 * r0, c0, u00, v0, -1.0F);
            }
        }
    }

    private static float diskFade(float f, boolean solidCentre) {
        float rim = MathHelper.clamp((1.0F - f) / 0.35F, 0.0F, 1.0F);
        float centre = solidCentre ? 1.0F : MathHelper.clamp((f - 0.08F) / 0.2F, 0.0F, 1.0F);
        return rim * rim * centre;
    }

    private static void diskVertex(MatrixStack.Entry entry, VertexConsumer vc, float x, float y, float z,
                                   int color, float u, float v, float ny) {
        vc.vertex(entry, x, y, z)
                .color(color)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(FULL_BRIGHT)
                .normal(entry, 0.0F, ny, 0.0F);
    }

    private static float[] rings(float top, float funnelStart) {
        if (funnelStart >= top) {
            return new float[] {0.0F, top};
        }

        float[] ys = new float[FUNNEL_STEPS + 2];
        ys[0] = 0.0F;
        for (int i = 0; i <= FUNNEL_STEPS; i++) {
            ys[i + 1] = funnelStart + (top - funnelStart) * i / FUNNEL_STEPS;
        }

        return ys;
    }

    private static void tube(MatrixStack.Entry entry, VertexConsumer vc, int sides, float[] rings, float funnelStart, float top,
                             float radius, float widen, int color, float v0, float vScale, float rotation, boolean inward) {
        for (int ring = 0; ring < rings.length - 1; ring++) {
            float yA = rings[inward ? ring : ring + 1];
            float yB = rings[inward ? ring + 1 : ring];
            float sA = funnel(yA, funnelStart, top);
            float sB = funnel(yB, funnelStart, top);
            float rA = radius * (1.0F + widen * sA * sA);
            float rB = radius * (1.0F + widen * sB * sB);
            int cA = fade(color, sA);
            int cB = fade(color, sB);
            float vA = v0 + (top - yA) * vScale;
            float vB = v0 + (top - yB) * vScale;

            for (int i = 0; i < sides; i++) {
                float a0 = rotation + i * TAU / sides;
                float a1 = rotation + (i + 1) * TAU / sides;
                float cos0 = MathHelper.cos(a0), sin0 = MathHelper.sin(a0);
                float cos1 = MathHelper.cos(a1), sin1 = MathHelper.sin(a1);
                float mid = (a0 + a1) * 0.5F;
                float nx = inward ? -MathHelper.cos(mid) : MathHelper.cos(mid);
                float nz = inward ? -MathHelper.sin(mid) : MathHelper.sin(mid);
                float u0 = (float) i / sides * 2.0F, u1 = (float) (i + 1) / sides * 2.0F;

                texturedVertex(entry, vc, cos0 * rA, yA, sin0 * rA, cA, u0, vA, nx, nz);
                texturedVertex(entry, vc, cos0 * rB, yB, sin0 * rB, cB, u0, vB, nx, nz);
                texturedVertex(entry, vc, cos1 * rB, yB, sin1 * rB, cB, u1, vB, nx, nz);
                texturedVertex(entry, vc, cos1 * rA, yA, sin1 * rA, cA, u1, vA, nx, nz);
            }
        }
    }

    private static float funnel(float y, float funnelStart, float top) {
        if (top <= funnelStart) {
            return 0.0F;
        }

        return MathHelper.clamp((y - funnelStart) / (top - funnelStart), 0.0F, 1.0F);
    }

    private static int fade(int argb, float s) {
        float k = (float) Math.pow(1.0F - s, 1.5);
        int a = (int) ((argb >>> 24) * k);
        int r = (int) (((argb >> 16) & 0xFF) * k);
        int g = (int) (((argb >> 8) & 0xFF) * k);
        int b = (int) ((argb & 0xFF) * k);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static void splash(MatrixStack.Entry entry, VertexConsumer vc, float y, float radius, float pulse) {
        for (int ring = 0; ring < SPLASH_RINGS; ring++) {
            float f0 = (float) ring / SPLASH_RINGS;
            float f1 = (float) (ring + 1) / SPLASH_RINGS;
            int c0 = withAlpha(SPLASH_COLOR, (int) (210 * pulse * (1.0F - f0) * (1.0F - f0)));
            int c1 = withAlpha(SPLASH_COLOR, (int) (210 * pulse * (1.0F - f1) * (1.0F - f1)));
            float y0 = y + VORTEX_DIP * (1.0F - (1.0F - f0) * (1.0F - f0)) * 0.9F;
            float y1 = y + VORTEX_DIP * (1.0F - (1.0F - f1) * (1.0F - f1)) * 0.9F;
            float r0 = f0 * radius;
            float r1 = f1 * radius;

            for (int seg = 0; seg < SPLASH_SEGMENTS; seg++) {
                float a0 = seg * TAU / SPLASH_SEGMENTS;
                float a1 = (seg + 1) * TAU / SPLASH_SEGMENTS;
                float cos0 = MathHelper.cos(a0), sin0 = MathHelper.sin(a0);
                float cos1 = MathHelper.cos(a1), sin1 = MathHelper.sin(a1);
                doubleSidedQuad(entry, vc,
                        cos0 * r0, y0, sin0 * r0, c0,
                        cos0 * r1, y1, sin0 * r1, c1,
                        cos1 * r1, y1, sin1 * r1, c1,
                        cos1 * r0, y0, sin1 * r0, c0);
            }
        }
    }

    private static void depthTube(MatrixStack.Entry entry, VertexConsumer vc, int sides, float radius, float y0, float y1, float rotation) {
        for (int i = 0; i < sides; i++) {
            float a0 = rotation + i * TAU / sides;
            float a1 = rotation + (i + 1) * TAU / sides;
            float x0 = MathHelper.cos(a0) * radius, z0 = MathHelper.sin(a0) * radius;
            float x1 = MathHelper.cos(a1) * radius, z1 = MathHelper.sin(a1) * radius;

            vc.vertex(entry, x0, y1, z0);
            vc.vertex(entry, x0, y0, z0);
            vc.vertex(entry, x1, y0, z1);
            vc.vertex(entry, x0, y1, z0);
            vc.vertex(entry, x1, y0, z1);
            vc.vertex(entry, x1, y1, z1);

            vc.vertex(entry, x1, y0, z1);
            vc.vertex(entry, x0, y0, z0);
            vc.vertex(entry, x0, y1, z0);
            vc.vertex(entry, x1, y1, z1);
            vc.vertex(entry, x1, y0, z1);
            vc.vertex(entry, x0, y1, z0);
        }
    }

    private static void texturedVertex(MatrixStack.Entry entry, VertexConsumer vc, float x, float y, float z,
                                       int color, float u, float v, float nx, float nz) {
        vc.vertex(entry, x, y, z)
                .color(color)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(FULL_BRIGHT)
                .normal(entry, nx, 0.0F, nz);
    }

    private static void doubleSidedQuad(MatrixStack.Entry entry, VertexConsumer vc,
                                        float x0, float y0, float z0, int c0,
                                        float x1, float y1, float z1, int c1,
                                        float x2, float y2, float z2, int c2,
                                        float x3, float y3, float z3, int c3) {
        vc.vertex(entry, x0, y0, z0).color(c0);
        vc.vertex(entry, x1, y1, z1).color(c1);
        vc.vertex(entry, x2, y2, z2).color(c2);
        vc.vertex(entry, x0, y0, z0).color(c0);
        vc.vertex(entry, x2, y2, z2).color(c2);
        vc.vertex(entry, x3, y3, z3).color(c3);

        vc.vertex(entry, x2, y2, z2).color(c2);
        vc.vertex(entry, x1, y1, z1).color(c1);
        vc.vertex(entry, x0, y0, z0).color(c0);
        vc.vertex(entry, x3, y3, z3).color(c3);
        vc.vertex(entry, x2, y2, z2).color(c2);
        vc.vertex(entry, x0, y0, z0).color(c0);
    }

    private static int withAlpha(int argb, int alpha) {
        return (MathHelper.clamp(alpha, 0, 255) << 24) | (argb & 0x00FFFFFF);
    }

    @Override
    public boolean rendersOutsideBoundingBox() {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return Integer.MAX_VALUE;
    }

    public boolean isInRenderDistance(ObeliskBlockEntity obeliskBlockEntity, Vec3d vec3d) {
        return true;
    }
}
