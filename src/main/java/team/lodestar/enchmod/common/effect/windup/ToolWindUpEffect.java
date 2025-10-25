package team.lodestar.enchmod.common.effect.windup;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import team.lodestar.enchmod.*;
import team.lodestar.lodestone.helpers.*;

public class ToolWindUpEffect extends MobEffect {
    public ToolWindUpEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(60, 200 ,200));
        var id = EnchMod.path("wind_up");
        addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, id, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, i -> 0.5f);
    }
}