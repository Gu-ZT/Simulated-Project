package dev.simulated_team.simulated.neoforge.mixin.item_renderer;

import dev.simulated_team.simulated.content.physics_staff.PhysicsStaffItem;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PhysicsStaffItem.class)
public abstract class PhysicsStaffItemMixin extends Item {

    public PhysicsStaffItemMixin(final Properties properties) {
        super(properties);
    }

}
