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
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record CreateBubbleArrowEffect(LevelBasedValue bubbleCount, LevelBasedValue bubbleDamage, LevelBasedValue bubbleDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<CreateBubbleArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("bubbleCount").forGetter(CreateBubbleArrowEffect::bubbleCount),
            LevelBasedValue.CODEC.fieldOf("bubbleDamage").forGetter(CreateBubbleArrowEffect::bubbleDamage),
            LevelBasedValue.CODEC.fieldOf("bubbleDuration").forGetter(CreateBubbleArrowEffect::bubbleDuration)
    ).apply(obj, CreateBubbleArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            float bubbleCount = bubbleCount().calculate(enchantmentLevel);
            float bubbleDamage = bubbleDamage().calculate(enchantmentLevel);
            float bubbleDuration = bubbleDuration().calculate(enchantmentLevel);
            data.setBubble(bubbleCount, bubbleDamage, bubbleDuration);
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    @Override
    public MapCodec<CreateBubbleArrowEffect> codec() {
        return CODEC;
    }
}