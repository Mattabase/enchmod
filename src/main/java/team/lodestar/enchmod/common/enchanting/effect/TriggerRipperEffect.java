package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.entity.PowerSpike;
import team.lodestar.lodestone.modules.core.easing.*;


public record TriggerRipperEffect(LevelBasedValue spikeCount) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerRipperEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("spikeCount").forGetter(TriggerRipperEffect::spikeCount)
    ).apply(obj, TriggerRipperEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity living) {
            int spikes = (int)spikeCount.calculate(enchantmentLevel);
            for (int i = 0; i < spikes; i++) {
                PowerSpike spike = new PowerSpike(
                        level,
                        living.position().add(new Vec3(0, living.getBbHeight() * 0.5, 0)),
                        entity.getUUID(),
                        ((LivingEntity) entity).getLastAttacker() instanceof Player
                );
                level.addFreshEntity(spike);
                spike.setDeltaMovement(
                        Easing.SINE_IN_OUT.asWeighedRandom(level.random, -0.25f, 0.25f),
                        Easing.SINE_IN_OUT.asWeighedRandom(level.random, 0.2f, 0.4f),
                        Easing.SINE_IN_OUT.asWeighedRandom(level.random, -0.25f, 0.25f)
                );
                spike.hurtMarked = true;
            }
        }
    }

    @Override
    public MapCodec<TriggerRipperEffect> codec() {
        return CODEC;
    }
}
