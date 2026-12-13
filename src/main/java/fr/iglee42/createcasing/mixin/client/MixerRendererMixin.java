package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.mixer.MechanicalMixerRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import fr.iglee42.createcasing.client.CCParts;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MechanicalMixerRenderer.class)
public class MixerRendererMixin {
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lcom/zurrtum/create/client/AllPartialModels;MECHANICAL_MIXER_HEAD:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$own(PartialModel original,
                                             @Local(argsOnly = true) MechanicalMixerBlockEntity source) {
        return CCParts.own(CCParts.MECHANICAL_MIXER_HEAD, source.getBlockState(), original);
    }
}
