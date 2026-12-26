package dev.eriksonn.aeronautics.mixin.custom_situational_music;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.eriksonn.aeronautics.api.CustomSituationalMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.Music;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MinecraftMixin {

	@Shadow @Nullable public LocalPlayer player;

	@Shadow @Nullable public ClientLevel level;

	@ModifyReturnValue(method = "getSituationalMusic", at = @At("RETURN"))
	private Music aeronautics$getSituationalMusic(final Music original) {
		if (this.level != null && this.player != null) {
			final Music customMusic = CustomSituationalMusic.getSituationalMusic(this.level, this.player);
			if (customMusic != null) {
				return customMusic;
			}
		}
		return original;
	}
}
