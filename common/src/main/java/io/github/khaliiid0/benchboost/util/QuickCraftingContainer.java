package io.github.khaliiid0.benchboost.util;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;

public final class QuickCraftingContainer extends TransientCraftingContainer {
    private boolean changeChecksEnabled = true;

    public QuickCraftingContainer(AbstractContainerMenu menu, int width, int height) {
        super(menu, width, height);
    }

    public boolean changeChecksEnabled() {
        return changeChecksEnabled;
    }

    public void setChangeChecksEnabled(boolean enabled) {
        changeChecksEnabled = enabled;
    }
}
