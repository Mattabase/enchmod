package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.util.Optional;

public class MeteorParticleEffect extends NetworkedParticleEffectType<NetworkedParticleEffectExtraData> {

    public MeteorParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, NetworkedParticleEffectExtraData extraData) {
        Vec3 pos = positionData.getAsVector();
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 6; j++) {
                double x = pos.x + (random.nextDouble() - random.nextDouble()) * 4.0;
                double y = pos.y + (random.nextDouble() - random.nextDouble()) * 4.0;
                double z = pos.z + (random.nextDouble() - random.nextDouble()) * 4.0;
                var particle = random.nextBoolean() ? ModParticleTypes.METEOR_EXPLOSION : ModParticleTypes.METEOR_SPARK;
                int lifetime = RandomHelper.randomBetween(random, 6, 10);
                float scale = 1 - (i / 16f);
                WorldParticleBuilder.create(particle)
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setSpinData(SpinParticleData.create(0).setSpinOffset(random.nextInt(4)*1.57f))
                        .setTransparencyData(GenericParticleData.create(1.0f, 0.9f).setEasing(Easing.SINE_IN).build())
                        .setScaleData(GenericParticleData.create(2f * scale).build())
                        .setColorData(colorData.getColor())
                        .setLifeDelay(i)
                        .setLifetime(lifetime)
                        .enableForcedSpawn()
                        .enableNoClip()
                        .spawn(level, x, y, z);
            }
        }
    }
}