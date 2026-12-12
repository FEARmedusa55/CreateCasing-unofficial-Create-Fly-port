package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.decoration.encasing.CasingBlock;
import com.zurrtum.create.content.decoration.encasing.EncasingRegistry;
import com.zurrtum.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import com.zurrtum.create.content.kinetics.simpleRelays.ShaftBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import fr.iglee42.createcasing.block.CreativeCogwheelBlock;
import fr.iglee42.createcasing.block.CustomEncasedCogwheelBlock;
import fr.iglee42.createcasing.block.CustomEncasedShaftBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CCBlocks {
    public static final List<String> WOODS = List.of("oak", "birch", "acacia", "jungle", "dark_oak", "mangrove",
        "cherry", "bamboo", "crimson", "warped");

    /** Shafts added here, by material. */
    public static final Map<String, ShaftBlock> SHAFTS = new LinkedHashMap<>();
    /** Cogwheels added here, by material. */
    public static final Map<String, CogWheelBlock> COGWHEELS = new LinkedHashMap<>();
    public static final Map<String, CogWheelBlock> LARGE_COGWHEELS = new LinkedHashMap<>();

    /** Every encased shaft and encased cogwheel added here, by casing. */
    public static final Map<Casing, List<EncasedShaftBlock>> ENCASED_SHAFTS = new LinkedHashMap<>();
    public static final Map<Casing, List<EncasedCogwheelBlock>> ENCASED_COGWHEELS = new LinkedHashMap<>();

    public static CreativeCogwheelBlock CREATIVE_COGWHEEL;
    public static CasingBlock CREATIVE_CASING;
    public static CasingBlock ZINC_CASING;

    private static BlockBehaviour.Properties andesite(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(color);
    }

    public static void register() {
        CREATIVE_COGWHEEL = Reg.blockItem(Reg.block("creative_cogwheel", CreativeCogwheelBlock::new,
            andesite(MapColor.COLOR_PURPLE).noOcclusion()), BlockItem::new, new Item.Properties().rarity(Rarity.EPIC));
        BlockStressValues.CAPACITIES.register(CREATIVE_COGWHEEL, () -> 16384.0);

        CREATIVE_CASING = casing("creative");
        ZINC_CASING = casing("zinc");

        for (String material : concat(List.of("brass", "copper", "zinc", "mldeg", "glass", "spruce"), WOODS)) {
            BlockBehaviour.Properties properties = andesite(MapColor.METAL).forceSolidOff();
            if (material.equals("glass")) {
                properties.noOcclusion();
            }
            SHAFTS.put(material, Reg.blockItem(Reg.block(material + "_shaft", ShaftBlock::new, properties),
                BlockItem::new, new Item.Properties()));
        }
        for (String material : concat(List.of("andesite", "brass", "copper", "zinc"), WOODS)) {
            COGWHEELS.put(material, cogwheel(material + "_cogwheel", false));
            LARGE_COGWHEELS.put(material, cogwheel(material + "_large_cogwheel", true));
        }

        for (Casing casing : Casing.values()) {
            registerEncased(casing);
        }
    }

    private static void registerEncased(Casing casing) {
        List<EncasedShaftBlock> shafts = new ArrayList<>();
        List<EncasedCogwheelBlock> cogwheels = new ArrayList<>();
        ENCASED_SHAFTS.put(casing, shafts);
        ENCASED_COGWHEELS.put(casing, cogwheels);
        String prefix = casing.id + "_encased_";

        if (!casing.createHasRelays()) {
            EncasedShaftBlock shaft = Reg.block(prefix + "shaft", p -> new EncasedShaftBlock(p, casing.block()),
                andesite(MapColor.PODZOL));
            EncasingRegistry.addVariant(AllBlocks.SHAFT, shaft);
            shafts.add(shaft);
            for (boolean large : new boolean[]{false, true}) {
                EncasedCogwheelBlock cog = Reg.block(prefix + (large ? "large_cogwheel" : "cogwheel"),
                    p -> new EncasedCogwheelBlock(p, large, casing.block()), andesite(MapColor.PODZOL));
                EncasingRegistry.addVariant(large ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL, cog);
                cogwheels.add(cog);
            }
        }

        SHAFTS.forEach((material, shaft) -> {
            CustomEncasedShaftBlock block = Reg.block(prefix + material + "_shaft",
                p -> new CustomEncasedShaftBlock(p, casing.block(), shaft, material), andesite(MapColor.PODZOL));
            EncasingRegistry.addVariant(shaft, block);
            shafts.add(block);
        });
        COGWHEELS.forEach((material, cogwheel) -> cogwheels.add(encasedCog(casing, material, cogwheel, false)));
        LARGE_COGWHEELS.forEach((material, cogwheel) -> cogwheels.add(encasedCog(casing, material, cogwheel, true)));
    }

    private static EncasedCogwheelBlock encasedCog(Casing casing, String material, CogWheelBlock cogwheel,
                                                   boolean large) {
        CustomEncasedCogwheelBlock block = Reg.block(
            casing.id + "_encased_" + material + (large ? "_large_cogwheel" : "_cogwheel"),
            p -> new CustomEncasedCogwheelBlock(p, large, casing.block(), cogwheel, material),
            andesite(MapColor.PODZOL));
        EncasingRegistry.addVariant(cogwheel, block);
        return block;
    }

    private static CasingBlock casing(String name) {
        return Reg.blockItem(Reg.block(name + "_casing", CasingBlock::new,
            andesite(MapColor.PODZOL).sound(SoundType.WOOD)), BlockItem::new, new Item.Properties());
    }

    private static CogWheelBlock cogwheel(String name, boolean large) {
        return Reg.blockItem(Reg.block(name, p -> large ? CogWheelBlock.large(p) : CogWheelBlock.small(p),
            andesite(MapColor.DIRT).sound(SoundType.WOOD)), CogwheelBlockItem::new, new Item.Properties());
    }

    private static List<String> concat(List<String> a, List<String> b) {
        List<String> all = new ArrayList<>(a);
        all.addAll(b);
        return all;
    }
}
