package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllDisplaySources;
import com.zurrtum.create.AllMountedStorageTypes;
import com.zurrtum.create.AllMovementBehaviours;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.contraptions.actors.psi.PortableStorageInterfaceBlock;
import com.zurrtum.create.content.decoration.encasing.EncasingRegistry;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlock;
import com.zurrtum.create.content.fluids.drain.ItemDrainBlock;
import com.zurrtum.create.content.fluids.hosePulley.HosePulleyBlock;
import com.zurrtum.create.content.fluids.pipes.SmartFluidPipeBlock;
import com.zurrtum.create.content.fluids.pipes.valve.FluidValveBlock;
import com.zurrtum.create.content.fluids.pump.PumpBlock;
import com.zurrtum.create.content.fluids.spout.SpoutBlock;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.content.fluids.tank.FluidTankItem;
import com.zurrtum.create.content.kinetics.crank.ValveHandleBlock;
import com.zurrtum.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.zurrtum.create.content.processing.AssemblyOperatorBlockItem;
import com.zurrtum.create.foundation.blockEntity.behaviour.CachedFluidInventoryBehaviour;
import fr.iglee42.createcasing.block.MaterialEncasedPipeBlock;
import fr.iglee42.createcasing.block.MaterialFluidPipeBlock;
import fr.iglee42.createcasing.block.MaterialGlassPipeBlock;
import fr.iglee42.createcasing.block.MaterialTankBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Create's copper fluid blocks again in andesite, brass and zinc. */
public class CCFluids {
    public static final List<String> MATERIALS = List.of("andesite", "brass", "zinc");

    /** One material's blocks. */
    public static final class Set {
        public final String material;
        public MaterialFluidPipeBlock pipe;
        public MaterialGlassPipeBlock glassPipe;
        public PumpBlock pump;
        public SmartFluidPipeBlock smartPipe;
        public FluidValveBlock valve;
        public ValveHandleBlock valveHandle;
        public MaterialTankBlock tank;
        public BlockEntityType<FluidTankBlockEntity> tankType;
        public HosePulleyBlock hosePulley;
        public ItemDrainBlock drain;
        public PortableStorageInterfaceBlock fluidInterface;
        public SteamEngineBlock engine;
        public WhistleBlock whistle;
        public SpoutBlock spout;
        public final Map<Casing, MaterialEncasedPipeBlock> encasedPipes = new LinkedHashMap<>();

        private Set(String material) {
            this.material = material;
        }
    }

    public static final Map<String, Set> SETS = new LinkedHashMap<>();

    public static void register() {
        for (String material : MATERIALS) {
            SETS.put(material, register(material));
        }
    }

    private static BlockBehaviour.Properties copper() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected());
    }

    /** Registers a block that behaves as a copy of a Create block, sharing its block entity where it has one. */
    private static <B extends Block> B add(String name, Block base, Function<BlockBehaviour.Properties, B> factory,
                                           BlockBehaviour.Properties properties, BlockEntityType<?> type) {
        B block = Reg.block(name, factory, properties);
        CCActors.standIn(block, base);
        if (type != null) {
            type.addValidBlock(block);
        }
        return block;
    }

    private static <B extends Block> B withItem(B block,
                                                BiFunction<? super B, Item.Properties, ? extends BlockItem> item) {
        return Reg.blockItem(block, item, new Item.Properties());
    }

    private static Set register(String material) {
        Set set = new Set(material);
        String prefix = material + "_";

        set.pipe = withItem(add(prefix + "fluid_pipe", AllBlocks.FLUID_PIPE,
            p -> new MaterialFluidPipeBlock(p, () -> set.glassPipe), copper().forceSolidOff(),
            AllBlockEntityTypes.FLUID_PIPE), BlockItem::new);
        set.glassPipe = add(prefix + "glass_fluid_pipe", AllBlocks.GLASS_FLUID_PIPE,
            p -> new MaterialGlassPipeBlock(p, set), copper().noOcclusion(), AllBlockEntityTypes.GLASS_FLUID_PIPE);
        for (Casing casing : Casing.values()) {
            MaterialEncasedPipeBlock encased = add(casing.id + "_encased_" + prefix + "fluid_pipe",
                AllBlocks.ENCASED_FLUID_PIPE, p -> new MaterialEncasedPipeBlock(p, casing.block(), set.pipe),
                copper().noOcclusion(), AllBlockEntityTypes.ENCASED_FLUID_PIPE);
            EncasingRegistry.addVariant(set.pipe, encased);
            set.encasedPipes.put(casing, encased);
        }

        set.pump = withItem(add(prefix + "mechanical_pump", AllBlocks.MECHANICAL_PUMP, PumpBlock::new, copper(),
            AllBlockEntityTypes.MECHANICAL_PUMP), BlockItem::new);
        stress(set.pump, AllBlocks.MECHANICAL_PUMP);
        set.smartPipe = withItem(add(prefix + "smart_fluid_pipe", AllBlocks.SMART_FLUID_PIPE,
            SmartFluidPipeBlock::new, copper(), AllBlockEntityTypes.SMART_FLUID_PIPE), BlockItem::new);
        set.valve = withItem(add(prefix + "fluid_valve", AllBlocks.FLUID_VALVE, FluidValveBlock::new, copper(),
            AllBlockEntityTypes.FLUID_VALVE), BlockItem::new);
        stress(set.valve, AllBlocks.FLUID_VALVE);
        set.valveHandle = withItem(add(prefix + "valve_handle", AllBlocks.COPPER_VALVE_HANDLE,
            p -> new ValveHandleBlock(null, p), copper(), AllBlockEntityTypes.VALVE_HANDLE), BlockItem::new);
        BlockStressValues.setGeneratorSpeed(set.valveHandle, 32);

        set.tank = add(prefix + "fluid_tank", AllBlocks.FLUID_TANK,
            p -> new MaterialTankBlock(p, () -> set.tankType),
            copper().noOcclusion().isRedstoneConductor((_, _, _) -> true)
                .lightLevel(MaterialTankBlock::getLight), null);
        // A type of its own, so that tanks of different materials never join into one.
        set.tankType = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateCasing.asResource(prefix + "fluid_tank"),
            FabricBlockEntityTypeBuilder.<FluidTankBlockEntity>create(
                (pos, state) -> new FluidTankBlockEntity(set.tankType, pos, state), set.tank).build());
        withItem(set.tank, FluidTankItem::new);
        fluidAccess(set.tankType);
        MountedFluidStorageType.REGISTRY.register(set.tank, AllMountedStorageTypes.FLUID_TANK);
        MovementBehaviour.REGISTRY.register(set.tank, AllMovementBehaviours.FLUID_TANK);
        DisplaySource.BY_BLOCK.add(set.tank, AllDisplaySources.BOILER);

        set.hosePulley = withItem(add(prefix + "hose_pulley", AllBlocks.HOSE_PULLEY, HosePulleyBlock::new,
            copper().noOcclusion(), AllBlockEntityTypes.HOSE_PULLEY), BlockItem::new);
        stress(set.hosePulley, AllBlocks.HOSE_PULLEY);
        set.drain = withItem(add(prefix + "item_drain", AllBlocks.ITEM_DRAIN, ItemDrainBlock::new, copper(),
            AllBlockEntityTypes.ITEM_DRAIN), BlockItem::new);
        set.fluidInterface = withItem(add(prefix + "portable_fluid_interface", AllBlocks.PORTABLE_FLUID_INTERFACE,
            PortableStorageInterfaceBlock::forFluids, copper(), AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE),
            BlockItem::new);
        MovementBehaviour.REGISTRY.register(set.fluidInterface, AllMovementBehaviours.PORTABLE_FLUID_INTERFACE);

        set.engine = withItem(add(prefix + "steam_engine", AllBlocks.STEAM_ENGINE, SteamEngineBlock::new,
            copper().forceSolidOn(), AllBlockEntityTypes.STEAM_ENGINE), BlockItem::new);
        BlockStressValues.CAPACITIES.register(set.engine,
            () -> BlockStressValues.getCapacity(AllBlocks.STEAM_ENGINE));
        BlockStressValues.setGeneratorSpeed(set.engine, 64, true);
        set.whistle = withItem(add(prefix + "steam_whistle", AllBlocks.STEAM_WHISTLE, WhistleBlock::new, copper(),
            AllBlockEntityTypes.STEAM_WHISTLE), BlockItem::new);
        set.spout = withItem(add(prefix + "spout", AllBlocks.SPOUT, SpoutBlock::new, copper(),
            AllBlockEntityTypes.SPOUT), AssemblyOperatorBlockItem::new);
        return set;
    }

    /** What Create does for its own tank so that other mods' pipes can use it. */
    private static void fluidAccess(BlockEntityType<FluidTankBlockEntity> type) {
        BlockEntityBehaviour.add(type, (FluidTankBlockEntity be) -> new CachedFluidInventoryBehaviour<>(be, tank -> {
            if (tank.fluidCapability == null) {
                tank.refreshCapability();
            }
            return tank.fluidCapability;
        }));
        FluidStorage.SIDED.registerForBlockEntity(CachedFluidInventoryBehaviour::get, type);
    }

    private static void stress(Block block, Block base) {
        BlockStressValues.IMPACTS.register(block, () -> BlockStressValues.getImpact(base));
    }
}
