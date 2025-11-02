package team.lodestar.enchmod.common.effect.windup;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.wayward_attributes.*;
import team.lodestar.wayward_attributes.registry.*;

public class RangedWindUpEffect extends MobEffect {
    public RangedWindUpEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(200, 200, 60));
        var id = EnchMod.path("wind_up");
        addAttributeModifier(WaywardAttributeTypes.DRAW_SPEED, id, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, i -> 0.5f);
    }
}