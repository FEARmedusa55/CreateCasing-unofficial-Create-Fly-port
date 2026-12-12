package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.simpleRelays.ICogWheel;
import fr.iglee42.createcasing.client.CCParts;
import fr.iglee42.createcasing.client.CCRelays;
import net.minecraft.world.level.block.state.BlockState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The fallback renderer, used without Flywheel: our large cogwheels need the large cogwheel path. */
@Mixin(BracketedKineticBlockEntityRenderer.class)
public class BracketedKineticRendererMixin {
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean createcasing$large(boolean original, @Local BlockState state) {
        return original || CCRelays.material(state.getBlock()) != null && ICogWheel.isLargeCog(state);
    }

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lcom/zurrtum/create/client/AllPartialModels;SHAFTLESS_LARGE_COGWHEEL:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$teeth(PartialModel original, @Local BlockState state) {
        String material = CCRelays.material(state.getBlock());
        return material == null ? original : CCParts.SHAFTLESS_LARGE_COGWHEEL.get(material);
    }
}
