package fr.iglee42.createcasing.client;

import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.AllBlockEntityBehaviours;
import com.zurrtum.create.client.AllBlockEntityRenders;
import com.zurrtum.create.client.AllCasings;
import com.zurrtum.create.client.AllCTBehaviours;
import com.zurrtum.create.client.AllModels;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.decoration.encasing.EncasedCTBehaviour;
import com.zurrtum.create.client.content.fluids.tank.FluidTankCTBehaviour;
import com.zurrtum.create.client.content.fluids.tank.FluidTankRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.foundation.block.connected.AllCTTypes;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.FluidTankTooltipBehaviour;
import com.zurrtum.create.client.infrastructure.model.CTModel;
import com.zurrtum.create.client.infrastructure.model.FluidTankModel;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.zurrtum.create.content.fluids.pipes.EncasedPipeBlock;
import fr.iglee42.createcasing.CCFluids;
import fr.iglee42.createcasing.CCMachines;
import fr.iglee42.createcasing.CreateCasing;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

public class CCFluidClient {
    /** For each of our blocks, what to draw in place of each of Create's copper parts. */
    private static final Map<net.minecraft.world.level.block.Block, Map<PartialModel, PartialModel>> SWAPS =
        new IdentityHashMap<>();

    /** The part to draw for this block where Create would draw the given one. */
    public static PartialModel swap(PartialModel original, BlockState state) {
        Map<PartialModel, PartialModel> parts = SWAPS.get(state.getBlock());
        return parts == null ? original : parts.getOrDefault(original, original);
    }

    private static PartialModel partial(String path) {
        return PartialModel.of(CreateCasing.asResource("block/" + path));
    }

    static void init() {
        CCFluids.SETS.values().forEach(CCFluidClient::init);
        CCMachines.CHAIN_CONVEYORS.forEach((casing, block) -> swaps(block,
            AllPartialModels.CHAIN_CONVEYOR_SHAFT, partial("chain_conveyor/" + casing.id + "/shaft"),
            AllPartialModels.CHAIN_CONVEYOR_GUARD, partial("chain_conveyor/" + casing.id + "/guard")));
    }

    private static void init(CCFluids.Set set) {
        String material = set.material;

        Map<ComponentPartials, Map<Direction, PartialModel>> attachments = new EnumMap<>(ComponentPartials.class);
        for (ComponentPartials type : ComponentPartials.values()) {
            Map<Direction, PartialModel> byDirection = new EnumMap<>(Direction.class);
            for (Direction d : Iterate.directions) {
                byDirection.put(d, partial("fluid_pipe/" + material + "/" + type.name().toLowerCase(Locale.ROOT)
                    + "/" + d.getSerializedName()));
            }
            attachments.put(type, byDirection);
        }
        PartialModel casing = partial("fluid_pipe/" + material + "/casing");

        for (var block : new net.minecraft.world.level.block.Block[]{set.pipe, set.glassPipe, set.pump,
            set.valve, set.smartPipe}) {
            AllModels.register(block, (state, unbaked) -> new MaterialPipeModel(state, unbaked, attachments, casing));
        }
        set.encasedPipes.forEach((casingType, block) -> {
            CTSpriteShiftEntry shift = CreateCasingClient.casingShift(casingType);
            if (shift != null) {
                AllCasings.make(block, shift,
                    (s, f) -> !s.getValue(EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(f)));
            }
            var behaviour = shift == null ? AllCTBehaviours.COPPER_CASING : new EncasedCTBehaviour(shift);
            AllModels.register(block, (state, unbaked) -> new MaterialPipeModel.Encased(state,
                new CTModel(state, unbaked, behaviour), attachments, casing));
        });

        var tankBehaviour = new FluidTankCTBehaviour(
            CreateCasingClient.connected(AllCTTypes.RECTANGLE, "fluid_tank/" + material),
            CreateCasingClient.connected(AllCTTypes.RECTANGLE_WITHOUT_SINGLE, "fluid_tank_top/" + material),
            CreateCasingClient.connected(AllCTTypes.RECTANGLE_WITHOUT_SINGLE, "fluid_tank_inner/" + material));
        AllModels.register(set.tank, (state, unbaked) -> new FluidTankModel(state, unbaked, tankBehaviour));
        AllBlockEntityRenders.render(set.tankType, FluidTankRenderer::new);
        AllBlockEntityBehaviours.add(set.tankType, FluidTankTooltipBehaviour::new);

        swaps(set.tank,
            AllPartialModels.BOILER_GAUGE, partial("steam_engine/" + material + "/gauge"),
            AllPartialModels.BOILER_GAUGE_DIAL, partial("steam_engine/" + material + "/gauge_dial"));
        swaps(set.valveHandle, AllPartialModels.VALVE_HANDLE, partial(material + "_valve_handle"));
        swaps(set.hosePulley,
            AllPartialModels.HOSE_MAGNET, partial("hose_pulley/" + material + "/pulley_magnet"),
            AllPartialModels.HOSE_HALF_MAGNET, partial("hose_pulley/" + material + "/rope_half_magnet"));
        swaps(set.fluidInterface, AllPartialModels.PORTABLE_FLUID_INTERFACE_TOP,
            partial("portable_fluid_interface/" + material + "/block_top"));
        swaps(set.spout, AllPartialModels.SPOUT_BOTTOM, partial("spout/" + material + "/bottom"));
    }

    private static void swaps(net.minecraft.world.level.block.Block block, PartialModel... pairs) {
        Map<PartialModel, PartialModel> map = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        SWAPS.put(block, map);
    }
}
