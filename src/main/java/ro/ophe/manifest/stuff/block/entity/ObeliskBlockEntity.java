package ro.ophe.manifest.stuff.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.*;
import net.minecraft.util.math.BlockPos;
import ro.ophe.manifest.registry.ManifestStuff;

import java.util.List;

public class ObeliskBlockEntity extends BlockEntity implements BeamEmitter {
    List<BeamEmitter.BeamSegment> beamSegments = List.of(new BeamEmitter.BeamSegment(16711759));

    public ObeliskBlockEntity(BlockPos pos, BlockState state) {
        super(ManifestStuff.OBELISK_BLOCK_ENTITY_BLOCK_ENTITY_TYPE, pos, state);
    }

    public List<BeamEmitter.BeamSegment> getBeamSegments() {
        return this.beamSegments;
    }
}
