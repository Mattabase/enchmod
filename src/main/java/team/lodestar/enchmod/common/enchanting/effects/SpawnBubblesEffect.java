package team.lodestar.enchmod.common.enchanting.effects;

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
import team.lodestar.enchmod.common.entity.InfinityArrow;
import team.lodestar.enchmod.core.handlers.BubbleArrowsHandler;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record SpawnBubblesEffect(LevelBasedValue bubbleCount, LevelBasedValue bubbleDamage, LevelBasedValue bubbleDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<SpawnBubblesEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("bubbleCount").forGetter(SpawnBubblesEffect::bubbleCount),
            LevelBasedValue.CODEC.fieldOf("bubbleDamage").forGetter(SpawnBubblesEffect::bubbleDamage),
            LevelBasedValue.CODEC.fieldOf("bubbleDuration").forGetter(SpawnBubblesEffect::bubbleDuration)
    ).apply(obj, SpawnBubblesEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        int bubbleCount = Mth.floor(this.bubbleCount.calculate(enchantmentLevel));
        float bubbleDamage = this.bubbleDamage.calculate(enchantmentLevel);
        float bubbleDuration = this.bubbleDuration.calculate(enchantmentLevel)*20;

        float horizontal = entity.getBbWidth() * 0.6f;
        for (int i = 0; i < bubbleCount; i++) {
            double angle = i * 6.28f / bubbleCount;
            float v = 0.25f;
            Vec3 velocity = new Vec3(Math.sin(angle) * v, v, Math.cos(angle) * v);
            var position = origin.add(velocity.multiply(horizontal, 2, horizontal));
            BubbleArrowsHandler.createBubble()
                    .setOwner(item.owner())
                    .figureOutInfinity(level, item.itemStack())
                    .spawnBubble(level, position, velocity, bubbleDamage, bubbleDuration);

        }
    }

    @Override
    public MapCodec<SpawnBubblesEffect> codec() {
        return CODEC;
    }
}