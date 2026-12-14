package fr.iglee42.createcasing.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.content.fluids.tank.BoilerData;
import fr.iglee42.createcasing.CCActors;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A boiler counts our steam engines and whistles. */
@Mixin(BoilerData.class)
public class BoilerDataMixin {
    @WrapOperation(method = {"evaluate", "checkPipeOrganAdvancement"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean createcasing$ours(BlockState state, Object block, Operation<Boolean> original) {
        return original.call(state, block) || CCActors.standsFor(state, block);
    }
}
