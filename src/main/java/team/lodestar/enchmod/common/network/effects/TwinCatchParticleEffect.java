package team.lodestar.enchmod.common.network.effects;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

import java.awt.*;

public class TwinCatchParticleEffect extends NetworkedParticleEffectType<NetworkedParticleEffectExtraData> {

    public TwinCatchParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, NetworkedParticleEffectExtraData extraData) {
        Vec3 position = positionData.getAsVector();
        for (int i = 0; i < 8; i++) {
            Vec3 offset = new Vec3(random.nextFloat() * 2f - 1f, 0.2f, random.nextFloat() * 2f - 1f);
            Vec3 pos = position.add(offset.scale(0.75f));
            Color color = (i % 2 == 0) ? new Color(255, 255, 96) : new Color(96, 255, 255);
            WorldParticleBuilder.create(ModParticleTypes.TWIN_CATCH)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setMotion(offset.scale(0.2f))
                    .setFriction(0.75f)
                    .setTransparencyData(GenericParticleData.create(1.0f))
                    .setScaleData(GenericParticleData.create(0.4f))
                    .setColorData(ColorParticleData.create(color))
                    .setFullBrightLighting()
                    .setLifeDelay(i)
                    .setLifetime(12)
                    .enableNoClip()
                    .spawn(level, pos)

                    .setRenderType(LodestoneWorldParticleRenderType.ADDITIVE)
                    .setTransparencyData(GenericParticleData.create(0.5f))
                    .setColorData(ColorParticleData.create(Color.WHITE))
                    .setLifetime(8)
                    .spawn(level, pos);
        }
    }
}