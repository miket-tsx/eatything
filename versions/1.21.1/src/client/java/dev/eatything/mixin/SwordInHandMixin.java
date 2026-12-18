package dev.eatything.mixin;

import dev.eatything.MealAbility;
import dev.eatything.client.EatythingClient;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemInHandRenderer.class)
public abstract class SwordInHandMixin {
    @ModifyVariable(method = "renderItem", at = @At("HEAD"), argsOnly = true, index = 2)
    private ItemStack eatything$swapSword(ItemStack held) {
        if (EatythingClient.activeMeal != null
                && EatythingClient.activeMeal.ability().equals(MealAbility.SWORD.id)) {
            return new ItemStack(Items.IRON_SWORD);
        }
        return held;
    }
}
