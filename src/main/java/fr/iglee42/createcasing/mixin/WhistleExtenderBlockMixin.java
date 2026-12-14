package fr.iglee42.createcasing.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleExtenderBlock;
import fr.iglee42.createcasing.CCActors;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A whistle's extension stands on our whistles and grows from their items. */
@Mixin(WhistleExtenderBlock.class)
public class WhistleExtenderBlockMixin {
    @WrapOperation(method = "canSurvive", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean createcasing$onOurs(BlockState state, Object block, Operation<Boolean> original) {
        return original.call(state, block) || CCActors.standsFor(state, block);
    }

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private boolean createcasing$anyWhistle(ItemStack stack, Object item, Operation<Boolean> original) {
        return original.call(stack, item) || CCActors.standsFor(Block.byItem(stack.getItem()).defaultBlockState(),
            AllBlocks.STEAM_WHISTLE);
    }
}
