package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.zurrtum.create.client.content.contraptions.pulley.AbstractPulleyVisual;
import com.zurrtum.create.client.content.fluids.hosePulley.HosePulleyVisual;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A hose pulley's magnet in its material, drawn by Flywheel. */
@Mixin(HosePulleyVisual.class)
public abstract class HosePulleyVisualMixin extends AbstractPulleyVisual<HosePulleyBlockEntity> {
    private HosePulleyVisualMixin() {
        super(null, null, 0);
    }

    @ModifyExpressionValue(method = "getMagnetModel", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;HOSE_MAGNET:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$magnet(PartialModel original) {
        return CCFluidClient.swap(original, blockEntity.getBlockState());
    }

    @ModifyExpressionValue(method = "getHalfMagnetModel", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/AllPartialModels;HOSE_HALF_MAGNET:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$halfMagnet(PartialModel original) {
        return CCFluidClient.swap(original, blockEntity.getBlockState());
    }
}
