package dev.eatything;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record ActiveMeal(String ability, int power, String source) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ActiveMeal> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ActiveMeal::ability,
            ByteBufCodecs.VAR_INT, ActiveMeal::power,
            ByteBufCodecs.STRING_UTF8, ActiveMeal::source,
            ActiveMeal::new
    );
}
