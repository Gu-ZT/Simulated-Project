package dev.simulated_team.simulated.neoforge.service;

import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterBlockEntity;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.screen.LinkedTypewriterMenuCommon;
import dev.simulated_team.simulated.content.linked_typewriter.LinkedTypewriterMenuImpl;
import dev.simulated_team.simulated.service.SimMenuService;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class NeoForgeSimMenuService implements SimMenuService {
	@Override
	public <T extends LinkedTypewriterMenuCommon> T getLoaderLinkedTypewriter(final MenuType<?> type, final int id, final Inventory inv, final RegistryFriendlyByteBuf extraData) {
		return (T) new LinkedTypewriterMenuImpl(type, id, inv, extraData);
	}

	@Override
	public <T extends LinkedTypewriterMenuCommon> T getLoaderLinkedTypewriter(final MenuType<?> type, final int id, final Inventory inv, final LinkedTypewriterBlockEntity be) {
		return (T) new LinkedTypewriterMenuImpl(type, id, inv, be);
	}

	@Override
	public void openScreen(final ServerPlayer player, final MenuProvider factory, final Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
		player.openMenu(new MenuProvider() {
			@Override
			public Component getDisplayName() {
				return factory.getDisplayName();
			}

			@Override
			public @Nullable AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player p) {
				return factory.createMenu(containerId, playerInventory, p);
			}

			@Override
			public void writeClientSideData(final ServerPlayer sp, final AbstractContainerMenu menu, final RegistryFriendlyByteBuf buf) {
				extraDataWriter.accept(buf);
			}
		});
	}
}
