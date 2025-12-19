package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.BubbleArrowsHandler;

public record SpawnBubblesEffect(LevelBasedValue bubbleCount, LevelBasedValue bubbleDamage, LevelBasedValue bubbleLifetime) implements EnchantmentEntityEffect {

    public static final MapCodec<SpawnBubblesEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("bubbleCount").forGetter(SpawnBubblesEffect::bubbleCount),
            LevelBasedValue.CODEC.fieldOf("bubbleDamage").forGetter(SpawnBubblesEffect::bubbleDamage),
            LevelBasedValue.CODEC.fieldOf("bubbleLifetime").forGetter(SpawnBubblesEffect::bubbleLifetime)
    ).apply(obj, SpawnBubblesEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        int bubbleCount = Mth.floor(bubbleCount().calculate(enchantmentLevel));
        float bubbleDamage = bubbleDamage().calculate(enchantmentLevel);
        float bubbleLifetime = bubbleLifetime().calculate(enchantmentLevel) * 20;

        var weapon = item.itemStack();

        BubbleArrowsHandler.createBubble()
                .setOwner(item.owner())
                .figureOutInfinity(level, weapon)
                .copyData(weapon)
                .spawnBubbles(level, origin, bubbleDamage, bubbleLifetime, bubbleCount);
    }

    @Override
    public MapCodec<SpawnBubblesEffect> codec() {
        return CODEC;
    }
}