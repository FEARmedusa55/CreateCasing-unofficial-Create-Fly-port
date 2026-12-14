package fr.iglee42.createcasing.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityVisual;
import com.zurrtum.create.client.content.kinetics.gearbox.GearboxRenderer;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.gearbox.GearboxBlockEntity;
import fr.iglee42.createcasing.block.ConfigurableGearboxBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Added to Create's gearbox render state: the shafts of a configurable gearbox. */
public interface CCGearboxShafts {
    record Shaft(SuperByteBufferRenderState model, Direction.Axis axis, float angle) {
        public void submit(PoseStack matrices, SubmitNodeCollector queue) {
            matrices.pushPose();
            matrices.rotateCentered(axis, Mth.DEG_TO_RAD * angle);
            model.submit(matrices, queue);
            matrices.popPose();
        }
    }

    List<Shaft> createcasing$shafts();

    boolean createcasing$configurable();

    void createcasing$setConfigurable(boolean configurable);

    /** A shaft's speed, turned the way a gearbox passes it on from the face it is driven from. */
    static float speed(GearboxBlockEntity be, Direction direction) {
        float speed = be.getSpeed();
        if (speed != 0 && be.source != null) {
            BlockPos offset = be.source.subtract(be.getBlockPos());
            Direction source = Direction.getApproximateNearest(offset.getX(), offset.getY(), offset.getZ());
            if (source.getAxis() == direction.getAxis()) {
                speed *= source == direction ? 1 : -1;
            } else if (source.getAxisDirection() == direction.getAxisDirection()) {
                speed *= -1;
            }
        }
        return speed;
    }

    static void extract(GearboxBlockEntity be, GearboxRenderer.GearboxRenderState state,
                        @Nullable CrumblingOverlay crumbling) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumbling);
        var lighting = SmartBlockEntityRenderer.getCardinalLighting(level);
        BlockState block = be.getBlockState();
        for (Direction direction : Direction.values()) {
            if (!block.getValue(ConfigurableGearboxBlock.face(direction))) {
                continue;
            }
            Direction.Axis axis = direction.getAxis();
            float angle = (level.getGameTime() * speed(be, direction) * 3f / 10) % 360
                + KineticBlockEntityVisual.rotationOffset(block, axis, be.getBlockPos());
            var model = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, block, direction)
                .cardinalLighting(lighting).light(state.lightCoords).extractRenderState();
            ((CCGearboxShafts) state).createcasing$shafts().add(new Shaft(model, axis, angle));
        }
    }
}
