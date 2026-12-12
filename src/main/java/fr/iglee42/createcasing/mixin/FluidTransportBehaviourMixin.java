package fr.iglee42.createcasing.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour;
import com.zurrtum.create.content.fluids.pipes.EncasedPipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Pipes next to one of our encased pipes draw the same rim as next to Create's. */
@Mixin(FluidTransportBehaviour.class)
public class FluidTransportBehaviourMixin {
    @ModifyExpressionValue(method = "getRenderedRimAttachment", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean createcasing$encasedPipe(boolean original, @Local(ordinal = 1) BlockState facing) {
        return original || facing.getBlock() instanceof EncasedPipeBlock;
    }
}
