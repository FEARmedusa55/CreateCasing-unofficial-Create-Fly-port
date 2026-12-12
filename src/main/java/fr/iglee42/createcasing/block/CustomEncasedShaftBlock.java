package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.simpleRelays.ShaftBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** An encased shaft holding one of this mod's shafts rather than Create's. */
public class CustomEncasedShaftBlock extends EncasedShaftBlock {
    private final ShaftBlock shaft;
    public final String material;

    public CustomEncasedShaftBlock(Properties properties, Block casing, ShaftBlock shaft, String material) {
        super(properties, casing);
        this.shaft = shaft;
        this.material = material;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        if (context.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        context.getLevel().levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, context.getClickedPos(), getId(state));
        KineticBlockEntity.switchToBlockState(context.getLevel(), context.getClickedPos(),
            shaft.defaultBlockState().setValue(AXIS, state.getValue(AXIS)));
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, @Nullable BlockEntity be) {
        return ItemRequirement.of(shaft.defaultBlockState(), be);
    }
}
