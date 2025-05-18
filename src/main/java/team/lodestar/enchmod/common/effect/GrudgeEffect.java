package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.helpers.ColorHelper;

public class GrudgeEffect extends MobEffect {
    public GrudgeEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(32, 64 ,127));
        var id = EnchMod.path("grudge");
        addAttributeModifier(Attributes.GRAVITY, id, 0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}