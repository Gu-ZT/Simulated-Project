package dev.simulated_team.simulated.mixin.spring_item_bounce;

import dev.simulated_team.simulated.data.advancements.SimAdvancements;
import dev.simulated_team.simulated.index.SimDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Shadow public abstract void playSound(SoundEvent soundEvent, float f, float g);

    @Shadow public abstract Level level();

    @Shadow public abstract Vec3 getPosition(float partialTicks);

    @Inject(method = "getEntityBounciness", at = @At("HEAD"), cancellable = true)
    private void simulated$bouncyItemVelocity(final CallbackInfoReturnable<Double> cir) {
        if (((Entity) (Object) this) instanceof final ItemEntity item) {
            final Float bounce = item.getItem().get(SimDataComponents.BOUNCINESS);
            if (bounce != null && bounce > 0) {
                cir.setReturnValue((double) bounce);
            }
        }
    }

    @Inject(method = "checkFallDamage", at = @At(value = "HEAD"))
    private void simulated$bouncyItemAdvancement(final boolean onGround, final BlockState blockState, final BlockPos blockPos,
                                                 final CallbackInfo ci) {
        if (onGround && ((Entity) (Object) this) instanceof final ItemEntity item) {
            final Float bounce = item.getItem().get(SimDataComponents.BOUNCINESS);
            if (bounce != null && bounce > 0) {
                if (item.fallDistance >= 128 && item.getOwner() instanceof final Player player) {
                    SimAdvancements.MUST_COME_UP.awardTo(player);
                }
            }
        }
    }
}
