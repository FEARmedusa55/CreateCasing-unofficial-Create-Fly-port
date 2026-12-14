package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.crank.ValveHandleVisual;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.crank.ValveHandleBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A valve handle in its material, drawn by Flywheel. */
@Mixin(ValveHandleVisual.class)
public class ValveHandleVisualMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;VALVE_HANDLE:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$valve_handle(PartialModel original, @Local(argsOnly = true) ValveHandleBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }
}
