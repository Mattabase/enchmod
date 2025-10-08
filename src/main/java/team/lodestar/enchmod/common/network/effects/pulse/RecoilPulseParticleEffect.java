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

import java.util.Optional;

public class RecoilPulseParticleEffect extends NetworkedParticleEffectType<RecoilPulseParticleEffect.RecoilPulseParticleEffectData> {

    public record RecoilPulseParticleEffectData(Vec3 velocity, float alpha, float recoilStrength) implements NetworkedParticleEffectExtraData {
        public static final Codec<RecoilPulseParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("velocity").forGetter(RecoilPulseParticleEffectData::velocity),
                Codec.FLOAT.fieldOf("alpha").forGetter(RecoilPulseParticleEffectData::alpha),
                Codec.FLOAT.fieldOf("recoilStrength").forGetter(RecoilPulseParticleEffectData::recoilStrength)
        ).apply(instance, RecoilPulseParticleEffectData::new));

        public static final StreamCodec<ByteBuf, RecoilPulseParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public RecoilPulseParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(RecoilPulseParticleEffectData.STREAM_CODEC);
    }

    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, RecoilPulseParticleEffectData extraData) {
        var velocity = extraData.velocity();
        var direction = velocity.normalize();
        var pos = positionData.getAsVector().subtract(velocity);
        var scaleData = GenericParticleData.create(1.0f).build();
        var transparencyData = GenericParticleData.create(extraData.alpha(), 0.5f * extraData.alpha()).setEasing(Easing.QUAD_IN).build();
        PulseParticleEffect.spawnPulse(level, positionData, colorData, scaleData, transparencyData, extraData.velocity(), 5);

        if (extraData.recoilStrength() >= 2) {
            var sideBuilder = WorldParticleBuilder.create(ModParticleTypes.RECOIL_PULSE_SIDE)
                    .setLengthData(GenericParticleData.create((extraData.recoilStrength() - 1.0f) * 0.5f).build())
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setTransparencyData(transparencyData)
                    .setColorData(colorData.getColor())
                    .setScaleData(scaleData)
                    .enableForcedSpawn()
                    .setMotion(velocity)
                    .setLifetime(5)
                    .enableNoClip();
            var backOffset = direction.scale(-1);
            var ref = Math.abs(backOffset.x) < 0.9f ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
            var u = backOffset.cross(ref);
            var v = backOffset.cross(u);
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * 2 * i / 8;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                Vec3 sideOffset = new Vec3(
                        cos * u.x + sin * v.x,
                        cos * u.y + sin * v.y,
                        cos * u.z + sin * v.z
                );
                var pointOffset = backOffset.add(sideOffset.scale(0.25f));
                var fullOffset = backOffset.scale(0.5f).add(sideOffset.scale(0.75f));
                var sidePos = pos.add(fullOffset);
                sideBuilder
                        .setBehavior(SparkParticleBehavior.sparkBehavior().setForcedDirection(pointOffset))
                        .spawn(level, sidePos.x(), sidePos.y(), sidePos.z());
            }
        }
    }
}