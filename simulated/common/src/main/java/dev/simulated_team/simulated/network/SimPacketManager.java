package dev.simulated_team.simulated.network;

import dev.anvilcraft.lib.v2.network.register.NetworkRegistrar;
import dev.simulated_team.simulated.Simulated;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class SimPacketManager {

    public static void init() {
        // Registration is performed automatically on RegisterPayloadHandlersEvent via AnvilLib NetworkRegistrar.
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        NetworkRegistrar.register(event.registrar("1"), Simulated.MOD_ID);
    }

    @FunctionalInterface
    public interface PacketSink {
        void sendPacket(CustomPacketPayload payload, CustomPacketPayload... additional);
    }

    public static PacketSink server() {
        return ClientPacketDistributor::sendToServer;
    }

    public static PacketSink player(final ServerPlayer player) {
        return (payload, additional) -> PacketDistributor.sendToPlayer(player, payload, additional);
    }

    public static PacketSink all() {
        return PacketDistributor::sendToAllPlayers;
    }

    public static PacketSink all(final MinecraftServer server) {
        return PacketDistributor::sendToAllPlayers;
    }

    public static PacketSink tracking(final Entity entity) {
        return (payload, additional) -> PacketDistributor.sendToPlayersTrackingEntity(entity, payload, additional);
    }

    public static PacketSink tracking(final BlockEntity blockEntity) {
        return (payload, additional) -> {
            if (blockEntity.getLevel() instanceof final ServerLevel serverLevel) {
                PacketDistributor.sendToPlayersTrackingChunk(serverLevel, ChunkPos.containing(blockEntity.getBlockPos()), payload, additional);
            }
        };
    }

    public static PacketSink tracking(final ServerLevel level, final ChunkPos chunkPos) {
        return (payload, additional) -> PacketDistributor.sendToPlayersTrackingChunk(level, chunkPos, payload, additional);
    }

    public static PacketSink tracking(final ServerLevel level, final BlockPos blockPos) {
        return (payload, additional) -> PacketDistributor.sendToPlayersTrackingChunk(level, ChunkPos.containing(blockPos), payload, additional);
    }
}
