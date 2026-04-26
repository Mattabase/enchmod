package team.lodestar.enchmod.common.network.effects;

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
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

public class ShieldBashParticleEffect extends WeaponParticleEffectType<WeaponParticleEffectData> {

    public ShieldBashParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WeaponParticleEffectData extraData) {
        var direction = extraData.getDirection();
        var velocity = direction.scale(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.3f, 0.4f));
        Vec3 pos = positionData.getAsVector();


        WorldParticleBuilder.create(ModParticleTypes.MEDIUM_PULSE)
                .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 2.5f, 3f)))
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .setTransparencyData(GenericParticleData.create(1f, 0.9f).build())
                .setBehavior(DirectionalParticleBehavior.directional(direction))
                .setColorData(colorData.getColor())
                .enableForcedSpawn()
                .setMotion(velocity)
                .setLifetime(5)
                .enableNoClip()
                .spawn(level, pos);

        var linesBuilder = WorldParticleBuilder.create(ModParticleTypes.MOTION_LINES)
                .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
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
        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2 * i / 16;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            Vec3 sideOffset = new Vec3(
                    cos * u.x + sin * v.x,
                    cos * u.y + sin * v.y,
                    cos * u.z + sin * v.z
            );
            var pointDirection = backOffset.add(sideOffset.scale(0.75f)).normalize();
            var fullOffset = backOffset.scale(0.75f).add(sideOffset.scale(2.5f));
            var sidePos = pos.add(fullOffset);
            linesBuilder
                    .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.8f, 1.2f)))
                    .setBehavior(SparkParticleBehavior.sparkBehavior().setForcedDirection(pointDirection))
                    .spawn(level, sidePos.x(), sidePos.y(), sidePos.z());
        }
    }
}