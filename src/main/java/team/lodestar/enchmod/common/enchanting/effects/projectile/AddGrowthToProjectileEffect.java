package team.lodestar.enchmod.common.enchanting.effects.projectile;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.CommonProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddGrowthToProjectileEffect(LevelBasedValue damageGain, LevelBasedValue gainLimit, LevelBasedValue gainInterval) implements EnchantmentEntityEffect {

    public static final MapCodec<AddGrowthToProjectileEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damageGain").forGetter(AddGrowthToProjectileEffect::damageGain),
            LevelBasedValue.CODEC.fieldOf("gainLimit").forGetter(AddGrowthToProjectileEffect::gainLimit),
            LevelBasedValue.CODEC.fieldOf("gainInterval").forGetter(AddGrowthToProjectileEffect::gainInterval)
    ).apply(obj, AddGrowthToProjectileEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile projectile) {
            var arrowData = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            arrowData.growthDamageGain.setValue(damageGain.calculate(enchantmentLevel));
            arrowData.growthGainLimit.setValue(gainLimit.calculate(enchantmentLevel));
            arrowData.growthGainInterval.setValue(gainInterval.calculate(enchantmentLevel));
            projectile.syncData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<AddGrowthToProjectileEffect> codec() {
        return CODEC;
    }
}