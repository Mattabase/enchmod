package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import team.lodestar.enchmod.*;
import team.lodestar.lodestone.helpers.*;

public class FrenzyEffect extends MobEffect {
    public FrenzyEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(255, 0 ,0));
        var id = EnchMod.path("frenzy");
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id, 0.5f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}