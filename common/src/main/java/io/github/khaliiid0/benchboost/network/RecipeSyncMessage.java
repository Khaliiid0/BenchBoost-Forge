package io.github.khaliiid0.benchboost.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record RecipeSyncMessage(int containerId, ItemStack output) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeSyncMessage> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        RecipeSyncMessage::containerId,
        ItemStack.OPTIONAL_STREAM_CODEC,
        RecipeSyncMessage::output,
        RecipeSyncMessage::new
    );

    public RecipeSyncMessage {
        output = output.copy();
    }
}
