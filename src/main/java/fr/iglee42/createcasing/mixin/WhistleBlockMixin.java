package fr.iglee42.createcasing.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Using a whistle's own item on it lengthens it. */
@Mixin(WhistleBlock.class)
public class WhistleBlockMixin {
    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private boolean createcasing$ownItem(ItemStack stack, Object item, Operation<Boolean> original) {
        return original.call(stack, item) || stack.getItem() == ((Block) (Object) this).asItem();
    }
}
