package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.contraptions.pulley.AbstractPulleyRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import fr.iglee42.createcasing.client.CCFluidClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The half-hidden magnet of one of our hose pulleys. */
@Mixin(AbstractPulleyRenderer.class)
public class PulleyRendererMixin {
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/content/contraptions/pulley/AbstractPulleyRenderer;halfMagnet:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$halfMagnet(PartialModel original, @Local(argsOnly = true) KineticBlockEntity be) {
        return CCFluidClient.swap(original, be.getBlockState());
    }
}
