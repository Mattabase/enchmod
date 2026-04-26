package team.lodestar.enchmod.core.handlers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import team.lodestar.enchmod.client.particle.effects.MotionLineParticleEffects;
import team.lodestar.enchmod.common.data.attachment.PullHopData;
import team.lodestar.enchmod.common.enchanting.effect.RechargePullHopEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentValueEffectHelper;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.awt.*;

import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEntityEffectHelper.findEnchantmentEffect;
import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEntityEnchantmentEffectFilter.byType;

public class PullHopHandler {
    public static final Color PULL_HOP_COLOR = new Color(131, 239, 41);

    public static void triggerPullHop(LivingEvent.LivingJumpEvent event) {
        LivingEntity entity = event.getEntity();
        boolean hasPullHopData = entity.hasData(ModAttachmentTypes.PULL_HOP_DATA);
        boolean canHop = entity.isUsingItem();
        var level = entity.level();
        long gameTime = level.getGameTime();
        Vec3 movement = entity instanceof ServerPlayer ? entity.getKnownMovement() : entity.getDeltaMovement();
        if (Math.sqrt(movement.x * movement.x + movement.z * movement.z) < 0.02f) {
            return;
        }
        if (!canHop && hasPullHopData) {
            var data = entity.getData(ModAttachmentTypes.PULL_HOP_DATA);
            canHop = data.canHopViaGracePeriod(level);
        }
        if (canHop) {
            var usedItem = entity.getUseItem();
            int enchantmentLevel;
            if (usedItem.isEmpty()) {
                var mainHandItem = entity.getMainHandItem();
                var offHandItem = entity.getMainHandItem();
                int mainHandEnchantmentLevel = ModEnchantmentKeys.getEnchantmentLevel(level, ModEnchantmentKeys.PULL_HOP, mainHandItem);
                int offHandEnchantmentLevel = ModEnchantmentKeys.getEnchantmentLevel(level, ModEnchantmentKeys.PULL_HOP, offHandItem);
                if (mainHandEnchantmentLevel > offHandEnchantmentLevel) {
                    enchantmentLevel = mainHandEnchantmentLevel;
                    usedItem = mainHandItem;
                } else {
                    enchantmentLevel = offHandEnchantmentLevel;
                    usedItem = offHandItem;
                }
            } else {
                enchantmentLevel = ModEnchantmentKeys.getEnchantmentLevel(level, ModEnchantmentKeys.PULL_HOP, usedItem);
            }
            if (enchantmentLevel > 0) {
                if (!hasPullHopData) {
                    var effect = findEnchantmentEffect(usedItem, byType(RechargePullHopEffect.class));
                    float activations = effect.getValue(RechargePullHopEffect::activations, 0f);
                    entity.setData(ModAttachmentTypes.PULL_HOP_DATA, new PullHopData(Mth.floor(activations), gameTime));
                    entity.syncData(ModAttachmentTypes.PULL_HOP_DATA);
                }
                var data = entity.getData(ModAttachmentTypes.PULL_HOP_DATA);
                if (data.tryHop(level)) {
                    var velocity = LodestoneEnchantmentValueEffectHelper.getComponentValue(usedItem, ModEnchantmentComponents.PULL_HOP_VELOCITY.get(), 0);
                    if (entity instanceof Player player) {
                        if (level.isClientSide) {
                            ClientOnly.handlePullHopPlayerMovement(player, velocity);
                        }
                    } else {
                        movement = movement.add(entity.getLookAngle().multiply(velocity, 0, velocity));
                        entity.setDeltaMovement(movement);
                        entity.hasImpulse = true;
                    }

                    float pitch = 1.0f - (((float)(enchantmentLevel - (data.getAvailableHops() + 1)) / enchantmentLevel) * 0.3f);
                    SoundHelper.playSound(entity, ModSoundEvents.PULL_HOP_DASH.get(), entity.getSoundSource(), 1.0f, pitch);

                    entity.syncData(ModAttachmentTypes.PULL_HOP_DATA);
                }
            }
        }
    }

    public static class ClientOnly {

        public static void handlePullHopPlayerMovement(Player player, float velocity) {
            var minecraft = Minecraft.getInstance();
            if (player.equals(minecraft.player)) {
                Options options = minecraft.options;
                int left = options.keyLeft.isDown() ? 1 : 0;
                int right = options.keyRight.isDown() ? 1 : 0;
                int up = options.keyUp.isDown() ? 1 : 0;
                int down = options.keyDown.isDown() ? 1 : 0;
                int forwards = up - down;
                int sidestep = left - right;
                var movement = player.getDeltaMovement();
                var forwardsVector = player.getLookAngle().multiply(1, 0, 1);
                var sidestepVector = new Vec3(0, 1, 0).cross(forwardsVector);
                var direction = forwardsVector.scale(forwards).add(sidestepVector.scale(sidestep));
                movement = movement.add(direction.multiply(velocity, 0, velocity));
                player.setDeltaMovement(movement);
            }
            spawnParticle(player);
        }

        public static void spawnParticle(Player player) {
            var level = player.level();
            var random = player.getRandom();
            var movement = player.getDeltaMovement();
            var color = ColorParticleData.createGrayParticleColor(random, 0.8f, 1f);
            WorldParticleBuilder.create(ModParticleTypes.SMALL_PULSE)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.75f, 1f)))
                    .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                    .setTransparencyData(GenericParticleData.create(1f, 0.7f).build())
                    .setBehavior(DirectionalParticleBehavior.directional(movement.normalize().multiply(0.25f, 1f, 0.25f)))
                    .setColorData(color)
                    .enableForcedSpawn()
                    .setMotion(movement.scale(0.2f))
                    .setLifetime(6)
                    .enableNoClip()
                    .spawn(level, player.position());
            MotionLineParticleEffects.spawnMotionLines(player, color, 2, 4, b -> b
                    .modifyScaleData(d -> d.multiplyValue(0.5f))
                    .modifyLengthData(d -> d.multiplyValue(0.75f)));
        }
    }
}