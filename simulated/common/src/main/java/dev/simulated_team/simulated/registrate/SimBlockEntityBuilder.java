package dev.simulated_team.simulated.registrate;

import com.simibubi.create.foundation.data.CreateBlockEntityBuilder;
import dev.anvilcraft.lib.v2.registrum.AbstractRegistrum;
import dev.anvilcraft.lib.v2.registrum.builders.BuilderCallback;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class SimBlockEntityBuilder<T extends BlockEntity, P> extends CreateBlockEntityBuilder<T, P> {

    public SimBlockEntityBuilder(final AbstractRegistrum<?> owner, final P parent, final String name, final BuilderCallback callback, final BlockEntityFactory<T> factory) {
        super(owner, parent, name, callback, factory);
    }
}
