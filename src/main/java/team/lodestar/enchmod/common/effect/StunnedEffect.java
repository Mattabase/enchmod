package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import team.lodestar.enchmod.*;
import team.lodestar.lodestone.helpers.*;

public class StunnedEffect extends MobEffect {
    public StunnedEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(80, 50 ,50));
        var id = EnchMod.path("stunned");
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id, -0.4f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, id, -0.4f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}