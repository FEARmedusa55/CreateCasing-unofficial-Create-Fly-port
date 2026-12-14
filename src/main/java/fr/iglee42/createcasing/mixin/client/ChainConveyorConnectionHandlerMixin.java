package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorConnectionHandler;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Chains can be hung between our conveyors too. */
@Mixin(ChainConveyorConnectionHandler.class)
public class ChainConveyorConnectionHandlerMixin {
    @WrapOperation(method = "onItemUsedOnBlock", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private static boolean createcasing$anyConveyor(BlockState state, Object block, Operation<Boolean> original) {
        return original.call(state, block) || state.getBlock() instanceof ChainConveyorBlock;
    }
}
