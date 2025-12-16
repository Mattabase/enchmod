package team.lodestar.enchmod.common.enchanting.effect.projectile.aspect;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FluxAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddFluxAspectToProjectileEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<AddFluxAspectToProjectileEffect> CODEC = MapCodec.unit(new AddFluxAspectToProjectileEffect());

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile projectile) {
            var aspectData = projectile.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
            FluxAspectData.find(item.itemStack()).ifPresent(aspectData::addFluxAspect);
            projectile.syncData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<AddFluxAspectToProjectileEffect> codec() {
        return CODEC;
    }
}