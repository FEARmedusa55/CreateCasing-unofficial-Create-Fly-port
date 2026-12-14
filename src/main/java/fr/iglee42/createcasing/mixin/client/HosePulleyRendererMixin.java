package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.fluids.hosePulley.HosePulleyRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A hose pulley's magnet in its material. */
@Mixin(HosePulleyRenderer.class)
public class HosePulleyRendererMixin {
    @ModifyExpressionValue(method = "renderMagnet", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;HOSE_MAGNET:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$hose_magnet(PartialModel original, @Local(argsOnly = true) HosePulleyBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }
}
