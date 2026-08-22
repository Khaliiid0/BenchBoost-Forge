package io.github.khaliiid0.benchboost.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import io.github.khaliiid0.benchboost.BenchBoost;

public final class BenchBoostNetwork {
    private static final int PROTOCOL_VERSION = 1;
    private static final SimpleChannel CHANNEL = ChannelBuilder
        .named(BenchBoost.id("main"))
        .networkProtocolVersion(PROTOCOL_VERSION)
        .simpleChannel();
    private static boolean registered;

    private BenchBoostNetwork() {}

    public static synchronized void register() {
        if (registered) {
            return;
        }

        CHANNEL.play()
            .clientbound()
            .addMain(RecipeSyncMessage.class, RecipeSyncMessage.CODEC, (message, context) -> ClientRecipeSync.apply(message))
            .build();
        registered = true;
    }

    public static void sendResult(ServerPlayer player, int containerId, net.minecraft.world.item.ItemStack output) {
        CHANNEL.send(new RecipeSyncMessage(containerId, output), PacketDistributor.PLAYER.with(player));
    }
}
