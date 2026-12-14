package fr.iglee42.createcasing;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class CreateCasing implements ModInitializer {
    public static final String MODID = "createcasing";

    public static Identifier asResource(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    @Override
    public void onInitialize() {
        CCBlocks.register();
        CCBlockEntities.register();
        CCMachines.register();
        CCActors.register();
        CCFluids.register();
        CCTransmissions.register();
        Recaser.register();
        CCItems.register();
    }
}
