package team.lodestar.enchmod.common.enchanting.effects.counter_attack;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.CounterAttackHandler;

public record TriggerCounterDamageEffect(LevelBasedValue power) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerCounterDamageEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("power").forGetter(TriggerCounterDamageEffect::power)
    ).apply(obj, TriggerCounterDamageEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity target) {
            LivingEntity attacker = item.owner();
            if (attacker != null) {
                float power = power().calculate(enchantmentLevel);
                CounterAttackHandler.triggerCounterAttack(level, attacker, item.itemStack(), target, power);
            }
        }
    }

    @Override
    public MapCodec<TriggerCounterDamageEffect> codec() {
        return CODEC;
    }
}
