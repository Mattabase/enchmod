package team.lodestar.enchmod.common.network.effects;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.client.particle.effects.WeaponParticleEffects;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.modules.core.easing.*;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType.WeaponParticleEffectData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

public class ForwardStrikeAttackParticleEffect extends WeaponParticleEffectType<WeaponParticleEffectData> {

    public ForwardStrikeAttackParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WeaponParticleEffectData extraData) {
        var slash = WeaponParticleEffects.spawnSlashParticle(level, positionData.getAsVector(), ModParticleTypes.FORWARD_STRIKE, colorData);
        slash.getBuilder()
                .setRenderType(LodestoneWorldParticleRenderType.ADDITIVE)
                .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 1.25f, 1.75f)).build())
                .setMotion(extraData.getDirection().scale(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.5f, 0.7f)))
                .setBehavior(SparkParticleBehavior.sparkBehavior());
        slash.spawnParticles();
    }
}