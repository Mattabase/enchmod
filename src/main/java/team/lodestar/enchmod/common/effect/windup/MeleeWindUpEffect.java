package team.lodestar.enchmod.common.effect.windup;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import team.lodestar.enchmod.*;
import team.lodestar.lodestone.helpers.*;

public class MeleeWindUpEffect extends MobEffect {
    public MeleeWindUpEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(200, 200 ,60));
        var id = EnchMod.path("wind_up");
        addAttributeModifier(Attributes.ATTACK_SPEED, id, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, i -> 0.5f);
    }
}