package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;
import team.lodestar.lodestone.systems.particle.world.behaviors.BillboardParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

public class MagicBarrierParticleEffect extends NetworkedParticleEffectType<MagicBarrierParticleEffect.MagicBarrierParticleEffectData> {

    public record MagicBarrierParticleEffectData(UUID owner) implements NetworkedParticleEffectExtraData {
        public static final Codec<MagicBarrierParticleEffect.MagicBarrierParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("owner").forGetter(MagicBarrierParticleEffect.MagicBarrierParticleEffectData::owner)
        ).apply(instance, MagicBarrierParticleEffect.MagicBarrierParticleEffectData::new));

        public static final StreamCodec<ByteBuf, MagicBarrierParticleEffect.MagicBarrierParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public MagicBarrierParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(MagicBarrierParticleEffect.MagicBarrierParticleEffectData.STREAM_CODEC);
    }

    @Override
    public void act(Level level, RandomSource randomSource, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, MagicBarrierParticleEffectData extraData) {
        var pos = positionData.getAsVector();
        var scaleData = GenericParticleData.create(0.3f).build();


        LivingEntity owner = null;
        if (level instanceof ClientLevel clientLevel) {
            Entity entity = clientLevel.getEntities().get(extraData.owner());
            if (entity instanceof LivingEntity looker) {
                owner = looker;
            }
        }


        Minecraft mc = Minecraft.getInstance();

        if (owner != null) {
            Entity camera = mc.cameraEntity;
            if (camera != null && camera.getUUID().equals(extraData.owner)) {
                if (mc.options.getCameraType().isFirstPerson()) return;

                long gameTime = level.getGameTime();
                float angle = gameTime / 20F;
                double x = Math.cos(angle) + pos.x;
                double z = Math.sin(angle) + pos.z;
                Vec3 particlePos = new Vec3(x, pos.y, z);

                double x2 = Math.cos(angle + Math.PI) + pos.x;
                double z2 = Math.sin(angle + Math.PI) + pos.z;
                Vec3 particlePos2 = new Vec3(x2, pos.y, z2);

                Vec3 particleDirection = pos.subtract(particlePos).normalize();

                Function<Vec3, Consumer<LodestoneWorldParticle>> behavior = pp -> particle -> {
                    particle.setParticlePosition(pp);
                    particle.setOldParticlePosition(pp);
                    particle.remove();
                };


                WorldParticleBuilder.create(ModParticleTypes.MAGIC_BARRIER.get())
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setBehavior(DirectionalParticleBehavior.directional(particleDirection))
                        .setColorData(colorData.getColor())
                        .setScaleData(scaleData)
                        .setLifetime(1)
                        .enableForcedSpawn()
                        .enableNoClip()
                        .addRenderActor(behavior.apply(particlePos))
                        .spawn(level, pos);

                WorldParticleBuilder.create(ModParticleTypes.MAGIC_BARRIER.get())
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setBehavior(DirectionalParticleBehavior.directional(particleDirection))
                        .setColorData(colorData.getColor())
                        .setScaleData(scaleData)
                        .setLifetime(1)
                        .enableForcedSpawn()
                        .enableNoClip()
                        .addRenderActor(behavior.apply(particlePos2))
                        .spawn(level, pos);

            }
        }
    }

}
