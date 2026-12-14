package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.client.content.contraptions.actors.psi.PortableStorageInterfaceRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import fr.iglee42.createcasing.CCActors;
import fr.iglee42.createcasing.client.CCFluidClient;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Our fluid interfaces move fluid-interface parts, with a top in their material. */
@Mixin(PortableStorageInterfaceRenderer.class)
public class PortableInterfaceRendererMixin {
    @WrapOperation(method = {"getMiddleForState", "getTopForState"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private static boolean createcasing$fluid(BlockState state, Object block, Operation<Boolean> original) {
        return original.call(state, block) || CCActors.standsFor(state, block);
    }

    @ModifyReturnValue(method = "getTopForState", at = @At("RETURN"))
    private static PartialModel createcasing$top(PartialModel original, BlockState state) {
        return CCFluidClient.swap(original, state);
    }
}
