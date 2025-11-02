package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.VectorReadingData;
import team.lodestar.enchmod.common.enchanting.effects.*;
import team.lodestar.enchmod.common.network.effects.vector_reading.VectorReadingDisplayParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_reading.VectorReadingRadialParticleEffect;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.awt.*;

import static team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEffectCommonsHelper.attackPredicate;
import static team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEntityEffectHelper.findEnchantmentEffect;
import static team.lodestar.lodestone.systems.enchanting.LodestoneEntityEnchantmentEffectFilter.byType;

public class VectorReadingHandler {

    public static final Color EMERALD_COLOR = new Color(176, 239, 21);

    public static void triggerRadialPulse(ServerLevel level, LivingEntity shieldUser, float damage, float range, int duration) {
        ModParticleEffectTypes.VECTOR_READING_RADIAL.createEffect(shieldUser)
                .customData(new VectorReadingRadialParticleEffect.VectorReadingRadialParticleEffectData(range))
                .color(EMERALD_COLOR)
                .spawn(level);
        var area = shieldUser.getBoundingBox()
                .inflate(range*2, 2f, range*2);
        var targets = level.getEntitiesOfClass(LivingEntity.class, area, attackPredicate(shieldUser));
        for (LivingEntity target : targets) {
            applyDragonsDream(level, target, damage, duration);
        }
    }

    public static void triggerDirectionalPulse(ServerLevel level, LivingEntity shieldUser, ItemStack shield, float vectorReadingDamage, int vectorReadingDuration) {
        var effect = findEnchantmentEffect(shield, byType(TriggerShieldBashEffect.class));
        float damage = effect.getValue(TriggerShieldBashEffect::damage, 6f);
        float force = effect.getValue(TriggerShieldBashEffect::force, 1f);
        float cooldown = effect.getValue(TriggerShieldBashEffect::cooldown, 4f);

        triggerDirectionalPulse(level, shieldUser, damage, force, vectorReadingDamage, vectorReadingDuration);

        if (shieldUser instanceof Player player) {
            ItemCooldowns cooldowns = player.getCooldowns();
            Item shieldItem = shield.getItem();
            if (cooldowns.isOnCooldown(shieldItem)) {
                int duration = Mth.floor(cooldown * 20);
                cooldowns.removeCooldown(shieldItem);
                cooldowns.addCooldown(shieldItem, duration);
            }
        }
    }

    public static void triggerDirectionalPulse(ServerLevel level, LivingEntity shieldUser,
                                               float bashDamage, float bashForce, float vectorReadingDamage, int vectorReadingDuration) {
        ModParticleEffectTypes.SHIELD_BASH.createEffect()
                .color(EMERALD_COLOR)
                .forwardOffset(1.4f)
                .upwardOffset(-0.2f)
                .originatesFrom(shieldUser)
                .spawn(level);
        var targets = ShieldBashHandler.triggerShieldBash(level, shieldUser, bashDamage, bashForce, false);
        for (LivingEntity target : targets) {
            applyDragonsDream(level, target, vectorReadingDamage, vectorReadingDuration);
        }
    }

    public static void handleDragonsDreamIndicator(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!entity.hasData(ModAttachmentTypes.VECTOR_READING_DATA)) return;

        if (!entity.hasEffect(ModMobEffectTypes.DRAGONS_DREAM)) {
            entity.removeData(ModAttachmentTypes.VECTOR_READING_DATA);
            return;
        }
        var data = entity.getData(ModAttachmentTypes.VECTOR_READING_DATA);
        if (data.shouldPlayIndicatorSound()) {
            SoundHelper.playSound(entity, ModSoundEvents.DRAGONS_DREAM_INDICATE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    public static void handleDragonsDreamDamage(LivingDamageEvent.Post event) {
        var target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        var source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (!source.is(ModTags.DamageTypeTags.TRIGGERS_VECTOR_READING)) {
            return;
        }
        if (!target.hasData(ModAttachmentTypes.VECTOR_READING_DATA)) {
            return;
        }
        Entity directAttacker = source.getDirectEntity();
        if (directAttacker == null) {
            return;
        }
        var data = target.getData(ModAttachmentTypes.VECTOR_READING_DATA);
        var optional = data.findUnfavorableAngle(target, directAttacker);
        if (optional.isPresent()) {
            var angle = optional.get();
            target.invulnerableTime = 0;
            target.hurt(DamageTypeHelper.create(level, ModDamageTypeKeys.DRAGONS_DREAM, attacker), angle.damage());

            ModParticleEffectTypes.VECTOR_READING_DAMAGE.createEffect()
                    .color(EMERALD_COLOR)
                    .originatesFrom(directAttacker)
                    .forwardOffset(-target.getBbWidth())
                    .targets(target)
                    .tiedToTarget()
                    .spawn(level);
            float pitch = RandomHelper.randomBetween(level.random, 0.6f, 0.8f);
            SoundHelper.playSound(directAttacker, ModSoundEvents.DRAGONS_DREAM_DAMAGE.get(), attacker.getSoundSource(), 1.0f, pitch);
        }
    }

    public static void applyDragonsDream(ServerLevel level, LivingEntity target, float damage, int duration) {
        int amplifier = 0;
        VectorReadingData data;
        if (target.hasEffect(ModMobEffectTypes.DRAGONS_DREAM) && target.hasData(ModAttachmentTypes.VECTOR_READING_DATA)) {
            data = target.getData(ModAttachmentTypes.VECTOR_READING_DATA);
            amplifier = data.getActiveAngles() - 1;
        } else {
            data = new VectorReadingData();
        }
        data = data.addAngle(level, damage);
        target.setData(ModAttachmentTypes.VECTOR_READING_DATA, data);
        target.addEffect(new MobEffectInstance(ModMobEffectTypes.DRAGONS_DREAM, duration, amplifier));

        var particleData = new VectorReadingDisplayParticleEffect.VectorReadingDisplayParticleEffectData(target.getId(), data.getUnfavorableAngles());
        ModParticleEffectTypes.VECTOR_READING_DISPLAY.createEffect(target)
                .customData(particleData)
                .color(EMERALD_COLOR)
                .spawn(level);
    }
}
