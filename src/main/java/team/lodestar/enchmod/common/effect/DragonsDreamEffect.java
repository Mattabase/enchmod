package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.enchmod.core.handlers.VectorReadingHandler;
import team.lodestar.lodestone.helpers.ColorHelper;

public class DragonsDreamEffect extends MobEffect {
    public DragonsDreamEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(VectorReadingHandler.EMERALD_COLOR));
    }
}