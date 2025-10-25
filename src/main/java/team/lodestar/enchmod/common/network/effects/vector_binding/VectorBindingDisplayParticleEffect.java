package team.lodestar.enchmod.common.network.effects.vector_binding;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.common.data.attachment.VectorBindingData;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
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
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class VectorBindingDisplayParticleEffect extends NetworkedParticleEffectType<VectorBindingDisplayParticleEffect.VectorBindingParticleEffectData> {

    public record VectorBindingParticleEffectData(int target, List<VectorBindingData.UnfavorableAngle> angles) implements NetworkedParticleEffectExtraData {
        public static final Codec<VectorBindingParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("target").forGetter(VectorBindingParticleEffectData::target),
                VectorBindingData.UnfavorableAngle.CODEC.listOf().fieldOf("angles").forGetter(VectorBindingParticleEffectData::angles)
        ).apply(instance, VectorBindingParticleEffectData::new));

        public static final StreamCodec<ByteBuf, VectorBindingParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public VectorBindingDisplayParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(VectorBindingParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, VectorBindingParticleEffectData extraData) {
        int target = extraData.target;
        if (target == -1) {
            return;
        }
        var anchor = level.getEntity(target);
        if (anchor == null) {
            return;
        }
        var pos = positionData.getAsVector();
        var offset = pos.subtract(anchor.position());

        for (int i = 0; i < 2; i++) {
            var renderType = i == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.TRANSPARENT;
            float alpha = i == 0 ? 0.4f : 0.8f;
            WorldParticleBuilder.create(ModParticleTypes.SMALL_PULSE)
                    .addRenderActor(particle -> particle.setParticlePosition(anchor.position().add(offset)))
                    .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 1.6f, 2f)))
                    .setBehavior(DirectionalParticleBehavior.directional(new Vec3(0, 1, 0)))
                    .setTransparencyData(GenericParticleData.create(alpha, 0f).build())
                    .setColorData(colorData.getColor())
                    .setRenderType(renderType)
                    .enableForcedSpawn()
                    .setLifetime(8)
                    .enableNoClip()
                    .spawn(level, pos);
        }
        var angles = extraData.angles;
        for (VectorBindingData.UnfavorableAngle angle : angles) {
            float width = 0.5f + anchor.getBbWidth();
            float x = Mth.sin(angle.getAngle()) * width;
            float y = RandomHelper.randomBetween(random, -0.15f, 0.15f);
            float z = Mth.cos(angle.getAngle()) * width;
            var pointerOffset = offset.add(x, y, z);
            var pointerMotion = pointerOffset.subtract(offset).normalize().scale(-0.2f);
            for (int i = 0; i < 4; i++) {
                int delay = 24 * (i+1);
                for (int j = 0; j < 2; j++) {
                    var renderType = j == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.TRANSPARENT;
                    float alpha = j == 0 ? 0.2f : 0.8f;
                    int lifetime = j == 0 ? 8 : 14;
                    Consumer<LodestoneWorldParticle> positionActor = particle -> particle.setParticlePosition(anchor.position().add(pointerOffset));
                    WorldParticleBuilder.create(ModParticleTypes.DRAGONS_DREAM_POINTER)
                            .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 0.6f, 0.9f)))
                            .addTickActor(particle -> particle.setParticleSpeed(particle.getParticleSpeed().scale(0.95f)))
                            .addSpawnActor(positionActor)
                            .addRenderActor(positionActor)
                            .setBehavior(SparkParticleBehavior.sparkBehavior().setForcedDirection(pointerMotion.normalize()))
                            .setTransparencyData(GenericParticleData.create(alpha, 0f).setEasing(Easing.SINE_IN_OUT).build())
                            .setColorData(colorData.getColor())
                            .setRenderType(renderType)
                            .setMotion(pointerMotion)
                            .setLifetime(lifetime)
                            .enableForcedSpawn()
                            .setLifeDelay(delay)
                            .enableNoClip()
                            .spawn(level, pos);
                }
            }
        }
    }
}