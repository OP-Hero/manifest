package ro.ophe.manifest.stuff.block.entity.renderer.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;

@Environment(EnvType.CLIENT)
public class ObeliskBlockEntityRenderState extends BlockEntityRenderState {
    public boolean hasBeam;
    public float time;
    public int beamHeight;
    public float beamThickness;
}
