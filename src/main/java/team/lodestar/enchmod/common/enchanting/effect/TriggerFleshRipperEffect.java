package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.entity.DeliciousSoul;
import team.lodestar.enchmod.common.entity.FleshChunk;
import team.lodestar.lodestone.helpers.RandomHelper;

public record TriggerFleshRipperEffect(LevelBasedValue health, LevelBasedValue hunger) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerFleshRipperEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("health").forGetter(TriggerFleshRipperEffect::health),
            LevelBasedValue.CODEC.fieldOf("hunger").forGetter(TriggerFleshRipperEffect::hunger)
    ).apply(obj, TriggerFleshRipperEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity living) {
            for (int i = 0; i<100; i++) {
                FleshChunk chunk = new FleshChunk(level, living.position().add(new Vec3(0, living.getBbHeight() * 0.5, 0)), living.getLastAttacker().getUUID(),
                        health.calculate(enchantmentLevel), (int) hunger.calculate(enchantmentLevel));
                level.addFreshEntity(chunk);
                chunk.setDeltaMovement(
                        RandomHelper.randomBetween(level.random, -0.25f, 0.25f),
                        RandomHelper.randomBetween(level.random, 0.2f, 0.4f),
                        RandomHelper.randomBetween(level.random, -0.25f, 0.25f)
                );
                chunk.hurtMarked = true;
            }
        }
    }

    @Override
    public MapCodec<TriggerFleshRipperEffect> codec() {
        return CODEC;
    }
}
