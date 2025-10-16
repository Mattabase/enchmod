package team.lodestar.enchmod.common.network.effects.pulse;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;

public class PetrifyingGazeParticleEffect extends PulseParticleEffect {

    public PetrifyingGazeParticleEffect(String id) {
        super(id);
    }

    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, PulseParticleEffectData extraData) {
        var transparencyData = GenericParticleData.create(extraData.alpha(), 0.25f * extraData.alpha()).setEasing(Easing.QUAD_IN).build();
        for (int i = 0; i < 4; i++) {
            var scaleData = GenericParticleData.create(extraData.scale() * (1f + i * 0.2f)).build();
            int lifetime = extraData.lifetime() + i * 2;
            int lifeDelay = i * 6;
            var velocity = extraData.velocity().scale((i+1) * 0.5f);
            var spin = SpinParticleData.create(0).randomSpinOffset(random);
            PulseParticleEffect.spawnPulse(level, ModParticleTypes.PETRIFYING_GAZE.get(), positionData, colorData, scaleData, transparencyData, velocity, lifetime,
                    b -> b.setSpinData(spin).setLifeDelay(lifeDelay));
        }
    }
}