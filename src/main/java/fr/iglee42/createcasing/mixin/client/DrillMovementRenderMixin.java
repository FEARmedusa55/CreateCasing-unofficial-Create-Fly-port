package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.drill.DrillMovementRenderBehaviour;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.contraptions.behaviour.MovementContext;
import fr.iglee42.createcasing.client.CCParts;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DrillMovementRenderBehaviour.class)
public class DrillMovementRenderMixin {
    @ModifyExpressionValue(method = "getRenderState", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lcom/zurrtum/create/client/AllPartialModels;DRILL_HEAD:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$own(PartialModel original,
                                             @Local(argsOnly = true) MovementContext source) {
        return CCParts.own(CCParts.DRILL_HEAD, source.state, original);
    }
}
