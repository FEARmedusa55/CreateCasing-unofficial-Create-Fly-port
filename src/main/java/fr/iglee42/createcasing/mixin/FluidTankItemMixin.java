package fr.iglee42.createcasing.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.content.fluids.tank.FluidTankItem;
import fr.iglee42.createcasing.block.MaterialTankBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Placing a whole layer on a wide tank of ours looks for our block entity type. */
@Mixin(FluidTankItem.class)
public class FluidTankItemMixin {
    @WrapOperation(method = "tryMultiPlace", at = @At(value = "INVOKE",
        target = "Lcom/zurrtum/create/api/connectivity/ConnectivityHandler;partAt(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity createcasing$ourType(BlockEntityType<?> type, BlockGetter level, BlockPos pos,
                                             Operation<BlockEntity> original) {
        if (((BlockItem) (Object) this).getBlock() instanceof MaterialTankBlock tank) {
            type = tank.getBlockEntityType();
        }
        return original.call(type, level, pos);
    }
}
