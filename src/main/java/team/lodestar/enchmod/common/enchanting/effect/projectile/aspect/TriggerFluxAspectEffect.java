package team.lodestar.enchmod.common.enchanting.effect.projectile.aspect;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FluxAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;

public record TriggerFluxAspectEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<TriggerFluxAspectEffect> CODEC = MapCodec.unit(new TriggerFluxAspectEffect());

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity target) {
            FluxAspectData.find(item.itemStack()).ifPresent(data -> data.apply(target));
        }
    }

    @Override
    public MapCodec<TriggerFluxAspectEffect> codec() {
        return CODEC;
    }
}
