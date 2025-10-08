package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.chunk.ChunkSource;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class GrudgeHandler {

    public static void addGrudgeEffect(LivingEntity entity, int amount, int maxStacks) {
        int maxAmplifier = maxStacks - 1;
        var effect = entity.getEffect(ModMobEffectTypes.GRUDGE);
        if (effect != null) {
            //TODO: once we write a proper potion effect manager type thing in Lodestone, update this to use that
            effect.duration = 600;
            effect.amplifier += amount;
            if (effect.amplifier > maxAmplifier && effect.amplifier - amount <= maxAmplifier) {
                effect.amplifier = maxAmplifier;
            } else if (effect.amplifier < 0) {
                entity.removeEffect(ModMobEffectTypes.GRUDGE);
                sendForAllPlayerTrackingEntity(entity, new ClientboundRemoveMobEffectPacket(entity.getId(), ModMobEffectTypes.GRUDGE));
                return;
            }
        } else if (amount > 0) {
            effect = new MobEffectInstance(ModMobEffectTypes.GRUDGE, 600, amount - 1);
            entity.addEffect(effect);
        }
        if (effect != null) {
            sendForAllPlayerTrackingEntity(entity, new ClientboundUpdateMobEffectPacket(entity.getId(), effect, false));
        }
    }

    private static void sendForAllPlayerTrackingEntity(LivingEntity entity, Packet<ClientGamePacketListener> packet) {
        ChunkSource chunkSource = entity.level().getChunkSource();
        if (chunkSource instanceof ServerChunkCache chunkCache) {
            chunkCache.broadcast(entity, packet);
        }
    }

    public static void handleGrudgeDamage(LivingDamageEvent.Pre event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            if (event.getEntity() instanceof LivingEntity target) {
                DamageSource damageSource = event.getSource();
                if (damageSource.getEntity() instanceof LivingEntity attacker) {
                    var grudgeEffect = target.getEffect(ModMobEffectTypes.GRUDGE);
                    if (grudgeEffect != null) {
                        var weapon = damageSource.getWeaponItem();
                        float multiplier = createEffectActivator(ModEnchantmentComponents.GRUDGE_STRENGTH.get(), serverLevel)
                                .setItemContext(weapon)
                                .countValue(weapon, attacker);
                        int grudgeStacks = grudgeEffect.getAmplifier() + 1;
                        float grudgeDamage = Math.min(grudgeStacks, 5) * 0.5f + Math.max(grudgeStacks - 5, 0) * 0.25f;
                        event.setNewDamage(event.getNewDamage() + (multiplier * grudgeDamage));
                    }
                }
            }
        }
    }
}