package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.lodestone.helpers.ColorHelper;

public class CounterEffect extends MobEffect {
    public CounterEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(229, 213, 72));
    }
}