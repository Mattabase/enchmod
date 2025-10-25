package team.lodestar.enchmod.common.enchanting.effects.whirlwind;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEffectCommonsHelper;
import team.lodestar.enchmod.core.handlers.WhirlwindHandler;

public record TriggerWhirlwindEffect(LevelBasedValue radius, LevelBasedValue power) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerWhirlwindEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(TriggerWhirlwindEffect::radius),
            LevelBasedValue.CODEC.fieldOf("power").forGetter(TriggerWhirlwindEffect::power)
    ).apply(obj, TriggerWhirlwindEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            if (EnchantmentEffectCommonsHelper.isChargedAttack(attacker)) {
                WhirlwindHandler.tryTriggerWhirlwind(level, item.itemStack(), attacker, radius.calculate(enchantmentLevel), power.calculate(enchantmentLevel));
            }
        }
    }

    @Override
    public MapCodec<TriggerWhirlwindEffect> codec() {
        return CODEC;
    }
}
