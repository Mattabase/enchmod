package team.lodestar.enchmod.common.enchanting.effects.arrow_modifiers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.ArrowProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateGrowthArrowEffect(LevelBasedValue damageGain, LevelBasedValue gainLimit, LevelBasedValue gainInterval) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateGrowthArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damageGain").forGetter(CreateGrowthArrowEffect::damageGain),
            LevelBasedValue.CODEC.fieldOf("gainLimit").forGetter(CreateGrowthArrowEffect::gainLimit),
            LevelBasedValue.CODEC.fieldOf("gainInterval").forGetter(CreateGrowthArrowEffect::gainInterval)
    ).apply(obj, CreateGrowthArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            ArrowProjectileData arrowData = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            arrowData.growthDamageGain.setValue(damageGain.calculate(enchantmentLevel));
            arrowData.growthGainLimit.setValue(gainLimit.calculate(enchantmentLevel));
            arrowData.growthGainInterval.setValue(gainInterval.calculate(enchantmentLevel));
        }
    }

    @Override
    public MapCodec<CreateGrowthArrowEffect> codec() {
        return CODEC;
    }
}