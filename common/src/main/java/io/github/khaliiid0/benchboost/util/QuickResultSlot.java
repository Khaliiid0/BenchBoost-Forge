package io.github.khaliiid0.benchboost.util;

import java.util.Collections;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;

public final class QuickResultSlot extends ResultSlot {
    private final Player craftingPlayer;
    private final CraftingContainer craftingContainer;
    private final ResultContainer resultContainer;
    private int craftedCount;

    public QuickResultSlot(
        Player player,
        CraftingContainer craftingContainer,
        ResultContainer resultContainer,
        int slot,
        int x,
        int y
    ) {
        super(player, craftingContainer, resultContainer, slot, x, y);
        this.craftingPlayer = player;
        this.craftingContainer = craftingContainer;
        this.resultContainer = resultContainer;
    }

    @Override
    public ItemStack remove(int amount) {
        if (hasItem()) {
            craftedCount += Math.min(amount, getItem().getCount());
        }
        return getItem().copy();
    }

    @Override
    protected void onSwapCraft(int crafted) {
        craftedCount += crafted;
        resultContainer.setItem(0, getItem().copy());
    }

    @Override
    public void set(ItemStack stack) {
        // The cached result is controlled by CraftingOptimizer, not vanilla slot writes.
    }

    @Override
    protected void checkTakeAchievements(ItemStack stack) {
        if (craftedCount > 0) {
            stack.onCraftedBy(craftingPlayer, craftedCount);
            ForgeEventFactory.firePlayerCraftingEvent(craftingPlayer, stack, craftingContainer);
        }
        craftedCount = 0;

        RecipeHolder<?> recipe = resultContainer.getRecipeUsed();
        if (recipe != null) {
            craftingPlayer.triggerRecipeCrafted(recipe, craftingContainer.getItems());
            if (!recipe.value().isSpecial()) {
                craftingPlayer.awardRecipes(Collections.singleton(recipe));
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onTake(Player player, ItemStack stack) {
        checkTakeAchievements(stack);

        CraftingInput.Positioned positioned = craftingContainer.asPositionedCraftInput();
        CraftingInput input = positioned.input();
        int left = positioned.left();
        int top = positioned.top();
        RecipeHolder<CraftingRecipe> recipe = (RecipeHolder<CraftingRecipe>) resultContainer.getRecipeUsed();

        ForgeHooks.setCraftingPlayer(player);
        try {
            if (recipe == null || !recipe.value().matches(input, player.level())) {
                return;
            }

            NonNullList<ItemStack> remaining = recipe.value().getRemainingItems(input);
            for (int x = 0; x < input.width(); x++) {
                for (int y = 0; y < input.height(); y++) {
                    int realIndex = x + left + (y + top) * craftingContainer.getWidth();
                    ItemStack current = craftingContainer.getItem(realIndex);
                    ItemStack remainder = remaining.get(x + y * input.width());

                    if (!current.isEmpty()) {
                        craftingContainer.removeItem(realIndex, 1);
                        current = craftingContainer.getItem(realIndex);
                    }

                    if (remainder.isEmpty()) {
                        continue;
                    }

                    if (current.isEmpty()) {
                        craftingContainer.setItem(realIndex, remainder);
                    }
                    else if (ItemStack.isSameItemSameComponents(current, remainder)) {
                        remainder.grow(current.getCount());
                        craftingContainer.setItem(realIndex, remainder);
                    }
                    else if (!player.getInventory().add(remainder)) {
                        player.drop(remainder, false);
                    }
                }
            }
        }
        finally {
            ForgeHooks.setCraftingPlayer(null);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ItemStack getItem() {
        if (craftingPlayer.level().isClientSide()) {
            return super.getItem();
        }

        RecipeHolder<CraftingRecipe> recipe = (RecipeHolder<CraftingRecipe>) resultContainer.getRecipeUsed();
        if (recipe != null && recipe.value().matches(craftingContainer.asCraftInput(), craftingPlayer.level())) {
            return super.getItem();
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack safeTake(int amount, int maxAmount, Player player) {
        if (player.level().isClientSide()) {
            return ItemStack.EMPTY;
        }
        return super.safeTake(amount, maxAmount, player);
    }

    public void recordCrafted(int count) {
        craftedCount += count;
    }
}
