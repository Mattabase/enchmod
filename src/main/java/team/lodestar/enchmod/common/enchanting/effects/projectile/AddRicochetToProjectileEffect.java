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
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddRicochetToProjectileEffect(LevelBasedValue amount, LevelBasedValue damage) implements EnchantmentEntityEffect {

    public static final MapCodec<AddRicochetToProjectileEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(AddRicochetToProjectileEffect::amount),
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(AddRicochetToProjectileEffect::damage)
    ).apply(obj, AddRicochetToProjectileEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile projectile) {
            var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            data.ricochetLimit.setValue(amount.calculate(enchantmentLevel));
            data.ricochetDamageGain.setValue(damage.calculate(enchantmentLevel));
            projectile.syncData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<AddRicochetToProjectileEffect> codec() {
        return CODEC;
    }
}