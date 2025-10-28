package team.lodestar.enchmod.common.enchanting.effects.projectile.arrow;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;

import static team.lodestar.enchmod.common.enchanting.helper.EnchantmentEntityEffectHelper.fetchEnchantmentEffectValues;

public record CreateAcidRainArrowEffect(LevelBasedValue acidLimit, LevelBasedValue acidDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateAcidRainArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("acidLimit").forGetter(CreateAcidRainArrowEffect::acidLimit),
            LevelBasedValue.CODEC.fieldOf("acidDuration").forGetter(CreateAcidRainArrowEffect::acidDuration)
    ).apply(obj, CreateAcidRainArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            float acidLimit = acidLimit().calculate(enchantmentLevel);
            float acidDuration = Mth.floor(acidDuration().calculate(enchantmentLevel)*20);
            data.acidLimit.setValue(acidLimit);
            data.acidDuration.setValue(acidDuration);
            data.setAcid();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateAcidRainArrowEffect> codec() {
        return CODEC;
    }
}