package team.lodestar.enchmod.common.network.effects;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.client.particle.effects.WeaponParticleEffects;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType.WeaponParticleEffectData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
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
        var velocity = direction.scale(RandomHelper.randomBetween(random, 0.3f, 0.4f));
        Vec3 pos = positionData.getAsVector();
        var slash = WeaponParticleEffects.spawnSlashParticle(level, pos, ModParticleTypes.RECOIL, colorData);
        boolean flip = !(direction.y > 0);
        slash.getBuilder()
                .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 1.75f, 2.5f)).build())
                .setMotion(velocity)
                .setSpinData(SpinParticleData.create(0).setSpinOffset(flip ? 3.14f : 0))
                .setBehavior(DirectionalParticleBehavior.directional(direction));
        slash.spawnParticles();

        var sideBuilder = WorldParticleBuilder.create(ModParticleTypes.MOTION_LINES)
                .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 0.8f, 1.2f)).build())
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
            var fullOffset = backOffset.scale(0.75f).add(sideOffset.scale(1.5f));
            var sidePos = pos.add(fullOffset);
            sideBuilder
                    .setBehavior(SparkParticleBehavior.sparkBehavior().setForcedDirection(pointDirection))
                    .spawn(level, sidePos.x(), sidePos.y(), sidePos.z());
        }
    }
}