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

import java.awt.*;

public record TriggerPerilEffect(LevelBasedValue damage) implements EnchantmentEntityEffect {
    public static final MapCodec<TriggerPerilEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerPerilEffect::damage)
    ).apply(obj, TriggerPerilEffect::new));

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }

    @Override
    public void apply(ServerLevel serverLevel, int i, EnchantedItemInUse enchantedItemInUse, Entity entity, Vec3 vec3) {
        var attacker = enchantedItemInUse.owner();
        if (attacker == null) return;
        if (!(entity instanceof LivingEntity victim)) return;
        float maxHealth = attacker.getMaxHealth();
        float currentHealth = attacker.getHealth();
        float damagePerLevel = damage().calculate(i);

        float finalDamage = getFinalDamage(maxHealth, currentHealth, damagePerLevel);

        var lastDamageSource = victim.getLastDamageSource();
        if (lastDamageSource != null) {
            victim.invulnerableTime = 0;
            victim.hurt(lastDamageSource, finalDamage);
        }
    }

    private static float getFinalDamage(float maxHealth, float currentHealth, float damagePerLevel) {
        float firstStage = (float) Math.ceil(maxHealth / 1.7f); //for normal player -> at 6 hearts
        float secondStage = (float) Math.ceil(maxHealth / 2.5f); //for normal player -> at 4 hearts
        float thirdStage = 2f; //for normal player -> at 1 heart

        float finalDamage = 0; //No damage bonus with good health

        if (currentHealth <= firstStage) {
            finalDamage = damagePerLevel;
        }

        if (currentHealth <= secondStage) {
            finalDamage = damagePerLevel + 1;
        }

        if (currentHealth <= thirdStage) {
            finalDamage = damagePerLevel + 2;
        }
        return finalDamage;
    }
}
