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
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record TriggerSoulRuptureEffect(LevelBasedValue damage, LevelBasedValue range, LevelBasedValue explosionTimer) implements EnchantmentEntityEffect {
    public static final MapCodec<TriggerSoulRuptureEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerSoulRuptureEffect::damage),
            LevelBasedValue.CODEC.fieldOf("range").forGetter(TriggerSoulRuptureEffect::range),
            LevelBasedValue.CODEC.fieldOf("explosionTimer").forGetter(TriggerSoulRuptureEffect::explosionTimer)
    ).apply(obj, TriggerSoulRuptureEffect::new));

    @Override
    public void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse enchantedItemInUse, Entity entity, Vec3 vec3) {
        if (entity instanceof LivingEntity living) {
            List<MobEffectInstance> effects = living.getActiveEffects().stream().toList();
            VolatileSoul soul = new VolatileSoul(serverLevel, living.position().add(new Vec3(0, living.getBbHeight() * 0.5, 0)),
                    living.getLastAttacker().getUUID(),
                    enchantedItemInUse.itemStack(),
                    damage().calculate(enchantmentLevel),
                    range().calculate(enchantmentLevel),
                    explosionTimer().calculate(enchantmentLevel) * 20,
                    effects
            );

            serverLevel.addFreshEntity(soul);
            soul.hurtMarked = true;
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
