package team.lodestar.enchmod.common.enchanting.effects.projectile;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddBubbleTrailToProjectileEffect(LevelBasedValue bubbleInterval, LevelBasedValue bubbleDamage, LevelBasedValue bubbleDuration, LevelBasedValue bubbleLimit) implements EnchantmentEntityEffect {

    public static final MapCodec<AddBubbleTrailToProjectileEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("bubbleInterval").forGetter(AddBubbleTrailToProjectileEffect::bubbleInterval),
            LevelBasedValue.CODEC.fieldOf("bubbleDamage").forGetter(AddBubbleTrailToProjectileEffect::bubbleDamage),
            LevelBasedValue.CODEC.fieldOf("bubbleDuration").forGetter(AddBubbleTrailToProjectileEffect::bubbleDuration),
            LevelBasedValue.CODEC.fieldOf("bubbleLimit").forGetter(AddBubbleTrailToProjectileEffect::bubbleLimit)
    ).apply(obj, AddBubbleTrailToProjectileEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile projectile) {
            var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            float bubbleInterval = bubbleInterval().calculate(enchantmentLevel);
            float bubbleDamage = bubbleDamage().calculate(enchantmentLevel);
            float bubbleDuration = bubbleDuration().calculate(enchantmentLevel);
            int bubbleLimit = Mth.floor(bubbleLimit().calculate(enchantmentLevel));
            data.setBubbleTrail(bubbleInterval, bubbleDamage, bubbleDuration, bubbleLimit);
            projectile.syncData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<AddBubbleTrailToProjectileEffect> codec() {
        return CODEC;
    }
}