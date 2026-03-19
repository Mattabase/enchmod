package team.lodestar.enchmod.client.particle.effects;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.function.Consumer;

public class MotionLineParticleEffects {

    public static void spawnMotionLines(Entity target, ColorParticleData color, int delay, int amount) {
        spawnMotionLines(target, color, delay, amount, b -> {});
    }
    public static void spawnMotionLines(Entity target, ColorParticleData color, int delay, int amount, Consumer<WorldParticleBuilder> modifier) {
        var random = target.getRandom();
        var transparencyData = GenericParticleData.create(1f, 0.4f).setEasing(Easing.QUAD_IN).build();
        var builder = WorldParticleBuilder.create(ModParticleTypes.MOTION_LINES.get())
                .setBehavior(SparkParticleBehavior.sparkBehavior())
                .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                .setScaleData(GenericParticleData.create(0.75f, 0f))
                .setLengthData(GenericParticleData.create(1.25f))
                .setTransparencyData(transparencyData)
                .setColorData(color)
                .enableForcedSpawn()
                .setLifetime(10)
                .enableNoClip()
                .act(modifier);
        for (int i = 0; i < amount; i++) {
            builder.setLifeDelay(delay + i)
                    .clearSpawnActors()
                    .addSpawnActor(p -> {
                        float offsetScale = 0.4f;
                        Vec3 offset = new Vec3(
                                RandomHelper.randomBetween(random, -offsetScale, offsetScale),
                                RandomHelper.randomBetween(random, -offsetScale, offsetScale),
                                RandomHelper.randomBetween(random, -offsetScale, offsetScale)
                        );
                        var position = target.position().add(0, target.getBbHeight() / 2, 0).add(offset);
                        p.setParticlePosition(position);
                        p.setParticleSpeed(target.getDeltaMovement().scale(0.2f));
                    })
                    .spawn(target.level(), target.position());
        }
    }
}
