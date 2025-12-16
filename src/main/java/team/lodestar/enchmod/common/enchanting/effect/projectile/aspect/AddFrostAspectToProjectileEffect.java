package team.lodestar.enchmod.common.enchanting.effect.projectile.aspect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FireAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddFrostAspectToProjectileEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<AddFrostAspectToProjectileEffect> CODEC = MapCodec.unit(new AddFrostAspectToProjectileEffect());

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile projectile) {
            var aspectData = projectile.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
            FrostAspectData.find(item.itemStack()).ifPresent(aspectData::addFrostAspect);
            projectile.syncData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<AddFrostAspectToProjectileEffect> codec() {
        return CODEC;
    }
}