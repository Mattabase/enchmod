package team.lodestar.enchmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.particle.effects.GrudgeParticleEffects;
import team.lodestar.lodestone.helpers.ColorHelper;

public class PetrifyingGazeEffect extends MobEffect {
    public PetrifyingGazeEffect() {
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(16, 14, 23));
        var id = EnchMod.path("petrifying_gaze");
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id, -0.25f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, id, -0.25f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, id, -0.25f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    public boolean shouldApplyEffectTickThisTick(int p_295946_, int p_295536_) {
        return true;
    }
}