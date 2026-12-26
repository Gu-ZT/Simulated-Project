package dev.simulated_team.simulated.network.packets.linked_typewriter;

import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterBlockEntity;
import dev.anvilcraft.lib.v2.network.packet.IServerboundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TypewriterDisconnectUser(BlockPos pos) implements IServerboundPacket {

    public static final Type<TypewriterDisconnectUser> TYPE = new Type<>(Simulated.path("typewriter_disconnect_user"));

    public static final StreamCodec<ByteBuf, TypewriterDisconnectUser> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TypewriterDisconnectUser::pos, TypewriterDisconnectUser::new
    );

    @Override
    public void handleOnServer(final Player _rawPlayer) {
        if (_rawPlayer.level().isLoaded(this.pos) &&
                _rawPlayer.level().getBlockEntity(this.pos) instanceof final LinkedTypewriterBlockEntity lbe) {
            if (lbe.checkUser(((ServerPlayer) _rawPlayer).getUUID())) {
                lbe.disconnectUser();
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
