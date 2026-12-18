package dev.eatything;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.resources.ResourceLocation;

public final class Eatything {
    public static final String MOD_ID = "eatything";
    public static SimpleParticleType GREEN_BITE;

    private Eatything() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        GREEN_BITE = net.minecraft.core.Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("green_bite"), new GreenBiteType());
        EatythingEntities.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                MealKeeper.tick(player);
            }
        });
        EatNetworking.register();

        ServerPlayNetworking.registerGlobalReceiver(EatNetworking.EatPayload.ID, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> EatService.eat(player, payload.target()));
        });
        ServerPlayNetworking.registerGlobalReceiver(EatNetworking.ThrowSwordPayload.ID, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> SwordThrowing.throwSword(player));
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ActiveMeal meal = MealKeeper.get(handler.getPlayer());
            if (meal != null) {
                sendMeal(handler.getPlayer(), meal);
            }
        });

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayer player)) {
                return true;
            }
            ActiveMeal meal = MealKeeper.get(player);
            if (meal == null || !meal.ability().equals(MealAbility.TOTEM.id)) {
                return true;
            }
            MealKeeper.clear(player);
            player.setHealth(player.getMaxHealth());
            player.getFoodData().setFoodLevel(20);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
            player.level().broadcastEntityEvent(player, (byte) 35);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            return false;
        });
    }

    public static void sendMeal(ServerPlayer player, ActiveMeal meal) {
        if (meal == null) {
            ServerPlayNetworking.send(player, new EatNetworking.MealResetPayload(false));
        } else {
            ServerPlayNetworking.send(player, new EatNetworking.MealPayload(meal));
        }
    }
}
