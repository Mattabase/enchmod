package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.*;

public record CreateNailingArrowEffect(LevelBasedValue someValue) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateNailingArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("someValue").forGetter(CreateNailingArrowEffect::someValue)
    ).apply(obj, CreateNailingArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow) {
            ProjectileData projectileData = entity.getData(ModAttachmentTypes.PROJECTILE_DATA);
            projectileData.setNailing();
        }
    }

    @Override
    public MapCodec<CreateNailingArrowEffect> codec() {
        return CODEC;
    }
}