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
import team.lodestar.enchmod.common.data.attachment.ArrowProjectileData;
import team.lodestar.enchmod.common.data.attachment.AspectProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateBurningArrowEffect(LevelBasedValue igniteDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateBurningArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("igniteDuration").forGetter(CreateBurningArrowEffect::igniteDuration)
    ).apply(obj, CreateBurningArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            AspectProjectileData aspectData = arrow.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
            aspectData.addFireAspect(igniteDuration.calculate(enchantmentLevel));
            arrow.igniteForSeconds(100); //Matches vanilla Flame behavior
        }
    }

    @Override
    public MapCodec<CreateBurningArrowEffect> codec() {
        return CODEC;
    }
}