package dev.simulated_team.simulated.neoforge.service;

import com.simibubi.create.api.data.datamaps.BlazeBurnerFuel;
import com.simibubi.create.api.registry.CreateDataMaps;
import dev.simulated_team.simulated.service.SimItemService;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;

public class NeoForgeSimItemService implements SimItemService {

    @Override
    public int getBurnTime(final ItemStack stack) {
        final CookingFuel fuel = stack.get(DataComponents.COOKING_FUEL);
        if (fuel == null) {
            return 0;
        }
        try {
            return fuel.burnTime().get(null, 0);
        } catch (final Exception ignored) {
            return 1600;
        }
    }

    @Override
    public int getSuperheatedBurnTime(final ItemStack stack) {
        final BlazeBurnerFuel fuel = stack.getItem().builtInRegistryHolder().getData(CreateDataMaps.SUPERHEATED_BLAZE_BURNER_FUELS);
        if(fuel != null) {
            return fuel.burnTime();
        }
        return 0;
    }
}