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
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.util.Optional;

public class GrowthParticleEffect extends NetworkedParticleEffectType<GrowthParticleEffect.GrowthParticleEffectData> {

    public record GrowthParticleEffectData(Vec3 direction) implements NetworkedParticleEffectExtraData {
        public static final Codec<GrowthParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("direction").forGetter(GrowthParticleEffectData::direction)
        ).apply(instance, GrowthParticleEffectData::new));

        public static final StreamCodec<ByteBuf, GrowthParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public GrowthParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(GrowthParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, GrowthParticleEffectData extraData) {
        Vec3 pos = positionData.getAsVector();
        WorldParticleBuilder.create(ModParticleTypes.GROWTH)
                .setTransparencyData(GenericParticleData.create(1.0f, 0.5f).setEasing(Easing.SINE_IN).build())
                .setBehavior(DirectionalParticleBehavior.directional(extraData.direction()))
                .setScaleData(GenericParticleData.create(0.25f).build())
                .setColorData(colorData.getColor())
                .enableForcedSpawn()
                .setLifetime(10)
                .enableNoClip()
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}