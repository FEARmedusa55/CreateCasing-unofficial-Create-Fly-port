package fr.iglee42.createcasing.client;

import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.catnip.render.SpriteShiftMap;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.belt.BeltBlock;
import fr.iglee42.createcasing.BeltCasings;
import fr.iglee42.createcasing.Casing;
import fr.iglee42.createcasing.CreateCasing;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import com.zurrtum.create.client.foundation.model.SimpleModelPart;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.Map;

/** The belt casing textures and covers in our materials. */
public final class CCBelts {
    private static final Map<Casing, SpriteShiftMap> TEXTURES = new EnumMap<>(Casing.class);
    private static final Map<Casing, PartialModel[]> COVERS = new EnumMap<>(Casing.class);

    static void init() {
        for (Casing casing : BeltCasings.CASINGS) {
            TEXTURES.put(casing, SpriteShiftMap.create(map -> {
                for (int i = 1; i < 16; i++) {
                    map.add(Identifier.fromNamespaceAndPath("create", "block/belt/brass_casing_" + i),
                        CreateCasing.asResource("block/belt/" + casing.id + "_casing_" + i));
                }
            }));
            COVERS.put(casing, new PartialModel[]{cover(casing, "x"), cover(casing, "z")});
        }
    }

    private static PartialModel cover(Casing casing, String axis) {
        return PartialModel.of(CreateCasing.asResource("block/belt_cover/" + casing.id + "_belt_cover_" + axis));
    }

    public static PartialModel cover(Casing casing, BlockState belt) {
        boolean alongX = belt.getValue(BeltBlock.HORIZONTAL_FACING).getAxis() == Direction.Axis.X;
        return COVERS.get(casing)[alongX ? 0 : 1];
    }

    public static BlockStateModelPart retexture(BlockStateModelPart part, Casing casing) {
        SpriteShiftMap textures = TEXTURES.get(casing);
        QuadCollection.Builder builder = new QuadCollection.Builder();
        for (BakedQuad quad : part.getQuads(null)) {
            builder.addUnculledFace(textures.replaceQuad(quad));
        }
        for (Direction direction : Iterate.directions) {
            for (BakedQuad quad : part.getQuads(direction)) {
                builder.addCulledFace(direction, textures.replaceQuad(quad));
            }
        }
        return new SimpleModelPart(builder.build(), part.useAmbientOcclusion(), part.particleMaterial());
    }
}
