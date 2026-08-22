package io.github.khaliiid0.benchboost.mixin;

import io.github.khaliiid0.benchboost.util.CraftingOptimizer;
import io.github.khaliiid0.benchboost.util.QuickCraftingContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InventoryMenu.class, remap = false)
public abstract class MixinInventoryMenu extends AbstractCraftingMenu {
    protected MixinInventoryMenu(MenuType<?> type, int id, int width, int height) {
        super(type, id, width, height);
    }

    @Shadow
    private Player owner;

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true, require = 1)
    private void benchboost$batchCraft(Player player, int slot, CallbackInfoReturnable<ItemStack> callback) {
        if (slot == 0) {
            callback.setReturnValue(CraftingOptimizer.handleShiftCraft(
                owner,
                benchboost$self(),
                benchboost$self().slots.get(0),
                (QuickCraftingContainer) this.craftSlots,
                this.resultSlots,
                9,
                45
            ));
        }
    }

    private InventoryMenu benchboost$self() {
        return (InventoryMenu) (Object) this;
    }
}
