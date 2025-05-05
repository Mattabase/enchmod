package team.lodestar.enchmod.enchantment.effects;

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

public record AddItemInBubble(LevelBasedValue lifetime, LevelBasedValue velocity) implements EnchantmentEntityEffect {
    public static final MapCodec<AddItemInBubble> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(LevelBasedValue.CODEC.fieldOf("lifetime").forGetter(AddItemInBubble::lifetime), LevelBasedValue.CODEC.fieldOf("velocity").forGetter(AddItemInBubble::velocity)).apply(instance, AddItemInBubble::new));

    public AddItemInBubble(LevelBasedValue lifetime, LevelBasedValue velocity) {
        this.lifetime = lifetime;
        this.velocity = velocity;
    }

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof ItemEntity itemEntity) {
            BubblePreservationHandler.addToBubble(itemEntity, this.lifetime.calculate(enchantmentLevel), this.velocity.calculate(enchantmentLevel));
        }
    }

    public MapCodec<AddItemInBubble> codec() {
        return CODEC;
    }

    public LevelBasedValue lifetime() {
        return this.lifetime;
    }

    public LevelBasedValue velocity() {
        return this.velocity;
    }
}
