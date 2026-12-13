package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.contraptions.actors.roller.RollerRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.contraptions.actors.roller.RollerBlockEntity;
import fr.iglee42.createcasing.client.CCParts;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RollerRenderer.class)
public class RollerRendererMixin {
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lcom/zurrtum/create/client/AllPartialModels;ROLLER_FRAME:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$own(PartialModel original,
                                             @Local(argsOnly = true) RollerBlockEntity source) {
        return CCParts.own(CCParts.ROLLER_FRAME, source.getBlockState(), original);
    }
}
