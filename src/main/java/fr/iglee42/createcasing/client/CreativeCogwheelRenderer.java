package fr.iglee42.createcasing.client;

import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import fr.iglee42.createcasing.block.CreativeCogwheelBlock;
import fr.iglee42.createcasing.block.CreativeCogwheelBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** Turns a cogwheel inside the still housing, when Flywheel is off. */
public class CreativeCogwheelRenderer
    extends KineticBlockEntityRenderer<CreativeCogwheelBlockEntity, KineticBlockEntityRenderer.KineticRenderState> {

    public CreativeCogwheelRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(CreativeCogwheelBlockEntity be, KineticRenderState state) {
        return CachedBuffers.partialFacingVertical(AllPartialModels.SHAFTLESS_COGWHEEL, be.getBlockState(),
            Direction.fromAxisAndDirection(be.getBlockState().getValue(CreativeCogwheelBlock.AXIS),
                Direction.AxisDirection.POSITIVE));
    }
}
