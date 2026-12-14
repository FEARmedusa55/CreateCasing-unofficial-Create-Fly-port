package fr.iglee42.createcasing.mixin.client;

import com.zurrtum.create.client.content.kinetics.gearbox.GearboxRenderer;
import fr.iglee42.createcasing.client.CCGearboxShafts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

@Mixin(GearboxRenderer.GearboxRenderState.class)
public class GearboxRenderStateMixin implements CCGearboxShafts {
    @Unique
    private final List<CCGearboxShafts.Shaft> createcasing$shafts = new ArrayList<>();

    @Unique
    private boolean createcasing$configurable;

    @Override
    public boolean createcasing$configurable() {
        return createcasing$configurable;
    }

    @Override
    public void createcasing$setConfigurable(boolean configurable) {
        createcasing$configurable = configurable;
    }

    @Override
    public List<CCGearboxShafts.Shaft> createcasing$shafts() {
        return createcasing$shafts;
    }
}
