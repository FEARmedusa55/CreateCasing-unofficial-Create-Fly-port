package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.infrastructure.model.BeltModel;
import com.zurrtum.create.content.kinetics.belt.BeltBlockEntity;
import fr.iglee42.createcasing.BeltCasings;
import fr.iglee42.createcasing.Casing;
import fr.iglee42.createcasing.client.CCBelts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Draws a belt in our casing as a brass cased one with the casing's textures. */
@Mixin(BeltModel.class)
public class BeltModelMixin {
    @WrapMethod(method = "addPartsWithInfo")
    private void createcasing$retexture(BlockAndTintGetter world, BlockPos pos, BlockState state, RandomSource random,
                                        List<BlockStateModelPart> parts, Operation<Void> original) {
        int first = parts.size();
        original.call(world, pos, state, random, parts);
        Casing casing = BeltCasings.of(world.getBlockEntity(pos));
        if (casing != null) {
            for (int i = first; i < parts.size(); i++) {
                parts.set(i, CCBelts.retexture(parts.get(i), casing));
            }
        }
    }

    @ModifyExpressionValue(method = "addPartsWithInfo", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/content/kinetics/belt/BeltBlockEntity;casing:Lcom/zurrtum/create/content/kinetics/belt/BeltBlockEntity$CasingType;"))
    private BeltBlockEntity.CasingType createcasing$asBrass(BeltBlockEntity.CasingType original,
                                                            @Local BeltBlockEntity belt) {
        return BeltCasings.of(belt) == null ? original : BeltBlockEntity.CasingType.BRASS;
    }

    @ModifyExpressionValue(method = "addPartsWithInfo", at = @At(value = "FIELD",
        target = "Lcom/zurrtum/create/client/infrastructure/model/BeltModel;brassCover:Lcom/zurrtum/create/client/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel createcasing$cover(PartialModel original, @Local BeltBlockEntity belt,
                                            @Local(argsOnly = true) BlockState state) {
        Casing casing = BeltCasings.of(belt);
        return casing == null ? original : CCBelts.cover(casing, state);
    }

    @WrapMethod(method = "particleMaterialWithInfo")
    private Material.Baked createcasing$particle(BlockAndTintGetter world, BlockPos pos, BlockState state,
                                                 Operation<Material.Baked> original) {
        Casing casing = BeltCasings.of(world.getBlockEntity(pos));
        return casing == null ? original.call(world, pos, state) : Minecraft.getInstance().getModelManager()
            .getBlockStateModelSet().getParticleMaterial(casing.block().defaultBlockState());
    }
}
