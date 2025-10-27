package team.lodestar.enchmod.client.particle.effects;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.block.AcidPuddleBlockEntity;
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
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderType;
import team.lodestar.lodestone.systems.rendering.rendeertype.ShaderUniformHandler;

public class AcidDropletParticles {

    public static void spawnAcidDrip(AcidDroplet entity) {
        Level level = entity.level();
        Vec3 anchor = entity.getPosition(1.0f);
        RandomSource random = entity.getRandom();
        float offset = 0.05f;
        float scale = Mth.clamp(entity.age, 0, 10) / 10f;
        int lifetime = Mth.clamp(entity.age * 2, 8, 20);
        int delay = random.nextInt(1, 4);
        Vec3 pos = anchor.add(new Vec3(
                RandomHelper.randomBetween(random, -offset, offset),
                RandomHelper.randomBetween(random, -offset, offset),
                RandomHelper.randomBetween(random, -offset, offset)
        ));
        WorldParticleBuilder.create(ModParticleTypes.SOFT_AND_WET_TRAIL)
                .setColorData(ColorParticleData.create(AcidRainHandler.ACID_COLOR))
                .addSpawnActor(p -> {
                    p.setParticleSpeed(entity.getDeltaMovement());
                })
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setTransparencyData(GenericParticleData.create(0.8f))
                .setNaturalLighting()
                .setScaleData(GenericParticleData.create(0.7f * scale, 1.2f * scale).build())
                .setLifeDelay(delay)
                .setLifetime(lifetime)
                .setBehavior(SparkParticleBehavior.sparkBehavior())
                .spawn(level, pos.x(), pos.y(), pos.z());

    }

    public static void spawnAcidOoze(AcidPuddleBlockEntity puddle) {
//        Level level = puddle.getLevel();
//        if (level.getGameTime() % 6L == 0) {
//            RandomSource random = level.getRandom();
//            Vec3 pos = puddle.getBlockPos().getBottomCenter();
//            int delay = random.nextInt(2, 6);
//            WorldParticleBuilder.create(ModParticleTypes.SOFT_AND_WET_TRAIL)
//                    .setColorData(ColorParticleData.create(AcidRainHandler.ACID_COLOR))
//                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
//                    .setTransparencyData(GenericParticleData.create(1f))
//                    .setScaleData(GenericParticleData.create(2f).build())
//                    .setRandomMotion(0.04f, 0)
//                    .setFriction(0.98f)
//                    .setLifeDelay(delay)
//                    .setBehavior(DirectionalParticleBehavior.directional(new Vec3(0, 1, 0)))
//                    .setLifetime(60)
//                    .spawn(level, pos.x, pos.y+0.01f, pos.z);
//        }
    }
}
