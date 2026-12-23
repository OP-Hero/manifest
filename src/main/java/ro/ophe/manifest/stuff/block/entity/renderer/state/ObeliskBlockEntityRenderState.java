package ro.ophe.manifest.stuff.block.entity.renderer.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.TestInstanceBlockEntity;
import net.minecraft.client.render.block.entity.state.BeaconBlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.StructureBlockBlockEntityRenderState;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class ObeliskBlockEntityRenderState extends BlockEntityRenderState {
    public BeaconBlockEntityRenderState beaconState;
}
