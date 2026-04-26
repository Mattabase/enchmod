package team.lodestar.enchmod.common.network.effects;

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
import team.lodestar.enchmod.client.particle.effects.WeaponParticleEffects;
import team.lodestar.enchmod.registry.ModParticleTypes;

import team.lodestar.lodestone.modules.core.easing.*;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType.WeaponParticleEffectData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.Optional;

public class ThornsRetaliationParticleEffect extends WeaponParticleEffectType<ThornsRetaliationParticleEffect.ThornsRetaliationEffectData> {

    public static class ThornsRetaliationEffectData extends WeaponParticleEffectData {
        public static final Codec<ThornsRetaliationEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("direction").forGetter(WeaponParticleEffectData::getDirection),
                Codec.BOOL.fieldOf("mirror").forGetter(WeaponParticleEffectData::isMirrored),
                Codec.FLOAT.fieldOf("slashRotation").forGetter(WeaponParticleEffectData::getSlashRotation),
                Codec.INT.fieldOf("thornCount").forGetter(data -> data.thornCount)
        ).apply(instance, ThornsRetaliationEffectData::new));

        public static final StreamCodec<ByteBuf, ThornsRetaliationEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

        public static final ThornsRetaliationEffectData DEFAULT = new ThornsRetaliationEffectData(Vec3.ZERO, false, 0, 0);

        public final int thornCount;

        public ThornsRetaliationEffectData(Vec3 direction, boolean isMirrored, float slashRotation, int thornCount) {
            super(direction, isMirrored, slashRotation);
            this.thornCount = thornCount;
        }

        public ThornsRetaliationEffectData withThornCount(int thornCount) {
            return new ThornsRetaliationEffectData(getDirection(), isMirrored(), getSlashRotation(), thornCount);
        }

        @Override
        public WeaponParticleEffectData modify(Vec3 direction, boolean isMirrored, float slashRotation) {
            return new ThornsRetaliationEffectData(direction, isMirrored, slashRotation, thornCount);
        }
    }

    public ThornsRetaliationParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<? extends NetworkedParticleEffectExtraData> getDefaultExtraData() {
        return Optional.of(ThornsRetaliationEffectData.DEFAULT);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(ThornsRetaliationEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, ThornsRetaliationEffectData extraData) {
        var direction = extraData.getDirection();
        float thornsCount = extraData.thornCount;
        float yRot = ((float) (Mth.atan2(direction.x, direction.z) * (double) (180F / (float) Math.PI)));
        float yaw = (float) Math.toRadians(yRot);
        Vec3 left = new Vec3(-Math.cos(yaw), 0, Math.sin(yaw));
        for (int i = 0; i < thornsCount; i++) {
            Vec3 thornDirection = direction;
            if (thornsCount > 1) {
                float thornAngle = i / thornsCount * 0.8f - 0.4f;
                thornDirection = direction
                        .add(left.scale(Math.sin(thornAngle)))
                        .normalize();
            }
            var slash = WeaponParticleEffects.spawnSlashParticle(level, positionData.getAsVector(), ModParticleTypes.THORNS, colorData);
            slash.getBuilder()
                    .setSpinData(SpinParticleData.create(0).build())
                    .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.4f, 0.5f)).build())
                    .setMotion(thornDirection.scale(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.2f, 0.3f)))
                    .setBehavior(SparkParticleBehavior.sparkBehavior());
            slash.spawnParticles();
        }
    }
}