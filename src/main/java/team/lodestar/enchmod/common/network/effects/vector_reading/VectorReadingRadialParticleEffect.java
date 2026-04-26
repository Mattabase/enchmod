package team.lodestar.enchmod.common.network.effects.vector_reading;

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

import team.lodestar.lodestone.modules.core.easing.*;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.util.Optional;

public class VectorReadingRadialParticleEffect extends NetworkedParticleEffectType<VectorReadingRadialParticleEffect.VectorReadingRadialParticleEffectData> {

    public record VectorReadingRadialParticleEffectData(float range) implements NetworkedParticleEffectExtraData {
        public static final Codec<VectorReadingRadialParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("range").forGetter(VectorReadingRadialParticleEffectData::range)
        ).apply(instance, VectorReadingRadialParticleEffectData::new));

        public static final StreamCodec<ByteBuf, VectorReadingRadialParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public VectorReadingRadialParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(VectorReadingRadialParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, VectorReadingRadialParticleEffectData extraData) {
        float range = extraData.range();
        var pos = positionData.getAsVector();

        for (int i = 0; i < 2; i++) {
            var renderType = i == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.LUMITRANSPARENT;
            float alpha = i == 0 ? 0.1f : 0.7f;
            WorldParticleBuilder.create(ModParticleTypes.LARGE_PULSE)
                    .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 1.8f, 2.2f) * range))
                    .setBehavior(DirectionalParticleBehavior.directional(new Vec3(0, 1, 0)))
                    .setTransparencyData(GenericParticleData.create(alpha, 0f).build())
                    .setColorData(colorData.getColor())
                    .setRenderType(renderType)
                    .setNaturalLighting()
                    .enableForcedSpawn()
                    .setLifetime(8)
                    .enableNoClip()
                    .spawn(level, pos);
        }
    }
}