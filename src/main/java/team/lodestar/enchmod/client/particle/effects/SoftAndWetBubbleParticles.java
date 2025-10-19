package team.lodestar.enchmod.client.particle.effects;

import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.registry.ModParticleTypes;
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
        if (entity.getDeltaMovement().length() > 0.02f) {
            if (level.getGameTime() % 2L == 0) {
                var random = level.random;
                float offset = 0.05f;
                var bubblePos = entity.getPosition(0.5f).add(0, entity.getBbHeight() / 2f, 0);
                var bubbleX = bubblePos.x + RandomHelper.randomBetween(random, -offset, offset);
                var bubbleY = bubblePos.y + RandomHelper.randomBetween(random, -offset, offset);
                var bubbleZ = bubblePos.z + RandomHelper.randomBetween(random, -offset, offset);

                for (int i = 0; i < 2; i++) {
                    var renderType = i == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.TRANSPARENT;
                    int lifetime = 24 * (i+1);
                    float alpha = i == 0 ? 0.8f : 0.5f;
                    float scale = i == 0 ? 0.15f : 0.125f;
                    WorldParticleBuilder.create(ModParticleTypes.SOFT_AND_WET_TRAIL)
                            .setTransparencyData(GenericParticleData.create(alpha, 0f).setEasing(Easing.SINE_IN_OUT).build())
                            .setColorData(ColorParticleData.create(entity.getBubbleColor().brighter()))
                            .setScaleData(GenericParticleData.create(scale).build())
                            .setRenderType(renderType)
                            .setLifetime(lifetime)
                            .enableForcedSpawn()
                            .enableNoClip()
                            .spawn(level, bubbleX, bubbleY, bubbleZ);

                }
            }
        }
    }
}
