package fr.iglee42.createcasing.client;

import com.zurrtum.create.Create;
import com.zurrtum.create.client.infrastructure.ponder.AllCreatePonderTags;
import com.zurrtum.create.client.infrastructure.ponder.scenes.*;
import com.zurrtum.create.client.infrastructure.ponder.scenes.fluid.*;
import com.zurrtum.create.client.infrastructure.ponder.scenes.highLogistics.FrogAndConveyorScenes;
import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import fr.iglee42.createcasing.CCActors;
import fr.iglee42.createcasing.CCBlocks;
import fr.iglee42.createcasing.CCFluids;
import fr.iglee42.createcasing.CCMachines;
import fr.iglee42.createcasing.CCTransmissions;
import fr.iglee42.createcasing.CreateCasing;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Create's own Ponder scenes on this mod's copies of its blocks, and the original's three scenes. */
public class CCPonder {
    static void init() {
        // Create's scenes and their text are under Create's name.
        PonderIndex.addPlugin(new PonderPlugin() {
            @Override
            public String getModId() {
                return Create.MOD_ID;
            }

            @Override
            public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
                register(helper.withKeyFunction(BuiltInRegistries.ITEM::getKey));
            }
        });
        PonderIndex.addPlugin(new PonderPlugin() {
            @Override
            public String getModId() {
                return CreateCasing.MODID;
            }

            @Override
            public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
                registerOwn(helper.withKeyFunction(BuiltInRegistries.ITEM::getKey));
            }
        });
    }

    private static List<Item> items(Iterable<? extends Block> blocks) {
        List<Item> items = new ArrayList<>();
        blocks.forEach(block -> items.add(block.asItem()));
        return items;
    }

    private static List<Item> fluid(Function<CCFluids.Set, Block> block) {
        return items(CCFluids.SETS.values().stream().map(block).toList());
    }

    private static List<Item> actor(Block createBlock) {
        return items(BuiltInRegistries.BLOCK.stream()
            .filter(block -> CCActors.standsFor(block.defaultBlockState(), createBlock)).toList());
    }

    private static void register(PonderSceneRegistrationHelper<Item> helper) {
        Identifier relays = AllCreatePonderTags.KINETIC_RELAYS;
        Identifier appliances = AllCreatePonderTags.KINETIC_APPLIANCES;
        Identifier actors = AllCreatePonderTags.CONTRAPTION_ACTOR;
        Identifier fluids = AllCreatePonderTags.FLUIDS;

        helper.forComponents(items(CCMachines.GEARBOXES.values()))
            .addStoryBoard("gearbox", KineticsScenes::gearbox, relays);
        helper.forComponents(items(CCMachines.CLUTCHES.values()))
            .addStoryBoard("clutch", KineticsScenes::clutch, relays);
        helper.forComponents(items(CCMachines.GEARSHIFTS.values()))
            .addStoryBoard("gearshift", KineticsScenes::gearshift, relays);
        helper.forComponents(items(CCMachines.CHAIN_DRIVES.values()))
            .addStoryBoard("chain_drive/relay", ChainDriveScenes::chainDriveAsRelay)
            .addStoryBoard("chain_drive/gearshift", ChainDriveScenes::adjustableChainGearshift);
        helper.forComponents(items(CCMachines.CHAIN_GEARSHIFTS.values()))
            .addStoryBoard("chain_drive/gearshift", ChainDriveScenes::adjustableChainGearshift);
        helper.forComponents(items(CCMachines.CHAIN_CONVEYORS.values()))
            .addStoryBoard("high_logistics/chain_conveyor", FrogAndConveyorScenes::conveyor);

        helper.forComponents(actor(com.zurrtum.create.AllBlocks.DEPOT))
            .addStoryBoard("depot", BeltScenes::depot);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.MECHANICAL_PRESS))
            .addStoryBoard("mechanical_press/pressing", ProcessingScenes::pressing)
            .addStoryBoard("mechanical_press/compacting", ProcessingScenes::compacting);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.MECHANICAL_MIXER))
            .addStoryBoard("mechanical_mixer/mixing", ProcessingScenes::mixing);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.DEPLOYER))
            .addStoryBoard("deployer/filter", DeployerScenes::filter, appliances)
            .addStoryBoard("deployer/modes", DeployerScenes::modes)
            .addStoryBoard("deployer/processing", DeployerScenes::processing)
            .addStoryBoard("deployer/redstone", DeployerScenes::redstone)
            .addStoryBoard("deployer/contraption", DeployerScenes::contraption, actors);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.PORTABLE_STORAGE_INTERFACE))
            .addStoryBoard("portable_interface/transfer", MovementActorScenes::psiTransfer, actors)
            .addStoryBoard("portable_interface/redstone", MovementActorScenes::psiRedstone);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.ENCASED_FAN))
            .addStoryBoard("fan/direction", FanScenes::direction, appliances)
            .addStoryBoard("fan/processing", FanScenes::processing);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.MECHANICAL_HARVESTER))
            .addStoryBoard("harvester", MovementActorScenes::harvester);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.MECHANICAL_PLOUGH))
            .addStoryBoard("plough", MovementActorScenes::plough);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.MECHANICAL_ROLLER))
            .addStoryBoard("mechanical_roller/clear_and_pave", RollerScenes::clearAndPave)
            .addStoryBoard("mechanical_roller/fill", RollerScenes::fill);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.MECHANICAL_SAW))
            .addStoryBoard("mechanical_saw/processing", MechanicalSawScenes::processing, appliances)
            .addStoryBoard("mechanical_saw/breaker", MechanicalSawScenes::treeCutting)
            .addStoryBoard("mechanical_saw/contraption", MechanicalSawScenes::contraption, actors);
        helper.forComponents(actor(com.zurrtum.create.AllBlocks.MECHANICAL_DRILL))
            .addStoryBoard("mechanical_drill/breaker", MechanicalDrillScenes::breaker, appliances)
            .addStoryBoard("mechanical_drill/contraption", MechanicalDrillScenes::contraption, actors);

        helper.forComponents(fluid(s -> s.pipe))
            .addStoryBoard("fluid_pipe/flow", PipeScenes::flow, fluids)
            .addStoryBoard("fluid_pipe/interaction", PipeScenes::interaction)
            .addStoryBoard("fluid_pipe/encasing", PipeScenes::encasing);
        helper.forComponents(fluid(s -> s.pump))
            .addStoryBoard("mechanical_pump/flow", PumpScenes::flow, fluids, appliances)
            .addStoryBoard("mechanical_pump/speed", PumpScenes::speed);
        helper.forComponents(fluid(s -> s.valve))
            .addStoryBoard("fluid_valve", PipeScenes::valve, fluids, appliances);
        helper.forComponents(fluid(s -> s.smartPipe))
            .addStoryBoard("smart_pipe", PipeScenes::smart, fluids);
        helper.forComponents(fluid(s -> s.tank))
            .addStoryBoard("fluid_tank/storage", FluidTankScenes::storage, fluids)
            .addStoryBoard("fluid_tank/sizes", FluidTankScenes::sizes);
        helper.forComponents(fluid(s -> s.hosePulley))
            .addStoryBoard("hose_pulley/intro", HosePulleyScenes::intro, fluids, appliances)
            .addStoryBoard("hose_pulley/level", HosePulleyScenes::level)
            .addStoryBoard("hose_pulley/infinite", HosePulleyScenes::infinite);
        helper.forComponents(fluid(s -> s.spout)).addStoryBoard("spout", SpoutScenes::filling, fluids);
        helper.forComponents(fluid(s -> s.drain)).addStoryBoard("item_drain", DrainScenes::emptying, fluids);
        helper.forComponents(fluid(s -> s.fluidInterface))
            .addStoryBoard("portable_interface/transfer_fluid", FluidMovementActorScenes::transfer, fluids, actors)
            .addStoryBoard("portable_interface/redstone_fluid", MovementActorScenes::psiRedstone);
        helper.forComponents(fluid(s -> s.whistle)).addStoryBoard("steam_whistle", SteamScenes::whistle);
        helper.forComponents(fluid(s -> s.engine)).addStoryBoard("steam_engine", SteamScenes::engine);
        helper.forComponents(fluid(s -> s.valveHandle))
            .addStoryBoard("valve_handle", KineticsScenes::valveHandle, AllCreatePonderTags.KINETIC_SOURCES);
    }

    private static void registerOwn(PonderSceneRegistrationHelper<Item> helper) {
        helper.forComponents(CCBlocks.CREATIVE_COGWHEEL.asItem())
            .addStoryBoard("creative_cogwheel", CCPonderScenes::creativeCogwheel,
                AllCreatePonderTags.KINETIC_SOURCES);
        helper.forComponents(items(CCTransmissions.CONFIGURABLE_GEARBOXES.values()))
            .addStoryBoard("configurable_gearbox", CCPonderScenes::configurableGearbox,
                AllCreatePonderTags.KINETIC_RELAYS);
        helper.forComponents(items(CCTransmissions.AUTO_CLUTCHES.values()))
            .addStoryBoard("auto_clutch", CCPonderScenes::autoClutch, AllCreatePonderTags.KINETIC_RELAYS);
    }
}
