package team.lodestar.enchmod.common.network.effects.pulse;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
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
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.type.LodestoneWorldParticleType;

import java.util.Optional;
import java.util.function.Consumer;

public class PulseParticleEffect extends NetworkedParticleEffectType<PulseParticleEffect.PulseParticleEffectData> {

    public record PulseParticleEffectData(Vec3 velocity, float alpha, float scale, int lifetime) implements NetworkedParticleEffectExtraData {
        public static final Codec<PulseParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("velocity").forGetter(PulseParticleEffectData::velocity),
                Codec.FLOAT.fieldOf("alpha").forGetter(PulseParticleEffectData::alpha),
                Codec.FLOAT.fieldOf("scale").forGetter(PulseParticleEffectData::scale),
                Codec.INT.fieldOf("lifetime").forGetter(PulseParticleEffectData::lifetime)
        ).apply(instance, PulseParticleEffectData::new));

        public static final StreamCodec<ByteBuf, PulseParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public PulseParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(PulseParticleEffectData.STREAM_CODEC);
    }

    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, PulseParticleEffectData extraData) {
        float alpha = extraData.alpha();
        var scaleData = GenericParticleData.create(extraData.scale).build();
        var transparencyData = GenericParticleData.create(alpha, alpha * 0.75f).setEasing(Easing.QUAD_IN).build();
        spawnPulse(level, positionData, colorData, scaleData, transparencyData, extraData.velocity(), Mth.floor(extraData.lifetime));
    }

    public static void spawnPulse(Level level, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, GenericParticleData scaleData, GenericParticleData transparencyData, Vec3 velocity, int lifetime) {
        spawnPulse(level, ModParticleTypes.RECOIL_PULSE.get(), positionData, colorData, scaleData, transparencyData, velocity, lifetime, b -> {
        });
    }

    public static void spawnPulse(Level level, LodestoneWorldParticleType particleType, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, GenericParticleData scaleData, GenericParticleData transparencyData, Vec3 velocity, int lifetime, Consumer<WorldParticleBuilder> modifier) {
        var direction = velocity.normalize();
        var pos = positionData.getAsVector().subtract(velocity);
        WorldParticleBuilder.create(particleType)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setBehavior(DirectionalParticleBehavior.directional(direction))
                .setTransparencyData(transparencyData)
                .setColorData(colorData.getColor())
                .setLifetime(lifetime)
                .setScaleData(scaleData)
                .setMotion(velocity)
                .enableForcedSpawn()
                .enableNoClip()
                .act(modifier)
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}