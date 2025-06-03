package team.lodestar.enchmod.client.particle.effects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleTypes;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.BillboardParticleBehavior;

import java.awt.*;

public class GrudgeParticleEffects {
    public static void spawnGrudgeParticle(@NotNull LivingEntity livingEntity, int amplifier) {
        if (!livingEntity.dead) {
            Vec3 pos = livingEntity.getEyePosition();
            var rand = livingEntity.level().getRandom();
            WorldParticleBuilder.create(LodestoneParticleTypes.SMOKE_PARTICLE)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setColorData(ColorParticleData.create(new Color(30, 17, 17), new Color(250, 63, 63)).setEasing(Easing.EXPO_IN).build())
                    .setLifetime(20)
                    .enableNoClip()
                    .enableForcedSpawn()
                    .setBehavior(BillboardParticleBehavior.INSTANCE)
                    .addRenderActor(particle -> {
                        if (!livingEntity.dead) {
                            Vec3 vecToCamera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                                    .subtract(livingEntity.getEyePosition()).normalize();
                            Vec3 eyePos = livingEntity.getEyePosition()
                                    .subtract(vecToCamera.scale((float) particle.age * 0.02f + 0.25f));
                            particle.setPos(eyePos.x, eyePos.y, eyePos.z);
                        }
                    })
                    .setScaleData(GenericParticleData.create(0.5f, 1.5f).setEasing(Easing.QUAD_IN).build())
                        .setTransparencyData(GenericParticleData.create(1.0f, 0.6f).build())
                    .setSpinData(SpinParticleData
                            .create(rand.nextFloat() * 0.1f - 0.05f)
                            .setSpinOffset(rand.nextFloat() * (float) Math.PI * 2)
                            .setEasing(Easing.LINEAR).build())
                    .spawn(livingEntity.level(), pos.x, pos.y, pos.z);
        }
    }
}
