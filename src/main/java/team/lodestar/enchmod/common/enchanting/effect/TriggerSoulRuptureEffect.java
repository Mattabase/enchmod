package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.entity.VolatileSoul;

import java.util.List;

public record TriggerSoulRuptureEffect(LevelBasedValue damage, LevelBasedValue range, LevelBasedValue explosionTimer) implements EnchantmentEntityEffect {
    public static final MapCodec<TriggerSoulRuptureEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerSoulRuptureEffect::damage),
            LevelBasedValue.CODEC.fieldOf("range").forGetter(TriggerSoulRuptureEffect::range),
            LevelBasedValue.CODEC.fieldOf("explosionTimer").forGetter(TriggerSoulRuptureEffect::explosionTimer)
    ).apply(obj, TriggerSoulRuptureEffect::new));

    @Override
    public void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse enchantedItemInUse, Entity entity, Vec3 vec3) {
        if (entity instanceof LivingEntity living) {
            float explosionTimer = explosionTimer().calculate(enchantmentLevel);
            Vec3 pos = living.position().add(new Vec3(0, living.getBbHeight() * 0.5, 0));
            float multiplier = explosionTimer / (60F * explosionTimer);
            Vec3 floatingDirection = living.getDeltaMovement().multiply(multiplier, 0, multiplier);
            List<MobEffectInstance> effects = living.getActiveEffects().stream().toList();
            VolatileSoul soul = new VolatileSoul(serverLevel, pos,
                    living.getLastAttacker().getUUID(),
                    enchantedItemInUse.itemStack(),
                    damage().calculate(enchantmentLevel),
                    range().calculate(enchantmentLevel),
                    explosionTimer * 20,
                    effects
            );
            soul.setDeltaMovement(floatingDirection.x, floatingDirection.y, floatingDirection.z);
            serverLevel.addFreshEntity(soul);
            soul.hurtMarked = true;
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
