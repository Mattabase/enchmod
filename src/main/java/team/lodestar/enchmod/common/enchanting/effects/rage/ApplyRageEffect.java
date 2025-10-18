package team.lodestar.enchmod.common.enchanting.effects.rage;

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
import team.lodestar.enchmod.core.handlers.RageHandler;

public record ApplyRageEffect(LevelBasedValue duration, LevelBasedValue limit) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplyRageEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(ApplyRageEffect::duration),
            LevelBasedValue.CODEC.fieldOf("limit").forGetter(ApplyRageEffect::limit)
    ).apply(obj, ApplyRageEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            float limit = limit().calculate(enchantmentLevel);
            float duration = duration().calculate(enchantmentLevel) * 20;
            RageHandler.applyRage(attacker, Mth.floor(duration), Mth.floor(limit));
        }
    }

    @Override
    public MapCodec<ApplyRageEffect> codec() {
        return CODEC;
    }
}
