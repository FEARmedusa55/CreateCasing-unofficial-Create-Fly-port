package fr.iglee42.createcasing.mixin.client;

import com.zurrtum.create.client.content.kinetics.base.EncasedShaftRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import fr.iglee42.createcasing.block.CustomEncasedShaftBlock;
import fr.iglee42.createcasing.client.CCParts;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EncasedShaftRenderer.class)
public class EncasedShaftRendererMixin {
    @Inject(method = "getShaftModel", at = @At("HEAD"), cancellable = true)
    private void createcasing$ownShaft(BlockState state, CallbackInfoReturnable<PartialModel> cir) {
        if (state.getBlock() instanceof CustomEncasedShaftBlock block) {
            cir.setReturnValue(CCParts.SHAFT.get(block.material));
        }
    }
}
