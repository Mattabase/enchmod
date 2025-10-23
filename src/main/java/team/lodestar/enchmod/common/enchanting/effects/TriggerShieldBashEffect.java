package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.KnockbackHandler;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.concurrent.atomic.AtomicBoolean;

public record TriggerShieldBashEffect(LevelBasedValue damage, LevelBasedValue force, LevelBasedValue cooldown) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerShieldBashEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerShieldBashEffect::damage),
            LevelBasedValue.CODEC.fieldOf("force").forGetter(TriggerShieldBashEffect::force),
            LevelBasedValue.CODEC.fieldOf("cooldown").forGetter(TriggerShieldBashEffect::cooldown)
    ).apply(obj, TriggerShieldBashEffect::new));


    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity shieldUser = item.owner();
        if (shieldUser == null) {
            return;
        }
        InteractionHand shieldHand = shieldUser.getUsedItemHand();
        if (shieldUser instanceof Player player) {
            Item shieldItem = player.getItemInHand(shieldHand).getItem();
            int cooldown = Mth.floor(cooldown().calculate(enchantmentLevel) * 20);
            player.stopUsingItem();
            player.getCooldowns().addCooldown(shieldItem, cooldown);
        }
        shieldUser.swing(shieldHand, true);
        ModParticleEffectTypes.SHIELD_BASH.createEffect()
                .forwardOffset(1.4f)
                .upwardOffset(-0.2f)
                .originatesFrom(shieldUser)
                .spawn(level);
        float pitch = RandomHelper.randomBetween(level.random, 0.9f, 1.1f);
        SoundHelper.playSound(shieldUser, ModSoundEvents.SHIELD_BASH.get(), shieldUser.getSoundSource(), 1.0f, pitch);

        float force = force().calculate(enchantmentLevel);
        float damage = damage().calculate(enchantmentLevel);
        var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.COUNTER_ATTACK, shieldUser);

        var area = shieldUser.getBoundingBox()
                .inflate(1.5f, 1f, 1.5f)
                .move(shieldUser.getLookAngle().scale(2f));
        var targets = level.getEntitiesOfClass(LivingEntity.class, area, KnockbackHandler.knockbackPredicate(shieldUser));
        var needsVelocityUpdate = new AtomicBoolean();
        targets.forEach(target -> {
            target.hurt(damageSource, damage);
            var knockbackVelocity = KnockbackHandler.getAppliedKnockback(shieldUser, target, damageSource, force, 0.5f);
            if (knockbackVelocity.length() > 0.0) {
                target.push(knockbackVelocity);
            }
            else {
                var selfVelocity = KnockbackHandler.getAppliedKnockback(shieldUser, target, damageSource, force, 0.75f, true);
                shieldUser.push(selfVelocity.reverse());
                needsVelocityUpdate.set(true);
            }
        });
        if (targets.isEmpty()) {

            var selfVelocity = shieldUser.getLookAngle().scale(-0.25f * force);
            if (shieldUser.getDeltaMovement().length() < selfVelocity.length()) {
                shieldUser.setDeltaMovement(selfVelocity);
            }
            else {
                shieldUser.push(selfVelocity);
            }
            needsVelocityUpdate.set(true);
        }
        if (needsVelocityUpdate.get()) {
            if (shieldUser instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }
        }
    }

    @Override
    public MapCodec<TriggerShieldBashEffect> codec() {
        return CODEC;
    }
}

