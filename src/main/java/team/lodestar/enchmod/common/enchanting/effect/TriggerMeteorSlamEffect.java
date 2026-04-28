package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.ExplosionHandler;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

public record TriggerMeteorSlamEffect(LevelBasedValue radius, LevelBasedValue damage, LevelBasedValue cooldown) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerMeteorSlamEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(TriggerMeteorSlamEffect::radius),
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerMeteorSlamEffect::damage),
            LevelBasedValue.CODEC.fieldOf("cooldown").forGetter(TriggerMeteorSlamEffect::cooldown)
    ).apply(obj, TriggerMeteorSlamEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var attacker = item.owner();
        if (attacker != null) {
            var explosionCenter = entity.position().add(0, entity.getBbHeight() / 2, 0);
            float radius = radius().calculate(enchantmentLevel);
            float damage = damage().calculate(enchantmentLevel);
            float cooldown = cooldown().calculate(enchantmentLevel);
            var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.METEOR, attacker);

            var stack = item.itemStack();
            if (attacker instanceof Player player) {
                var cooldowns = player.getCooldowns();
                var usedItem = stack.getItem();
                if (cooldowns.isOnCooldown(usedItem)) {
                    return;
                }
                cooldowns.addCooldown(usedItem, Mth.floor(cooldown*20));
            }
            ExplosionHandler.createExplosion()
                    .setAspectData(stack)
                    .setOwner(attacker)
                    .spawnExplosion(level, damageSource, explosionCenter, damage, radius);
            SoundHelper.playSound(attacker, ModSoundEvents.METEOR_SLAM.get(), attacker.getSoundSource(), 1.0f, 1.0f);
        }
    }

    @Override
    public MapCodec<TriggerMeteorSlamEffect> codec() {
        return CODEC;
    }
}
