package ro.ophe.manifest.stuff.block.entity.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BeaconBlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.*;
import org.jspecify.annotations.Nullable;
import ro.ophe.manifest.stuff.block.entity.ObeliskBlockEntity;
import ro.ophe.manifest.stuff.block.entity.renderer.state.ObeliskBlockEntityRenderState;

@Environment(EnvType.CLIENT)
public class ObeliskBlockEntityRenderer implements BlockEntityRenderer<ObeliskBlockEntity, ObeliskBlockEntityRenderState> {
    private final BeaconBlockEntityRenderer<ObeliskBlockEntity> beaconBlockEntityRenderer = new BeaconBlockEntityRenderer<>();

    public ObeliskBlockEntityRenderState createRenderState() {
        return new ObeliskBlockEntityRenderState();
    }

    public void updateRenderState(
            ObeliskBlockEntity obeliskBlockEntity,
            ObeliskBlockEntityRenderState obeliskBlockEntityRenderState,
            float f,
            Vec3d vec3d,
            ModelCommandRenderer.@Nullable CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.updateRenderState(obeliskBlockEntity, obeliskBlockEntityRenderState, f, vec3d, crumblingOverlayCommand);
        obeliskBlockEntityRenderState.beaconState = new BeaconBlockEntityRenderState();
        BlockEntityRenderState.updateBlockEntityRenderState(obeliskBlockEntity, obeliskBlockEntityRenderState.beaconState, crumblingOverlayCommand);
        BeaconBlockEntityRenderer.updateBeaconRenderState(obeliskBlockEntity, obeliskBlockEntityRenderState.beaconState, f, vec3d);
    }

    public void render(
            ObeliskBlockEntityRenderState obeliskBlockEntityRenderState,
            MatrixStack matrixStack,
            OrderedRenderCommandQueue orderedRenderCommandQueue,
            CameraRenderState cameraRenderState
    ) {
        this.beaconBlockEntityRenderer.render(obeliskBlockEntityRenderState.beaconState, matrixStack, orderedRenderCommandQueue, cameraRenderState);
    }

    @Override
    public boolean rendersOutsideBoundingBox() {
        return this.beaconBlockEntityRenderer.rendersOutsideBoundingBox();
    }

    @Override
    public int getRenderDistance() {
        return 2147483647;
    }

    public boolean isInRenderDistance(ObeliskBlockEntity obeliskBlockEntity, Vec3d vec3d) {
        return true;
    }
}
