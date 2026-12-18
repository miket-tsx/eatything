package dev.eatything;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class SwordThrowing {
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    private SwordThrowing() {
    }

    public static void throwSword(ServerPlayer player) {
        ActiveMeal meal = MealKeeper.get(player);
        if (meal == null || !meal.ability().equals(MealAbility.SWORD.id) || player.isSpectator()) {
            return;
        }
        long now = System.currentTimeMillis();
        Long lastThrow = COOLDOWNS.get(player.getUUID());
        if (lastThrow != null && now - lastThrow < 900L) {
            return;
        }
        COOLDOWNS.put(player.getUUID(), now);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7F, 1.3F);
        player.level().addFreshEntity(new ThrownSwordProjectile(player.level(), player));
        player.displayClientMessage(Component.translatable("eatything.sword_thrown"), true);
    }
}
