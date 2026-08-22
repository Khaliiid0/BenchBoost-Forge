package io.github.khaliiid0.benchboost.util;

import io.github.khaliiid0.benchboost.BenchBoost;
import io.github.khaliiid0.benchboost.BenchBoostConfig;
import io.github.khaliiid0.benchboost.mixin.AbstractContainerMenuInvoker;
import io.github.khaliiid0.benchboost.network.BenchBoostNetwork;
import io.github.khaliiid0.benchboost.platform.PlatformHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

public final class CraftingOptimizer {
    private static final int MAX_BATCH_CRAFTS = 4096;

    private CraftingOptimizer() {}

    public static void queueSlotUpdate(
        Level level,
        Player player,
        AbstractContainerMenu menu,
        QuickCraftingContainer craftingContainer,
        ResultContainer resultContainer
    ) {
        SlotUpdateManager.queue(level, player, menu, craftingContainer, resultContainer);
    }

    @SuppressWarnings("unchecked")
    public static void updateResult(
        ServerLevel level,
        Player player,
        AbstractContainerMenu menu,
        QuickCraftingContainer craftingContainer,
        ResultContainer resultContainer
    ) {
        if (!craftingContainer.changeChecksEnabled() || !isCurrentMenu(player, menu)) {
            return;
        }

        try {
            ItemStack output = ItemStack.EMPTY;
            CraftingInput input = craftingContainer.asCraftInput();
            RecipeHolder<CraftingRecipe> oldRecipe = (RecipeHolder<CraftingRecipe>) resultContainer.getRecipeUsed();
            RecipeHolder<CraftingRecipe> recipe = oldRecipe;

            if (recipe == null || !recipe.value().matches(input, level)) {
                recipe = findRecipe(input, level);
            }
            if (recipe != null) {
                output = PlatformHooks.assemble(recipe.value(), input, level);
            }

            boolean recipeChanged = oldRecipe != recipe;
            boolean outputMissing = resultContainer.getItem(0).isEmpty();
            boolean moddedOutputChanged = recipe != null
                && (recipe.value().isSpecial() || !recipe.value().getClass().getName().startsWith("net.minecraft"))
                && !ItemStack.matches(output, resultContainer.getItem(0));

            if (recipeChanged || outputMissing || moddedOutputChanged) {
                publishResult(player, menu, resultContainer, recipe, output);
            }
        }
        catch (RuntimeException error) {
            recoverFromRecipeFailure(player, menu, resultContainer, error);
        }
    }

    public static ItemStack handleShiftCraft(
        Player player,
        AbstractContainerMenu menu,
        Slot resultSlot,
        QuickCraftingContainer craftingContainer,
        ResultContainer resultContainer,
        int outputStart,
        int outputEnd
    ) {
        return handleShiftCraft(
            player,
            menu,
            resultSlot,
            craftingContainer,
            resultContainer,
            (container, output) -> !((AbstractContainerMenuInvoker) container)
                .benchboost$moveItemStackTo(output, outputStart, outputEnd, true)
        );
    }

    @SuppressWarnings("unchecked")
    public static ItemStack handleShiftCraft(
        Player player,
        AbstractContainerMenu menu,
        Slot resultSlot,
        QuickCraftingContainer craftingContainer,
        ResultContainer resultContainer,
        OutputMover outputMover
    ) {
        ItemStack finalOutput = ItemStack.EMPTY;
        if (resultSlot == null || !resultSlot.hasItem()) {
            return finalOutput;
        }

        craftingContainer.setChangeChecksEnabled(false);
        try {
            CraftingInput input = craftingContainer.asCraftInput();
            RecipeHolder<CraftingRecipe> recipe = (RecipeHolder<CraftingRecipe>) resultContainer.getRecipeUsed();
            int crafts = 0;

            while (recipe != null && recipe.value().matches(input, player.level())) {
                if (++crafts > MAX_BATCH_CRAFTS) {
                    BenchBoost.LOGGER.error(
                        "Stopped an unexpectedly long batch-craft loop for recipe {} after {} crafts",
                        recipe.id(),
                        MAX_BATCH_CRAFTS
                    );
                    break;
                }

                ItemStack output = PlatformHooks.assemble(recipe.value(), input, player.level());
                if (output.isEmpty()) {
                    BenchBoost.LOGGER.error("Recipe {} matched but produced an empty output; stopping batch craft", recipe.id());
                    break;
                }

                finalOutput = output.copy();
                output.onCraftedBy(player, 1);
                ForgeEventFactory.firePlayerCraftingEvent(player, output, craftingContainer);

                if (!player.level().isClientSide() && outputMover.outputRejected(menu, output)) {
                    return ItemStack.EMPTY;
                }

                if (!(resultSlot instanceof QuickResultSlot quickResultSlot)) {
                    BenchBoost.LOGGER.error("BenchBoost result-slot replacement was not applied; stopping batch craft safely");
                    break;
                }
                quickResultSlot.recordCrafted(finalOutput.getCount());
                resultSlot.onTake(player, output);
                resetStackedContents(input);
            }
        }
        catch (RuntimeException error) {
            if (BenchBoostConfig.logRecipeErrors()) {
                BenchBoost.LOGGER.error("A recipe failed during batch crafting; BenchBoost restored the crafting grid state", error);
            }
            else {
                BenchBoost.LOGGER.error(
                    "A recipe failed during batch crafting; BenchBoost restored the crafting grid state: {}",
                    error.toString()
                );
            }
        }
        finally {
            craftingContainer.setChangeChecksEnabled(true);
            if (player.level() instanceof ServerLevel serverLevel) {
                updateResult(serverLevel, player, menu, craftingContainer, resultContainer);
            }
        }
        return finalOutput;
    }

    @Nullable
    public static RecipeHolder<CraftingRecipe> findRecipe(CraftingInput input, ServerLevel level) {
        return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level).orElse(null);
    }

    public static void resetStackedContents(CraftingInput input) {
        StackedItemContents contents = input.stackedContents();
        contents.clear();
        for (ItemStack stack : input.items()) {
            if (!stack.isEmpty()) {
                contents.accountStack(stack, 1);
            }
        }
    }

    private static boolean isCurrentMenu(Player player, AbstractContainerMenu menu) {
        return player.containerMenu == menu || player.inventoryMenu == menu;
    }

    private static void publishResult(
        Player player,
        AbstractContainerMenu menu,
        ResultContainer resultContainer,
        @Nullable RecipeHolder<CraftingRecipe> recipe,
        ItemStack output
    ) {
        resultContainer.setItem(0, output);
        resultContainer.setRecipeUsed(recipe);
        if (player instanceof ServerPlayer serverPlayer) {
            BenchBoostNetwork.sendResult(serverPlayer, menu.containerId, output);
        }
    }

    private static void recoverFromRecipeFailure(
        Player player,
        AbstractContainerMenu menu,
        ResultContainer resultContainer,
        RuntimeException error
    ) {
        publishResult(player, menu, resultContainer, null, ItemStack.EMPTY);
        if (BenchBoostConfig.logRecipeErrors()) {
            BenchBoost.LOGGER.error("A recipe threw while updating a crafting grid; the result was safely cleared", error);
        }
        else {
            BenchBoost.LOGGER.error(
                "A recipe threw while updating a crafting grid; the result was safely cleared: {}",
                error.toString()
            );
        }
    }

    @FunctionalInterface
    public interface OutputMover {
        boolean outputRejected(AbstractContainerMenu menu, ItemStack output);
    }
}
