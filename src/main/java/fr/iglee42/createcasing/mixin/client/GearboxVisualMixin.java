package fr.iglee42.createcasing.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityVisual;
import com.zurrtum.create.client.content.kinetics.base.RotatingInstance;
import com.zurrtum.create.client.content.kinetics.gearbox.GearboxVisual;
import com.zurrtum.create.content.kinetics.gearbox.GearboxBlockEntity;
import fr.iglee42.createcasing.block.ConfigurableGearboxBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumMap;

/**
 * A configurable gearbox gets all six shafts from Create's visual, and the ones on faces without a shaft are hidden.
 */
@Mixin(GearboxVisual.class)
public abstract class GearboxVisualMixin extends KineticBlockEntityVisual<GearboxBlockEntity> {
    @Shadow
    @Final
    protected EnumMap<Direction, RotatingInstance> keys;

    private GearboxVisualMixin() {
        super(null, null, 0);
    }

    /** It has no axis, so none of the six faces is left out. */
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
    private Comparable<?> createcasing$noAxis(BlockState state, Property<?> property,
                                              Operation<Comparable<?>> original) {
        return state.getBlock() instanceof ConfigurableGearboxBlock ? null : original.call(state, property);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void createcasing$created(CallbackInfo ci) {
        createcasing$showShafts();
    }

    @Inject(method = "update", at = @At("TAIL"))
    private void createcasing$updated(float partialTick, CallbackInfo ci) {
        createcasing$showShafts();
    }

    @Unique
    private void createcasing$showShafts() {
        BlockState state = blockEntity.getBlockState();
        if (state.getBlock() instanceof ConfigurableGearboxBlock) {
            keys.forEach((direction, shaft) ->
                shaft.handle().setVisible(state.getValue(ConfigurableGearboxBlock.face(direction))));
        }
    }
}
