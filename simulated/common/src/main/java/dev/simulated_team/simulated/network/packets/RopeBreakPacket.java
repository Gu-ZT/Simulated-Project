package dev.simulated_team.simulated.network.packets;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.rope.RopeStrandHolderBehavior;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.RopeAttachment;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.RopeAttachmentPoint;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.ServerLevelRopeManager;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.ServerRopeStrand;
import dev.anvilcraft.lib.v2.network.packet.IServerboundPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.UUID;

public record RopeBreakPacket(UUID uuid) implements IServerboundPacket {
    public static final Type<RopeBreakPacket> TYPE = new Type<>(Simulated.path("break_rope"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RopeBreakPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, RopeBreakPacket::uuid,
            RopeBreakPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public void handleOnServer(final Player _rawPlayer) {
        final ServerPlayer player = ((ServerPlayer) _rawPlayer);

        final Level level = player.level();

        final ServerLevelRopeManager manager = ServerLevelRopeManager.getOrCreate(level);
        final ServerRopeStrand strand = manager.getStrand(this.uuid);

        if (strand != null) {
            final RopeAttachment startAttachment = strand.getAttachment(RopeAttachmentPoint.START);
            if (startAttachment == null) {
                return;
            }

            final BlockPos blockAttachment = startAttachment.blockAttachment();

            if (!level.isLoaded(blockAttachment)) {
                return;
            }

            final BlockEntity blockEntity = level.getBlockEntity(blockAttachment);

            if (!(blockEntity instanceof final SmartBlockEntity smartBlockEntity)) {
                return;
            }

            final RopeStrandHolderBehavior holder = smartBlockEntity.getBehaviour(RopeStrandHolderBehavior.TYPE);

            if (holder == null) {
                return;
            }

            holder.destroyRope(player, null, !player.hasInfiniteMaterials());
        }
    }
}
