package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** An encased cogwheel holding one of this mod's cogwheels rather than Create's. */
public class CustomEncasedCogwheelBlock extends EncasedCogwheelBlock {
    private final CogWheelBlock cogwheel;
    public final String material;

    public CustomEncasedCogwheelBlock(Properties properties, boolean large, Block casing, CogWheelBlock cogwheel,
                                      String material) {
        super(properties, large, casing);
        this.cogwheel = cogwheel;
        this.material = material;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        if (context.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        context.getLevel().levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, context.getClickedPos(), getId(state));
        KineticBlockEntity.switchToBlockState(context.getLevel(), context.getClickedPos(),
            cogwheel.defaultBlockState().setValue(AXIS, state.getValue(AXIS)));
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, @Nullable BlockEntity be) {
        return ItemRequirement.of(cogwheel.defaultBlockState(), be);
    }
}
