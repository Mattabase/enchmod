package team.lodestar.enchmod.common.enchanting.effects.rage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.RageHandler;

public record TriggerRageDamageEffect(LevelBasedValue damageRatio) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerRageDamageEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damageRatio").forGetter(TriggerRageDamageEffect::damageRatio)
    ).apply(obj, TriggerRageDamageEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity target) {
            LivingEntity attacker = item.owner();
            if (attacker != null) {
                float damageRatio = damageRatio().calculate(enchantmentLevel);
                RageHandler.triggerRage(level, attacker, target, damageRatio);
            }
        }
    }

    @Override
    public MapCodec<TriggerRageDamageEffect> codec() {
        return CODEC;
    }
}
