package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.base.IRotate;
import com.zurrtum.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.ICogWheel;
import com.zurrtum.create.foundation.block.IBE;
import fr.iglee42.createcasing.CCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

public class CreativeCogwheelBlock extends RotatedPillarKineticBlock
    implements IBE<CreativeCogwheelBlockEntity>, ICogWheel {

    public CreativeCogwheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState placedOn = context.getLevel()
            .getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
        BlockState state = super.getStateForPlacement(context);
        if (ICogWheel.isSmallCog(placedOn)) {
            state = state.setValue(AXIS, ((IRotate) placedOn.getBlock()).getRotationAxis(placedOn));
        }
        return state;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public boolean isDedicatedCogWheel() {
        return true;
    }

    @Override
    public boolean isSmallCog() {
        return true;
    }

    @Override
    public Class<CreativeCogwheelBlockEntity> getBlockEntityClass() {
        return CreativeCogwheelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CreativeCogwheelBlockEntity> getBlockEntityType() {
        return CCBlockEntities.CREATIVE_COGWHEEL;
    }
}
