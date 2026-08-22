package io.github.khaliiid0.benchboost.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class PlatformHooks {
    private PlatformHooks() {}

    public static ItemStack assemble(CraftingRecipe recipe, CraftingInput input, Level level) {
        return recipe.assemble(input, level.registryAccess());
    }

    @Nullable
    public static Screen currentScreen() {
        return Minecraft.getInstance().screen;
    }
}
