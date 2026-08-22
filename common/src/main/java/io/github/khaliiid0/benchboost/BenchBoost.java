package io.github.khaliiid0.benchboost;

import com.mojang.logging.LogUtils;
import io.github.khaliiid0.benchboost.network.BenchBoostNetwork;
import io.github.khaliiid0.benchboost.api.CraftingMenuAccess;
import io.github.khaliiid0.benchboost.util.SlotUpdateManager;
import io.github.khaliiid0.benchboost.util.QuickCraftingContainer;
import io.github.khaliiid0.benchboost.util.QuickResultSlot;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.GameTest;
import org.slf4j.Logger;

@Mod(BenchBoost.MOD_ID)
public final class BenchBoost {
    public static final String MOD_ID = "benchboost";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BenchBoost(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, BenchBoostConfig.SPEC);
        BenchBoostNetwork.register();
        SlotUpdateManager.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @GameTest(maxTicks = 40)
    public void craftingOptimizationWorks(GameTestHelper helper) {
        var player = helper.makeMockServerPlayer(false);
        InventoryMenu menu = player.inventoryMenu;

        helper.assertTrue(menu instanceof CraftingMenuAccess, "InventoryMenu is missing BenchBoost access");
        CraftingMenuAccess access = (CraftingMenuAccess) menu;
        helper.assertTrue(
            access.benchboost$getCraftingContainer() instanceof QuickCraftingContainer,
            "BenchBoost crafting-container mixin was not applied"
        );
        helper.assertTrue(menu.getResultSlot() instanceof QuickResultSlot, "BenchBoost result-slot mixin was not applied");

        access.benchboost$getCraftingContainer().setItem(0, new ItemStack(Items.OAK_LOG, 64));

        helper.runAfterDelay(3, () -> {
            helper.assertTrue(menu.getResultSlot().hasItem(), "Oak logs did not produce a crafting result");
            menu.quickMoveStack(player, 0);
            helper.assertTrue(
                access.benchboost$getCraftingContainer().isEmpty(),
                "Batch crafting did not consume the input stack"
            );
            helper.assertValueEqual(
                256,
                player.getInventory().countItem(Items.OAK_PLANKS),
                "oak plank count",
                "Batch crafting produced the wrong number of items"
            );
            helper.succeed();
        });
    }
}
