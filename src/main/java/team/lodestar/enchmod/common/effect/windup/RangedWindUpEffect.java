package team.lodestar.enchmod.common.effect.windup;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.lodestone.helpers.ColorHelper;

public class RangedWindUpEffect extends MobEffect {
    public RangedWindUpEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(200, 200, 60));
    }

    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        LivingEntity entity = event.getEntity();
        var windUp = entity.getEffect(ModMobEffectTypes.RANGED_WIND_UP);
        if (windUp != null) {
            int duration = event.getDuration();
            int reduction = Math.min((windUp.getAmplifier() + 1) * 5, 20);
            event.setDuration(duration - reduction);
        }
    }
}