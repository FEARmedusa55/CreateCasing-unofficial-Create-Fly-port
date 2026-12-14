package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.client.content.kinetics.steamEngine.SteamEngineRenderer;
import fr.iglee42.createcasing.CCActors;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Our engines' pistons move like Create's. */
@Mixin(SteamEngineRenderer.class)
public class SteamEngineRendererMixin {
    @WrapOperation(method = "getTargetAngle", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private static boolean createcasing$ours(BlockState state, Object block, Operation<Boolean> original) {
        return original.call(state, block) || CCActors.standsFor(state, block);
    }
}
