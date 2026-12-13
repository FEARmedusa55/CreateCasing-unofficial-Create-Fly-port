package fr.iglee42.createcasing.client;

import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import fr.iglee42.createcasing.CCActors;
import fr.iglee42.createcasing.CCBlocks;
import fr.iglee42.createcasing.Casing;
import fr.iglee42.createcasing.CreateCasing;

import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/** Models of the moving parts, by material. */
public class CCParts {
    public static final Map<String, PartialModel> SHAFT = new HashMap<>();
    public static final Map<String, PartialModel> COGWHEEL = new HashMap<>();
    public static final Map<String, PartialModel> SHAFTLESS_COGWHEEL = new HashMap<>();
    public static final Map<String, PartialModel> SHAFTLESS_LARGE_COGWHEEL = new HashMap<>();
    public static final PartialModel CREATIVE_COGWHEEL = part("creative_cogwheel/block");

    public static final Map<Casing, PartialModel> MECHANICAL_MIXER_HEAD = new HashMap<>();
    public static final Map<Casing, PartialModel> DRILL_HEAD = new HashMap<>();
    public static final Map<Casing, PartialModel> ROLLER_FRAME = new HashMap<>();

    /** The part for the casing of this block, or Create's own for any block not added here. */
    public static PartialModel own(Map<Casing, PartialModel> parts, BlockState state, PartialModel original) {
        Casing casing = CCActors.casing(state);
        return casing == null ? original : parts.getOrDefault(casing, original);
    }

    public static void init() {
        for (Casing casing : Casing.values()) {
            if (casing != Casing.ANDESITE) {
                MECHANICAL_MIXER_HEAD.put(casing, part("mixer/" + casing.id + "/head"));
                DRILL_HEAD.put(casing, part("mechanical_drill/" + casing.id + "/head"));
                ROLLER_FRAME.put(casing, part("mechanical_roller/" + casing.id + "/frame"));
            }
        }
        CCBlocks.SHAFTS.keySet().forEach(material -> SHAFT.put(material, part("shaft/" + material)));
        CCBlocks.COGWHEELS.keySet().forEach(material -> {
            COGWHEEL.put(material, part("cogwheel/" + material));
            SHAFTLESS_COGWHEEL.put(material, part("cogwheel_shaftless/" + material));
            SHAFTLESS_LARGE_COGWHEEL.put(material, part("large_cogwheel_shaftless/" + material));
        });
    }

    private static PartialModel part(String path) {
        return PartialModel.of(CreateCasing.asResource("block/" + path));
    }
}
