package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.darkhax.bookshelf.common.api.data.codecs.map.MapCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.ProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateHeavyArrowEffect(LevelBasedValue force) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateHeavyArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("force").forGetter(CreateHeavyArrowEffect::force)
    ).apply(obj, CreateHeavyArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow) {
            ProjectileData projectileData = entity.getData(ModAttachmentTypes.PROJECTILE_DATA);
            projectileData.setHeavy();
        }
    }

    @Override
    public MapCodec<CreateHeavyArrowEffect> codec() {
        return CODEC;
    }
}