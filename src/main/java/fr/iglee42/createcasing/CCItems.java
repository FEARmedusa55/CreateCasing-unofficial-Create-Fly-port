package fr.iglee42.createcasing;

import com.zurrtum.create.content.processing.sequenced.SequencedAssemblyItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.List;

public class CCItems {
    public static void register() {
        for (String sheet : List.of("andesite", "zinc", "shadow_steel", "refined_radiance", "industrial_iron",
            "weathered_iron", "chorium")) {
            Reg.item(sheet + "_sheet", Item::new, new Item.Properties());
        }
        Reg.item("chorium_ingot", Item::new, new Item.Properties().rarity(Rarity.EPIC));
        Reg.item("processing_chorium", SequencedAssemblyItem::new, new Item.Properties().rarity(Rarity.EPIC));

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CreateCasing.asResource("main"),
            FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.createcasing.base"))
                .icon(() -> new ItemStack(CCBlocks.ZINC_CASING))
                .displayItems((parameters, output) -> Reg.TAB_ITEMS.forEach(output::accept))
                .build());
    }
}
