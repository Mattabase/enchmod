package team.lodestar.enchmod.common.network.effects.vector_binding;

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
import team.lodestar.enchmod.common.network.effects.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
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
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.Optional;

public class VectorBindingRadialParticleEffect extends NetworkedParticleEffectType<VectorBindingRadialParticleEffect.VectorBindingParticleEffectData> {

    public record VectorBindingParticleEffectData(float range) implements NetworkedParticleEffectExtraData {
        public static final Codec<VectorBindingParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("range").forGetter(VectorBindingParticleEffectData::range)
        ).apply(instance, VectorBindingParticleEffectData::new));

        public static final StreamCodec<ByteBuf, VectorBindingParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public VectorBindingRadialParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(VectorBindingParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, VectorBindingParticleEffectData extraData) {
        float range = extraData.range();
        Vec3 pos = positionData.getAsVector();


        for (int i = 0; i < 2; i++) {
            var renderType = i == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.TRANSPARENT;
            float alpha = i == 0 ? 0.4f : 0.8f;
            WorldParticleBuilder.create(ModParticleTypes.LARGE_PULSE)
                    .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 1.8f, 2.2f) * range))
                    .setBehavior(DirectionalParticleBehavior.directional(new Vec3(0, 1, 0)))
                    .setTransparencyData(GenericParticleData.create(alpha, 0f).build())
                    .setColorData(colorData.getColor())
                    .setRenderType(renderType)
                    .enableForcedSpawn()
                    .setLifetime(8)
                    .enableNoClip()
                    .spawn(level, pos);
        }

        float offsetScale = 1.25f * range;
        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2 * i / 16;
            var offset = new Vec3(Math.sin(angle) * offsetScale, -0.2f, Math.cos(angle) * offsetScale);
            var linePos = pos.add(offset);
            for (int j = 0; j < 2; j++) {
                var renderType = j == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.TRANSPARENT;
                float alpha = j == 0 ? 0.4f : 0.8f;
                var motion = offset.normalize().scale(RandomHelper.randomBetween(random, 0.2f, 0.3f));
                WorldParticleBuilder.create(ModParticleTypes.DRAGONS_DREAM_POINTER)
                        .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 1f, 1.5f)))
                        .setLengthData(GenericParticleData.create(RandomHelper.randomBetween(random, 1.5f, 2.5f)))
                        .setTransparencyData(GenericParticleData.create(0, alpha, 0).setEasing(Easing.SINE_IN_OUT, Easing.EXPO_IN_OUT))
                        .setSpinData(SpinParticleData.create(0).setSpinOffset(3.14f))
                        .setBehavior(SparkParticleBehavior.sparkBehavior())
                        .setColorData(colorData.getColor())
                        .setRenderType(renderType)
                        .enableForcedSpawn()
                        .setLifetime(12)
                        .setLifeDelay(1)
                        .enableNoClip()
                        .setMotion(motion)
                        .spawn(level, linePos);

            }
        }
    }
}