package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import team.lodestar.enchmod.common.data.attachment.projectile.EnchantedAspectData;
import team.lodestar.enchmod.common.network.effects.FancyExplosionParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentDataHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import javax.annotation.Nullable;
import java.util.List;

public class ExplosionHandler {

    public static ExplosionSpawner createExplosion() {
        return new ExplosionSpawner();
    }

    public static class ExplosionSpawner {
        public Entity owner;
        public EnchantedAspectData aspectData;
        public ColorParticleData colorParticleData = null;
        public boolean isInfinity;
        public boolean spawnParticles = true;
        public List<MobEffectInstance> effectsToApply = List.of();
        public boolean damagePets = true;

        public ExplosionSpawner setOwner(Entity owner) {
            this.owner = owner;
            return this;
        }

        public ExplosionSpawner setAspectData(Entity aspectBearer) {
            return setAspectData(aspectBearer.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA));
        }

        public ExplosionSpawner setAspectData(ItemStack aspectBearer) {
            return setAspectData(new EnchantedAspectData(aspectBearer));
        }

        public ExplosionSpawner setAspectData(EnchantedAspectData aspectData) {
            this.aspectData = aspectData;
            return this;
        }

        public ExplosionSpawner figureOutInfinity(ServerLevel level, ItemStack stack) {
            if (LodestoneEnchantmentDataHelper.getEnchantmentLevel(level, Enchantments.INFINITY, stack) > 0) {
                return setInfinity(true);
            }
            return this;
        }

        public ExplosionSpawner figureOutInfinity(Entity entity) {
            if (entity instanceof InfinityHandler.IInfinityState infinity) {
                return setInfinity(infinity.isInfinitySourced());
            }
            return this;
        }

        public ExplosionSpawner setInfinity(boolean infinity) {
            isInfinity = infinity;
            return this;
        }

        public ExplosionSpawner disableParticles() {
            spawnParticles = false;
            return this;
        }

        public ExplosionSpawner customColor(ColorParticleData data) {
            colorParticleData = data;
            return this;
        }

        public ExplosionSpawner distributeEffects(List<MobEffectInstance> effects) {
            this.effectsToApply = effects;
            return this;
        }

        public ExplosionSpawner sparePets() {
            this.damagePets = false;
            return this;
        }

        public void spawnExplosion(ServerLevel level, DamageSource damageSource, Vec3 explosionCenter, float damage, float radius) {
            var explosion = new Explosion(
                    level, owner, damageSource, new AspectedExplosionDamageCalculator(aspectData, damage, damagePets, effectsToApply),
                    explosionCenter.x, explosionCenter.y, explosionCenter.z, radius, false,
                    Explosion.BlockInteraction.KEEP, //todo make this state configurable as well, since overload enchantment exists
                    ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE
            );
            if (EventHooks.onExplosionStart(level, explosion)) {
                return;
            }

            explosion.explode();
            explosion.finalizeExplosion(false);
            if (!spawnParticles) return;
            var effect = ModParticleEffectTypes.FANCY_EXPLOSION
                    .createEffect(explosionCenter)
                    .customData(new FancyExplosionParticleEffect.FancyExplosionParticleEffectData(radius));
            var color = isInfinity ? InfinityHandler.createInfinityParticleColor(level.random) : colorParticleData != null ? colorParticleData : ColorParticleData.createGrayParticleColor(level.random);

            if (aspectData != null) {   
                var optional = aspectData.pickAspectedColor();
                if (optional.isPresent()) {
                    effect.color(optional.get());
                } else {
                    effect.color(color);
                }
            } else {
                effect.color(color);
            }
            effect.spawn(level);
        }
    }

    public static class AspectedExplosionDamageCalculator extends ExplosionDamageCalculator {
        @Nullable
        public final EnchantedAspectData enchantedAspectData;
        public final float damage;
        public final List<MobEffectInstance> effectsToApply;
        public final boolean damagePets;

        public AspectedExplosionDamageCalculator(@Nullable EnchantedAspectData enchantedAspectData, float damage, boolean damagePets, List<MobEffectInstance> effectsToApply) {
            this.enchantedAspectData = enchantedAspectData;
            this.damage = damage;
            this.effectsToApply = effectsToApply;
            this.damagePets = damagePets;
        }

        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            if (!(entity instanceof LivingEntity)) {
                return false;
            }
            if (!damagePets && entity instanceof TamableAnimal tamableanimal && tamableanimal.isTame()) {
                return false;
            }
            return super.shouldDamageEntity(explosion, entity);
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            if (enchantedAspectData != null) {
                enchantedAspectData.apply(entity);
            }
            if (!effectsToApply.isEmpty() && entity instanceof LivingEntity living) {
                for (MobEffectInstance effect : effectsToApply) {
                    living.addEffect(effect);
                }
            }
            return damage;
        }
    }
}