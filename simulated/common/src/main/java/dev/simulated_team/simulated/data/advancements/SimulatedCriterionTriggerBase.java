package dev.simulated_team.simulated.data.advancements;

import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
public abstract class SimulatedCriterionTriggerBase<T extends SimulatedCriterionTriggerBase.Instance> extends SimpleCriterionTrigger<T> {

    private final Identifier id;

    public SimulatedCriterionTriggerBase(final Identifier id) {
        this.id = id;
    }

    public Identifier getId() {
        return this.id;
    }

    protected void trigger(final ServerPlayer player, @Nullable final List<Supplier<Object>> suppliers) {
        super.trigger(player, instance -> instance.test(suppliers));
    }

    public abstract static class Instance implements SimpleCriterionTrigger.SimpleInstance {
        private final Identifier id;

        public Instance(final Identifier id) {
            this.id = id;
        }

        public Identifier getId() {
            return this.id;
        }

        @Override
        public Optional<Holder<LootItemCondition>> player() {
            return Optional.empty();
        }

        @Override
        public void validate(final ValidationContextSource validationContextSource) {
        }

        protected abstract boolean test(@Nullable List<Supplier<Object>> suppliers);
    }
}