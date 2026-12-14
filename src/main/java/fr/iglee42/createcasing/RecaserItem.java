package fr.iglee42.createcasing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** The recaser as an item; what it does is in {@link Recaser}. */
public class RecaserItem extends Item {
    public RecaserItem(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatableWithFallback("createcasing.recaser.use",
            "Right-click a block to change its casing or material").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatableWithFallback("createcasing.recaser.cost",
            "Uses one sheet of the new one, from your off hand or inventory").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatableWithFallback("createcasing.recaser.tank",
            "Sneak on a tank to change the whole tank, one sheet per block").withStyle(ChatFormatting.DARK_GRAY));
    }
}
