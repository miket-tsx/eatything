package dev.eatything.mixin;

import dev.eatything.MealAbility;
import dev.eatything.client.EatythingClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class SwordInHandMixin {
    @Inject(method = "extractPlayerState", at = @At("RETURN"))
    private void eatything$swapSword(net.minecraft.client.Camera camera,
            net.minecraft.client.DeltaTracker delta, float partialTick,
            PlayerRenderState state, CallbackInfo ci) {
        if (EatythingClient.activeMeal == null
                || !EatythingClient.activeMeal.ability().equals(MealAbility.SWORD.id)) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return;
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        var hands = state.firstPersonHandsAndItems;
        hands.mainHandItem = sword;
        hands.mainHandRenderState.clear();
        client.getItemModelResolver().updateForLiving(hands.mainHandRenderState, sword,
                ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, player);
        hands.offHandItem = sword;
        hands.offHandRenderState.clear();
        client.getItemModelResolver().updateForLiving(hands.offHandRenderState, sword,
                ItemDisplayContext.FIRST_PERSON_LEFT_HAND, player);
    }
}
