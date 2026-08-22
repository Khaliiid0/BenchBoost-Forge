package io.github.khaliiid0.benchboost.mixin;

import io.github.khaliiid0.benchboost.api.CraftingMenuAccess;
import io.github.khaliiid0.benchboost.util.QuickCraftingContainer;
import io.github.khaliiid0.benchboost.util.QuickResultSlot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = AbstractCraftingMenu.class, remap = false)
public abstract class MixinAbstractCraftingMenu implements CraftingMenuAccess {
    @Shadow
    @Final
    protected CraftingContainer craftSlots;

    @Shadow
    @Final
    protected ResultContainer resultSlots;

    @Redirect(
        method = "<init>",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/inventory/AbstractContainerMenu;II)Lnet/minecraft/world/inventory/TransientCraftingContainer;"
        ),
        require = 1
    )
    private TransientCraftingContainer benchboost$createCraftingContainer(
        AbstractContainerMenu menu,
        int width,
        int height
    ) {
        return new QuickCraftingContainer(menu, width, height);
    }

    @Redirect(
        method = "addResultSlot",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/Container;III)Lnet/minecraft/world/inventory/ResultSlot;"
        ),
        require = 1
    )
    private ResultSlot benchboost$createResultSlot(
        Player player,
        CraftingContainer craftingContainer,
        Container resultContainer,
        int slot,
        int x,
        int y
    ) {
        return new QuickResultSlot(player, craftingContainer, (ResultContainer) resultContainer, slot, x, y);
    }

    @Override
    public CraftingContainer benchboost$getCraftingContainer() {
        return craftSlots;
    }

    @Override
    public ResultContainer benchboost$getResultContainer() {
        return resultSlots;
    }
}
