package team.lodestar.enchmod.common.effect.aspect;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.lodestone.helpers.ColorHelper;

import java.util.List;

public class EnfrostedEffect extends MobEffect {

    private static final ResourceLocation ENFROSTED_MODIFIER = EnchMod.path("enfrosted");
    private static final float ENFROSTMENT = 0.8f;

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
            //We add 5, resulting in a gain of 3 per tick
            int limit = Mth.floor(livingEntity.getTicksRequiredToFreeze() * ENFROSTMENT);
            livingEntity.setTicksFrozen(Math.min(limit, livingEntity.getTicksFrozen() + 5));
        }
        return true;
    }

    public static void removeFrostedModifiers(LivingEntity entity) {
        var affectedAttributes = List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH);
        for (Holder<Attribute> attribute : affectedAttributes) {
            var instance = entity.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            if (!instance.hasModifier(ENFROSTED_MODIFIER)) {
                continue;
            }
            instance.removeModifier(ENFROSTED_MODIFIER);
        }
    }

    public static void addFrostedModifiers(LivingEntity entity) {
        MobEffectInstance effect = entity.getEffect(ModMobEffectTypes.ENFROSTED);
        if (effect == null) {
            return;
        }
        var affectedAttributes = List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH);
        //TODO: Make Jump Strength Debuff amp up with consecutive jumps
        var modifiers = List.of(-0.4f, -0.1f);
        float delta = Math.min(entity.getPercentFrozen() / ENFROSTMENT, 1f);
        if (delta > 0) {
            for (int i = 0; i < affectedAttributes.size(); i++) {
                var attribute = affectedAttributes.get(i);
                float modifier = modifiers.get(i) * delta * (effect.amplifier + 1);
                var instance = entity.getAttribute(attribute);
                if (instance == null) {
                    continue;
                }
                instance.addTransientModifier(new AttributeModifier(ENFROSTED_MODIFIER, modifier, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }
}