package team.lodestar.enchmod.common.enchanting.effects.generic;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.helpers.EntityHelper;

public record ApplyStackingEffect(Holder<MobEffect> effect, LevelBasedValue duration, LevelBasedValue limit) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplyStackingEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            MobEffect.CODEC.fieldOf("effect").forGetter(ApplyStackingEffect::effect),
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(ApplyStackingEffect::duration),
            LevelBasedValue.CODEC.fieldOf("limit").forGetter(ApplyStackingEffect::limit)
    ).apply(obj, ApplyStackingEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            int limit = Mth.floor(limit().calculate(enchantmentLevel));
            int duration = Mth.floor(duration().calculate(enchantmentLevel) * 20);
            var effect = attacker.getEffect(effect());

            if (effect != null) {
                EntityHelper.amplifyEffect(effect, attacker, 1, limit + 1);
                EntityHelper.extendEffect(effect, attacker, duration, duration);
                return;
            }
            attacker.addEffect(new MobEffectInstance(effect(), duration, 0));
        }
    }

    @Override
    public MapCodec<ApplyStackingEffect> codec() {
        return CODEC;
    }
}
