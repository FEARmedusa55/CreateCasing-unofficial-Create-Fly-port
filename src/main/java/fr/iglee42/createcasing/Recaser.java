package fr.iglee42.createcasing;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour;
import com.zurrtum.create.content.fluids.tank.FluidTankBlock;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Right-click a block with the recaser to put it in another casing or material, paid with that material's sheet. The
 * sheet in the off hand is used, or else the first one in the inventory.
 */
public final class Recaser {
    public static Item ITEM;

    /** Blocks that stand for one another: set (casing or material) to kind of block to block. */
    private static final class Family {
        final Map<String, Map<String, Block>> sets = new LinkedHashMap<>();
        final Map<Block, String[]> blocks = new LinkedHashMap<>();

        void add(String set, String kind, Block block) {
            sets.computeIfAbsent(set, k -> new LinkedHashMap<>()).put(kind, block);
            blocks.put(block, new String[]{set, kind});
        }
    }

    private static Family casings;
    private static Family fluids;

    /** Which sheet tag (under c:plates) pays for a set. */
    private static final Map<String, String> PLATES = new LinkedHashMap<>();

    static {
        PLATES.put("andesite", "andesite_alloy");
        PLATES.put("brass", "brass");
        PLATES.put("copper", "copper");
        PLATES.put("zinc", "zinc");
        PLATES.put("railway", "obsidian");
        PLATES.put("shadow_steel", "shadow_steel");
        PLATES.put("refined_radiance", "refined_radiance");
        PLATES.put("creative", "chorium");
        PLATES.put("industrial_iron", "industrial_iron");
        PLATES.put("weathered_iron", "weathered_iron");
    }

    private static final List<String> MACHINES = List.of("depot", "press", "mixer", "deployer", "encased_fan",
        "mechanical_harvester", "mechanical_saw", "mechanical_drill", "mechanical_plough", "mechanical_roller",
        "portable_storage_interface", "gearbox", "clutch", "gearshift", "configurable_gearbox", "automatic_clutch",
        "encased_chain_drive", "adjustable_chain_gearshift", "chain_conveyor");

    static void register() {
        ITEM = Reg.item("recaser", RecaserItem::new, new Item.Properties().stacksTo(1));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).is(ITEM) || player.isSpectator()
                || !player.mayBuild()) {
                return InteractionResult.PASS;
            }
            return use(level, hit.getBlockPos(), player);
        });
    }

    private static void collect() {
        casings = new Family();
        fluids = new Family();
        Block[] copper = {AllBlocks.FLUID_PIPE, AllBlocks.GLASS_FLUID_PIPE, AllBlocks.MECHANICAL_PUMP,
            AllBlocks.SMART_FLUID_PIPE, AllBlocks.FLUID_VALVE, AllBlocks.FLUID_TANK, AllBlocks.HOSE_PULLEY,
            AllBlocks.ITEM_DRAIN, AllBlocks.PORTABLE_FLUID_INTERFACE, AllBlocks.STEAM_ENGINE,
            AllBlocks.STEAM_WHISTLE, AllBlocks.SPOUT};
        for (Block block : copper) {
            fluids.add("copper", BuiltInRegistries.BLOCK.getKey(block).getPath(), block);
        }
        fluids.add("copper", "valve_handle", AllBlocks.COPPER_VALVE_HANDLE);
        for (String material : CCFluids.MATERIALS) {
            for (String kind : List.copyOf(fluids.sets.get("copper").keySet())) {
                fluids.add(material, kind, BuiltInRegistries.BLOCK.getValue(
                    CreateCasing.asResource(material + "_" + kind)));
            }
        }

        for (Block block : BuiltInRegistries.BLOCK) {
            var id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(CreateCasing.MODID) || fluids.blocks.containsKey(block)) {
                continue;
            }
            for (Casing casing : Casing.values()) {
                if (id.getPath().startsWith(casing.id + "_")) {
                    String kind = id.getPath().substring(casing.id.length() + 1);
                    if (kind.startsWith("encased_") || MACHINES.contains(kind)) {
                        casings.add(casing.id, kind, block);
                    }
                }
            }
        }
        // The blocks Create itself already has in a casing.
        Map<String, Block> andesite = new LinkedHashMap<>();
        andesite.put("encased_shaft", AllBlocks.ANDESITE_ENCASED_SHAFT);
        andesite.put("encased_cogwheel", AllBlocks.ANDESITE_ENCASED_COGWHEEL);
        andesite.put("encased_large_cogwheel", AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL);
        andesite.put("depot", AllBlocks.DEPOT);
        andesite.put("press", AllBlocks.MECHANICAL_PRESS);
        andesite.put("mixer", AllBlocks.MECHANICAL_MIXER);
        andesite.put("deployer", AllBlocks.DEPLOYER);
        andesite.put("encased_fan", AllBlocks.ENCASED_FAN);
        andesite.put("mechanical_harvester", AllBlocks.MECHANICAL_HARVESTER);
        andesite.put("mechanical_saw", AllBlocks.MECHANICAL_SAW);
        andesite.put("mechanical_drill", AllBlocks.MECHANICAL_DRILL);
        andesite.put("mechanical_plough", AllBlocks.MECHANICAL_PLOUGH);
        andesite.put("mechanical_roller", AllBlocks.MECHANICAL_ROLLER);
        andesite.put("portable_storage_interface", AllBlocks.PORTABLE_STORAGE_INTERFACE);
        andesite.put("gearbox", AllBlocks.GEARBOX);
        andesite.put("clutch", AllBlocks.CLUTCH);
        andesite.put("gearshift", AllBlocks.GEARSHIFT);
        andesite.put("encased_chain_drive", AllBlocks.ENCASED_CHAIN_DRIVE);
        andesite.put("adjustable_chain_gearshift", AllBlocks.ADJUSTABLE_CHAIN_GEARSHIFT);
        andesite.put("chain_conveyor", AllBlocks.CHAIN_CONVEYOR);
        andesite.forEach((kind, block) -> casings.add("andesite", kind, block));
        casings.add("brass", "encased_shaft", AllBlocks.BRASS_ENCASED_SHAFT);
        casings.add("brass", "encased_cogwheel", AllBlocks.BRASS_ENCASED_COGWHEEL);
        casings.add("brass", "encased_large_cogwheel", AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL);
        casings.add("copper", "encased_fluid_pipe", AllBlocks.ENCASED_FLUID_PIPE);
    }

    /** A sheet that can change the block, what it changes it into, and the stack it is in. */
    private record Change(Block next, ItemStack sheet) {
    }

    /** The first sheet, off hand before inventory, that pays for a different set with this kind of block in it. */
    private static @Nullable Change change(Player player, Family family, String[] current) {
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(player.getOffhandItem());
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            stacks.add(player.getInventory().getItem(i));
        }
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            for (var entry : PLATES.entrySet()) {
                Block next = family.sets.getOrDefault(entry.getKey(), Map.of()).get(current[1]);
                if (next != null && !entry.getKey().equals(current[0]) && stack.is(plates(entry.getValue()))) {
                    return new Change(next, stack);
                }
            }
        }
        return null;
    }

    /** The sheets that would change this block, for telling the player. */
    private static Component accepted(Family family, String[] current) {
        MutableComponent names = Component.empty();
        String separator = "";
        for (var entry : PLATES.entrySet()) {
            if (!entry.getKey().equals(current[0])
                && family.sets.getOrDefault(entry.getKey(), Map.of()).containsKey(current[1])) {
                for (var item : BuiltInRegistries.ITEM.getTagOrEmpty(plates(entry.getValue()))) {
                    names.append(separator).append(new ItemStack(item).getHoverName());
                    separator = " or ";
                    break;
                }
            }
        }
        return names;
    }

    private static TagKey<Item> plates(String metal) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "plates/" + metal));
    }

    private static InteractionResult use(Level level, BlockPos clicked, Player player) {
        if (casings == null) {
            collect();
        }
        BlockState state = level.getBlockState(clicked);
        Family family = fluids.blocks.containsKey(state.getBlock()) ? fluids : casings;
        String[] current = family.blocks.get(state.getBlock());
        if (current == null) {
            return InteractionResult.PASS;
        }
        Change change = change(player, family, current);
        if (change == null) {
            if (level.isClientSide()) {
                player.sendOverlayMessage(Component.translatableWithFallback("createcasing.recaser.no_sheet",
                    "Recaser: for this block carry %s", accepted(family, current)));
            }
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        List<BlockPos> positions = new ArrayList<>(List.of(clicked));
        boolean keepData = true;
        if (level.getBlockEntity(clicked) instanceof FluidTankBlockEntity tank) {
            FluidTankBlockEntity controller = tank.getControllerBE();
            if (controller != null && controller.getTotalTankSize() > 1) {
                if (player.isShiftKeyDown()) {
                    // The whole tank changes at once and keeps its shape and contents.
                    positions.clear();
                    for (int y = 0; y < controller.getHeight(); y++) {
                        for (int x = 0; x < controller.getWidth(); x++) {
                            for (int z = 0; z < controller.getWidth(); z++) {
                                BlockPos at = controller.getBlockPos().offset(x, y, z);
                                if (level.getBlockState(at).is(state.getBlock())) {
                                    positions.add(at);
                                }
                            }
                        }
                    }
                } else {
                    keepData = false; // Breaking it out of the tank shares the contents out as usual.
                }
            }
        }
        // One sheet for each block, as the original charges for a whole tank; nothing is done unless there are enough.
        if (!player.isCreative() && !pay(player, change.sheet(), positions.size())) {
            player.sendOverlayMessage(Component.translatableWithFallback("createcasing.recaser.too_few",
                "Recaser: changing the whole tank takes %s x %s", positions.size(),
                change.sheet().getHoverName()));
            return InteractionResult.FAIL;
        }
        replace(level, positions, change.next(), keepData);
        return InteractionResult.SUCCESS;
    }

    /** Takes that many sheets, the chosen stack first, or none at all if there are not enough. */
    private static boolean pay(Player player, ItemStack chosen, int count) {
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(chosen);
        if (player.getOffhandItem() != chosen && player.getOffhandItem().is(chosen.getItem())) {
            stacks.add(player.getOffhandItem());
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack != chosen && stack != player.getOffhandItem() && stack.is(chosen.getItem())) {
                stacks.add(stack);
            }
        }
        if (stacks.stream().mapToInt(ItemStack::getCount).sum() < count) {
            return false;
        }
        for (ItemStack stack : stacks) {
            int taken = Math.min(count, stack.getCount());
            stack.shrink(taken);
            count -= taken;
        }
        return true;
    }

    /** Swaps the blocks, carrying what their block entities hold across to the new ones. */
    private static void replace(Level level, List<BlockPos> positions, Block next, boolean keepData) {
        List<BlockState> states = new ArrayList<>();
        List<CompoundTag> data = new ArrayList<>();
        for (BlockPos pos : positions) {
            states.add(level.getBlockState(pos));
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof KineticBlockEntity kinetic) {
                kinetic.detachKinetics();
                kinetic.removeSource();
            }
            data.add(be != null && keepData ? be.saveWithoutMetadata(level.registryAccess()) : null);
            FluidTransportBehaviour.cacheFlows(level, pos);
            if (keepData) {
                // Gone before the block changes, so that nothing drops and no tank splits.
                level.removeBlockEntity(pos);
            }
        }
        for (int i = 0; i < positions.size(); i++) {
            BlockPos pos = positions.get(i);
            BlockState state = next.withPropertiesOf(states.get(i));
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null && data.get(i) != null) {
                be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(),
                    data.get(i)));
                be.setChanged();
                if (be instanceof SmartBlockEntity smart) {
                    smart.sendData();
                }
            }
        }
        for (int i = 0; i < positions.size(); i++) {
            BlockPos pos = positions.get(i);
            level.updateNeighborsAt(pos, next);
            FluidTransportBehaviour.loadFlows(level, pos);
            BlockState placed = level.getBlockState(pos);
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(placed));
            // The event above only throws the particles here, so the breaking sound of the original is played too.
            SoundType sound = placed.getSoundType();
            level.playSound(null, pos, sound.getBreakSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F,
                sound.getPitch() * 0.8F);
        }
    }
}
