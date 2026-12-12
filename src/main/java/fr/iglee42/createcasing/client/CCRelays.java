package fr.iglee42.createcasing.client;

import fr.iglee42.createcasing.CCBlocks;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/** Which material each of this mod's unencased shafts and cogwheels is made of. */
public class CCRelays {
    private static final Map<Block, String> MATERIALS = new IdentityHashMap<>();

    static void init() {
        CCBlocks.SHAFTS.forEach((material, block) -> MATERIALS.put(block, material));
        CCBlocks.COGWHEELS.forEach((material, block) -> MATERIALS.put(block, material));
        CCBlocks.LARGE_COGWHEELS.forEach((material, block) -> MATERIALS.put(block, material));
    }

    public static @Nullable String material(Block block) {
        return MATERIALS.get(block);
    }
}
