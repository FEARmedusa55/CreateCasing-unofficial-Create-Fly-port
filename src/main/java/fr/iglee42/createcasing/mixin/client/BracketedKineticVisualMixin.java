package fr.iglee42.createcasing.mixin.client;

import com.zurrtum.create.client.content.kinetics.simpleRelays.BracketedKineticBlockEntityVisual;
import com.zurrtum.create.client.flywheel.api.visual.BlockEntityVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import fr.iglee42.createcasing.client.CCVisuals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Create picks the moving model by block and would draw ours as a plain shaft or wooden cogwheel. */
@Mixin(BracketedKineticBlockEntityVisual.class)
public class BracketedKineticVisualMixin {
    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private static void createcasing$ownModels(VisualizationContext context, BracketedKineticBlockEntity be,
                                               float partialTick,
                                               CallbackInfoReturnable<BlockEntityVisual<BracketedKineticBlockEntity>> cir) {
        BlockEntityVisual<BracketedKineticBlockEntity> visual = CCVisuals.relay(context, be, partialTick);
        if (visual != null) {
            cir.setReturnValue(visual);
        }
    }
}
