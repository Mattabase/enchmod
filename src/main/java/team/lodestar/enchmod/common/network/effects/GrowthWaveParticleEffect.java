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
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.util.Optional;

public class GrowthWaveParticleEffect extends NetworkedParticleEffectType<GrowthWaveParticleEffect.GrowthWaveBounceParticleEffectData> {

    public record GrowthWaveBounceParticleEffectData(Vec3 velocity) implements NetworkedParticleEffectExtraData {
        public static final Codec<GrowthWaveBounceParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("velocity").forGetter(GrowthWaveBounceParticleEffectData::velocity)
        ).apply(instance, GrowthWaveBounceParticleEffectData::new));

        public static final StreamCodec<ByteBuf, GrowthWaveBounceParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public GrowthWaveParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(GrowthWaveBounceParticleEffectData.STREAM_CODEC);
    }

    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, GrowthWaveBounceParticleEffectData extraData) {
        Vec3 velocity = extraData.velocity();
        Vec3 offset = new Vec3(velocity.x(), velocity.y(), velocity.z());
        Vec3 pos = positionData.getAsVector();
        WorldParticleBuilder.create(ModParticleTypes.RICOCHET_BOUNCE)
                .setRenderType(LodestoneWorldParticleRenderType.ADDITIVE)
                .setColorData(colorData.getColor())
                .setLifetime(10)
                .enableNoClip()
                .enableForcedSpawn()
                .setScaleData(GenericParticleData.create(0.5f).build())
                .setTransparencyData(GenericParticleData.create(1.0f, 0.5f).setEasing(Easing.SINE_IN).build())
                .setSpinData(SpinParticleData.create(0.0f, 0.5f).setEasing(Easing.LINEAR).build())
                .setBehavior(DirectionalParticleBehavior.directional(offset))
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}