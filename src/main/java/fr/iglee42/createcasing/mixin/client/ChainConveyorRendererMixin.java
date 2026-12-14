package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A chain conveyor's wheel and guards in its casing. */
@Mixin(ChainConveyorRenderer.class)
public class ChainConveyorRendererMixin {
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;CHAIN_CONVEYOR_SHAFT:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$chain_conveyor_shaft(PartialModel original,
                                                       @Local(argsOnly = true) ChainConveyorBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;CHAIN_CONVEYOR_GUARD:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$chain_conveyor_guard(PartialModel original,
                                                       @Local(argsOnly = true) ChainConveyorBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }
}
