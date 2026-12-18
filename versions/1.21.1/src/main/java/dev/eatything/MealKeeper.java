package dev.eatything;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

public final class MealKeeper {
    private static final String OBJECTIVE = "eatything_meal";
    private static final ResourceLocation HEALTH_BONUS = Eatything.id("health_bonus");

    private MealKeeper() {
    }

    public static ActiveMeal get(ServerPlayer player) {
        Objective objective = objective(player.getScoreboard());
        if (objective == null) {
            return null;
        }
        int packed = player.getScoreboard().getOrCreatePlayerScore(player, objective).get();
        if (packed <= 0) {
            return null;
        }
        MealAbility[] abilities = MealAbility.values();
        int index = packed / 1000;
        if (index < 0 || index >= abilities.length) {
            return null;
        }
        return new ActiveMeal(abilities[index].id, Math.max(1, packed % 1000), abilities[index].id);
    }

    public static void set(ServerPlayer player, ActiveMeal meal) {
        MealAbility ability = MealAbility.byId(meal.ability());
        int packed = ability.ordinal() * 1000 + Math.max(1, Math.min(999, meal.power()));
        player.getScoreboard().getOrCreatePlayerScore(player, objective(player.getScoreboard())).set(packed);
        updateHealth(player, meal);
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 120, 1, false, false));
        Eatything.sendMeal(player, meal);
    }

    public static void clear(ServerPlayer player) {
        Objective objective = objective(player.getScoreboard());
        if (objective != null) {
            player.getScoreboard().resetSinglePlayerScore(player, objective);
        }
        updateHealth(player, null);
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        player.removeEffect(MobEffects.DAMAGE_BOOST);
        player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        player.removeEffect(MobEffects.JUMP);
        player.removeEffect(MobEffects.SLOW_FALLING);
        Eatything.sendMeal(player, null);
    }

    public static void tick(ServerPlayer player) {
        ActiveMeal meal = get(player);
        if (meal == null) {
            return;
        }
        MealAbility ability = MealAbility.byId(meal.ability());
        int power = Math.max(1, meal.power());

        if (ability == MealAbility.CHICKEN || ability == MealAbility.FEATHER
                || ability == MealAbility.ELYTRA || ability == MealAbility.WOOL) {
            player.fallDistance = 0;
            if (!player.onGround() && player.getDeltaMovement().y < 0.02D) {
                player.setDeltaMovement(player.getDeltaMovement().x,
                        Math.max(-0.04D, player.getDeltaMovement().y * 0.72D - 0.015D),
                        player.getDeltaMovement().z);
                player.hurtMarked = true;
            }
        }

        if (ability == MealAbility.SLIME && player.onGround() && player.getDeltaMovement().y <= 0) {
            player.setDeltaMovement(player.getDeltaMovement().x, 0.72D, player.getDeltaMovement().z);
            player.hurtMarked = true;
        }

        if (ability == MealAbility.ENDER && player.isShiftKeyDown() && player.tickCount % 24 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, false, false));
        }

        if (player.tickCount % 10 == 0) {
            applyEffects(player, ability, power);
        }
    }

    private static void applyEffects(ServerPlayer player, MealAbility ability, int power) {
        int seconds = Math.min(240, power * 60);
        int amp = power - 1;

        switch (ability) {
            case CHICKEN -> {
                effect(player, MobEffects.JUMP, seconds, amp);
                effect(player, MobEffects.SLOW_FALLING, seconds, 0);
            }
            case IRON -> {
                effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp + 1);
                effect(player, MobEffects.DAMAGE_BOOST, seconds, amp);
            }
            case FEATHER -> effect(player, MobEffects.SLOW_FALLING, seconds, 0);
            case ENDER -> {
                effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp);
                effect(player, MobEffects.NIGHT_VISION, seconds, 0);
            }
            case BLAZE, OBSIDIAN -> {
                effect(player, MobEffects.FIRE_RESISTANCE, seconds, 0);
                effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp);
            }
            case SLIME -> effect(player, MobEffects.JUMP, seconds, amp + 2);
            case CREEPER -> effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp);
            case DIAMOND -> {
                effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp + 2);
                effect(player, MobEffects.REGENERATION, seconds, 0);
            }
            case GOLD -> {
                effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp + 1);
                effect(player, MobEffects.LUCK, seconds, amp);
            }
            case EMERALD -> effect(player, MobEffects.HERO_OF_THE_VILLAGE, seconds, 0);
            case REDSTONE, MACHINE -> effect(player, MobEffects.DIG_SPEED, seconds, amp + 1);
            case LAPIS, PRISMARINE, WATER -> {
                effect(player, MobEffects.WATER_BREATHING, seconds, 0);
                effect(player, MobEffects.CONDUIT_POWER, seconds, 0);
                effect(player, MobEffects.DOLPHINS_GRACE, seconds, 0);
            }
            case COAL -> {
                effect(player, MobEffects.DIG_SPEED, seconds, amp);
                effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp);
            }
            case BEDROCK -> effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, 3);
            case NETHERITE -> {
                effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp + 1);
                effect(player, MobEffects.DAMAGE_BOOST, seconds, amp + 1);
            }
            case TRIDENT -> {
                effect(player, MobEffects.DAMAGE_BOOST, seconds, amp + 2);
                effect(player, MobEffects.DOLPHINS_GRACE, seconds, 0);
            }
            case ELYTRA, WOOL -> effect(player, MobEffects.SLOW_FALLING, seconds, 0);
            case BOOK -> {
                effect(player, MobEffects.LUCK, seconds, amp);
                effect(player, MobEffects.HERO_OF_THE_VILLAGE, seconds, 0);
            }
            case ICE -> effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp + 2);
            case SNOW -> effect(player, MobEffects.SATURATION, seconds, 0);
            case PUMPKIN -> effect(player, MobEffects.NIGHT_VISION, seconds, 0);
            case GLOWSTONE, TORCH -> {
                effect(player, MobEffects.NIGHT_VISION, seconds, 0);
                effect(player, MobEffects.GLOWING, seconds, 0);
            }
            case SPONGE, DIRT -> effect(player, MobEffects.ABSORPTION, seconds, amp + 2);
            case HAY, MILK -> {
                effect(player, MobEffects.SATURATION, seconds, amp + 1);
                effect(player, MobEffects.REGENERATION, seconds, 0);
            }
            case EGG, SEED -> effect(player, MobEffects.JUMP, seconds, amp + 1);
            case BOW -> effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp + 1);
            case SHIELD -> effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp + 1);
            case DRAGON -> {
                effect(player, MobEffects.DAMAGE_BOOST, seconds, amp + 3);
                effect(player, MobEffects.REGENERATION, seconds, amp + 1);
            }
            case COPPER -> effect(player, MobEffects.DIG_SPEED, seconds, amp + 2);
            case AMETHYST -> effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp + 2);
            case QUARTZ -> effect(player, MobEffects.DAMAGE_BOOST, seconds, amp + 1);
            case MOSS, FOOD -> effect(player, MobEffects.REGENERATION, seconds, amp + 1);
            case MUD -> effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp + 1);
            case LEAVES -> {
                effect(player, MobEffects.JUMP, seconds, amp);
                effect(player, MobEffects.INVISIBILITY, seconds, 0);
            }
            case WOOD -> effect(player, MobEffects.DAMAGE_BOOST, seconds, amp + 1);
            case STONE, ROCK, METAL, OTHER -> effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp + 1);
            case SAND -> effect(player, MobEffects.DIG_SPEED, seconds, amp + 1);
            case GLASS -> effect(player, MobEffects.MOVEMENT_SPEED, seconds, amp);
            case POTION -> {
                effect(player, MobEffects.ABSORPTION, seconds, amp + 1);
                effect(player, MobEffects.FIRE_RESISTANCE, seconds, 0);
            }
            case SLEEP -> {
                effect(player, MobEffects.REGENERATION, seconds, 0);
                effect(player, MobEffects.NIGHT_VISION, seconds, 0);
            }
            default -> effect(player, MobEffects.DAMAGE_RESISTANCE, seconds, amp);
        }
    }

    private static void effect(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> type,
                               int seconds, int amplifier) {
        player.addEffect(new MobEffectInstance(type, seconds * 20, amplifier, false, false));
    }

    private static Objective objective(Scoreboard board) {
        Objective objective = board.getObjective(OBJECTIVE);
        if (objective == null) {
            objective = board.addObjective(OBJECTIVE, ObjectiveCriteria.DUMMY,
                    Component.literal("Eatything Meal"), ObjectiveCriteria.RenderType.INTEGER, false, null);
        }
        return objective;
    }

    private static void updateHealth(ServerPlayer player, ActiveMeal meal) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) {
            return;
        }
        health.removeModifier(HEALTH_BONUS);
        if (meal != null) {
            double bonus = switch (MealAbility.byId(meal.ability())) {
                case IRON -> 20.0D;
                case DIAMOND, NETHERITE, DRAGON -> 12.0D;
                case BEDROCK -> 30.0D;
                case TOTEM, SPONGE, POTION -> 4.0D;
                default -> 0.0D;
            };
            if (bonus > 0) {
                health.addTransientModifier(new AttributeModifier(HEALTH_BONUS, bonus, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }
}
