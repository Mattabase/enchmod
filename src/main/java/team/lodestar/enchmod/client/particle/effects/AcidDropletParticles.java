package team.lodestar.enchmod.client.particle.effects;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.entity.AcidDroplet;
import team.lodestar.enchmod.core.handlers.AcidRainHandler;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

public class AcidDropletParticles {
    public static void spawnAcidDrip(AcidDroplet entity) {
        Level level = entity.level();
        Vec3 anchor = entity.getPosition(1.0f);
        RandomSource random = entity.getRandom();
        for (int i = 0; i < 3; i++) {
            Vec3 pos = anchor.add(new Vec3(
                    RandomHelper.randomBetween(random, -0.1f, 0.1f),
                    RandomHelper.randomBetween(random, -0.1f, 0.1f),
                    RandomHelper.randomBetween(random, -0.1f, 0.1f)
            ));
            Vec3 vel = new Vec3(
                    RandomHelper.randomBetween(random, -0.1f, 0.1f),
                    RandomHelper.randomBetween(random, -0.1f, 0.1f),
                    RandomHelper.randomBetween(random, -0.1f, 0.1f)
            );
            WorldParticleBuilder.create(ModParticleTypes.ACID_DRIP)
                    .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                    .setColorData(ColorParticleData.create(AcidRainHandler.ACID_COLOR))
                    .setTransparencyData(GenericParticleData.create(0.75f, 0.25f))
                    .setScaleData(GenericParticleData.create(0.5f).build())
                    .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                    .setGravity(2.0f)
                    .setMotion(vel)
                    .setLifetime(10)
                    .enableForcedSpawn()
                    .spawn(level, pos.x(), pos.y(), pos.z());
        }
    }

    public static void spawnAcidPuddle(AcidDroplet entity) {
        Level level = entity.level();
        Vec3 anchor = entity.getPosition(1.0f);
        RandomSource random = entity.getRandom();
        Vec3 pos = anchor.add(new Vec3(
                RandomHelper.randomBetween(random, -0.4f, 0.4f),
                0,
                RandomHelper.randomBetween(random, -0.4f, 0.4f)
        ));
        pos = pos.scale(16f);
        pos = new Vec3(Math.floor(pos.x), pos.y, Math.floor(pos.z));
        pos = pos.scale(1f/16f);
        //float angle = (float)(RandomHelper.randomBetween( random, 0, 3) * Math.PI);
        WorldParticleBuilder.create(ModParticleTypes.ACID_PUDDLE)
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.RANDOM_SPRITE)
                .setBehavior(DirectionalParticleBehavior.directional(new Vec3(0f, 1.0f, 0f)))
                .setColorData(ColorParticleData.create(AcidRainHandler.ACID_COLOR))
                .setTransparencyData(GenericParticleData.create(0.5f, 0.5f, 0.0f))
                .setScaleData(GenericParticleData.create(0.5f).build())
                .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                .setLifetime(6)
                .enableForcedSpawn()
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}
