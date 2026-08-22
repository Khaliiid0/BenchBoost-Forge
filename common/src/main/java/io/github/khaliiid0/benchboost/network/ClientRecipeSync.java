package io.github.khaliiid0.benchboost.network;

import io.github.khaliiid0.benchboost.api.CraftingMenuAccess;
import io.github.khaliiid0.benchboost.platform.PlatformHooks;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

final class ClientRecipeSync {
    private ClientRecipeSync() {}

    static void apply(RecipeSyncMessage message) {
        if (!(PlatformHooks.currentScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        if (screen.getMenu().containerId != message.containerId()) {
            return;
        }

        if (screen.getMenu() instanceof CraftingMenuAccess access) {
            access.benchboost$getResultContainer().setItem(0, message.output().copy());
        }
    }
}
