package team.lodestar.enchmod.client.particle.effects;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.entity.VolatileSoul;
import team.lodestar.enchmod.registry.ModParticleTypes;

import team.lodestar.lodestone.modules.core.easing.*;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

public class VolatileSoulParticles {

    public static void spawnIdle(VolatileSoul entity, Vec3 pos) {
        Level level = entity.level();
        int timer = (int) entity.getExplosionTimer();
        int lifeTime = 30;
        float radius = entity.getExplosionRadius();

        RandomSource random = entity.getRandom();
        WorldParticleBuilder.create(ModParticleTypes.VOLATILE_SOUL_IDLE)
                .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                .setLifetime(lifeTime)
                .addTickActor(p -> {
                    p.setPos(entity.position().x, entity.position().y + 0.2, entity.position().z);

                    if (p.getAge() == lifeTime) {
                        if (timer > 31) {
                            spawnIdle(entity, p.getPos());
                        } else {
                            spawnRupture(level, p.getPos(), 10, 0, false);
                            for (int i = 0; i < 5 * radius; i++) {
                                double x = p.getPos().x + (random.nextDouble() - random.nextDouble()) * (radius * 1.3F);
                                double y = p.getPos().y + (random.nextDouble() - random.nextDouble()) * (radius * 1.3F);
                                double z = p.getPos().z + (random.nextDouble() - random.nextDouble()) * (radius * 1.3F);
                                spawnRupture(level, new Vec3(x, y, z), Easing.SINE_IN_OUT.asWeighedRandom(random, 6, 10), i, true);
                            }
                        }
                    }
                })
                .setTransparencyData(GenericParticleData.create(1.0F))
                .setScaleData(GenericParticleData.create(1.0f).build())
                .spawn(level, pos);
    }

    public static void spawnRupture(Level level, Vec3 currentPos, int lifeTime, int lifeDelay, boolean small) {
        WorldParticleBuilder.create(small ? ModParticleTypes.VOLATILE_SOUL_RUPTURE_SMALL : ModParticleTypes.VOLATILE_SOUL_RUPTURE)
                .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                .setLifetime(lifeTime)
                .setLifeDelay(lifeDelay)
                .setTransparencyData(GenericParticleData.create(1.0F))
                .setScaleData(GenericParticleData.create(small ? Easing.SINE_IN_OUT.asWeighedRandom(level.getRandom(), 0.1F, 0.5F) : 1.0F).build())
                .spawn(level, currentPos);
    }
}
