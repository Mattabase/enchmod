package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.BubblePreservationHandler;

public record PutItemInBubbleEffect(LevelBasedValue lifetime, LevelBasedValue speed) implements EnchantmentEntityEffect {

    public static final MapCodec<PutItemInBubbleEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("lifetime").forGetter(PutItemInBubbleEffect::lifetime),
            LevelBasedValue.CODEC.fieldOf("speed").forGetter(PutItemInBubbleEffect::speed)
    ).apply(obj, PutItemInBubbleEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof ItemEntity itemEntity) {
            int lifetime = Mth.floor(lifetime().calculate(enchantmentLevel) * 20);
            float speed = speed().calculate(enchantmentLevel);
            BubblePreservationHandler.addToBubble(itemEntity, lifetime, speed);
        }
    }

    @Override
    public MapCodec<PutItemInBubbleEffect> codec() {
        return CODEC;
    }
}
