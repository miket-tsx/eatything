package dev.eatything;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.CRC32;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public final class MealRecipes {
    private MealRecipes() {
    }

    public static ActiveMeal from(ItemStack stack) {
        String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
        String hoverName = stack.getHoverName().getString();
        MealAbility ability = forItem(name, stack.getItem());
        int power = powerFor(name, ability);
        return new ActiveMeal(ability.id, power, hoverName);
    }

    private static MealAbility forItem(String name, Item item) {
        if (name.contains("diamond")) return MealAbility.DIAMOND;
        if (name.contains("netherite")) return MealAbility.NETHERITE;
        if (name.contains("iron") || name.equals("raw_iron")) return MealAbility.IRON;
        if (name.contains("gold") || name.equals("raw_gold")) return MealAbility.GOLD;
        if (name.contains("emerald")) return MealAbility.EMERALD;
        if (name.contains("lapis")) return MealAbility.LAPIS;
        if (name.contains("redstone")) return MealAbility.REDSTONE;
        if (name.contains("coal")) return MealAbility.COAL;
        if (name.contains("copper") || name.equals("raw_copper")) return MealAbility.COPPER;
        if (name.contains("amethyst")) return MealAbility.AMETHYST;
        if (name.contains("quartz")) return MealAbility.QUARTZ;
        if (name.contains("obsidian")) return MealAbility.OBSIDIAN;
        if (name.contains("bedrock")) return MealAbility.BEDROCK;
        if (name.contains("prismarine")) return MealAbility.PRISMARINE;
        if (name.contains("glowstone") || name.contains("sea_lantern")) return MealAbility.GLOWSTONE;
        if (name.contains("torch") || name.contains("lantern")) return MealAbility.TORCH;
        if (name.contains("pumpkin") || name.contains("melon")) return MealAbility.PUMPKIN;
        if (name.contains("sponge")) return MealAbility.SPONGE;
        if (name.contains("hay")) return MealAbility.HAY;
        if (name.contains("slime")) return MealAbility.SLIME;
        if (name.contains("honey")) return MealAbility.HAY;
        if (name.contains("ice") || name.contains("packed_ice") || name.contains("blue_ice")) return MealAbility.ICE;
        if (name.contains("snow")) return MealAbility.SNOW;
        if (name.contains("moss")) return MealAbility.MOSS;
        if (name.contains("mud") || name.contains("clay")) return MealAbility.MUD;
        if (name.contains("glass")) return MealAbility.GLASS;
        if (name.contains("wool") || name.contains("carpet")) return MealAbility.WOOL;
        if (name.contains("leaves")) return MealAbility.LEAVES;
        if (name.contains("planks") || name.contains("log") || name.contains("wood") || name.contains("stem")) return MealAbility.WOOD;
        if (name.contains("bookshelf") || name.contains("book") || name.contains("paper")) return MealAbility.BOOK;
        if (name.contains("crafting") || name.contains("table") || name.contains("chest") || name.contains("barrel")) return MealAbility.MACHINE;
        if (name.contains("furnace") || name.contains("smoker") || name.contains("blast") || name.contains("piston") || name.contains("dispenser") || name.contains("dropper") || name.contains("observer")) return MealAbility.MACHINE;
        if (name.contains("tnt")) return MealAbility.CREEPER;
        if (name.contains("spawner")) return MealAbility.BEDROCK;
        if (name.contains("bed")) return MealAbility.SLEEP;
        if (name.contains("sand") || name.contains("gravel")) return MealAbility.SAND;
        if (name.contains("dirt") || name.contains("grass_block") || name.contains("farmland")) return MealAbility.DIRT;
        if (name.contains("seed") || name.contains("sapling") || name.contains("flower")) return MealAbility.SEED;
        if (name.contains("egg")) return MealAbility.EGG;
        if (name.contains("milk")) return MealAbility.MILK;
        if (name.contains("chicken")) return MealAbility.CHICKEN;
        if (name.contains("feather")) return MealAbility.FEATHER;
        if (name.contains("ender")) return MealAbility.ENDER;
        if (name.contains("blaze")) return MealAbility.BLAZE;
        if (name.contains("creeper")) return MealAbility.CREEPER;
        if (name.contains("sword")) return MealAbility.SWORD;
        if (name.contains("trident")) return MealAbility.TRIDENT;
        if (name.contains("elytra")) return MealAbility.ELYTRA;
        if (name.contains("totem")) return MealAbility.TOTEM;
        if (name.contains("bow")) return MealAbility.BOW;
        if (name.contains("shield")) return MealAbility.SHIELD;
        if (name.contains("dragon")) return MealAbility.DRAGON;
        if (name.contains("potion") || name.contains("stew") || name.contains("soup")) return MealAbility.POTION;
        if (name.contains("bread") || name.contains("meat") || name.contains("apple") || name.contains("carrot") || name.contains("potato") || name.contains("berry") || name.contains("fruit")) return MealAbility.FOOD;

        if (item instanceof net.minecraft.world.item.BlockItem blockItem) {
            Block block = blockItem.getBlock();
            String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
            return fallback(blockName);
        }
        return fallback(name);
    }

    private static MealAbility fallback(String name) {
        MealAbility[] pool = {
                MealAbility.STONE, MealAbility.ROCK, MealAbility.METAL, MealAbility.OTHER,
                MealAbility.STONE, MealAbility.WATER, MealAbility.GLASS, MealAbility.STONE
        };
        return pool[Math.floorMod(hash(name), pool.length)];
    }

    private static int powerFor(String name, MealAbility ability) {
        if (ability == MealAbility.STONE || ability == MealAbility.ROCK || ability == MealAbility.OTHER) {
            return 1 + Math.floorMod(hash(name), 3);
        }
        return 1;
    }

    private static int hash(String value) {
        CRC32 crc = new CRC32();
        crc.update(value.getBytes(StandardCharsets.UTF_8));
        return (int) crc.getValue();
    }
}
