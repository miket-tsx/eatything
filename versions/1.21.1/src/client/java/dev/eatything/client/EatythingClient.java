package dev.eatything.client;

import dev.eatything.ActiveMeal;
import dev.eatything.EatNetworking;
import dev.eatything.EatTarget;
import dev.eatything.Eatything;
import dev.eatything.MealAbility;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class EatythingClient implements ClientModInitializer {
    public static ActiveMeal activeMeal;

    @Override
    public void onInitializeClient() {
        EatythingClientRenderers.register();
        ClientPlayNetworking.registerGlobalReceiver(EatNetworking.MealPayload.ID, (payload, context) ->
                context.client().execute(() -> activeMeal = payload.meal()));
        ClientPlayNetworking.registerGlobalReceiver(EatNetworking.MealResetPayload.ID, (payload, context) ->
                context.client().execute(() -> activeMeal = null));
        ClientPlayNetworking.registerGlobalReceiver(EatNetworking.EatFxPayload.ID, (payload, context) ->
                context.client().execute(() -> EatingAnimation.start(payload.source(), payload.ability(), payload.icon())));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudRenderCallback.EVENT.register((graphics, tracker) -> EatingAnimation.render(graphics, tracker.getGameTimeDeltaPartialTick(false)));
    }

    private void tick(Minecraft client) {
        if (client.player == null || client.screen != null || !client.options.keyShift.isDown()) {
            return;
        }
        while (client.options.keyAttack.consumeClick()) {
            sendTarget(client);
        }
        if (activeMeal != null && activeMeal.ability().equals(MealAbility.SWORD.id)) {
            while (client.options.keyUse.consumeClick()) {
                ClientPlayNetworking.send(new EatNetworking.ThrowSwordPayload(false));
            }
        }
    }

    private static void sendTarget(Minecraft client) {
        HitResult hit = client.hitResult;
        if (hit instanceof BlockHitResult block) {
            ClientPlayNetworking.send(new EatNetworking.EatPayload(new EatTarget(0, block.getBlockPos(), 0)));
        } else if (hit instanceof EntityHitResult entity) {
            ClientPlayNetworking.send(new EatNetworking.EatPayload(new EatTarget(1, entity.getEntity().blockPosition(), entity.getEntity().getId())));
        }
    }
}
