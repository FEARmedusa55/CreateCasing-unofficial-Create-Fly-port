package fr.iglee42.createcasing.mixin;

import com.zurrtum.create.content.kinetics.belt.BeltBlockEntity;
import fr.iglee42.createcasing.BeltCasings;
import fr.iglee42.createcasing.Casing;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers which of our casings a belt wears. */
@Mixin(BeltBlockEntity.class)
public abstract class BeltBlockEntityMixin implements BeltCasings.Holder {
    @Unique
    private static final String KEY = "createcasing:casing";

    @Shadow
    public BeltBlockEntity.CasingType casing;

    @Unique
    private @Nullable Casing createcasing$casing;

    @Override
    public @Nullable Casing createcasing$getCasing() {
        return createcasing$casing;
    }

    @Override
    public void createcasing$setCasing(@Nullable Casing casing) {
        createcasing$casing = casing;
        BeltBlockEntity self = (BeltBlockEntity) (Object) this;
        self.setChanged();
        self.sendData();
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void createcasing$write(ValueOutput view, boolean clientPacket, CallbackInfo ci) {
        if (createcasing$casing != null) {
            view.putString(KEY, createcasing$casing.id);
        }
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void createcasing$read(ValueInput view, boolean clientPacket, CallbackInfo ci) {
        Casing before = createcasing$casing;
        String id = view.getStringOr(KEY, "");
        createcasing$casing = BeltCasings.CASINGS.stream().filter(c -> c.id.equals(id)).findFirst().orElse(null);
        BeltBlockEntity self = (BeltBlockEntity) (Object) this;
        if (clientPacket && before != createcasing$casing && self.hasLevel()) {
            self.getLevel().sendBlockUpdated(self.getBlockPos(), self.getBlockState(), self.getBlockState(), 16);
        }
    }

    /** Create does nothing when the type does not change, but our casing still has to come off. */
    @Inject(method = "setCasingType", at = @At("HEAD"))
    private void createcasing$sameType(BeltBlockEntity.CasingType type, CallbackInfo ci) {
        if (casing == type && createcasing$casing != null) {
            createcasing$setCasing(null);
        }
    }

    @ModifyArg(method = "setCasingType", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;levelEvent(ILnet/minecraft/core/BlockPos;I)V"), index = 2)
    private int createcasing$particles(int original) {
        return createcasing$casing == null ? original : Block.getId(createcasing$casing.block().defaultBlockState());
    }

    @Inject(method = "setCasingType", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
        target = "Lcom/zurrtum/create/content/kinetics/belt/BeltBlockEntity;casing:Lcom/zurrtum/create/content/kinetics/belt/BeltBlockEntity$CasingType;"))
    private void createcasing$replaced(BeltBlockEntity.CasingType type, CallbackInfo ci) {
        createcasing$casing = null;
    }
}
