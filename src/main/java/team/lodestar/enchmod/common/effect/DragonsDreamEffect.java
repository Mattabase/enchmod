package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.core.handlers.VectorBindingHandler;
import team.lodestar.lodestone.helpers.ColorHelper;

public class DragonsDreamEffect extends MobEffect {
    public DragonsDreamEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(VectorBindingHandler.EMERALD_COLOR));
    }
}