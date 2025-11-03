package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.wayward_attributes.registry.*;

public class CloakedEffect extends MobEffect {
    public CloakedEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(11, 11, 22));
        var id = EnchMod.path("cloaked");
        addAttributeModifier(WaywardAttributeTypes.DETECTION_RADIUS, id, -1f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}