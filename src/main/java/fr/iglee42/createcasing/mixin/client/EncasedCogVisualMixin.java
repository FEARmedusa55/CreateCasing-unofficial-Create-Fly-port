package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.simpleRelays.encased.EncasedLargeCogVisual;
import com.zurrtum.create.client.content.kinetics.simpleRelays.encased.EncasedSmallCogVisual;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import fr.iglee42.createcasing.block.CustomEncasedCogwheelBlock;
import fr.iglee42.createcasing.client.CCParts;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Draws the teeth of the encased cogwheel in its own material. */
@Mixin({EncasedSmallCogVisual.class, EncasedLargeCogVisual.class})
public class EncasedCogVisualMixin {
    @ModifyExpressionValue(method = "<init>", require = 0, at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lcom/zurrtum/create/client/AllPartialModels;SHAFTLESS_COGWHEEL_CULL:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$small(PartialModel original, @Local(argsOnly = true) KineticBlockEntity be) {
        return be.getBlockState().getBlock() instanceof CustomEncasedCogwheelBlock block
            ? CCParts.SHAFTLESS_COGWHEEL.get(block.material) : original;
    }

    @ModifyExpressionValue(method = "<init>", require = 0, at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lcom/zurrtum/create/client/AllPartialModels;SHAFTLESS_LARGE_COGWHEEL:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$large(PartialModel original, @Local(argsOnly = true) KineticBlockEntity be) {
        return be.getBlockState().getBlock() instanceof CustomEncasedCogwheelBlock block
            ? CCParts.SHAFTLESS_LARGE_COGWHEEL.get(block.material) : original;
    }
}
