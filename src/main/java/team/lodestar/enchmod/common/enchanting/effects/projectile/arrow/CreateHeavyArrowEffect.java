package team.lodestar.enchmod.common.enchanting.effects.projectile.arrow;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateHeavyArrowEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<CreateHeavyArrowEffect> CODEC = MapCodec.unit(new CreateHeavyArrowEffect());

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            data.setHeavy();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateHeavyArrowEffect> codec() {
        return CODEC;
    }
}