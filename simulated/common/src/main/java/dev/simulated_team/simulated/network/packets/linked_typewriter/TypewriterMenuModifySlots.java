package dev.simulated_team.simulated.network.packets.linked_typewriter;

import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.screen.LinkedTypewriterMenuCommon;
import dev.anvilcraft.lib.v2.network.packet.IServerboundPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;

public record TypewriterMenuModifySlots(ItemStack first, ItemStack second) implements IServerboundPacket {

    public static final Type<TypewriterMenuModifySlots> TYPE = new Type<>(Simulated.path("entry_modify"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TypewriterMenuModifySlots> CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, TypewriterMenuModifySlots::first,
            ItemStack.OPTIONAL_STREAM_CODEC, TypewriterMenuModifySlots::second,
            TypewriterMenuModifySlots::new
    );

    @Override
    public void handleOnServer(final Player _rawPlayer) {
        final ServerPlayer player = ((ServerPlayer) _rawPlayer);

        if (player.containerMenu instanceof final LinkedTypewriterMenuCommon menu) {
            menu.ghostInventory.set(0, ItemResource.of(this.first), this.first.getCount());
            menu.ghostInventory.set(1, ItemResource.of(this.second), this.second.getCount());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
