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
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record ModifyArrowGravityEffect(LevelBasedValue multiplier) implements EnchantmentEntityEffect {

    public static final MapCodec<ModifyArrowGravityEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("multiplier").forGetter(ModifyArrowGravityEffect::multiplier)
    ).apply(obj, ModifyArrowGravityEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow) {
            var data = entity.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            data.gravity.multiplyValue(multiplier.calculate(enchantmentLevel));
        }
    }

    @Override
    public MapCodec<ModifyArrowGravityEffect> codec() {
        return CODEC;
    }
}
