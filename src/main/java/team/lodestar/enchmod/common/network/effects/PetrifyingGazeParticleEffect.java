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

public class PetrifyingGazeParticleEffect extends NetworkedParticleEffectType<PetrifyingGazeParticleEffect.PulseParticleEffectData> {

    public record PulseParticleEffectData(Vec3 velocity, float alpha, float scale, int lifetime) implements NetworkedParticleEffectExtraData {
        public static final Codec<PulseParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("direction").forGetter(PulseParticleEffectData::velocity),
                Codec.FLOAT.fieldOf("alpha").forGetter(PulseParticleEffectData::alpha),
                Codec.FLOAT.fieldOf("scale").forGetter(PulseParticleEffectData::scale),
                Codec.INT.fieldOf("lifetime").forGetter(PulseParticleEffectData::lifetime)
        ).apply(instance, PulseParticleEffectData::new));

        public static final StreamCodec<ByteBuf, PulseParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }
    
    public PetrifyingGazeParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(PulseParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, PulseParticleEffectData extraData) {
        var transparencyData = GenericParticleData.create(extraData.alpha(), 0.25f * extraData.alpha()).setEasing(Easing.QUAD_IN).build();
        for (int i = 0; i < 4; i++) {
            var scaleData = GenericParticleData.create(extraData.scale() * (1f + i * 0.2f)).build();
            int lifetime = extraData.lifetime() + i * 2;
            int lifeDelay = i * 6;
            var velocity = extraData.velocity().scale((i+1) * 0.5f);
            var spin = SpinParticleData.create(0).randomSpinOffset(random);
            var direction = velocity.normalize();
            var pos = positionData.getAsVector().subtract(velocity);
            WorldParticleBuilder.create(ModParticleTypes.PETRIFYING_GAZE.get())
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setBehavior(DirectionalParticleBehavior.directional(direction))
                    .setTransparencyData(transparencyData)
                    .setColorData(colorData.getColor())
                    .setLifeDelay(lifeDelay)
                    .setScaleData(scaleData)
                    .setLifetime(lifetime)
                    .setMotion(velocity)
                    .enableForcedSpawn()
                    .setSpinData(spin)
                    .enableNoClip()
                    .spawn(level, pos.x(), pos.y(), pos.z());
        }
    }
}