package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.gearbox.GearboxBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;
import java.util.function.Supplier;

/** A gearbox that gives back its own vertical item when it lies on its side. */
public class CustomGearboxBlock extends GearboxBlock {
    private final Supplier<Item> verticalItem;

    public CustomGearboxBlock(Properties properties, Supplier<Item> verticalItem) {
        super(properties);
        this.verticalItem = verticalItem;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return state.getValue(AXIS).isVertical() ? super.getDrops(state, builder)
            : List.of(new ItemStack(verticalItem.get()));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData) {
        return state.getValue(AXIS).isVertical() ? super.getCloneItemStack(world, pos, state, includeData)
            : new ItemStack(verticalItem.get());
    }
}
