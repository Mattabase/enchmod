package team.lodestar.enchmod.common.effect.aspect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.lodestone.helpers.ColorHelper;

public class EnflamedEffect extends MobEffect {
    public EnflamedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(255, 243, 104));
    }

}