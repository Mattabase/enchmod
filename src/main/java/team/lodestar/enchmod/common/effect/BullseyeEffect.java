package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.lodestone.helpers.ColorHelper;

public class BullseyeEffect extends MobEffect {
    public BullseyeEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(255, 0 ,0));
    }
}