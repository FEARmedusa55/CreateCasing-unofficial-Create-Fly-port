package fr.iglee42.createcasing.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.impl.contraption.BlockMovementChecksImpl;
import fr.iglee42.createcasing.CCActors;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockMovementChecksImpl.class)
public class MovementChecksMixin {
    @WrapOperation(method = "isNotSupportiveFallback", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private static boolean createcasing$ours(BlockState state, Object block, Operation<Boolean> original) {
        return original.call(state, block) || CCActors.standsFor(state, block);
    }
}
