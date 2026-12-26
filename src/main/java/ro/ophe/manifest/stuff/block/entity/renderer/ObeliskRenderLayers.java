package ro.ophe.manifest.stuff.block.entity.renderer;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.TextureTransform;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.joml.Matrix4f;
import ro.ophe.manifest.Manifest;

@Environment(EnvType.CLIENT)
public class ObeliskRenderLayers {
    public static final Identifier SWIRL_TEXTURE = Identifier.ofVanilla("textures/entity/creeper/creeper_armor.png");

    private static final RenderPipeline SWIRL_PIPELINE = RenderPipeline.builder(RenderPipelines.TRANSFORMS_PROJECTION_FOG_SNIPPET)
            .withLocation(Manifest.id("pipeline/obelisk_swirl"))
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withShaderDefine("APPLY_TEXTURE_MATRIX")
            .withSampler("Sampler0")
            .withBlend(BlendFunction.ADDITIVE)
            .withCull(false)
            .withDepthWrite(false)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .build();

    private static final TextureTransform SWIRL_SCROLL = new TextureTransform("manifest_obelisk_swirl", () -> {
        float ticks = (Util.getMeasuringTimeMs() % 500_000L) / 50.0F;
        float u = (ticks * 0.004F) % 1.0F;
        float v = (-ticks * 0.02F) % 1.0F;
        return new Matrix4f().translation(u, v, 0.0F);
    });

    public static final RenderLayer OBELISK_SWIRL = RenderLayer.of("manifest_obelisk_swirl",
            RenderSetup.builder(SWIRL_PIPELINE)
                    .texture("Sampler0", SWIRL_TEXTURE)
                    .textureTransform(SWIRL_SCROLL)
                    .useLightmap()
                    .useOverlay()
                    .translucent()
                    .build());
}
