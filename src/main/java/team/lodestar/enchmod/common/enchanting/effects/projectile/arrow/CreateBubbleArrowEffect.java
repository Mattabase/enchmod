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

public record CreateBubbleArrowEffect(LevelBasedValue bubbleCount, LevelBasedValue bubbleDamage, LevelBasedValue bubbleLifetime) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateBubbleArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("bubbleCount").forGetter(CreateBubbleArrowEffect::bubbleCount),
            LevelBasedValue.CODEC.fieldOf("bubbleDamage").forGetter(CreateBubbleArrowEffect::bubbleDamage),
            LevelBasedValue.CODEC.fieldOf("bubbleLifetime").forGetter(CreateBubbleArrowEffect::bubbleLifetime)
    ).apply(obj, CreateBubbleArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
//            if (!arrow.isCritArrow()) {
//                return;
//            }
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            data.bubbleCount.setValue(bubbleCount.calculate(enchantmentLevel));
            data.bubbleDamage.setValue(bubbleDamage.calculate(enchantmentLevel));
            data.bubbleLifetime.setValue(bubbleLifetime.calculate(enchantmentLevel));
            data.setBubble();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateBubbleArrowEffect> codec() {
        return CODEC;
    }
}