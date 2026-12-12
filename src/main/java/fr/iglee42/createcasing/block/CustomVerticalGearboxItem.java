package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.gearbox.VerticalGearboxItem;
import net.minecraft.world.level.block.Block;

public class CustomVerticalGearboxItem extends VerticalGearboxItem {
    private final Block gearbox;

    public CustomVerticalGearboxItem(Properties properties, Block gearbox) {
        super(properties);
        this.gearbox = gearbox;
    }

    @Override
    public Block getBlock() {
        return gearbox;
    }
}
