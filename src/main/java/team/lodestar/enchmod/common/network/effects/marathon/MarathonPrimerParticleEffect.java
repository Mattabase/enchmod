package team.lodestar.enchmod.common.network.effects.marathon;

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
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

public class MarathonPrimerParticleEffect extends WeaponParticleEffectType<WeaponParticleEffectData> {

    public MarathonPrimerParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WeaponParticleEffectData extraData) {
        var direction = extraData.getDirection();
        var velocity = direction.scale(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.15f, 0.2f));
        Vec3 pos = positionData.getAsVector();
        boolean flip = !(direction.y > 0);
        var slash = WeaponParticleEffects.spawnSlashParticle(level, pos, ModParticleTypes.MEDIUM_PULSE, colorData);
        slash.getBuilder()
                .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 1.25f, 1.5f)).build())
                .setMotion(velocity)
                .setSpinData(SpinParticleData.create(0).setSpinOffset(flip ? 3.14f : 0))
                .setBehavior(DirectionalParticleBehavior.directional(direction));
        slash.spawnParticles();

        var sideBuilder = WorldParticleBuilder.create(ModParticleTypes.MOTION_LINES)
                .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.4f, 0.8f)).build())
                .setSpinData(SpinParticleData.create(0).setSpinOffset(3.14f))
                .setColorData(colorData.getColor())
                .enableForcedSpawn()
                .setMotion(velocity)
                .setLifetime(6)
                .enableNoClip();
        var backOffset = direction.scale(-1);
        var ref = Math.abs(backOffset.x) < 0.9f ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        var u = backOffset.cross(ref);
        var v = backOffset.cross(u);
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2 * i / 12;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            Vec3 sideOffset = new Vec3(
                    cos * u.x + sin * v.x,
                    cos * u.y + sin * v.y,
                    cos * u.z + sin * v.z
            );
            var pointDirection = backOffset.add(sideOffset.scale(0.25f)).normalize();
            var fullOffset = backOffset.scale(0.75f).add(sideOffset.scale(0.75f));
            var sidePos = pos.add(fullOffset);
            sideBuilder
                    .setBehavior(SparkParticleBehavior.sparkBehavior().setForcedDirection(pointDirection))
                    .spawn(level, sidePos.x(), sidePos.y(), sidePos.z());
        }
    }
}