package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import team.lodestar.lodestone.helpers.ColorHelper;

public class TerrifiedEffect extends MobEffect {
    public TerrifiedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(16, 14, 23));
    }

    public boolean shouldApplyEffectTickThisTick(int p_295946_, int p_295536_) {
        return true;
    }
}