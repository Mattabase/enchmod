package team.lodestar.enchmod.common.enchanting.effects;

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
import team.lodestar.enchmod.core.handlers.GrudgeHandler;

public record ApplyGrudgeEffect(LevelBasedValue threshold, LevelBasedValue damage) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplyGrudgeEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("threshold").forGetter(ApplyGrudgeEffect::threshold),
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(ApplyGrudgeEffect::damage)
    ).apply(obj, ApplyGrudgeEffect::new));
    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity target) {
            LivingEntity attacker = item.owner();
            if (attacker != null) {
                if (attacker instanceof Player player) {
                    if (player.getAttackStrengthScale(0.5F) <= 0.9F)
                        return;
                }
                float threshold = threshold().calculate(enchantmentLevel);
                float damage = damage().calculate(enchantmentLevel);
                GrudgeHandler.applyGrudge(level, attacker, target, threshold, damage);
            }
        }
    }

    @Override
    public MapCodec<ApplyGrudgeEffect> codec() {
        return CODEC;
    }
}
