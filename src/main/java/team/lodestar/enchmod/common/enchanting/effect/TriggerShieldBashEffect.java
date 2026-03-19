package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.ShieldBashHandler;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;
import team.lodestar.lodestone.modules.toolkit.enchanting.*;

import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEffectCommonsHelper.disableShield;
import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEntityEffectHelper.hasEnchantmentEffect;

public record TriggerShieldBashEffect(LevelBasedValue damage, LevelBasedValue force, LevelBasedValue cooldown) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerShieldBashEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerShieldBashEffect::damage),
            LevelBasedValue.CODEC.fieldOf("force").forGetter(TriggerShieldBashEffect::force),
            LevelBasedValue.CODEC.fieldOf("cooldown").forGetter(TriggerShieldBashEffect::cooldown)
    ).apply(obj, TriggerShieldBashEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity shieldUser = item.owner();
        if (shieldUser == null) {
            return;
        }
        ItemStack shield = item.itemStack();
        if (hasEnchantmentEffect(shield, LodestoneEntityEnchantmentEffectFilter.byRegistry(ModEnchantmentEffects.TRIGGER_VECTOR_READING))) {
            return;
        }

        int cooldown = Mth.floor(cooldown().calculate(enchantmentLevel) * 20);
        if (disableShield(shieldUser, shield, cooldown)) {
            float damage = damage().calculate(enchantmentLevel);
            float force = force().calculate(enchantmentLevel);
            ShieldBashHandler.triggerShieldBash(level, shieldUser, damage, force, true);
        }
    }

    @Override
    public MapCodec<TriggerShieldBashEffect> codec() {
        return CODEC;
    }
}

