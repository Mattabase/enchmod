package team.lodestar.enchmod.common.effect.aspect;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import team.lodestar.lodestone.helpers.ColorHelper;

public class EnfrostedEffect extends MobEffect {
    public EnfrostedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(180, 234, 255));
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (livingEntity.canFreeze()) {
            //Vanilla subtracts 2 continuously if the entity isn't in powdered snow.
            //We add 4, resulting in a gain of 2 per tick
            int limit = Mth.floor(livingEntity.getTicksRequiredToFreeze() * 0.8f);
            livingEntity.setTicksFrozen(Math.min(limit, livingEntity.getTicksFrozen() + 2));
        }
        return true;
    }
}