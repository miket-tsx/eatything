package dev.eatything;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class EatService {
    private static final long EAT_COOLDOWN_MS = 650L;
    private static final java.util.Map<java.util.UUID, Long> LAST_EAT = new java.util.concurrent.ConcurrentHashMap<>();

    private EatService() {
    }

    public static void eat(ServerPlayer player, EatTarget target) {
        if (player.isSpectator() || player.isDeadOrDying()) {
            return;
        }
        long now = System.currentTimeMillis();
        Long last = LAST_EAT.get(player.getUUID());
        if (last != null && now - last < EAT_COOLDOWN_MS) {
            return;
        }
        LAST_EAT.put(player.getUUID(), now);

        ItemStack food;
        String source;
        if (target.kind() == 1) {
            Entity entity = player.level().getEntity(target.entityId());
            if (entity == null || entity.isRemoved() || entity.distanceToSqr(player) > 36.0D) {
                return;
            }
            food = mobFood(entity);
            source = entity.getDisplayName().getString();
            entity.hurt(player.damageSources().playerAttack(player), Float.MAX_VALUE);
            if (!entity.isRemoved()) {
                entity.discard();
            }
        } else {
            BlockPos pos = target.pos();
            if (!player.level().hasChunkAt(pos) || player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 36.0D) {
                return;
            }
            var state = player.level().getBlockState(pos);
            if (state.isAir() || state.getDestroySpeed(player.level(), pos) < 0) {
                return;
            }
            food = new ItemStack(state.getBlock().asItem());
            source = state.getBlock().getName().getString();
            if (!player.isCreative()) {
                player.level().destroyBlock(pos, false);
            }
        }

        if (food.isEmpty()) {
            return;
        }
        ActiveMeal meal = MealRecipes.from(food);
        MealKeeper.set(player, meal);
        player.getFoodData().eat(4, 0.6F);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.85F, 0.7F + player.getRandom().nextFloat() * 0.2F);
        ServerPlayNetworking.send(player, new EatNetworking.EatFxPayload(source, meal.ability(), food));
    }

    private static ItemStack mobFood(Entity entity) {
        String type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        if (type.equals("chicken")) return new ItemStack(Items.CHICKEN);
        if (type.equals("iron_golem")) return new ItemStack(Items.IRON_INGOT);
        if (type.equals("snow_golem")) return new ItemStack(Items.SNOWBALL);
        if (type.equals("blaze")) return new ItemStack(Items.BLAZE_ROD);
        if (type.equals("creeper")) return new ItemStack(Items.GUNPOWDER);
        if (type.equals("enderman")) return new ItemStack(Items.ENDER_PEARL);
        if (type.equals("slime")) return new ItemStack(Items.SLIME_BALL);
        if (type.equals("dragon")) return new ItemStack(Items.DRAGON_BREATH);
        return new ItemStack(Items.STONE);
    }

}
