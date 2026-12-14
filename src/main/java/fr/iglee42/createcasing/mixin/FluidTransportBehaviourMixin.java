package fr.iglee42.createcasing.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour;
import com.zurrtum.create.content.fluids.pipes.EncasedPipeBlock;
import fr.iglee42.createcasing.CCActors;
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

    /** A hose pulley of ours gets the same plain rim as Create's. */
    @ModifyExpressionValue(method = "getRenderedRimAttachment", at = @At(value = "INVOKE",
        target = "Lcom/zurrtum/create/content/fluids/FluidPropagator;hasFluidCapability(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private boolean createcasing$hosePulley(boolean original, @Local(ordinal = 1) BlockState facing) {
        return original && !CCActors.standsFor(facing, AllBlocks.HOSE_PULLEY);
    }
}
