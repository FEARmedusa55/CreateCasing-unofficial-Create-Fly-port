package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.RotationPropagator;
import com.zurrtum.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.foundation.block.IBE;
import fr.iglee42.createcasing.CCTransmissions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Consumer;

/** A clutch that lets go by itself when the network's speed or stress meets a condition. */
public class AutoClutchBlock extends AbstractEncasedShaftBlock implements IBE<AutoClutchBlockEntity> {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    /** Set by the client to open the settings screen. */
    public static Consumer<AutoClutchBlockEntity> screenOpener = be -> {
    };

    public AutoClutchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public Class<AutoClutchBlockEntity> getBlockEntityClass() {
        return AutoClutchBlockEntity.class;
    }

    @Override
    public BlockEntityType<AutoClutchBlockEntity> getBlockEntityType() {
        return CCTransmissions.AUTO_CLUTCH;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide()) {
            withBlockEntityDo(level, pos, be -> screenOpener.accept(be));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof KineticBlockEntity be) {
            RotationPropagator.handleAdded(level, pos, be);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return getBlockEntityOptional(level, pos).map(AutoClutchBlockEntity::getComparatorOutput).orElse(0);
    }
}
