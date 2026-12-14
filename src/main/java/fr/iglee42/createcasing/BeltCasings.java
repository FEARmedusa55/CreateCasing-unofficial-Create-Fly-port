package fr.iglee42.createcasing;

import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Belts in the casings Create cannot put on them. To Create such a belt is andesite cased; which casing it really
 * wears is kept beside that, on the block entity.
 */
public final class BeltCasings {
    /** Andesite and brass are Create's own. */
    public static final List<Casing> CASINGS = List.of(Casing.COPPER, Casing.RAILWAY, Casing.SHADOW_STEEL,
        Casing.REFINED_RADIANCE, Casing.CREATIVE, Casing.INDUSTRIAL_IRON, Casing.WEATHERED_IRON, Casing.ZINC);

    /** Added to Create's belt block entity. */
    public interface Holder {
        @Nullable Casing createcasing$getCasing();

        void createcasing$setCasing(@Nullable Casing casing);
    }

    private BeltCasings() {
    }

    public static @Nullable Casing of(Object belt) {
        return belt instanceof Holder holder ? holder.createcasing$getCasing() : null;
    }
}
