package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.client.particle.effects.MotionLineParticleEffects;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.util.Optional;

public class PullHookParticleEffect extends NetworkedParticleEffectType<PullHookParticleEffect.PullHookParticleEffectData> {

    public record PullHookParticleEffectData(int target) implements NetworkedParticleEffectExtraData {
        public static final Codec<PullHookParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("target").forGetter(PullHookParticleEffectData::target)
        ).apply(instance, PullHookParticleEffectData::new));

        public static final StreamCodec<ByteBuf, PullHookParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public PullHookParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(PullHookParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, PullHookParticleEffectData extraData) {
        if (level.getEntity(extraData.target()) instanceof LivingEntity target) {
            MotionLineParticleEffects.spawnMotionLines(target, colorData.getColor(), 2, 8, b -> b
                    .modifyScaleData(d -> d.multiplyValue(0.75f))
                    .modifyLengthData(d -> d.multiplyValue(0.75f)));
        }
    }
}