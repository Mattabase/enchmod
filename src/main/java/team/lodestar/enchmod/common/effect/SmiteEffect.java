package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.helpers.ColorHelper;

public class SmiteEffect extends MobEffect {
    public SmiteEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(252, 218 ,129));
    }
}