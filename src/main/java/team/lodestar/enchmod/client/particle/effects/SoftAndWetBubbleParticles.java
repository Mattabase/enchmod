package team.lodestar.enchmod.client.particle.effects;

import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

public class SoftAndWetBubbleParticles {

    public static void spawnBubbleTrail(SoftAndWetBubble entity) {
        var level = entity.level();
        long interval = 4L;
        if (entity.getDeltaMovement().length() > 0.02f) {
            interval = 2L;
        }
        if (entity.getAge() % interval == 0) {
            var random = level.random;
            float offset = 0.06f;
            var bubblePos = entity.getPosition(0.5f).add(0, entity.getBbHeight() / 2f, 0);
            var bubbleX = bubblePos.x + RandomHelper.randomBetween(random, -offset, offset);
            var bubbleY = bubblePos.y + RandomHelper.randomBetween(random, -offset, offset);
            var bubbleZ = bubblePos.z + RandomHelper.randomBetween(random, -offset, offset);

            WorldParticleBuilder.create(ModParticleTypes.SOFT_AND_WET_TRAIL)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setColorData(ColorParticleData.create(entity.getBubbleColor()))
                    .setTransparencyData(GenericParticleData.create(0.9f).build())
                    .setScaleData(GenericParticleData.create(0.25f).build())
                    .setNaturalLighting()
                    .setLifetime(16)
                    .enableNoClip()
                    .spawn(level, bubbleX, bubbleY, bubbleZ);
        }
    }
}
