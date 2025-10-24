package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.WindUpHandler;

public record TriggerWindUpEffect(Holder<MobEffect> windUpType, LevelBasedValue duration, LevelBasedValue amplifier) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerWindUpEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            MobEffect.CODEC.fieldOf("wind_up_type").forGetter(TriggerWindUpEffect::windUpType),
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(TriggerWindUpEffect::duration),
            LevelBasedValue.CODEC.fieldOf("amplifier").forGetter(TriggerWindUpEffect::amplifier)
    ).apply(obj, TriggerWindUpEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            int duration = Mth.ceil(this.duration.calculate(enchantmentLevel) * 20);
            int amplifier = Mth.ceil(this.amplifier.calculate(enchantmentLevel));
            WindUpHandler.tryApplyWindUp(level, entity, item.itemStack(), windUpType,
                    duration, amplifier);
        }
    }

    @Override
    public MapCodec<TriggerWindUpEffect> codec() {
        return CODEC;
    }
}
