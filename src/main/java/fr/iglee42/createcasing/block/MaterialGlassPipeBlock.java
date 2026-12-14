package fr.iglee42.createcasing.block;

import com.zurrtum.create.AllItems;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement;
import com.zurrtum.create.content.fluids.pipes.EncasedPipeBlock;
import com.zurrtum.create.content.fluids.pipes.FluidPipeBlock;
import com.zurrtum.create.content.fluids.pipes.GlassFluidPipeBlock;
import fr.iglee42.createcasing.CCFluids;
import fr.iglee42.createcasing.Casing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.BlockHitResult;

/** A glass pipe that turns back into the pipe of its own material. */
public class MaterialGlassPipeBlock extends GlassFluidPipeBlock {
    private final CCFluids.Set set;

    public MaterialGlassPipeBlock(Properties properties, CCFluids.Set set) {
        super(properties);
        this.set = set;
    }

    @Override
    public BlockState toRegularPipe(LevelAccessor world, BlockPos pos, BlockState state) {
        Direction side = Direction.get(Direction.AxisDirection.POSITIVE, state.getValue(AXIS));
        return set.pipe.updateBlockState(set.pipe.defaultBlockState()
            .setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(side), true)
            .setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(side.getOpposite()), true), side, null, world, pos);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(AllItems.COPPER_CASING)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockState encased = set.encasedPipes.get(Casing.COPPER).defaultBlockState();
        for (Direction d : Iterate.directionsInAxis(getAxis(state))) {
            encased = encased.setValue(EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(d), true);
        }
        FluidTransportBehaviour.cacheFlows(level, pos);
        level.setBlockAndUpdate(pos, encased);
        FluidTransportBehaviour.loadFlows(level, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(set.pipe);
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, @Nullable BlockEntity be) {
        return ItemRequirement.of(set.pipe.defaultBlockState(), be);
    }
}
