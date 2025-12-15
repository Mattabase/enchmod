package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class ExplosionHandler {

    public static void triggerSimplifiedExplosion(ServerLevel level, @Nullable LivingEntity explosionOwner, DamageSource damageSource, Vec3 explosionCenter, float damage, float radius, boolean spawnParticles) {
        var explosion = new Explosion(
                level, explosionOwner, damageSource, new SimpleExplosionDamageCalculator(damage),
                explosionCenter.x, explosionCenter.y, explosionCenter.z, radius, false,
                Explosion.BlockInteraction.KEEP,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE
        );
        if (net.neoforged.neoforge.event.EventHooks.onExplosionStart(level, explosion)) {
            return;
        }

        explosion.explode();
        explosion.finalizeExplosion(spawnParticles);
    }


    public static class SimpleExplosionDamageCalculator extends ExplosionDamageCalculator {
        public final float damage;

        public SimpleExplosionDamageCalculator(float damage) {
            this.damage = damage;
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            return damage;
        }
    }
}
