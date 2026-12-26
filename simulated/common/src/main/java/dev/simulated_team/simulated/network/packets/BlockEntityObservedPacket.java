package dev.simulated_team.simulated.network.packets;

import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.util.Observable;
import dev.anvilcraft.lib.v2.network.packet.IServerboundPacket;
import net.minecraft.world.entity.player.Player;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public record BlockEntityObservedPacket(BlockPos pos) implements IServerboundPacket {

    public static final Type<BlockEntityObservedPacket> TYPE = new Type<>(Simulated.path("be_observed"));
    public static final StreamCodec<ByteBuf, BlockEntityObservedPacket> CODEC = BlockPos.STREAM_CODEC.map(BlockEntityObservedPacket::new, BlockEntityObservedPacket::pos);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public void handleOnServer(final Player _rawPlayer) {
        final Level level = _rawPlayer.level();
        final ServerPlayer player = ((ServerPlayer) _rawPlayer);

        // More than 4 blocks + interaction range is way too far to observe a block
        if (!player.isWithinBlockInteractionRange(this.pos, 4.0)) {
            return;
        }

        if (level.getBlockEntity(this.pos) instanceof final Observable observable) {
            observable.onObserved(player);
        }
    }
}
