package team.lodestar.enchmod.common.enchanting.effects.arrow_modifiers;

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
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateBubbleArrowEffect(LevelBasedValue bubbleCount, LevelBasedValue bubbleDamage, LevelBasedValue bubbleLifetime) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateBubbleArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("bubbleCount").forGetter(CreateBubbleArrowEffect::bubbleCount),
            LevelBasedValue.CODEC.fieldOf("bubbleDamage").forGetter(CreateBubbleArrowEffect::bubbleDamage),
            LevelBasedValue.CODEC.fieldOf("bubbleLifetime").forGetter(CreateBubbleArrowEffect::bubbleLifetime)
    ).apply(obj, CreateBubbleArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            ArrowProjectileData arrowData = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            arrowData.bubbleCount.setValue(bubbleCount.calculate(enchantmentLevel));
            arrowData.bubbleDamage.setValue(bubbleDamage.calculate(enchantmentLevel));
            arrowData.bubbleLifetime.setValue(bubbleLifetime.calculate(enchantmentLevel));
            arrowData.setBubble();
        }
    }

    @Override
    public MapCodec<CreateBubbleArrowEffect> codec() {
        return CODEC;
    }
}