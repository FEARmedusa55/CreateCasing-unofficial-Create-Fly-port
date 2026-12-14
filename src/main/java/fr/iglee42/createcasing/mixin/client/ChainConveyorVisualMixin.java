package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorVisual;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A chain conveyor's wheel and guards in its casing, drawn by Flywheel. */
@Mixin(ChainConveyorVisual.class)
public abstract class ChainConveyorVisualMixin extends SingleAxisRotatingVisual<ChainConveyorBlockEntity> {
    private ChainConveyorVisualMixin() {
        super(null, null, 0, null);
    }

    // Before the superclass constructor runs, so it has to be static.
    @ModifyExpressionValue(method = "<init>", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;CHAIN_CONVEYOR_SHAFT:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private static PartialModel createcasing$shaft(PartialModel original,
                                                   @Local(argsOnly = true) ChainConveyorBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }

    @ModifyExpressionValue(method = "setupGuards", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;CHAIN_CONVEYOR_GUARD:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$guard(PartialModel original) {
        return CCFluidClient.swap(original, blockEntity.getBlockState());
    }
}
