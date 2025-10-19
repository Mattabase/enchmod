package team.lodestar.enchmod.client.particle.effects;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.entity.AcidDroplet;
import team.lodestar.enchmod.core.handlers.AcidRainHandler;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.registry.client.LodestoneShaders;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderType;
import team.lodestar.lodestone.systems.rendering.rendeertype.ShaderUniformHandler;

public class AcidDropletParticles {


    public static void spawnAcidDrip(AcidDroplet entity) {
        Level level = entity.level();
        if (level.getGameTime() % 2L == 0) {
            Vec3 anchor = entity.getPosition(1.0f);
            RandomSource random = entity.getRandom();
            float offset = 0.05f;
            for (int i = 0; i < 3; i++) {
                int delay = random.nextInt(1, 4);
                Vec3 pos = anchor.add(new Vec3(
                        RandomHelper.randomBetween(random, -offset, offset),
                        RandomHelper.randomBetween(random, -offset, offset),
                        RandomHelper.randomBetween(random, -offset, offset)
                ));
                WorldParticleBuilder.create(ModParticleTypes.ACID_DRIP)
                        .setColorData(ColorParticleData.create(AcidRainHandler.ACID_COLOR))
                        .setTransparencyData(GenericParticleData.create(1f, 0f))
                        .setScaleData(GenericParticleData.create(0.5f, 1.5f).build())
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setLifetime(20)
                        .setLifeDelay(delay)
                        .addTickActor(p -> p.setParticleSpeed(entity.getDeltaMovement()))
                        .spawn(level, pos.x(), pos.y(), pos.z());
            }
        }
    }

    public static void spawnAcidPuddle(AcidDroplet entity) {
        Level level = entity.level();
        if (level.getGameTime() % 2L == 0) {
            var anchor = entity.getPosition(1.0f);
            var random = entity.getRandom();
            float offset = 0.85f;
            var pos = anchor.add(new Vec3(
                    RandomHelper.randomBetween(random, -offset, offset),
                    0,
                    RandomHelper.randomBetween(random, -offset, offset)
            ));
            pos = pos.scale(16f);
            pos = new Vec3(Math.floor(pos.x), pos.y, Math.floor(pos.z));
            pos = pos.scale(1f / 16f);
            int lifetime = RandomHelper.randomBetween(random, 15, 30);
            int lifeDelay = RandomHelper.randomBetween(random, 2, 8);
            float angle = random.nextInt(4) * 1.57f;
            WorldParticleBuilder.create(ModParticleTypes.ACID_PUDDLE)
                    .setScaleData(GenericParticleData.create(0.4f, 0.8f).setEasing(Easing.EXPO_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0f, 0.7f, 0f).setEasing(Easing.EXPO_OUT, Easing.SINE_IN_OUT))
                    .setBehavior(DirectionalParticleBehavior.directional(new Vec3(0f, 1.0f, 0f)))
                    .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.RANDOM_SPRITE)
                    .setColorData(ColorParticleData.create(AcidRainHandler.ACID_COLOR))
                    .setSpinData(SpinParticleData.create(0).setSpinOffset(angle))
                    .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                    .setLifeDelay(lifeDelay)
                    .setLifetime(lifetime)
                    .spawn(level, pos.x(), pos.y(), pos.z());
        }
    }
}
