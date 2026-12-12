package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlocks;
import net.minecraft.world.level.block.Block;

import java.util.Locale;
import java.util.function.Supplier;

/** A casing that things can be wrapped in. Creative and zinc casings are added by this mod. */
public enum Casing {
    ANDESITE(() -> AllBlocks.ANDESITE_CASING),
    BRASS(() -> AllBlocks.BRASS_CASING),
    COPPER(() -> AllBlocks.COPPER_CASING),
    RAILWAY(() -> AllBlocks.RAILWAY_CASING),
    SHADOW_STEEL(() -> AllBlocks.SHADOW_STEEL_CASING),
    REFINED_RADIANCE(() -> AllBlocks.REFINED_RADIANCE_CASING),
    CREATIVE(() -> CCBlocks.CREATIVE_CASING),
    INDUSTRIAL_IRON(() -> AllBlocks.INDUSTRIAL_IRON_BLOCK),
    WEATHERED_IRON(() -> AllBlocks.WEATHERED_IRON_BLOCK),
    ZINC(() -> CCBlocks.ZINC_CASING);

    public final String id = name().toLowerCase(Locale.ROOT);
    private final Supplier<Block> block;

    Casing(Supplier<Block> block) {
        this.block = block;
    }

    public Block block() {
        return block.get();
    }

    /** Create already has the encased Create shaft and cogwheels for these two. */
    public boolean createHasRelays() {
        return this == ANDESITE || this == BRASS;
    }
}
