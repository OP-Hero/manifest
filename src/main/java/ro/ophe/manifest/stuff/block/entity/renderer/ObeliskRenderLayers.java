package ro.ophe.manifest.stuff.block.entity.renderer;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.util.Identifier;
import ro.ophe.manifest.Manifest;

@Environment(EnvType.CLIENT)
public class ObeliskRenderLayers {
    public static final Identifier SWIRL_TEXTURE = Identifier.ofVanilla("textures/entity/creeper/creeper_armor.png");
    public static final Identifier CLOUD_TEXTURE = Identifier.ofVanilla("textures/environment/clouds.png");

    private static final RenderPipeline BEAM_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
            .withLocation(Manifest.id("pipeline/obelisk_beam"))
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .build();

    private static final RenderPipeline SWIRL_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
            .withLocation(Manifest.id("pipeline/obelisk_swirl"))
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withBlend(BlendFunction.ADDITIVE)
            .withCull(false)
            .withDepthWrite(false)
            .build();

    private static final RenderPipeline RAYS_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
            .withLocation(Manifest.id("pipeline/obelisk_rays"))
            .withBlend(BlendFunction.LIGHTNING)
            .withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLES)
            .build();

    public static final RenderLayer OBELISK_BEAM = RenderLayer.of("manifest_obelisk_beam",
            RenderSetup.builder(BEAM_PIPELINE)
                    .texture("Sampler0", BeaconBlockEntityRenderer.BEAM_TEXTURE)
                    .translucent()
                    .build());

    public static final RenderLayer OBELISK_CLOUDS = RenderLayer.of("manifest_obelisk_clouds",
            RenderSetup.builder(BEAM_PIPELINE)
                    .texture("Sampler0", CLOUD_TEXTURE)
                    .translucent()
                    .build());

    public static final RenderLayer OBELISK_SWIRL = RenderLayer.of("manifest_obelisk_swirl",
            RenderSetup.builder(SWIRL_PIPELINE)
                    .texture("Sampler0", SWIRL_TEXTURE)
                    .translucent()
                    .build());

    public static final RenderLayer OBELISK_RAYS = RenderLayer.of("manifest_obelisk_rays",
            RenderSetup.builder(RAYS_PIPELINE)
                    .build());
}
