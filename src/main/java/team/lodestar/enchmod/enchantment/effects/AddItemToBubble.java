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

public record AddItemToBubble(LevelBasedValue bubblePower) implements EnchantmentEntityEffect {
    public static final MapCodec<AddItemToBubble> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(LevelBasedValue.CODEC.fieldOf("bubble_power").forGetter(AddItemToBubble::force)).apply(instance, AddItemToBubble::new));

    public AddItemToBubble(LevelBasedValue bubblePower) {
        this.bubblePower = bubblePower;
    }

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof ItemEntity itemEntity) {
            BubblePreservationHandler.addToBubble(itemEntity, this.bubblePower.calculate(enchantmentLevel));
        }
    }

    public MapCodec<AddItemToBubble> codec() {
        return CODEC;
    }

    public LevelBasedValue force() {
        return this.bubblePower;
    }
}
