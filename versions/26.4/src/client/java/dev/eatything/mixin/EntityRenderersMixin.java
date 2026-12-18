package dev.eatything.mixin;

import dev.eatything.EatythingEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.Registry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderers.class)
public abstract class EntityRenderersMixin {
    @Inject(method = "bootstrap", at = @At("RETURN"))
    private static void eatything$register(Registry<EntityRendererProvider<?>> registry, CallbackInfo ci) {
        Registry.registerForHolder(registry, dev.eatything.Eatything.id("thrown_sword"), context -> new ThrownItemRenderer(context));
    }
}
