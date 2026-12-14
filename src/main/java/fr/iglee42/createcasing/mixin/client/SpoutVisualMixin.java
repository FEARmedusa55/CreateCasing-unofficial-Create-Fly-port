package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.fluids.spout.SpoutVisual;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.fluids.spout.SpoutBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A spout's nozzle in its material, drawn by Flywheel. */
@Mixin(SpoutVisual.class)
public class SpoutVisualMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;SPOUT_BOTTOM:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$spout_bottom(PartialModel original, @Local(argsOnly = true) SpoutBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }
}
