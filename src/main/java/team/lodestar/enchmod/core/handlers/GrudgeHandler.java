package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.network.payloads.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class GrudgeHandler {

    public static void applyGrudge(ServerLevel level, LivingEntity attacker, LivingEntity target, float threshold, float damage) {
        var grudge = ModMobEffectTypes.GRUDGE;
        var effect = target.getEffect(grudge);
        int amplifier = 0;

        if (effect != null) {
            amplifier = effect.getAmplifier();
            if (amplifier >= threshold) {
                target.hurt(DamageTypeHelper.create(level, ModDamageTypeKeys.GRUDGE, attacker), damage);
                PacketDistributor.sendToPlayersTrackingEntity(target, new FrenzyCritParticleDataPayload(target));
            }
            else {
                amplifier++;
            }
        }
        target.addEffect(new MobEffectInstance(grudge, 600, amplifier));
    }
}