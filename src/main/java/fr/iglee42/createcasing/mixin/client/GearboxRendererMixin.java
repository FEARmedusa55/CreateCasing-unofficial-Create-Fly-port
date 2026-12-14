package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.kinetics.gearbox.GearboxRenderer;
import com.zurrtum.create.content.kinetics.gearbox.GearboxBlockEntity;
import fr.iglee42.createcasing.block.ConfigurableGearboxBlock;
import fr.iglee42.createcasing.client.CCGearboxShafts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/** Draws a configurable gearbox's shafts where Flywheel does not. */
@Mixin(GearboxRenderer.class)
public class GearboxRendererMixin {
    @WrapMethod(method = "extractRenderState(Lcom/zurrtum/create/content/kinetics/gearbox/GearboxBlockEntity;Lcom/zurrtum/create/client/content/kinetics/gearbox/GearboxRenderer$GearboxRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V")
    private void createcasing$extract(GearboxBlockEntity be, GearboxRenderer.GearboxRenderState state, float partialTick,
                                      Vec3 camera, @Nullable CrumblingOverlay crumbling, Operation<Void> original) {
        CCGearboxShafts shafts = (CCGearboxShafts) state;
        shafts.createcasing$shafts().clear();
        boolean configurable = be.getBlockState().getBlock() instanceof ConfigurableGearboxBlock;
        shafts.createcasing$setConfigurable(configurable);
        if (!configurable) {
            original.call(be, state, partialTick, camera, crumbling);
            return;
        }
        CCGearboxShafts.extract(be, state, crumbling);
    }

    @WrapMethod(method = "submit(Lcom/zurrtum/create/client/content/kinetics/gearbox/GearboxRenderer$GearboxRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V")
    private void createcasing$submit(GearboxRenderer.GearboxRenderState state, PoseStack matrices,
                                     SubmitNodeCollector queue, CameraRenderState camera, Operation<Void> original) {
        if (!((CCGearboxShafts) state).createcasing$configurable()) {
            original.call(state, matrices, queue, camera);
            return;
        }
        ((CCGearboxShafts) state).createcasing$shafts().forEach(shaft -> shaft.submit(matrices, queue));
    }
}
