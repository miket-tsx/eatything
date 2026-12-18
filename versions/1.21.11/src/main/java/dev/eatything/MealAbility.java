package dev.eatything;

import java.util.Locale;

public enum MealAbility {
    CHICKEN("chicken"),
    IRON("iron"),
    SWORD("sword"),
    FEATHER("feather"),
    ENDER("ender"),
    BLAZE("blaze"),
    SLIME("slime"),
    CREEPER("creeper"),
    DIAMOND("diamond"),
    GOLD("gold"),
    EMERALD("emerald"),
    REDSTONE("redstone"),
    LAPIS("lapis"),
    COAL("coal"),
    OBSIDIAN("obsidian"),
    BEDROCK("bedrock"),
    NETHERITE("netherite"),
    TRIDENT("trident"),
    ELYTRA("elytra"),
    TOTEM("totem"),
    BOOK("book"),
    WATER("water"),
    ICE("ice"),
    SNOW("snow"),
    PUMPKIN("pumpkin"),
    GLOWSTONE("glowstone"),
    TORCH("torch"),
    SPONGE("sponge"),
    HAY("hay"),
    MILK("milk"),
    EGG("egg"),
    BOW("bow"),
    SLEEP("sleep"),
    SHIELD("shield"),
    DRAGON("dragon"),
    PRISMARINE("prismarine"),
    COPPER("copper"),
    AMETHYST("amethyst"),
    QUARTZ("quartz"),
    MOSS("moss"),
    MUD("mud"),
    LEAVES("leaves"),
    WOOD("wood"),
    STONE("stone"),
    DIRT("dirt"),
    SAND("sand"),
    GLASS("glass"),
    WOOL("wool"),
    METAL("metal"),
    MACHINE("machine"),
    FOOD("food"),
    POTION("potion"),
    SEED("seed"),
    ROCK("rock"),
    OTHER("other");

    public final String id;

    MealAbility(String id) {
        this.id = id;
    }

    public static MealAbility byId(String id) {
        for (MealAbility ability : values()) {
            if (ability.id.equals(id)) {
                return ability;
            }
        }
        return OTHER;
    }

    public String label() {
        return "eatything.ability." + id;
    }
}
