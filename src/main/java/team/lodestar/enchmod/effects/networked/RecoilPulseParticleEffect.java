package team.lodestar.enchmod.effects.networked;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.client.ModParticleTypes;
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
import team.lodestar.lodestone.systems.particle.world.behaviors.PointyDirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.Optional;

public class RecoilPulseParticleEffect extends NetworkedParticleEffectType<RecoilPulseParticleEffect.RecoilRingParticleEffectData> {

    public record RecoilRingParticleEffectData(Vec3 velocity, float alpha, float power) implements NetworkedParticleEffectExtraData {
        public static final Codec<RecoilRingParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("velocity").forGetter(RecoilRingParticleEffectData::velocity),
                Codec.FLOAT.fieldOf("alpha").forGetter(RecoilRingParticleEffectData::alpha),
                Codec.FLOAT.fieldOf("power").forGetter(RecoilRingParticleEffectData::power)
        ).apply(instance, RecoilRingParticleEffectData::new));

        public static final StreamCodec<ByteBuf, RecoilRingParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public RecoilPulseParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(RecoilRingParticleEffectData.STREAM_CODEC);
    }

    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, RecoilRingParticleEffectData extraData) {
        Vec3 velocity = extraData.velocity();
        Vec3 direction = velocity.normalize();
        Vec3 pos = positionData.getAsVector().subtract(velocity);
        GenericParticleData scaleData = GenericParticleData.create(1.0f).build();
        GenericParticleData transparencyData = GenericParticleData.create(extraData.alpha(), 0.5f * extraData.alpha()).setEasing(Easing.QUAD_IN).build();
        WorldParticleBuilder.create(ModParticleTypes.RECOIL_PULSE)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setColorData(colorData.getColor())
                .setLifetime(5)
                .enableNoClip()
                .enableForcedSpawn()
                .setMotion(velocity)
                .setScaleData(scaleData)
                .setTransparencyData(transparencyData)
                .setBehavior(DirectionalParticleBehavior.directional(direction))
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .spawn(level, pos.x(), pos.y(), pos.z());
        if (extraData.power() >= 2) {
            var sideBuilder = WorldParticleBuilder.create(ModParticleTypes.RECOIL_PULSE_SIDE)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setColorData(colorData.getColor())
                    .setLifetime(5)
                    .enableNoClip()
                    .enableForcedSpawn()
                    .setMotion(velocity)
                    .setScaleData(scaleData)
                    .setTransparencyData(transparencyData)
                    .setLengthData(GenericParticleData.create((extraData.power() - 1.0f) * 0.5f).build());
            Vec3 backOffset = direction.multiply(-1, -1, -1);
            Vec3 ref = (Math.abs(backOffset.x) < 0.9f) ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
            Vec3 u = backOffset.cross(ref);
            Vec3 v = backOffset.cross(u);
            for (int i = 0; i < 8; i++) {
                float angle = (float) (Math.PI * 2 * i / 8);
                Vec3 sideOffset = new Vec3(
                        Math.cos(angle) * u.x + Math.sin(angle) * v.x,
                        Math.cos(angle) * u.y + Math.sin(angle) * v.y,
                        Math.cos(angle) * u.z + Math.sin(angle) * v.z
                );
                Vec3 pointOffset = backOffset.add(sideOffset.multiply(0.25f, 0.25f, 0.25f));
                Vec3 fullOffset = backOffset.multiply(0.5f, 0.5f, 0.5f).add(sideOffset.multiply(0.75f, 0.75f, 0.75f));
                Vec3 sidePos = pos.add(fullOffset);
                sideBuilder
                        .setBehavior(SparkParticleBehavior.sparkBehavior().setForcedDirection(pointOffset))
                        .spawn(level, sidePos.x(), sidePos.y(), sidePos.z());
            }
        }
    }
}