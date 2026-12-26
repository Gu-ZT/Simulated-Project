package dev.simulated_team.simulated.network.packets;

import com.simibubi.create.content.kinetics.chainConveyor.ServerChainConveyorHandler;
import dev.simulated_team.simulated.Simulated;
import dev.anvilcraft.lib.v2.network.packet.IServerboundPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public record RopeRidingPacket(UUID uuid, boolean stop) implements IServerboundPacket {
    public static final Type<RopeRidingPacket> TYPE = new Type<>(Simulated.path("ride_rope"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RopeRidingPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, RopeRidingPacket::uuid,
            ByteBufCodecs.BOOL, RopeRidingPacket::stop,
            RopeRidingPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public void handleOnServer(final Player _rawPlayer) {
        final ServerPlayer player = ((ServerPlayer) _rawPlayer);

        player.connection.aboveGroundTickCount = 0;
        player.connection.aboveGroundVehicleTickCount = 0;
        player.fallDistance = 0.0f;

        if (this.stop) {
            ServerChainConveyorHandler.handleStopRidingPacket(player);
        } else {
            ServerChainConveyorHandler.handleTTLPacket(player);
        }
    }
}
