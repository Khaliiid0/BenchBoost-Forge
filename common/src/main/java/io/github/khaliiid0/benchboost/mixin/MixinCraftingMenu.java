package io.github.khaliiid0.benchboost.mixin;

import io.github.khaliiid0.benchboost.api.CraftingMenuAccess;
import io.github.khaliiid0.benchboost.util.CraftingOptimizer;
import io.github.khaliiid0.benchboost.util.QuickCraftingContainer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CraftingMenu.class, remap = false)
public abstract class MixinCraftingMenu extends AbstractCraftingMenu {
    protected MixinCraftingMenu(MenuType<?> type, int id, int width, int height) {
        super(type, id, width, height);
    }

    @Shadow
    private Player player;

    @Shadow
    private ContainerLevelAccess access;

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true, require = 1)
    private void benchboost$batchCraft(Player movingPlayer, int slot, CallbackInfoReturnable<ItemStack> callback) {
        if (slot == 0) {
            callback.setReturnValue(CraftingOptimizer.handleShiftCraft(
                player,
                benchboost$self(),
                benchboost$self().slots.get(0),
                (QuickCraftingContainer) this.craftSlots,
                this.resultSlots,
                10,
                46
            ));
        }
    }

    @Inject(method = "slotChangedCraftingGrid", at = @At("HEAD"), cancellable = true, require = 1)
    private static void benchboost$queueGridUpdate(
        AbstractContainerMenu menu,
        ServerLevel level,
        Player player,
        CraftingContainer craftingContainer,
        ResultContainer resultContainer,
        @Nullable RecipeHolder<CraftingRecipe> recipeHint,
        CallbackInfo callback
    ) {
        if (menu instanceof CraftingMenuAccess access
            && access.benchboost$getCraftingContainer() instanceof QuickCraftingContainer quickContainer) {
            CraftingOptimizer.queueSlotUpdate(level, player, menu, quickContainer, resultContainer);
            callback.cancel();
        }
    }

    private CraftingMenu benchboost$self() {
        return (CraftingMenu) (Object) this;
    }
}
