package team.lodestar.enchmod.common.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.helpers.ColorHelper;

public class BloodlustEffect extends MobEffect {
    public BloodlustEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(222, 35 ,35));
        var id = EnchMod.path("bloodlust");
        addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                id,
                1.0,
                AttributeModifier.Operation.ADD_VALUE
        );
    }
}