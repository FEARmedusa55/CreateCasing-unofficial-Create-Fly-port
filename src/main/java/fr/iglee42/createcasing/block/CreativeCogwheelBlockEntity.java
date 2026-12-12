package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerKineticScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import fr.iglee42.createcasing.CCBlockEntities;
import fr.iglee42.createcasing.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class CreativeCogwheelBlockEntity extends GeneratingKineticBlockEntity {
    public ServerScrollValueBehaviour generatedSpeed;

    public CreativeCogwheelBlockEntity(BlockPos pos, BlockState state) {
        super(CCBlockEntities.CREATIVE_COGWHEEL, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        super.addBehaviours(behaviours);
        int max = CreativeMotorBlockEntity.MAX_SPEED;
        generatedSpeed = new ServerKineticScrollValueBehaviour(this);
        generatedSpeed.between(-max, max);
        generatedSpeed.setValue(CreativeMotorBlockEntity.DEFAULT_SPEED);
        generatedSpeed.withCallback(i -> updateGeneratedRotation());
        behaviours.add(generatedSpeed);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed()) {
            updateGeneratedRotation();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        return getBlockState().is(CCBlocks.CREATIVE_COGWHEEL) ? generatedSpeed.getValue() : 0;
    }
}
