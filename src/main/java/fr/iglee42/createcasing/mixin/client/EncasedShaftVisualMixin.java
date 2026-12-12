package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import fr.iglee42.createcasing.block.CustomEncasedShaftBlock;
import fr.iglee42.createcasing.client.CCParts;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SingleAxisRotatingVisual.class)
public class EncasedShaftVisualMixin {
    @ModifyExpressionValue(method = "encasedShaft", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lcom/zurrtum/create/client/AllPartialModels;ENCASED_SHAFT:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private static PartialModel createcasing$ownShaft(PartialModel original,
                                                      @Local(argsOnly = true) KineticBlockEntity be) {
        return be.getBlockState().getBlock() instanceof CustomEncasedShaftBlock block
            ? CCParts.SHAFT.get(block.material) : original;
    }
}
