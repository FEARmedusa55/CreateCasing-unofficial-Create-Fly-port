package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.zurrtum.create.content.decoration.encasing.EncasingRegistry;
import com.zurrtum.create.content.fluids.pipes.EncasedPipeBlock;
import com.zurrtum.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.zurrtum.create.content.kinetics.chainDrive.ChainGearshiftBlock;
import com.zurrtum.create.content.kinetics.transmission.ClutchBlock;
import com.zurrtum.create.content.kinetics.transmission.GearshiftBlock;
import fr.iglee42.createcasing.block.CustomGearboxBlock;
import fr.iglee42.createcasing.block.CustomVerticalGearboxItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** Create's machines in the casings it does not make them in. */
public class CCMachines {
    public static final Map<Casing, CustomGearboxBlock> GEARBOXES = new LinkedHashMap<>();
    public static final Map<Casing, ClutchBlock> CLUTCHES = new LinkedHashMap<>();
    public static final Map<Casing, GearshiftBlock> GEARSHIFTS = new LinkedHashMap<>();
    public static final Map<Casing, ChainDriveBlock> CHAIN_DRIVES = new LinkedHashMap<>();
    public static final Map<Casing, ChainGearshiftBlock> CHAIN_GEARSHIFTS = new LinkedHashMap<>();
    public static final Map<Casing, ChainConveyorBlock> CHAIN_CONVEYORS = new LinkedHashMap<>();
    public static final Map<Casing, EncasedPipeBlock> ENCASED_PIPES = new LinkedHashMap<>();

    public static void register() {
        for (Casing casing : Casing.values()) {
            if (casing != Casing.ANDESITE) {
                transmissions(casing);
            }
            if (casing != Casing.COPPER) {
                pipe(casing);
            }
        }
    }

    private static BlockBehaviour.Properties machine(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(color).noOcclusion();
    }

    private static <B extends Block> B withItem(String name, Function<BlockBehaviour.Properties, B> factory,
                                                BlockBehaviour.Properties properties) {
        return Reg.blockItem(Reg.block(name, factory, properties), BlockItem::new, new Item.Properties());
    }

    private static void transmissions(Casing casing) {
        Item[] vertical = new Item[1];
        CustomGearboxBlock gearbox = withItem(casing.id + "_gearbox",
            p -> new CustomGearboxBlock(p, () -> vertical[0]),
            machine(MapColor.PODZOL).pushReaction(PushReaction.PUSH));
        vertical[0] = Reg.item("vertical_" + casing.id + "_gearbox",
            p -> new CustomVerticalGearboxItem(p, gearbox), new Item.Properties());
        GEARBOXES.put(casing, gearbox);
        AllBlockEntityTypes.GEARBOX.addValidBlock(gearbox);

        ClutchBlock clutch = withItem(casing.id + "_clutch", ClutchBlock::new, machine(MapColor.PODZOL));
        CLUTCHES.put(casing, clutch);
        AllBlockEntityTypes.CLUTCH.addValidBlock(clutch);

        GearshiftBlock gearshift = withItem(casing.id + "_gearshift", GearshiftBlock::new, machine(MapColor.PODZOL));
        GEARSHIFTS.put(casing, gearshift);
        AllBlockEntityTypes.GEARSHIFT.addValidBlock(gearshift);

        ChainDriveBlock drive = withItem(casing.id + "_encased_chain_drive", ChainDriveBlock::new,
            machine(MapColor.PODZOL));
        CHAIN_DRIVES.put(casing, drive);
        AllBlockEntityTypes.ENCASED_SHAFT.addValidBlock(drive);

        ChainConveyorBlock conveyor = withItem(casing.id + "_chain_conveyor", ChainConveyorBlock::new,
            machine(MapColor.PODZOL));
        CHAIN_CONVEYORS.put(casing, conveyor);
        AllBlockEntityTypes.CHAIN_CONVEYOR.addValidBlock(conveyor);
        BlockStressValues.IMPACTS.register(conveyor, () -> BlockStressValues.getImpact(AllBlocks.CHAIN_CONVEYOR));

        ChainGearshiftBlock chainGearshift = withItem(casing.id + "_adjustable_chain_gearshift",
            ChainGearshiftBlock::new, machine(MapColor.NETHER));
        CHAIN_GEARSHIFTS.put(casing, chainGearshift);
        AllBlockEntityTypes.ADJUSTABLE_CHAIN_GEARSHIFT.addValidBlock(chainGearshift);
    }

    /** Create's copper fluid pipe inside another casing. */
    private static void pipe(Casing casing) {
        EncasedPipeBlock pipe = Reg.block(casing.id + "_encased_fluid_pipe",
            p -> new EncasedPipeBlock(p, casing.block()), machine(MapColor.TERRACOTTA_LIGHT_GRAY));
        ENCASED_PIPES.put(casing, pipe);
        EncasingRegistry.addVariant(AllBlocks.FLUID_PIPE, pipe);
        AllBlockEntityTypes.ENCASED_FLUID_PIPE.addValidBlock(pipe);
    }
}
