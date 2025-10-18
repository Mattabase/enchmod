package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.network.payloads.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.EntityHelper;

public class RageHandler {

    public static void applyRage(LivingEntity attacker, int duration, int limit) {
        var rage = ModMobEffectTypes.RAGE;
        var effect = attacker.getEffect(rage);

        if (effect != null) {
            EntityHelper.amplifyEffect(effect, attacker, 1, limit + 1);
            EntityHelper.extendEffect(effect, attacker, duration, duration);
        }
        else {
            attacker.addEffect(new MobEffectInstance(rage, duration, 0));
        }
    }

    public static void triggerRage(ServerLevel level, LivingEntity attacker, LivingEntity target, float damageRatio) {
        MobEffectInstance effect = attacker.getEffect(ModMobEffectTypes.RAGE);
        if (effect != null) {
            float damage = (effect.getAmplifier() + 1) * damageRatio;
            target.hurt(DamageTypeHelper.create(level, ModDamageTypeKeys.RAGE, attacker), damage);
            PacketDistributor.sendToPlayersTrackingEntity(target, new FrenzyCritParticleDataPayload(target));
        }

    }
}