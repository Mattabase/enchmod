package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.common.network.effects.FancyExplosionParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

public class BombArrowsHandler {

    public static void tickBombArrows(ServerLevel level, AbstractArrow arrow) {
        if (!arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        if (data.bombTimer == -1) {
            return;
        }
        int bombCountdown = data.bombDetonationCountdown.floor();
        float bombDetonationDamage = data.bombDetonationDamage.getValue();
        float bombDetonationRadius = data.bombDetonationRadius.getValue();
        data.bombTimer++;
        if (data.bombTimer == bombCountdown) {
            detonate(level, arrow.getOwner(), arrow.position(), bombDetonationDamage, bombDetonationRadius);
            data.removeBomb();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    public static void tickBombAttachments(ServerLevel level, LivingEntity stuckTarget) {
        if (!stuckTarget.hasData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA)) {
            return;
        }

        var data = stuckTarget.getData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);
        if (data.isEmpty()) {
            return;
        }
        boolean needsUpdate = data.tickBombAttachments(b -> {
            Entity attacker = level.getEntity(b.getAttacker());
            Vec3 explosionPosition = stuckTarget.position().add(0, stuckTarget.getBbHeight()/2, 0).add(b.getAttachmentDirection().scale(-0.25f));
            detonate(level, attacker, explosionPosition, b.getDamage(), b.getRadius());
        });
        if (needsUpdate) {
            stuckTarget.syncData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);
        }
    }

    public static void applyBombAttachment(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel)) {
            return;
        }
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            if (!arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) {
                return;
            }
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            int bombCountdown = data.bombDetonationCountdown.floor();
            float bombDetonationDamage = data.bombDetonationDamage.getValue();
            float bombDetonationRadius = data.bombDetonationRadius.getValue();
            if (bombCountdown <= 0 || bombDetonationDamage <= 0 || bombDetonationRadius <= 0) {
                return;
            }
            var bombData = target.getData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);
            bombData.addBombAttachment(arrow, target, bombCountdown, bombDetonationDamage, bombDetonationRadius);
            target.syncData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);

            data.removeBomb();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    public static boolean preventArrowSticking(AbstractArrow arrow) {
        if (arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            return data.visualData.isBomb;
        }
        return false;
    }

    public static void detonate(ServerLevel level, Entity owner, Vec3 position, float damage, float radius) {
        var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.BLAST_PROTECTION_RETALIATION, owner);
        ExplosionHandler.triggerSimplifiedExplosion(level, owner, damageSource, position, damage, radius, false);
        SoundHelper.playSound(owner, ModSoundEvents.BOMB_ARROW_DETONATION.get(), owner.getSoundSource(), 1.0f, 1.0f);

        ModParticleEffectTypes.FANCY_EXPLOSION
                .createEffect(position)
                .customData(new FancyExplosionParticleEffect.FancyExplosionParticleEffectData(radius))
                .color(ColorParticleData.createGrayParticleColor(level.random))
                .spawn(level);
    }
}