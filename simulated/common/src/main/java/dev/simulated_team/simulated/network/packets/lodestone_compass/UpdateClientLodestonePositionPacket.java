package dev.simulated_team.simulated.network.packets.lodestone_compass;

import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.navigation_targets.lodestone_compass_compatability.ClientLodestonePositions;
import dev.anvilcraft.lib.v2.network.packet.IClientboundPacket;
import net.minecraft.world.entity.player.Player;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import org.joml.Vector3d;

import java.util.UUID;

public record UpdateClientLodestonePositionPacket(UUID id, Vector3d sentPosition) implements IClientboundPacket {

	public static final Type<UpdateClientLodestonePositionPacket> TYPE = new Type<>(Simulated.path("update_client_lodestone"));

	public static final StreamCodec<ByteBuf, UpdateClientLodestonePositionPacket> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, UpdateClientLodestonePositionPacket::id,
			StreamCodec.of((byteBuf, p) -> {
				byteBuf.writeDouble(p.x);
				byteBuf.writeDouble(p.y);
				byteBuf.writeDouble(p.z);
			}, (byteBuf) ->
					new Vector3d(byteBuf.readDouble(), byteBuf.readDouble(), byteBuf.readDouble())), UpdateClientLodestonePositionPacket::sentPosition,
			UpdateClientLodestonePositionPacket::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	@Override
    public void handleOnClient(final Player _rawPlayer) {
		final Level level = (_rawPlayer != null ? _rawPlayer.level() : null);
		if (level instanceof final ClientLevel cl) {
			final ClientLodestonePositions positions = ClientLodestonePositions.clientPositions.get(cl);
			positions.CLIENT_LODESTONE_MAP.put(this.id, this.sentPosition);
		}
	}
}
