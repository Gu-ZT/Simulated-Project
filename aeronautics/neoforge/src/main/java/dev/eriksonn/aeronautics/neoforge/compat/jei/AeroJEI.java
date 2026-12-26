package dev.eriksonn.aeronautics.neoforge.compat.jei;

import dev.eriksonn.aeronautics.Aeronautics;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;

@JeiPlugin
public final class AeroJEI implements IModPlugin {

    private static final Identifier ID = Aeronautics.path("jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return ID;
    }

    @Override
    public void registerRecipes(final IRecipeRegistration registration) {
        // Milestone 1: Create 6.0.11 does not ship com.simibubi.create.compat.jei.ConversionRecipe yet.
    }
}
