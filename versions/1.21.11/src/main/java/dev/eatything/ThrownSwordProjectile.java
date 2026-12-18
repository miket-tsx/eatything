package dev.eatything;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownSwordProjectile extends ThrowableItemProjectile {
    public ThrownSwordProjectile(EntityType<? extends ThrownSwordProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public ThrownSwordProjectile(Level level, LivingEntity thrower) {
        this(EatythingEntities.THROWN_SWORD, level);
        this.setOwner(thrower);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.15D, thrower.getZ());
        this.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 2.6F, 0.2F);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.IRON_SWORD;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(this.getOwner() instanceof LivingEntity owner)) {
            return;
        }
        if (hit.getEntity().isAttackable()) {
            hit.getEntity().hurt(this.damageSources().thrown(this, owner), 9.0F);
            if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CRIT, hit.getLocation().x, hit.getLocation().y,
                        hit.getLocation().z, 14, 0.2D, 0.2D, 0.2D, 0.05D);
            }
        }
        this.discard();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }
}
