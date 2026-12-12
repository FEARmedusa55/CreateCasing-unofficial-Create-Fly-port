package fr.iglee42.createcasing.client;

import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import fr.iglee42.createcasing.CCBlocks;
import fr.iglee42.createcasing.CreateCasing;

import java.util.HashMap;
import java.util.Map;

/** Models of the moving parts, by material. */
public class CCParts {
    public static final Map<String, PartialModel> SHAFT = new HashMap<>();
    public static final Map<String, PartialModel> COGWHEEL = new HashMap<>();
    public static final Map<String, PartialModel> SHAFTLESS_COGWHEEL = new HashMap<>();
    public static final Map<String, PartialModel> SHAFTLESS_LARGE_COGWHEEL = new HashMap<>();
    public static final PartialModel CREATIVE_COGWHEEL = part("creative_cogwheel/block");

    public static void init() {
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
