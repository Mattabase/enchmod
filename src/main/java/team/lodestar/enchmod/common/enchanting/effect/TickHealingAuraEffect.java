package team.lodestar.enchmod.common.enchanting.effect;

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

public record TickHealingAuraEffect(LevelBasedValue healingAmount, LevelBasedValue healingInterval) implements EnchantmentEntityEffect {

    public static final MapCodec<TickHealingAuraEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("healingAmount").forGetter(TickHealingAuraEffect::healingAmount),
            LevelBasedValue.CODEC.fieldOf("healingInterval").forGetter(TickHealingAuraEffect::healingInterval)
    ).apply(obj, TickHealingAuraEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var healer = item.owner();

        if (healer == null) {
            return;
        }
        int interval = Mth.floor(healingInterval.calculate(enchantmentLevel)*20);
        if (level.getGameTime() % interval != 0) {
            return;
        }
        float healedAmount = healingAmount.calculate(enchantmentLevel);
        float horizontalRadius = 4f;
        float verticalRadius = 3f;
        var aabb = entity.getBoundingBox().inflate(horizontalRadius, verticalRadius, horizontalRadius);
        boolean success = false;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, aabb)) {
            if (target == healer) {
                continue;
            }
            target.heal(healedAmount);
            success = true;
        }
        if (success) {
            healer.heal(healedAmount/2);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}