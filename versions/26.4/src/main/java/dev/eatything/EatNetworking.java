package dev.eatything;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public final class EatNetworking {
    public record EatPayload(EatTarget target) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, EatPayload> CODEC =
                StreamCodec.composite(EatTarget.CODEC, EatPayload::target, EatPayload::new);
        public static final CustomPacketPayload.Type<EatPayload> ID =
                new CustomPacketPayload.Type<>(Eatything.id("eat"));

                @Override
                public CustomPacketPayload.Type<EatPayload> type() { return ID; }
    }

    public record ThrowSwordPayload(boolean unused) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, ThrowSwordPayload> CODEC =
                StreamCodec.unit(new ThrowSwordPayload(false));
        public static final CustomPacketPayload.Type<ThrowSwordPayload> ID =
                new CustomPacketPayload.Type<>(Eatything.id("throw_sword"));

                @Override
                public CustomPacketPayload.Type<ThrowSwordPayload> type() { return ID; }
    }

    public record MealPayload(ActiveMeal meal) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, MealPayload> CODEC =
                StreamCodec.composite(ActiveMeal.STREAM_CODEC, MealPayload::meal, MealPayload::new);
        public static final CustomPacketPayload.Type<MealPayload> ID =
                new CustomPacketPayload.Type<>(Eatything.id("meal"));

                @Override
                public CustomPacketPayload.Type<MealPayload> type() { return ID; }
    }

    public record MealResetPayload(boolean unused) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, MealResetPayload> CODEC =
                StreamCodec.unit(new MealResetPayload(false));
        public static final CustomPacketPayload.Type<MealResetPayload> ID =
                new CustomPacketPayload.Type<>(Eatything.id("meal_reset"));

                @Override
                public CustomPacketPayload.Type<MealResetPayload> type() { return ID; }
    }

    public record EatFxPayload(String source, String ability, ItemStack icon) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, EatFxPayload> CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, EatFxPayload::source,
                        ByteBufCodecs.STRING_UTF8, EatFxPayload::ability,
                        ItemStack.OPTIONAL_STREAM_CODEC, EatFxPayload::icon,
                        EatFxPayload::new
                );
        public static final CustomPacketPayload.Type<EatFxPayload> ID =
                new CustomPacketPayload.Type<>(Eatything.id("eat_fx"));

                @Override
                public CustomPacketPayload.Type<EatFxPayload> type() { return ID; }
    }

    private EatNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(EatPayload.ID, EatPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ThrowSwordPayload.ID, ThrowSwordPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MealPayload.ID, MealPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MealResetPayload.ID, MealResetPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EatFxPayload.ID, EatFxPayload.CODEC);
    }
}
