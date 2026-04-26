package team.lodestar.enchmod.common.network.effects.shockwave;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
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
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

public class ShockwaveKnockbackParticleEffect extends WeaponParticleEffectType<WeaponParticleEffectData> {

    public ShockwaveKnockbackParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WeaponParticleEffectData extraData) {
        spawnShockwaveGust(level, random, positionData, colorData, extraData.getDirection());
    }

    @OnlyIn(Dist.CLIENT)
    public static void spawnShockwaveGust(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, Vec3 direction) {
        var right = direction.cross(new Vec3(0, 1, 0)).normalize();
        var particleDirection = right.cross(direction).normalize();
        var slash = WeaponParticleEffects.spawnSlashParticle(level, positionData.getAsVector(), ModParticleTypes.SHOCKWAVE, colorData);
        boolean flip = !(direction.y > 0);
        slash.getBuilder()
                .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 1.25f, 1.75f)).build())
                .setMotion(direction.scale(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.8f, 1.2f)))
                .setSpinData(SpinParticleData.create(0).setSpinOffset(flip ? 3.14f : 0))
                .setBehavior(DirectionalParticleBehavior.directional(particleDirection));
        slash.spawnParticles();
    }
}