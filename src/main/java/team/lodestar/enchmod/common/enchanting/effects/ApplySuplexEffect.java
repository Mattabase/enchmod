package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.SuplexHandler;

public record ApplySuplexEffect(LevelBasedValue force, LevelBasedValue duration) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplySuplexEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("force").forGetter(ApplySuplexEffect::force),
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(ApplySuplexEffect::duration)
    ).apply(obj, ApplySuplexEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity target) {
            LivingEntity attacker = item.owner();
            if (attacker != null) {
                SuplexHandler.applySuplex(level, attacker, target, force.calculate(enchantmentLevel), Mth.floor(duration.calculate(enchantmentLevel)*20));
            }
        }
    }

    @Override
    public MapCodec<ApplySuplexEffect> codec() {
        return CODEC;
    }
}
