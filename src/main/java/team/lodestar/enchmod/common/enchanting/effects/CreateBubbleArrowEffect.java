package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.ProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateBubbleArrowEffect(LevelBasedValue damageGain, LevelBasedValue gainLimit, LevelBasedValue gainInterval) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateBubbleArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damageGain").forGetter(CreateBubbleArrowEffect::damageGain),
            LevelBasedValue.CODEC.fieldOf("gainLimit").forGetter(CreateBubbleArrowEffect::gainLimit),
            LevelBasedValue.CODEC.fieldOf("gainInterval").forGetter(CreateBubbleArrowEffect::gainInterval)
    ).apply(obj, CreateBubbleArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            ProjectileData projectileData = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
            projectileData.growthDamageGain.setValue(damageGain.calculate(enchantmentLevel));
            projectileData.growthGainLimit.setValue(gainLimit.calculate(enchantmentLevel));
            projectileData.growthGainInterval.setValue(gainInterval.calculate(enchantmentLevel));
        }
    }

    @Override
    public MapCodec<CreateBubbleArrowEffect> codec() {
        return CODEC;
    }
}