package team.lodestar.enchmod.common.effect.windup;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.lodestone.helpers.ColorHelper;

public class RangedWindUpEffect extends MobEffect {
    public RangedWindUpEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(200, 200, 60));
    }

    public static float modifyCrossbowChargeDuration(ItemStack stack, LivingEntity shooter) {
        var windUp = shooter.getEffect(ModMobEffectTypes.RANGED_WIND_UP);
        if (windUp != null) {
            float reduction = (windUp.getAmplifier()+1) * 0.4f;
            return Math.max(1 - reduction, 0.25f);
        }
        return 1f;
    }
}