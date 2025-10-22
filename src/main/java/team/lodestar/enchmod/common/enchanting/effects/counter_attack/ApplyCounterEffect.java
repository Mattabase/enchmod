package team.lodestar.enchmod.common.enchanting.effects.counter_attack;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.CounterAttackHandler;

public record ApplyCounterEffect(LevelBasedValue duration) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplyCounterEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(ApplyCounterEffect::duration)
    ).apply(obj, ApplyCounterEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity shieldUser = item.owner();
        if (shieldUser != null) {
            int duration = Mth.floor(duration().calculate(enchantmentLevel) * 20);
            CounterAttackHandler.applyCounter(shieldUser, duration);
        }
    }

    @Override
    public MapCodec<ApplyCounterEffect> codec() {
        return CODEC;
    }
}
