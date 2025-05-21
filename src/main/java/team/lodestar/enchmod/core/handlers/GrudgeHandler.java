package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.GrudgeTargetData;
import team.lodestar.enchmod.common.network.payloads.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.helpers.EntityHelper;

import java.util.Optional;
import java.util.UUID;

public class GrudgeHandler {

    public static void applyGrudge(LivingEntity attacker, LivingEntity target, int maxStacks) {
        if (target.level() instanceof ServerLevel level) {
            GrudgeTargetData grudgeData = attacker.getData(ModAttachmentTypes.GRUDGE_TARGET_DATA);
            UUID lastTarget = grudgeData.getLastTarget();
            int stacks = grudgeData.getStacks();
            if (!target.getUUID().equals(lastTarget)) {
                if (level.getEntity(lastTarget) instanceof LivingEntity lastTargetEntity) {
                    addGrudgeEffect(lastTargetEntity, -stacks, maxStacks);
                }
                lastTarget = target.getUUID();
                stacks = 0;
            }
            addGrudgeEffect(target, 1, maxStacks);
            stacks++;
            if (stacks > maxStacks) {
                stacks = maxStacks;
            }
            grudgeData.updateData(lastTarget, stacks);
        }
    }

    public static void addGrudgeEffect(LivingEntity entity, int amount, int maxStacks) {
        int maxAmplifier = maxStacks - 1;
        var effect = entity.getEffect(ModMobEffectTypes.GRUDGE);
        if (effect != null) {
            //TODO: once we write a proper potion effect manager type thing in Lodestone, update this to use that
            effect.duration = 200;
            effect.amplifier += amount;
            if (effect.amplifier > maxAmplifier && effect.amplifier - amount <= maxAmplifier) {
                effect.amplifier = maxAmplifier;
            }
            else if (effect.amplifier < 0) {
                entity.removeEffect(ModMobEffectTypes.GRUDGE);
            }
            EntityHelper.syncEffect(effect, entity);
        }
        else if (amount > 0) {
            effect = new MobEffectInstance(ModMobEffectTypes.GRUDGE, 200, amount - 1);
            entity.addEffect(effect);
        }
    }
}
