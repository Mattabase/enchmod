package team.lodestar.enchmod.common.enchanting.effects.projectile.arrow;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateAcidRainArrowEffect(LevelBasedValue dropletLimit, LevelBasedValue dropletInterval) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateAcidRainArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("dropletLimit").forGetter(CreateAcidRainArrowEffect::dropletLimit),
            LevelBasedValue.CODEC.fieldOf("dropletInterval").forGetter(CreateAcidRainArrowEffect::dropletInterval)
    ).apply(obj, CreateAcidRainArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            data.acidDropletLimit.setValue(dropletLimit.calculate(enchantmentLevel));
            data.acidDropletInterval.setValue(dropletInterval.calculate(enchantmentLevel));
            data.setAcid();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateAcidRainArrowEffect> codec() {
        return CODEC;
    }
}