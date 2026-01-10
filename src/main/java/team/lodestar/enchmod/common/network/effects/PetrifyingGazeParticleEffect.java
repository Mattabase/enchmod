package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.common.data.attachment.PetrifyingGazeData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.BillboardParticleBehavior;

import java.awt.*;
import java.util.Optional;
import java.util.UUID;

public class PetrifyingGazeParticleEffect extends NetworkedParticleEffectType<PetrifyingGazeParticleEffect.PetrifyingGazeParticleEffectData> {

    public record PetrifyingGazeParticleEffectData(UUID target, UUID looker) implements NetworkedParticleEffectExtraData {
        public static final Codec<PetrifyingGazeParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("target").forGetter(PetrifyingGazeParticleEffectData::target),
                UUIDUtil.CODEC.fieldOf("looker").forGetter(PetrifyingGazeParticleEffectData::looker)
        ).apply(instance, PetrifyingGazeParticleEffectData::new));

        public static final StreamCodec<ByteBuf, PetrifyingGazeParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }
    
    public PetrifyingGazeParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(PetrifyingGazeParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, PetrifyingGazeParticleEffectData extraData) {
        var transparencyData = GenericParticleData.create(0.75f).setEasing(Easing.QUAD_IN).build();
        var scaleData = GenericParticleData.create(0.5f).build();
        var pos = positionData.getAsVector();

        WorldParticleBuilder.create(ModParticleTypes.PETRIFYING_GAZE.get())
                .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                .setBehavior(BillboardParticleBehavior.INSTANCE)
                .setTransparencyData(transparencyData)
                .setColorData(colorData.getColor())
                .setScaleData(scaleData)
                .setLifetime(10)
                .enableForcedSpawn()
                .enableNoClip()
                .addRenderActor((particle) -> {
                    if (level instanceof ClientLevel clientLevel) {
                        Entity targetEntity = clientLevel.getEntities().get(extraData.target());
                        if (targetEntity instanceof LivingEntity target) {
                            Vec3 lockPos = target.getHitbox().getBottomCenter().add(0, target.getHitbox().getYsize() + 0.5f, 0);
                            particle.setPos(lockPos.x(), lockPos.y(), lockPos.z());
                        }
                    }
                })
                .addTickActor((particle) -> {
                    if (level instanceof ClientLevel clientLevel) {
                        Entity entity = clientLevel.getEntities().get(extraData.target());
                        if (entity instanceof LivingEntity target) {
                            if (target.hasData(ModAttachmentTypes.PETRIFYING_GAZE_DATA)) {
                                PetrifyingGazeData data = target.getData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
                                if (data.isWatched()) {
                                    particle.age = 4;
                                }
                            }
                        }
                    }
                })
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}