package fr.iglee42.createcasing;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class Reg {
    /** Everything shown in the creative tab, in registration order. */
    public static final List<Item> TAB_ITEMS = new ArrayList<>();

    private Reg() {
    }

    public static <B extends Block> B block(String name, Function<BlockBehaviour.Properties, B> factory,
                                            BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreateCasing.asResource(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    public static <I extends Item> I item(String name, Function<Item.Properties, I> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CreateCasing.asResource(name));
        I item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        TAB_ITEMS.add(item);
        return item;
    }

    public static <B extends Block> B blockItem(B block,
                                                BiFunction<? super B, Item.Properties, ? extends BlockItem> factory,
                                                Item.Properties properties) {
        item(BuiltInRegistries.BLOCK.getKey(block).getPath(), p -> {
            BlockItem item = factory.apply(block, p.useBlockDescriptionPrefix());
            item.registerBlocks(Item.BY_BLOCK, item);
            return item;
        }, properties);
        return block;
    }
}
