package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.entity.DeliciousSoul;
import team.lodestar.enchmod.registry.ModSoundEvents;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;

public record TriggerSoulEaterEffect(LevelBasedValue health, LevelBasedValue hunger) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerSoulEaterEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("health").forGetter(TriggerSoulEaterEffect::health),
            LevelBasedValue.CODEC.fieldOf("hunger").forGetter(TriggerSoulEaterEffect::hunger)
    ).apply(obj, TriggerSoulEaterEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity living) {
            DeliciousSoul soul = new DeliciousSoul(level, living.position().add(new Vec3(0, living.getBbHeight() * 0.5, 0)), living.getLastAttacker().getUUID(),
                    health.calculate(enchantmentLevel), (int)hunger.calculate(enchantmentLevel));
            level.addFreshEntity(soul);
            soul.setDeltaMovement(
                Easing.SINE_IN_OUT.asWeighedRandom(level.random, -0.2f, 0.2f),
                Easing.SINE_IN_OUT.asWeighedRandom(level.random, 0.2f, 0.4f),
                Easing.SINE_IN_OUT.asWeighedRandom(level.random, -0.2f, 0.2f)
            );
            soul.hurtMarked = true;
            soul.playSound(ModSoundEvents.SOUL_EATER_RELEASE.get(), 1f, Easing.SINE_IN_OUT.asWeighedRandom(soul.getRandom(), 0.8f, 1.0f));
        }
    }

    @Override
    public MapCodec<TriggerSoulEaterEffect> codec() {
        return CODEC;
    }
}
