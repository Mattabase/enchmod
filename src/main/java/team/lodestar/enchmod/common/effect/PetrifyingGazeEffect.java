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
        super(MobEffectCategory.HARMFUL, ColorHelper.getColor(151, 47, 47));
        var id = EnchMod.path("petrifying_gaze");
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id, -0.25f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity livingEntity, int amplifier) {
        if (livingEntity.level().isClientSide) {
            //GrudgeParticleEffects.spawnGrudgeParticle(livingEntity, amplifier);
        }
        return true;
    }

    public boolean shouldApplyEffectTickThisTick(int p_295946_, int p_295536_) {
        return true;
    }
}