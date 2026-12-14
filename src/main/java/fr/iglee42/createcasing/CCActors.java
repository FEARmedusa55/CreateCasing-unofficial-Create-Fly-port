package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllDisplaySources;
import com.zurrtum.create.AllInteractionBehaviours;
import com.zurrtum.create.AllMountedStorageTypes;
import com.zurrtum.create.AllMovementBehaviours;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.api.contraption.storage.item.MountedItemStorageType;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.zurrtum.create.content.contraptions.actors.plough.PloughBlock;
import com.zurrtum.create.content.contraptions.actors.psi.PortableStorageInterfaceBlock;
import com.zurrtum.create.content.contraptions.actors.roller.RollerBlock;
import com.zurrtum.create.content.contraptions.actors.roller.RollerBlockItem;
import com.zurrtum.create.content.kinetics.deployer.DeployerBlock;
import com.zurrtum.create.content.kinetics.drill.DrillBlock;
import com.zurrtum.create.content.kinetics.fan.EncasedFanBlock;
import com.zurrtum.create.content.kinetics.mixer.MechanicalMixerBlock;
import com.zurrtum.create.content.kinetics.press.MechanicalPressBlock;
import com.zurrtum.create.content.kinetics.saw.SawBlock;
import com.zurrtum.create.content.logistics.depot.DepotBlock;
import com.zurrtum.create.content.processing.AssemblyOperatorBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jspecify.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Depots, processing machines and contraption tools in the casings Create does not make them in. */
public class CCActors {
    /** Each block added here, to the Create block it is a copy of. */
    private static final Map<Block, Block> BASE = new IdentityHashMap<>();
    private static final Map<Block, Casing> CASINGS = new IdentityHashMap<>();

    /** True when the state is ours and stands in for the given Create block. */
    public static boolean standsFor(BlockState state, Object createBlock) {
        return BASE.get(state.getBlock()) == createBlock;
    }

    static void standIn(Block block, Block base) {
        BASE.put(block, base);
    }

    public static @Nullable Casing casing(BlockState state) {
        return CASINGS.get(state.getBlock());
    }

    public static void register() {
        for (Casing casing : Casing.values()) {
            if (casing != Casing.ANDESITE) {
                register(casing);
            }
        }
    }

    private static BlockBehaviour.Properties andesite(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(color);
    }

    private static <B extends Block> B add(Casing casing, String name, Block base,
                                           Function<BlockBehaviour.Properties, B> factory,
                                           BlockBehaviour.Properties properties,
                                           BiFunction<? super B, Item.Properties, ? extends BlockItem> item,
                                           BlockEntityType<?> type) {
        B block = Reg.blockItem(Reg.block(casing.id + "_" + name, factory, properties), item, new Item.Properties());
        BASE.put(block, base);
        CASINGS.put(block, casing);
        if (type != null) {
            type.addValidBlock(block);
        }
        if (base != AllBlocks.DEPOT) {
            // Follows Create's configured value for the block this is a copy of.
            BlockStressValues.IMPACTS.register(block, () -> BlockStressValues.getImpact(base));
        }
        return block;
    }

    private static void register(Casing casing) {
        DepotBlock depot = add(casing, "depot", AllBlocks.DEPOT, DepotBlock::new, andesite(MapColor.COLOR_GRAY),
            BlockItem::new, AllBlockEntityTypes.DEPOT);
        DisplaySource.BY_BLOCK.add(depot, AllDisplaySources.ITEM_NAMES);
        MovementBehaviour.REGISTRY.register(depot, AllMovementBehaviours.DEPOT);
        MovingInteractionBehaviour.REGISTRY.register(depot, AllInteractionBehaviours.DEPOT);
        MountedItemStorageType.REGISTRY.register(depot, AllMountedStorageTypes.DEPOT);

        add(casing, "press", AllBlocks.MECHANICAL_PRESS, MechanicalPressBlock::new,
            andesite(MapColor.PODZOL).noOcclusion(), AssemblyOperatorBlockItem::new,
            AllBlockEntityTypes.MECHANICAL_PRESS);
        add(casing, "mixer", AllBlocks.MECHANICAL_MIXER, MechanicalMixerBlock::new,
            andesite(MapColor.STONE).noOcclusion(), AssemblyOperatorBlockItem::new,
            AllBlockEntityTypes.MECHANICAL_MIXER);

        DeployerBlock deployer = add(casing, "deployer", AllBlocks.DEPLOYER, DeployerBlock::new,
            andesite(MapColor.PODZOL).noOcclusion(), AssemblyOperatorBlockItem::new, AllBlockEntityTypes.DEPLOYER);
        MovementBehaviour.REGISTRY.register(deployer, AllMovementBehaviours.DEPLOYER);
        MovingInteractionBehaviour.REGISTRY.register(deployer, AllInteractionBehaviours.DEPLOYER);

        add(casing, "encased_fan", AllBlocks.ENCASED_FAN, EncasedFanBlock::new, andesite(MapColor.PODZOL),
            BlockItem::new, AllBlockEntityTypes.ENCASED_FAN);

        HarvesterBlock harvester = add(casing, "mechanical_harvester", AllBlocks.MECHANICAL_HARVESTER,
            HarvesterBlock::new, andesite(MapColor.METAL).forceSolidOn(), BlockItem::new,
            AllBlockEntityTypes.HARVESTER);
        MovementBehaviour.REGISTRY.register(harvester, AllMovementBehaviours.MECHANICAL_HARVESTER);

        SawBlock saw = add(casing, "mechanical_saw", AllBlocks.MECHANICAL_SAW, SawBlock::new,
            andesite(MapColor.PODZOL), BlockItem::new, AllBlockEntityTypes.SAW);
        MovementBehaviour.REGISTRY.register(saw, AllMovementBehaviours.MECHANICAL_SAW);

        DrillBlock drill = add(casing, "mechanical_drill", AllBlocks.MECHANICAL_DRILL, DrillBlock::new,
            andesite(MapColor.PODZOL), BlockItem::new, AllBlockEntityTypes.DRILL);
        MovementBehaviour.REGISTRY.register(drill, AllMovementBehaviours.MECHANICAL_DRILL);

        PloughBlock plough = add(casing, "mechanical_plough", AllBlocks.MECHANICAL_PLOUGH, PloughBlock::new,
            andesite(MapColor.COLOR_GRAY).forceSolidOn(), BlockItem::new, null);
        MovementBehaviour.REGISTRY.register(plough, AllMovementBehaviours.MECHANICAL_PLOUGH);

        RollerBlock roller = add(casing, "mechanical_roller", AllBlocks.MECHANICAL_ROLLER, RollerBlock::new,
            andesite(MapColor.COLOR_GRAY).noOcclusion(), RollerBlockItem::new, AllBlockEntityTypes.MECHANICAL_ROLLER);
        MovementBehaviour.REGISTRY.register(roller, AllMovementBehaviours.MECHANICAL_ROLLER);

        PortableStorageInterfaceBlock storage = add(casing, "portable_storage_interface",
            AllBlocks.PORTABLE_STORAGE_INTERFACE, PortableStorageInterfaceBlock::forItems, andesite(MapColor.PODZOL),
            BlockItem::new, AllBlockEntityTypes.PORTABLE_STORAGE_INTERFACE);
        MovementBehaviour.REGISTRY.register(storage, AllMovementBehaviours.PORTABLE_STORAGE_INTERFACE);
    }
}
