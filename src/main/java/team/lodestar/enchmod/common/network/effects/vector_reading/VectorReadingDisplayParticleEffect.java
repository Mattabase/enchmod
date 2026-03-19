package team.lodestar.enchmod.common.network.effects.vector_reading;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.common.data.attachment.VectorReadingData;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class VectorReadingDisplayParticleEffect extends NetworkedParticleEffectType<VectorReadingDisplayParticleEffect.VectorReadingDisplayParticleEffectData> {

    public record VectorReadingDisplayParticleEffectData(int target, List<VectorReadingData.UnfavorableAngle> angles) implements NetworkedParticleEffectExtraData {
        public static final Codec<VectorReadingDisplayParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("target").forGetter(VectorReadingDisplayParticleEffectData::target),
                VectorReadingData.UnfavorableAngle.CODEC.listOf().fieldOf("angles").forGetter(VectorReadingDisplayParticleEffectData::angles)
        ).apply(instance, VectorReadingDisplayParticleEffectData::new));

        public static final StreamCodec<ByteBuf, VectorReadingDisplayParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public VectorReadingDisplayParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(VectorReadingDisplayParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, VectorReadingDisplayParticleEffectData extraData) {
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
            var renderType = i == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.LUMITRANSPARENT;
            float alpha = i == 0 ? 0.2f : 0.9f;
            WorldParticleBuilder.create(ModParticleTypes.SMALL_PULSE)
                    .addRenderActor(particle -> particle.setParticlePosition(anchor.position().add(offset)))
                    .setScaleData(GenericParticleData.create(1.8f))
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
        for (VectorReadingData.UnfavorableAngle angle : angles) {
            float width = 0.5f + anchor.getBbWidth();
            float x = Mth.sin(angle.getAngle()) * width;
            float y = RandomHelper.randomBetween(random, -0.15f, 0.15f);
            float z = Mth.cos(angle.getAngle()) * width;
            var pointerOffset = offset.add(x, y, z);
            var pointerMotion = pointerOffset.subtract(offset).normalize().scale(-0.2f);
            Consumer<LodestoneWorldParticle> positionActor = particle -> particle.setParticlePosition(anchor.position().add(pointerOffset));
            var pointers = WorldParticleBuilder.create(ModParticleTypes.DRAGONS_DREAM_POINTER)
                    .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 0.6f, 0.9f)))
                    .addTickActor(particle -> particle.setParticleSpeed(particle.getParticleSpeed().scale(0.95f)))
                    .setBehavior(SparkParticleBehavior.sparkBehavior().setForcedDirection(pointerMotion.normalize()))
                    .setColorData(colorData.getColor())
                    .addRenderActor(positionActor)
                    .addSpawnActor(positionActor)
                    .setMotion(pointerMotion)
                    .enableForcedSpawn()
                    .setLifetime(14)
                    .enableNoClip();
            for (int i = 0; i < 4; i++) {
                int delay = 24 * (i+1);
                pointers.setLifeDelay(delay);
                for (int j = 0; j < 2; j++) {
                    var renderType = j == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.LUMITRANSPARENT;
                    float alpha = j == 0 ? 0.2f : 0.8f;
                    pointers.setTransparencyData(GenericParticleData.create(alpha, 0f).setEasing(Easing.SINE_IN_OUT).build())
                            .setRenderType(renderType)
                            .spawn(level, pos);
                }
            }
        }
    }
}