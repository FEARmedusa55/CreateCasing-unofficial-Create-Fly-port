package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.fluids.tank.FluidTankBlock;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

/** A fluid tank with its own block entity type. */
public class MaterialTankBlock extends FluidTankBlock {
    private final Supplier<BlockEntityType<FluidTankBlockEntity>> type;

    public MaterialTankBlock(Properties properties, Supplier<BlockEntityType<FluidTankBlockEntity>> type) {
        super(properties, false);
        this.type = type;
    }

    @Override
    public BlockEntityType<? extends FluidTankBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
