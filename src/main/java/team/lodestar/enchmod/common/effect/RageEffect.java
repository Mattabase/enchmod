package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.lodestone.helpers.ColorHelper;

public class RageEffect extends MobEffect {
    public RageEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(151, 47, 47));
    }
}