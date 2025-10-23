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
import team.lodestar.enchmod.client.particle.effects.WeaponParticleEffects;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.util.Optional;

public class WhirlwindParticleEffect extends WeaponParticleEffectType<WhirlwindParticleEffect.WhirlwindParticleEffectData> {
    public static class WhirlwindParticleEffectData extends WeaponParticleEffectData {
        public static final Codec<WhirlwindParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("direction").forGetter(WeaponParticleEffectData::getDirection),
                Codec.BOOL.fieldOf("mirror").forGetter(WeaponParticleEffectData::isMirrored),
                Codec.FLOAT.fieldOf("slashRotation").forGetter(WeaponParticleEffectData::getSlashRotation),
                Codec.FLOAT.fieldOf("radius").forGetter(data -> data.power),
                Codec.INT.fieldOf("entity").forGetter(data -> data.entity)
        ).apply(instance, WhirlwindParticleEffectData::new));

        public static final StreamCodec<ByteBuf, WhirlwindParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

        public static final WhirlwindParticleEffectData DEFAULT = new WhirlwindParticleEffectData(Vec3.ZERO, false, 0, 0, -1);

        public final float power;
        public final int entity;

        public WhirlwindParticleEffectData(Vec3 direction, boolean isMirrored, float slashRotation, float power, int entity) {
            super(direction, isMirrored, slashRotation);
            this.power = power;
            this.entity = entity;
        }

        public WhirlwindParticleEffectData withPower(float power) {
            return new WhirlwindParticleEffectData(getDirection(), isMirrored(), getSlashRotation(), power, this.entity);
        }

        public WhirlwindParticleEffectData withEntity(int entity) {
            return new WhirlwindParticleEffectData(getDirection(), isMirrored(), getSlashRotation(), this.power, entity);
        }

        @Override
        public WeaponParticleEffectData modify(Vec3 direction, boolean isMirrored, float slashRotation) {
            return new WhirlwindParticleEffectData(direction, isMirrored, slashRotation, power, entity);
        }
    }

    public WhirlwindParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<? extends NetworkedParticleEffectExtraData> getDefaultExtraData() {
        return Optional.of(WhirlwindParticleEffectData.DEFAULT);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(WhirlwindParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WhirlwindParticleEffectData extraData) {
        var direction = extraData.getDirection();
        boolean flip = !(direction.y > 0);
        var right = direction.cross(new Vec3(0, 1, 0)).normalize();
        var particleDirection = right.cross(direction).normalize();
        var position = positionData.getAsVector();
        var slash = WeaponParticleEffects.spawnSlashParticle(level, position, ModParticleTypes.WHIRLWIND, colorData);
        slash.getBuilder()
                .setScaleData(GenericParticleData.create(1.5f + ((extraData.power - 1f) * 0.35f)).build())
                .setSpinData(SpinParticleData.create(0).setSpinOffset(flip ? 3.14f : 0))
                .setBehavior(DirectionalParticleBehavior.directional(particleDirection))
                .setLifetime(8);
        if (extraData.entity != -1) {
            var anchor = level.getEntity(extraData.entity);
            if (anchor != null) {
                var offset = anchor.position().subtract(position); //When using forward strike, maintain the offset as it was when the particle spawned
                slash.getBuilder().addRenderActor(particle -> particle.setParticlePosition(anchor.position().add(offset).add(0, 1.25, 0)));
            }
        }
        slash.spawnParticles();
    }
}