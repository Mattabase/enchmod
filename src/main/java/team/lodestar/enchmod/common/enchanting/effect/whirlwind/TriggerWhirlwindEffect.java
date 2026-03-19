package team.lodestar.enchmod.common.enchanting.effect.whirlwind;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.WhirlwindHandler;
import team.lodestar.lodestone.modules.toolkit.enchanting.*;

public record TriggerWhirlwindEffect(LevelBasedValue radius, LevelBasedValue damage) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerWhirlwindEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(TriggerWhirlwindEffect::radius),
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerWhirlwindEffect::damage)
    ).apply(obj, TriggerWhirlwindEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            if (LodestoneEnchantmentEffectCommonsHelper.isChargedAttack(attacker)) {
                WhirlwindHandler.tryTriggerWhirlwind(level, item.itemStack(), attacker, radius.calculate(enchantmentLevel), damage.calculate(enchantmentLevel));
            }
        }
    }

    @Override
    public MapCodec<TriggerWhirlwindEffect> codec() {
        return CODEC;
    }
}
