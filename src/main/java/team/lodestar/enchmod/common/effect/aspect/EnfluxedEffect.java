package team.lodestar.enchmod.common.effect.aspect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.lodestone.helpers.ColorHelper;

public class EnfluxedEffect extends MobEffect {
    public EnfluxedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(41, 225, 119));
    }

}