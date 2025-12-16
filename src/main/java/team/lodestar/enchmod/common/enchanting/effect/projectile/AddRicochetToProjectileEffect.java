package team.lodestar.enchmod.common.enchanting.effect.projectile;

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

public record AddRicochetToProjectileEffect(LevelBasedValue damage, LevelBasedValue limit) implements EnchantmentEntityEffect {

    public static final MapCodec<AddRicochetToProjectileEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(AddRicochetToProjectileEffect::damage),
            LevelBasedValue.CODEC.fieldOf("limit").forGetter(AddRicochetToProjectileEffect::limit)
    ).apply(obj, AddRicochetToProjectileEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile projectile) {
            var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            float damage = damage().calculate(enchantmentLevel);
            float limit = limit().calculate(enchantmentLevel);
            data.setRicochet(damage, limit);
            projectile.syncData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<AddRicochetToProjectileEffect> codec() {
        return CODEC;
    }
}