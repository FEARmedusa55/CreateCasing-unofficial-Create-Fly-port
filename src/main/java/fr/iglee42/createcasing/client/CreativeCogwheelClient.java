package fr.iglee42.createcasing.client;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.GeneratingKineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.KineticScrollValueBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import fr.iglee42.createcasing.block.CreativeCogwheelBlock;
import fr.iglee42.createcasing.block.CreativeCogwheelBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Speed setting, goggle text and sound of the creative cogwheel. */
public class CreativeCogwheelClient {
    static BlockEntityBehaviour<?> tooltip(CreativeCogwheelBlockEntity be) {
        return new GeneratingKineticTooltipBehaviour<>(be);
    }

    static BlockEntityBehaviour<?> audio(CreativeCogwheelBlockEntity be) {
        return new KineticAudioBehaviour<>(be);
    }

    static BlockEntityBehaviour<?> speed(CreativeCogwheelBlockEntity be) {
        return new KineticScrollValueBehaviour(
            CreateLang.translateDirect("kinetics.creative_motor.rotation_speed"), be, new ValueBox());
    }

    private static class ValueBox extends ValueBoxTransform.Sided {
        @Override
        protected Vec3 getSouthLocation() {
            return new Vec3(0.5, 0.5, 15.5 / 16);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.getValue(CreativeCogwheelBlock.AXIS) == direction.getAxis();
        }
    }
}
