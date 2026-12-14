package fr.iglee42.createcasing.block;

import com.zurrtum.create.AllAdvancements;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.content.fluids.FluidPropagator;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour;
import com.zurrtum.create.content.fluids.pipes.FluidPipeBlock;
import com.zurrtum.create.content.fluids.pipes.GlassFluidPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** A fluid pipe whose wrench window is the glass pipe of the same material. */
public class MaterialFluidPipeBlock extends FluidPipeBlock {
    private final Supplier<? extends GlassFluidPipeBlock> glass;

    public MaterialFluidPipeBlock(Properties properties, Supplier<? extends GlassFluidPipeBlock> glass) {
        super(properties);
        this.glass = glass;
    }

    /** Create's own method, but placing this material's glass pipe. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tryRemoveBracket(context)) {
            return InteractionResult.SUCCESS;
        }

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();

        Direction.Axis axis = FluidPropagator.getStraightPipeAxis(state);
        if (axis == null) {
            Vec3 clickLocation = context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
            double closest = Float.MAX_VALUE;
            Direction argClosest = Direction.UP;
            for (Direction direction : Iterate.directions) {
                if (clickedFace.getAxis() == direction.getAxis()) {
                    continue;
                }
                Vec3 centerOf = Vec3.atCenterOf(direction.getUnitVec3i());
                double distance = centerOf.distanceToSqr(clickLocation);
                if (distance < closest) {
                    closest = distance;
                    argClosest = direction;
                }
            }
            axis = argClosest.getAxis();
        }

        if (clickedFace.getAxis() == axis) {
            return InteractionResult.PASS;
        }
        if (!world.isClientSide()) {
            withBlockEntityDo(world, pos,
                pipe -> pipe.getBehaviour(FluidTransportBehaviour.TYPE).interfaces.values().stream()
                    .filter(c -> c != null && c.hasFlow()).findAny()
                    .ifPresent(_ -> AllAdvancements.GLASS_PIPE.trigger((ServerPlayer) context.getPlayer())));

            FluidTransportBehaviour.cacheFlows(world, pos);
            world.setBlockAndUpdate(pos, glass.get().defaultBlockState().setValue(GlassFluidPipeBlock.AXIS, axis)
                .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)));
            FluidTransportBehaviour.loadFlows(world, pos);
        }
        return InteractionResult.SUCCESS;
    }
}
