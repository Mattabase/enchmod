package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

import java.util.Optional;

public class FancyExplosionParticleEffect extends NetworkedParticleEffectType<FancyExplosionParticleEffect.FancyExplosionParticleEffectData> {

    public record FancyExplosionParticleEffectData(float radius) implements NetworkedParticleEffectExtraData {
        public static final Codec<FancyExplosionParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("radius").forGetter(FancyExplosionParticleEffectData::radius)
        ).apply(instance, FancyExplosionParticleEffectData::new));

        public static final StreamCodec<ByteBuf, FancyExplosionParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }
    public FancyExplosionParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(FancyExplosionParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, FancyExplosionParticleEffectData extraData) {
        float radius = extraData.radius;
        var cameraPosition = Minecraft.getInstance().cameraEntity.position();
        var pos = positionData.getAsVector();
        int density = Mth.floor(radius*1.5f);
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < density; j++) {
                double x = pos.x + (random.nextDouble() - random.nextDouble()) * radius;
                double y = pos.y + (random.nextDouble() - random.nextDouble()) * radius;
                double z = pos.z + (random.nextDouble() - random.nextDouble()) * radius;
                float difference = (float) cameraPosition.subtract(x, y, z).length();
                var particle = random.nextBoolean() ? ModParticleTypes.METEOR_EXPLOSION : ModParticleTypes.METEOR_SPARK;
                int lifetime = RandomHelper.randomBetween(random, 6, 10);
                float alpha = 1 * Math.min(difference, 6f) / 6f;
                float scale = 1 - (i / 16f);
                WorldParticleBuilder.create(particle)
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setSpinData(SpinParticleData.create(0).setSpinOffset(random.nextInt(4)*1.57f))
                        .setTransparencyData(GenericParticleData.create(alpha, 0.9f * alpha).setEasing(Easing.SINE_IN).build())
                        .setScaleData(GenericParticleData.create(2f * scale).build())
                        .setColorData(colorData.getColor())
                        .setLifeDelay(i)
                        .setLifetime(lifetime)
                        .enableForcedSpawn()
                        .enableNoClip()
                        .spawn(level, x, y, z);
            }
        }
    }
}