package fr.iglee42.createcasing.client;

import com.zurrtum.create.client.foundation.render.AllInstanceTypes;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.content.kinetics.base.RotatingInstance;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.zurrtum.create.client.content.kinetics.simpleRelays.BracketedKineticBlockEntityVisual.CogVisual;
import com.zurrtum.create.client.flywheel.api.instance.Instance;
import com.zurrtum.create.client.flywheel.api.visual.BlockEntityVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.model.Models;
import com.zurrtum.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class CCVisuals {
    /** The visual of one of this mod's shafts or cogwheels, or null for any other block. */
    public static @Nullable BlockEntityVisual<BracketedKineticBlockEntity> relay(VisualizationContext context,
                                                                                BracketedKineticBlockEntity be,
                                                                                float partialTick) {
        BlockState state = be.getBlockState();
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        String material = CCRelays.material(state.getBlock());
        if (material == null) {
            return null;
        }
        if (path.endsWith("_large_cogwheel")) {
            return new LargeCog(context, be, partialTick, material);
        }
        if (path.endsWith("_cogwheel")) {
            return new CogVisual(context, be, partialTick, Models.chunkPartial(CCParts.COGWHEEL.get(material)));
        }
        return new SingleAxisRotatingVisual<>(context, be, partialTick,
            Models.chunkPartial(CCParts.SHAFT.get(material)));
    }

    /** Create's large cogwheel visual with the teeth of the given material. */
    private static class LargeCog extends CogVisual {
        private final RotatingInstance shaft;

        LargeCog(VisualizationContext context, BracketedKineticBlockEntity be, float partialTick, String material) {
            super(context, be, partialTick, Models.chunkPartial(CCParts.SHAFTLESS_LARGE_COGWHEEL.get(material)));
            Direction.Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
            shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING,
                Models.chunkPartial(AllPartialModels.COGWHEEL_SHAFT)).createInstance();
            shaft.rotateToFace(axis).setup(be)
                .setRotationOffset(BracketedKineticBlockEntityRenderer.getShaftAngleOffset(axis, pos))
                .setPosition(getVisualPosition()).setChanged();
        }

        @Override
        public void update(float partialTick) {
            super.update(partialTick);
            shaft.setup(blockEntity)
                .setRotationOffset(BracketedKineticBlockEntityRenderer.getShaftAngleOffset(rotationAxis(), pos))
                .setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            super.updateLight(partialTick);
            relight(shaft);
        }

        @Override
        protected void _delete() {
            super._delete();
            shaft.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            super.collectCrumblingInstances(consumer);
            consumer.accept(shaft);
        }
    }
}
