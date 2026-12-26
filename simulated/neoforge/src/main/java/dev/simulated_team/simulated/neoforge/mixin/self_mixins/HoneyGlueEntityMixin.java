package dev.simulated_team.simulated.neoforge.mixin.self_mixins;

import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(HoneyGlueEntity.class)
public abstract class HoneyGlueEntityMixin implements IEntityWithComplexSpawn {

    @Shadow
    public abstract void addAdditionalSaveData(ValueOutput output);

    @Shadow
    public abstract void readAdditionalSaveData(ValueInput input);

    @Override
    public void writeSpawnData(final RegistryFriendlyByteBuf buf) {
        final TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, buf.registries());
        this.addAdditionalSaveData(output);
        buf.writeNbt(output.buildResult());
    }

    @Override
    public void readSpawnData(final RegistryFriendlyByteBuf buf) {
        final CompoundTag nbt = buf.readNbt();
        if (nbt != null) {
            this.readAdditionalSaveData(TagValueInput.create(ProblemReporter.DISCARDING, buf.registries(), nbt));
        }
    }

}
