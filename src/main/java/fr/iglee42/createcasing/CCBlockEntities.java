package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlockEntityTypes;
import fr.iglee42.createcasing.block.CreativeCogwheelBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class CCBlockEntities {
    public static BlockEntityType<CreativeCogwheelBlockEntity> CREATIVE_COGWHEEL;

    public static void register() {
        CREATIVE_COGWHEEL = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateCasing.asResource("creative_cogwheel"),
            FabricBlockEntityTypeBuilder.create(CreativeCogwheelBlockEntity::new, CCBlocks.CREATIVE_COGWHEEL).build());

        // Everything else reuses Create's block entities, so their renderers and behaviour come with them.
        CCBlocks.SHAFTS.values().forEach(AllBlockEntityTypes.BRACKETED_KINETIC::addValidBlock);
        CCBlocks.COGWHEELS.values().forEach(AllBlockEntityTypes.BRACKETED_KINETIC::addValidBlock);
        CCBlocks.LARGE_COGWHEELS.values().forEach(AllBlockEntityTypes.BRACKETED_KINETIC::addValidBlock);
        CCBlocks.ENCASED_SHAFTS.values()
            .forEach(list -> list.forEach(AllBlockEntityTypes.ENCASED_SHAFT::addValidBlock));
        CCBlocks.ENCASED_COGWHEELS.values().forEach(list -> list.forEach(block -> (block.isLargeCog()
            ? AllBlockEntityTypes.ENCASED_LARGE_COGWHEEL : AllBlockEntityTypes.ENCASED_COGWHEEL).addValidBlock(block)));
    }
}
