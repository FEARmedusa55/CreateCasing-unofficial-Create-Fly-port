package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.fluids.tank.FluidTankRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A boiler's gauge in the tank's material. */
@Mixin(FluidTankRenderer.class)
public class BoilerGaugeMixin {
    @ModifyExpressionValue(method = "updateBoilerState", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;BOILER_GAUGE:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$boiler_gauge(PartialModel original, @Local(argsOnly = true) FluidTankBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }

    @ModifyExpressionValue(method = "updateBoilerState", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;BOILER_GAUGE_DIAL:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$boiler_gauge_dial(PartialModel original, @Local(argsOnly = true) FluidTankBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }
}
