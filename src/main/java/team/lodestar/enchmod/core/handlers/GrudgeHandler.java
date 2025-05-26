package team.lodestar.enchmod.core.handlers;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.GrudgeTargetData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleTypes;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.BillboardParticleBehavior;

import java.awt.*;
import java.util.UUID;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class GrudgeHandler {

    public static void applyGrudge(LivingEntity attacker, LivingEntity target, int maxStacks, boolean increment) {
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
            if (increment) {
                int amount = (target.getMaxHealth() > 20.0f) ? 1 : 2;
                addGrudgeEffect(target, amount, maxStacks);
                stacks += amount;
                if (stacks > maxStacks) {
                    stacks = maxStacks;
                }
            }
            grudgeData.updateData(increment ? lastTarget : null, stacks);
        }
    }

    public static void addGrudgeEffect(LivingEntity entity, int amount, int maxStacks) {
        int maxAmplifier = maxStacks - 1;
        var effect = entity.getEffect(ModMobEffectTypes.GRUDGE);
        if (effect != null) {
            //TODO: once we write a proper potion effect manager type thing in Lodestone, update this to use that
            effect.duration = 600;
            effect.amplifier += amount;
            if (effect.amplifier > maxAmplifier && effect.amplifier - amount <= maxAmplifier) {
                effect.amplifier = maxAmplifier;
            }
            else if (effect.amplifier < 0) {
                entity.removeEffect(ModMobEffectTypes.GRUDGE);
                sendForAllPlayerTrackingEntity(entity, new ClientboundRemoveMobEffectPacket(entity.getId(), ModMobEffectTypes.GRUDGE));
                return;
            }
        }
        else if (amount > 0) {
            effect = new MobEffectInstance(ModMobEffectTypes.GRUDGE, 600, amount - 1);
            entity.addEffect(effect);
        }
        if (effect != null) {
        sendForAllPlayerTrackingEntity(entity, new ClientboundUpdateMobEffectPacket(entity.getId(), effect, false));
        }
    }

    private static void sendForAllPlayerTrackingEntity(LivingEntity entity, Packet<ClientGamePacketListener> packet) {
        ChunkSource chunkSource = entity.level().getChunkSource();
        if (chunkSource instanceof ServerChunkCache) {
            ServerChunkCache chunkCache = (ServerChunkCache)chunkSource;
            chunkCache.broadcast(entity, packet);
        }
    }

    public static void handleGrudgeDamage(LivingDamageEvent.Pre event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            if (event.getEntity() instanceof LivingEntity target) {
                DamageSource damageSource = event.getSource();
                if (damageSource.getEntity() instanceof LivingEntity attacker) {
                    MobEffectInstance grudgeEffect = target.getEffect(ModMobEffectTypes.GRUDGE);
                    if (grudgeEffect != null) {
                        ItemStack weapon = damageSource.getWeaponItem();
                        float grudgeDamageMult = createEffectActivator(ModEnchantmentComponents.GRUDGE_DAMAGE.get(), serverLevel)
                                .setItemContext(weapon)
                                .countValue(weapon, attacker);
                        int grudgeStacks = grudgeEffect.getAmplifier() + 1;

                        float grudgeDamage = (Math.min(grudgeStacks, 5) * 0.5f) + (Math.max(grudgeStacks - 5, 0) * 0.25f);
                        event.setNewDamage(event.getNewDamage() + (grudgeDamageMult * grudgeDamage));
                        EnchMod.LOGGER.info("Damage applied: {} ", event.getNewDamage());
                    }
                }
            }
        }
    }
}
