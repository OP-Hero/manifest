package ro.ophe.manifest.stuff.block.entity.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.BatchingRenderCommandQueue;
import net.minecraft.client.render.command.CustomCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.chunk.ChunkStatus;
import org.jspecify.annotations.Nullable;
import ro.ophe.manifest.registry.ManifestBlocks;
import ro.ophe.manifest.registry.ManifestStuff;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class ObeliskBeamQueue {
    public static final OrderedRenderCommandQueueImpl QUEUE = new OrderedRenderCommandQueueImpl();
    public static final OrderedRenderCommandQueueImpl DEPTH_QUEUE = new OrderedRenderCommandQueueImpl();
    public static final Set<BlockPos> RENDERED = new HashSet<>();

    private static final double MAX_DISTANCE = 4096.0;
    private static final CustomCommandRenderer COMMAND_RENDERER = new CustomCommandRenderer();
    private static Framebuffer solidDepth;
    private static Framebuffer sceneDepth;

    public static void submitDistantBeams() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world != null) {
            Vec3d cameraPos = client.gameRenderer.getCamera().getCameraPos();
            float time = ObeliskBlockEntityRenderer.beamTime(world.getTime(), client.getRenderTickCounter().getTickProgress(false));
            for (BlockPos pos : world.getAttachedOrElse(ManifestStuff.OBELISKS, List.of())) {
                boolean loaded = world.getChunkManager().getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, false) != null;
                if (RENDERED.contains(pos) || loaded && !world.getBlockState(pos).isOf(ManifestBlocks.OBELISK)) {
                    continue;
                }

                Vec3d offset = Vec3d.of(pos).subtract(cameraPos);
                float scale = (float) Math.min(1.0, MAX_DISTANCE / offset.length());

                MatrixStack matrices = new MatrixStack();
                matrices.scale(scale, scale, scale);
                matrices.translate(offset.x, offset.y, offset.z);

                int height = ObeliskBlockEntityRenderer.beamHeight(pos);
                float thickness = ObeliskBlockEntityRenderer.beamThickness(offset);
                ObeliskBlockEntityRenderer.renderBeam(time, height, thickness, matrices);
            }
        }

        RENDERED.clear();
    }

    public static void saveSolidDepth() {
        if (hasCommands()) {
            solidDepth = copyDepth(solidDepth);
        }
    }

    public static void renderBeforeClouds() {
        if (!hasCommands() || solidDepth == null || isAboveClouds()) {
            return;
        }

        Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
        sceneDepth = copyDepth(sceneDepth);

        main.copyDepthFrom(solidDepth);
        draw(QUEUE);

        main.copyDepthFrom(sceneDepth);
        draw(DEPTH_QUEUE);
    }

    public static void renderAfterClouds() {
        if (!hasCommands()) {
            return;
        }

        draw(QUEUE);
        DEPTH_QUEUE.clear();
        DEPTH_QUEUE.onNextFrame();
    }

    private static void draw(OrderedRenderCommandQueueImpl commands) {
        VertexConsumerProvider.Immediate vertexConsumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        for (BatchingRenderCommandQueue queue : commands.getBatchingQueues().values()) {
            COMMAND_RENDERER.render(queue, vertexConsumers);
            vertexConsumers.draw();
        }

        commands.clear();
        commands.onNextFrame();
    }

    private static Framebuffer copyDepth(@Nullable Framebuffer target) {
        Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
        if (target == null) {
            target = new SimpleFramebuffer("manifest_obelisk_depth", main.textureWidth, main.textureHeight, true);
        } else if (target.textureWidth != main.textureWidth || target.textureHeight != main.textureHeight) {
            target.resize(main.textureWidth, main.textureHeight);
        }

        target.copyDepthFrom(main);
        return target;
    }

    private static boolean isAboveClouds() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.getCloudRenderMode().getValue() == CloudRenderMode.OFF) {
            return false;
        }

        Camera camera = client.gameRenderer.getCamera();
        float tickDelta = client.getRenderTickCounter().getTickProgress(false);
        return camera.getCameraPos().y > camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.CLOUD_HEIGHT_VISUAL, tickDelta);
    }

    private static boolean hasCommands() {
        return QUEUE.getBatchingQueues().values().stream().anyMatch(BatchingRenderCommandQueue::hasCommands);
    }
}
