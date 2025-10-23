package team.lodestar.enchmod.common.network.effects.marathon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.client.particle.effects.WeaponParticleEffects;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType.WeaponParticleEffectData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.Optional;

public class MarathonPuntParticleEffect extends NetworkedParticleEffectType<MarathonPuntParticleEffect.MarathonPuntParticleEffectData> {

    public record MarathonPuntParticleEffectData(int target, int delay) implements NetworkedParticleEffectExtraData {
        public static final Codec<MarathonPuntParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("target").forGetter(MarathonPuntParticleEffectData::target),
                Codec.INT.fieldOf("delay").forGetter(MarathonPuntParticleEffectData::delay)
        ).apply(instance, MarathonPuntParticleEffectData::new));

        public static final StreamCodec<ByteBuf, MarathonPuntParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public MarathonPuntParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(MarathonPuntParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, MarathonPuntParticleEffectData extraData) {
        if (level.getEntity(extraData.target()) instanceof LivingEntity target) {
            int delay = extraData.delay;
            var pos = positionData.getAsVector();
            var transparencyData = GenericParticleData.create(1f, 0.4f).setEasing(Easing.QUAD_IN).build();
            WorldParticleBuilder.create(ModParticleTypes.MARATHON_PUNT.get())
                    .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                    .setSpinData(SpinParticleData.create(0.5f, 0f))
                    .setScaleData(GenericParticleData.create(2f, 0f))
                    .setTransparencyData(transparencyData)
                    .setColorData(colorData.getColor())
                    .setLifeDelay(delay)
                    .enableForcedSpawn()
                    .setLifetime(8)
                    .enableNoClip()
                    .spawn(level, pos.x(), pos.y(), pos.z());

            var builder = WorldParticleBuilder.create(ModParticleTypes.MOTION_LINES.get())
                    .setBehavior(SparkParticleBehavior.sparkBehavior())
                    .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                    .setScaleData(GenericParticleData.create(0.75f, 0f))
                    .setLengthData(GenericParticleData.create(1.25f))
                    .setTransparencyData(transparencyData)
                    .setColorData(colorData.getColor())
                    .enableForcedSpawn()
                    .setLifetime(10)
                    .enableNoClip();
            for (int i = 0; i < 40; i++) {
                builder.setLifeDelay(delay + i)
                        .clearSpawnActors()
                        .addSpawnActor(p -> {
                            float offsetScale = 0.4f;
                            Vec3 offset = new Vec3(
                                    RandomHelper.randomBetween(random, -offsetScale, offsetScale),
                                    RandomHelper.randomBetween(random, -offsetScale, offsetScale),
                                    RandomHelper.randomBetween(random, -offsetScale, offsetScale)
                            );
                            var position = target.position().add(0, target.getBbHeight() / 2, 0).add(offset);
                            p.setParticlePosition(position);
                            p.setParticleSpeed(target.getDeltaMovement().scale(0.2f));
                        })
                        .spawn(level, pos);
            }
        }
    }
}