package dev.eatything.client;

import dev.eatything.Eatything;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public final class EatythingClientRenderers {
    private EatythingClientRenderers() {
    }

    public static void register() {
        EntityRendererRegistry.register(dev.eatything.EatythingEntities.THROWN_SWORD, ThrownItemRenderer::new);
    }
}
