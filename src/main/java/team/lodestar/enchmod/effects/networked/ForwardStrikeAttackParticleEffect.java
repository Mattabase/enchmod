package team.lodestar.enchmod.effects.networked;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.effects.client.WeaponParticleEffects;
import team.lodestar.enchmod.registry.client.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.PointyDirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

public class ForwardStrikeAttackParticleEffect extends WeaponParticleEffectType {

    public ForwardStrikeAttackParticleEffect(String id) {
        super(id);
    }

    @Override
    public void spawnParticles(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, NetworkedParticleEffectExtraData nbtData, Vec3 direction, float angle, boolean mirror, float spinOffset) {
        var slash = WeaponParticleEffects.spawnSlashParticle(level, positionData.getAsVector(), ModParticleTypes.FORWARD_STRIKE, colorData);
        slash.getBuilder()
                .setSpinData(SpinParticleData.create(0).setSpinOffset(spinOffset+1.57f).build())
                .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 1f, 1.5f)).build())
                .setMotion(direction.scale(RandomHelper.randomBetween(random, 0.5f, 0.7f)))
                .setBehavior(SparkParticleBehavior.sparkBehavior());
        slash.spawnParticles();
    }
}