package fr.iglee42.createcasing.block;

import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.contraption.transformable.TransformableBlock;
import com.zurrtum.create.content.contraptions.StructureTransform;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.content.kinetics.base.KineticBlock;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/** A gearbox with a shaft only on the faces one has been put into. */
public class ConfigurableGearboxBlock extends KineticBlock implements IBE<GearboxBlockEntity>, TransformableBlock {
    public ConfigurableGearboxBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values()) {
            state = state.setValue(face(d), false);
        }
        registerDefaultState(state);
    }

    public static BooleanProperty face(Direction direction) {
        return PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (Direction d : Direction.values()) {
            builder.add(face(d));
        }
        super.createBlockStateDefinition(builder);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction direction) {
        return state.getValue(face(direction));
    }

    /** The wrench takes a shaft out of the clicked face; on an empty face it picks the gearbox up. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return takeShaft(state, context, context.getClickedFace());
    }

    /** Sneaking does the same to the face on the far side. */
    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return takeShaft(state, context, context.getClickedFace().getOpposite());
    }

    private InteractionResult takeShaft(BlockState state, UseOnContext context, Direction direction) {
        if (!state.getValue(face(direction))) {
            return super.onSneakWrenched(state, context);
        }
        Level level = context.getLevel();
        if (!level.isClientSide()) {
            Player player = context.getPlayer();
            if (player != null && !player.isCreative()) {
                player.addItem(new ItemStack(AllBlocks.SHAFT));
            }
            KineticBlockEntity.switchToBlockState(level, context.getClickedPos(), state.setValue(face(direction), false));
            IWrenchable.playRotateSound(level, context.getClickedPos());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        Direction direction = player.isShiftKeyDown() ? hit.getDirection().getOpposite() : hit.getDirection();
        if (!stack.is(AllBlocks.SHAFT.asItem()) || state.getValue(face(direction))) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            KineticBlockEntity.switchToBlockState(level, pos, state.setValue(face(direction), true));
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
        return super.areStatesKineticallyEquivalent(oldState, newState) && oldState == newState;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = new ArrayList<>(super.getDrops(state, builder));
        int shafts = (int) java.util.Arrays.stream(Direction.values()).filter(d -> state.getValue(face(d))).count();
        if (shafts > 0) {
            drops.add(new ItemStack(AllBlocks.SHAFT, shafts));
        }
        return drops;
    }

    private static BlockState turn(BlockState state, UnaryOperator<Direction> turn) {
        BlockState turned = state;
        for (Direction d : Direction.values()) {
            turned = turned.setValue(face(turn.apply(d)), state.getValue(face(d)));
        }
        return turned;
    }

    @Override
    public BlockState transform(BlockState state, StructureTransform transform) {
        return turn(state, d -> transform.rotateFacing(transform.mirrorFacing(d)));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return turn(state, rotation::rotate);
    }

    @Override
    public Class<GearboxBlockEntity> getBlockEntityClass() {
        return GearboxBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GearboxBlockEntity> getBlockEntityType() {
        return AllBlockEntityTypes.GEARBOX;
    }
}
