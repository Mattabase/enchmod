package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.util.Optional;

public class SoftAndWetPopParticleEffect extends NetworkedParticleEffectType<NetworkedParticleEffectExtraData> {

    public SoftAndWetPopParticleEffect(String id) {
        super(id);
    }

    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, NetworkedParticleEffectExtraData extraData) {
        Vec3 pos = positionData.getAsVector();
        WorldParticleBuilder.create(ModParticleTypes.SOFT_AND_WET_POP)
                .setTransparencyData(GenericParticleData.create(1.0f, 0.5f).setEasing(Easing.SINE_IN).build())
                .setScaleData(GenericParticleData.create(0.35f).build())
                .setColorData(colorData.getColor())
                .enableForcedSpawn()
                .setLifetime(8)
                .enableNoClip()
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}