package fr.iglee42.createcasing.client;

import com.zurrtum.create.client.AllBlockEntityBehaviours;
import com.zurrtum.create.client.AllBlockEntityRenders;
import com.zurrtum.create.client.AllCasings;
import com.zurrtum.create.client.AllModels;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.AllSpriteShifts;
import com.zurrtum.create.client.content.decoration.encasing.EncasedCTBehaviour;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.content.kinetics.simpleRelays.encased.EncasedCogCTBehaviour;
import com.zurrtum.create.client.content.kinetics.simpleRelays.encased.EncasedLargeCogCTBehaviour;
import com.zurrtum.create.client.flywheel.lib.model.Models;
import com.zurrtum.create.client.foundation.block.connected.AllCTTypes;
import com.zurrtum.create.client.infrastructure.model.BracketedKineticBlockModel;
import com.zurrtum.create.client.infrastructure.model.CTModel;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShifter;
import com.zurrtum.create.client.foundation.block.connected.CTType;
import com.zurrtum.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import fr.iglee42.createcasing.CCBlockEntities;
import fr.iglee42.createcasing.CCBlocks;
import fr.iglee42.createcasing.CCMachines;
import fr.iglee42.createcasing.CCTransmissions;
import fr.iglee42.createcasing.block.AutoClutchBlock;
import com.zurrtum.create.client.content.kinetics.transmission.SplitShaftRenderer;
import com.zurrtum.create.client.content.kinetics.transmission.SplitShaftVisual;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.content.kinetics.base.RotatedPillarKineticBlock;
import net.minecraft.client.Minecraft;
import fr.iglee42.createcasing.Casing;
import fr.iglee42.createcasing.CreateCasing;
import com.zurrtum.create.client.infrastructure.model.PipeAttachmentModel;
import com.zurrtum.create.content.fluids.pipes.EncasedPipeBlock;
import com.zurrtum.create.content.kinetics.gearbox.GearboxBlock;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

public class CreateCasingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
		fr.iglee42.createcasing.client.RecolourSpriteSource.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("createcasing", "recolour"));
		fr.iglee42.createcasing.client.FlywheelFirstLoadFix.register();
        CCParts.init();
        CCRelays.init();
        CCFluidClient.init();
        CCBelts.init();
        CCPonder.init();
        // Create draws these with a visual; this keeps the still block model from being drawn under it.
        CCBlocks.SHAFTS.values().forEach(block -> AllModels.register(block, BracketedKineticBlockModel::new));
        CCBlocks.COGWHEELS.values().forEach(block -> AllModels.register(block, BracketedKineticBlockModel::new));
        CCBlocks.LARGE_COGWHEELS.values().forEach(block -> AllModels.register(block, BracketedKineticBlockModel::new));

        casing(CCBlocks.CREATIVE_CASING, casingShift(Casing.CREATIVE));
        casing(CCBlocks.ZINC_CASING, casingShift(Casing.ZINC));
        CCBlocks.ENCASED_SHAFTS.forEach((casing, blocks) -> blocks.forEach(block -> shaft(casing, block)));
        CCBlocks.ENCASED_COGWHEELS.forEach((casing, blocks) -> blocks.forEach(block -> cogwheel(casing, block)));

        CCMachines.GEARBOXES.forEach((casing, block) -> connected(casing, block,
            (s, f) -> f.getAxis() == s.getValue(GearboxBlock.AXIS)));
        CCMachines.ENCASED_PIPES.forEach((casing, block) -> {
            CTSpriteShiftEntry shift = casingShift(casing);
            if (shift == null) {
                AllModels.register(block, PipeAttachmentModel::encased);
                return;
            }
            AllCasings.make(block, shift, (s, f) -> !s.getValue(EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(f)));
            EncasedCTBehaviour behaviour = new EncasedCTBehaviour(shift);
            AllModels.register(block, (state, unbaked) -> new PipeAttachmentModel.Encased(state,
                new CTModel(state, unbaked, behaviour)));
        });

        CCTransmissions.CONFIGURABLE_GEARBOXES.forEach((casing, block) -> {
            CTSpriteShiftEntry shift = casingShift(casing);
            if (shift != null) {
                casing(block, shift);
            }
        });
        CCTransmissions.AUTO_CLUTCHES.forEach((casing, block) -> connected(casing, block,
            (state, face) -> face.getAxis() != state.getValue(RotatedPillarKineticBlock.AXIS)));
        AllBlockEntityRenders.visual(CCTransmissions.AUTO_CLUTCH, SplitShaftRenderer::new, SplitShaftVisual::new);
        AllBlockEntityBehaviours.add(CCTransmissions.AUTO_CLUTCH, KineticAudioBehaviour::new,
            KineticTooltipBehaviour::new);
        AutoClutchBlock.screenOpener = be -> Minecraft.getInstance().gui.setScreen(new AutoClutchScreen(be));

        AllBlockEntityRenders.visual(CCBlockEntities.CREATIVE_COGWHEEL, CreativeCogwheelRenderer::new,
            (context, be, partialTick) -> new SingleAxisRotatingVisual<>(context, be, partialTick, Direction.UP,
                Models.chunkPartial(AllPartialModels.SHAFTLESS_COGWHEEL)));
        AllBlockEntityBehaviours.add(CCBlockEntities.CREATIVE_COGWHEEL, CreativeCogwheelClient::tooltip,
            CreativeCogwheelClient::audio, CreativeCogwheelClient::speed);
    }

    /** Connected textures on the sides of a block that show plain casing. */
    private static void connected(Casing casing, Block block, BiPredicate<BlockState, Direction> sides) {
        CTSpriteShiftEntry shift = casingShift(casing);
        if (shift != null) {
            AllCasings.make(block, shift, sides);
            AllModels.register(block, CTModel.of(new EncasedCTBehaviour(shift)));
        }
    }

    private static void casing(Block block, CTSpriteShiftEntry shift) {
        AllCasings.make(block, shift);
        AllModels.register(block, CTModel.of(new EncasedCTBehaviour(shift)));
    }

    private static void shaft(Casing casing, EncasedShaftBlock block) {
        CTSpriteShiftEntry shift = casingShift(casing);
        if (shift == null) {
            return;
        }
        AllCasings.make(block, shift, (s, f) -> f.getAxis() != s.getValue(EncasedShaftBlock.AXIS));
        AllModels.register(block, CTModel.of(new EncasedCTBehaviour(shift)));
    }

    private static void cogwheel(Casing casing, EncasedCogwheelBlock block) {
        CTSpriteShiftEntry shift = casingShift(casing);
        if (shift == null) {
            return;
        }
        AllCasings.make(block, shift, (s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS) && !s.getValue(
            f.getAxisDirection() == Direction.AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT
                : EncasedCogwheelBlock.BOTTOM_SHAFT));
        if (block.isLargeCog()) {
            AllModels.register(block, CTModel.of(new EncasedLargeCogCTBehaviour(shift)));
            return;
        }
        CTSpriteShiftEntry side = switch (casing) {
            case ANDESITE -> AllSpriteShifts.ANDESITE_ENCASED_COGWHEEL_SIDE;
            case BRASS -> AllSpriteShifts.BRASS_ENCASED_COGWHEEL_SIDE;
            default -> connected(AllCTTypes.VERTICAL, "encased_cogwheel/" + casing.id);
        };
        CTSpriteShiftEntry border = casing == Casing.BRASS ? AllSpriteShifts.BRASS_ENCASED_BORDER
            : AllSpriteShifts.ANDESITE_ENCASED_BORDER;
        AllModels.register(block, CTModel.of(new EncasedCogCTBehaviour(shift, side, border)));
    }

    /** The connected texture of a casing, or null for the two iron blocks that have none. */
    public static @Nullable CTSpriteShiftEntry casingShift(Casing casing) {
        return switch (casing) {
            case ANDESITE -> AllSpriteShifts.ANDESITE_CASING;
            case BRASS -> AllSpriteShifts.BRASS_CASING;
            case COPPER -> AllSpriteShifts.COPPER_CASING;
            case RAILWAY -> AllSpriteShifts.RAILWAY_CASING;
            case SHADOW_STEEL -> AllSpriteShifts.SHADOW_STEEL_CASING;
            case REFINED_RADIANCE -> AllSpriteShifts.REFINED_RADIANCE_CASING;
            case CREATIVE -> AllSpriteShifts.CREATIVE_CASING;
            case ZINC -> connected(AllCTTypes.OMNIDIRECTIONAL, "casing/zinc");
            case INDUSTRIAL_IRON, WEATHERED_IRON -> null;
        };
    }

    static CTSpriteShiftEntry connected(CTType type, String name) {
        return CTSpriteShifter.getCT(type, CreateCasing.asResource("block/" + name),
            CreateCasing.asResource("block/" + name + "_connected"));
    }
}
