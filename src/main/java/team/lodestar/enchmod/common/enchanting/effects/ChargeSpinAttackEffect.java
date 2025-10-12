package team.lodestar.enchmod.common.enchanting.effects;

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
import team.lodestar.enchmod.core.handlers.SpinAttackHandler;

public record ChargeSpinAttackEffect(LevelBasedValue radius, LevelBasedValue power) implements EnchantmentEntityEffect {

    public static final MapCodec<ChargeSpinAttackEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(ChargeSpinAttackEffect::radius),
            LevelBasedValue.CODEC.fieldOf("power").forGetter(ChargeSpinAttackEffect::power)
    ).apply(obj, ChargeSpinAttackEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            if (attacker instanceof Player player) {
                if (player.getAttackStrengthScale(0.5F) <= 0.9F)
                    return;
            }
            SpinAttackHandler.handleSpinAttack(level, item.itemStack(), attacker, radius.calculate(enchantmentLevel), power.calculate(enchantmentLevel));
        }
    }

    @Override
    public MapCodec<ChargeSpinAttackEffect> codec() {
        return CODEC;
    }
}
