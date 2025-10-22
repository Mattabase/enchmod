package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueEffectHelper;
import team.lodestar.enchmod.common.network.payloads.crit.CounterCritParticleDataPayload;
import team.lodestar.enchmod.common.network.payloads.crit.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

public class CounterAttackHandler {

    public static void applyCounter(LivingEntity attacker, int duration) {
        var counter = ModMobEffectTypes.COUNTER;
        var effect = attacker.getEffect(counter);

        if (effect != null) {
            EntityHelper.extendEffect(effect, attacker, duration, duration);
            return;
        }
        SoundHelper.playSound(attacker, ModSoundEvents.COUNTER_BLOCK.get(), 0.5f, 1f);
        attacker.addEffect(new MobEffectInstance(counter, duration, 0));
    }

    public static void triggerCounterAttack(ServerLevel level, LivingEntity attacker, ItemStack weapon, LivingEntity target, float power) {
        MobEffectInstance effect = attacker.getEffect(ModMobEffectTypes.COUNTER);
        if (effect != null) {
            float damage = EnchantmentValueEffectHelper.getAccurateAttackDamage(attacker, weapon) * (power - 1);
            target.hurt(DamageTypeHelper.create(level, ModDamageTypeKeys.COUNTER_ATTACK, attacker), damage);
            PacketDistributor.sendToPlayersTrackingEntity(target, new CounterCritParticleDataPayload(target));
            attacker.removeEffect(effect.getEffect());
            SoundHelper.playSound(attacker, ModSoundEvents.COUNTER_ATTACK.get(), 1f, 1f);
        }
    }
}