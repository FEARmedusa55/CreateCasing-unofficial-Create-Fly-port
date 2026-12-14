package fr.iglee42.createcasing.block;

import fr.iglee42.createcasing.CreateCasing;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** The automatic clutch's screen telling the server its settings. */
public record ConfigureAutoClutchPacket(BlockPos pos, int value, int mode, int operation)
    implements CustomPacketPayload {
    public static final Type<ConfigureAutoClutchPacket> TYPE =
        new Type<>(CreateCasing.asResource("configure_automatic_clutch"));
    private static final StreamCodec<RegistryFriendlyByteBuf, ConfigureAutoClutchPacket> CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, ConfigureAutoClutchPacket::pos,
        ByteBufCodecs.INT, ConfigureAutoClutchPacket::value,
        ByteBufCodecs.VAR_INT, ConfigureAutoClutchPacket::mode,
        ByteBufCodecs.VAR_INT, ConfigureAutoClutchPacket::operation,
        ConfigureAutoClutchPacket::new);

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (packet, context) -> packet.apply(context.player()));
    }

    private void apply(ServerPlayer player) {
        var modes = AutoClutchBlockEntity.Mode.values();
        var operations = AutoClutchBlockEntity.Operation.values();
        if (player.level().isLoaded(pos) && player.isWithinBlockInteractionRange(pos, 4) && player.mayBuild()
            && player.level().getBlockEntity(pos) instanceof AutoClutchBlockEntity clutch
            && mode >= 0 && mode < modes.length && operation >= 0 && operation < operations.length) {
            clutch.configure(value, modes[mode], operations[operation]);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
