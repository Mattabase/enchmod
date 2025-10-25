package team.lodestar.enchmod.common.enchanting.effects.whirlwind;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEffectCommonsHelper;
import team.lodestar.enchmod.core.handlers.WhirlwindHandler;

public record ChargeWhirlwindEffect(LevelBasedValue hitThreshold) implements EnchantmentEntityEffect {

    public static final MapCodec<ChargeWhirlwindEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("hitThreshold").forGetter(ChargeWhirlwindEffect::hitThreshold)
    ).apply(obj, ChargeWhirlwindEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            if (EnchantmentEffectCommonsHelper.isChargedAttack(attacker)) {
                int hitThreshold = Mth.floor(hitThreshold().calculate(enchantmentLevel));
                WhirlwindHandler.chargeWhirlwind(attacker, hitThreshold);
            }
        }
    }

    @Override
    public MapCodec<ChargeWhirlwindEffect> codec() {
        return CODEC;
    }
}
