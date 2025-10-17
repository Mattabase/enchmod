package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.BubblePreservationHandler;

public record PutItemInBubbleEffect(LevelBasedValue lifetime, LevelBasedValue velocity) implements EnchantmentEntityEffect {

    public static final MapCodec<PutItemInBubbleEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("lifetime").forGetter(PutItemInBubbleEffect::lifetime),
            LevelBasedValue.CODEC.fieldOf("direction").forGetter(PutItemInBubbleEffect::velocity)
    ).apply(obj, PutItemInBubbleEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof ItemEntity itemEntity) {
            BubblePreservationHandler.addToBubble(itemEntity, lifetime.calculate(enchantmentLevel), velocity.calculate(enchantmentLevel));
        }
    }

    @Override
    public MapCodec<PutItemInBubbleEffect> codec() {
        return CODEC;
    }
}
