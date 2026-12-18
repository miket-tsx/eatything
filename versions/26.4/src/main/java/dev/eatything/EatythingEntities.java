package dev.eatything;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class EatythingEntities {
    public static final EntityType<ThrownSwordProjectile> THROWN_SWORD = createType();

    private EatythingEntities() {
    }

    private static EntityType<ThrownSwordProjectile> createType() {
        EntityType.Builder<ThrownSwordProjectile> builder = EntityType.Builder.<ThrownSwordProjectile>of(
                (type, level) -> new ThrownSwordProjectile(type, level), MobCategory.MISC)
                .sized(0.3F, 0.3F)
                .clientTrackingRange(4)
                .updateInterval(1);
        var key = ResourceKey.create(Registries.ENTITY_TYPE, Eatything.id("thrown_sword"));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void register() {
        // Touching THROWN_SWORD above is the registration; don't freeze other mods out.
    }
}
