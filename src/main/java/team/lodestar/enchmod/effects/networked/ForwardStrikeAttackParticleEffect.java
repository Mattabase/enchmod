package team.lodestar.enchmod.effects.networked;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.effects.client.WeaponParticleEffects;
import team.lodestar.enchmod.registry.client.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType.WeaponParticleEffectData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.PointyDirectionalParticleBehavior;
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
                .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 1f, 1.5f)).build())
                .setMotion(extraData.getDirection().scale(RandomHelper.randomBetween(random, 0.5f, 0.7f)))
                .setBehavior(SparkParticleBehavior.sparkBehavior());
        slash.spawnParticles();
    }
}