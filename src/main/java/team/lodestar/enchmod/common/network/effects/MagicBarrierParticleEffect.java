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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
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

//Todo @uraneptus maybe move to client particle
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

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource randomSource, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, MagicBarrierParticleEffectData extraData) {
        var pos = positionData.getAsVector();
        var scaleData = GenericParticleData.create(0.2f).build();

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
                Function<Boolean, Consumer<LodestoneWorldParticle>> behavior = opposite -> particle -> {
                    float time = level.getGameTime() + particle.partialTicksCache;
                    float angle = time / 20F;
                    var playerPos = camera.getPosition(particle.partialTicksCache);

                    var calculatedAngle = opposite ? angle + Math.PI : angle;
                    var distance = 0.8;
                    double x = (Math.cos(calculatedAngle) * distance) + playerPos.x;
                    double z = (Math.sin(calculatedAngle) * distance) + playerPos.z;
                    double y = (Math.sin(calculatedAngle * 1.2) * 0.25) + playerPos.y + 1.2;
                    Vec3 particlePos = new Vec3(x, y, z);

                    particle.setParticlePosition(particlePos);
                    particle.setOldParticlePosition(particlePos);
                    particle.remove();
                };

                WorldParticleBuilder.create(ModParticleTypes.MAGIC_BARRIER.get())
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setBehavior(BillboardParticleBehavior.INSTANCE)
                        .setColorData(colorData.getColor())
                        .setScaleData(scaleData)
                        .setLifetime(1)
                        .enableForcedSpawn()
                        .enableNoClip()
                        .addRenderActor(behavior.apply(false))
                        .spawn(level, pos);

                WorldParticleBuilder.create(ModParticleTypes.MAGIC_BARRIER.get())
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setBehavior(BillboardParticleBehavior.INSTANCE)
                        .setColorData(colorData.getColor())
                        .setScaleData(scaleData)
                        .setLifetime(1)
                        .enableForcedSpawn()
                        .enableNoClip()
                        .addRenderActor(behavior.apply(true))
                        .spawn(level, pos);
            }
        }
    }

}
