package io.github.khaliiid0.benchboost.util;

import io.github.khaliiid0.benchboost.BenchBoost;
import io.github.khaliiid0.benchboost.BenchBoostConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

public final class SlotUpdateManager {
    private static final CoalescingUpdateQueue<QuickCraftingContainer> UPDATES = new CoalescingUpdateQueue<>();
    private static long serverTicks;
    private static boolean registered;

    private SlotUpdateManager() {}

    public static synchronized void register() {
        if (registered) {
            return;
        }
        TickEvent.ServerTickEvent.Post.BUS.addListener(SlotUpdateManager::onServerTick);
        ServerStoppedEvent.BUS.addListener(SlotUpdateManager::onServerStopped);
        registered = true;
    }

    public static void queue(
        Level level,
        Player player,
        AbstractContainerMenu menu,
        QuickCraftingContainer craftingContainer,
        ResultContainer resultContainer
    ) {
        if (level instanceof ServerLevel serverLevel) {
            UPDATES.put(
                craftingContainer,
                () -> CraftingOptimizer.updateResult(serverLevel, player, menu, craftingContainer, resultContainer)
            );
        }
    }

    private static void onServerTick(TickEvent.ServerTickEvent.Post event) {
        if (++serverTicks % BenchBoostConfig.gridUpdateInterval() != 0) {
            return;
        }

        UPDATES.drain(error -> BenchBoost.LOGGER.error(
            "A queued crafting update failed; other crafting grids will continue updating",
            error
        ));
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        UPDATES.clear();
        serverTicks = 0;
    }
}
