package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.api.stress.BlockStressValues;
import fr.iglee42.createcasing.block.AutoClutchBlock;
import fr.iglee42.createcasing.block.AutoClutchBlockEntity;
import fr.iglee42.createcasing.block.ConfigurableGearboxBlock;
import fr.iglee42.createcasing.block.ConfigureAutoClutchPacket;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** The blocks Create has no version of: gearboxes with shafts where you want them, and the automatic clutch. */
public class CCTransmissions {
    public static final Map<Casing, ConfigurableGearboxBlock> CONFIGURABLE_GEARBOXES = new LinkedHashMap<>();
    public static final Map<Casing, AutoClutchBlock> AUTO_CLUTCHES = new LinkedHashMap<>();
    public static BlockEntityType<AutoClutchBlockEntity> AUTO_CLUTCH;

    public static void register() {
        for (Casing casing : Casing.values()) {
            ConfigurableGearboxBlock gearbox = withItem(casing.id + "_configurable_gearbox",
                ConfigurableGearboxBlock::new);
            CONFIGURABLE_GEARBOXES.put(casing, gearbox);
            // Create's gearbox block entity: rotation reverses through it the same way.
            AllBlockEntityTypes.GEARBOX.addValidBlock(gearbox);

            AutoClutchBlock clutch = withItem(casing.id + "_automatic_clutch", AutoClutchBlock::new);
            AUTO_CLUTCHES.put(casing, clutch);
        }
        AUTO_CLUTCH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateCasing.asResource("automatic_clutch"),
            FabricBlockEntityTypeBuilder.create(AutoClutchBlockEntity::new,
                AUTO_CLUTCHES.values().toArray(Block[]::new)).build());
        ConfigureAutoClutchPacket.register();
    }

    private static <B extends Block> B withItem(String name, Function<BlockBehaviour.Properties, B> factory) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE)
            .mapColor(MapColor.PODZOL).noOcclusion();
        return Reg.blockItem(Reg.block(name, factory, properties), BlockItem::new, new Item.Properties());
    }
}
