package fr.iglee42.createcasing.client;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.infrastructure.model.PipeAttachmentModel;
import com.zurrtum.create.client.infrastructure.model.WrapperBlockStateModel;
import com.zurrtum.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.zurrtum.create.content.fluids.pipes.FluidPipeBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Create's pipe model with this material's rims, drains and casing window. */
public class MaterialPipeModel extends PipeAttachmentModel {
    private final Map<ComponentPartials, Map<Direction, PartialModel>> attachments;
    private final PartialModel casing;

    public MaterialPipeModel(BlockState state, UnbakedRoot unbaked,
                             Map<ComponentPartials, Map<Direction, PartialModel>> attachments, PartialModel casing) {
        super(state, unbaked);
        this.attachments = attachments;
        this.casing = casing;
    }

    @Override
    public void addPartsWithInfo(BlockAndTintGetter world, BlockPos pos, BlockState state, RandomSource random,
                                 List<BlockStateModelPart> parts) {
        collectModelParts(world, pos, state, random, parts);
        Optional.ofNullable(BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE))
            .map(BracketedBlockEntityBehaviour::getBracket)
            .map(bracket -> Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(bracket))
            .ifPresent(model -> model.collectParts(random, parts));
        FluidTransportBehaviour transport = BlockEntityBehaviour.get(world, pos, FluidTransportBehaviour.TYPE);
        if (transport != null) {
            for (Direction direction : Iterate.directions) {
                for (ComponentPartials partial :
                    transport.getRenderedRimAttachment(world, pos, state, direction).partials) {
                    attachments.get(partial).get(direction).get().collectParts(random, parts);
                }
            }
        }
        if (FluidPipeBlock.shouldDrawCasing(world, pos, state)) {
            casing.get().collectParts(random, parts);
        }
    }

    /** The same around a casing: the casing is drawn first. */
    public static class Encased extends MaterialPipeModel {
        public Encased(BlockState state, UnbakedRoot unbaked,
                       Map<ComponentPartials, Map<Direction, PartialModel>> attachments, PartialModel casing) {
            super(state, unbaked, attachments, casing);
        }

        @Override
        protected void collectModelParts(BlockAndTintGetter world, BlockPos pos, BlockState state,
                                         RandomSource random, List<BlockStateModelPart> parts) {
            ((WrapperBlockStateModel) model).addPartsWithInfo(world, pos, state, random, parts);
        }
    }
}
