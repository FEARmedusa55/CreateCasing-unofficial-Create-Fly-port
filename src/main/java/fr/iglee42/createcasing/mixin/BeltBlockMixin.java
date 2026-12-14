package fr.iglee42.createcasing.mixin;

import com.zurrtum.create.content.kinetics.belt.BeltBlock;
import com.zurrtum.create.content.kinetics.belt.BeltBlockEntity;
import fr.iglee42.createcasing.BeltCasings;
import fr.iglee42.createcasing.Casing;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Puts our casings on belts. */
@Mixin(BeltBlock.class)
public abstract class BeltBlockMixin {
    @Shadow
    public abstract void updateCoverProperty(LevelReader world, BlockPos pos, BlockState state);

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void createcasing$encase(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit,
                                     CallbackInfoReturnable<InteractionResult> cir) {
        if (player.isShiftKeyDown() || !player.mayBuild()) {
            return;
        }
        for (Casing casing : BeltCasings.CASINGS) {
            if (!stack.is(casing.block().asItem())) {
                continue;
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof BeltBlockEntity belt) {
                belt.setCasingType(BeltBlockEntity.CasingType.ANDESITE);
                ((BeltCasings.Holder) belt).createcasing$setCasing(casing);
                updateCoverProperty(level, pos, level.getBlockState(pos));
                SoundType sound = casing.block().defaultBlockState().getSoundType();
                level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS,
                    (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            }
            return;
        }
    }
}
