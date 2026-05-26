package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.common.data.attachment.PetrifyingGazeData;
import team.lodestar.enchmod.core.handlers.PetrifyingGazeHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.LodestoneWorldParticle;
import team.lodestar.lodestone.systems.particle.world.behaviors.BillboardParticleBehavior;

import java.awt.*;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

public class PetrifyingGazeParticleEffect extends NetworkedParticleEffectType<PetrifyingGazeParticleEffect.PetrifyingGazeParticleEffectData> {

    public record PetrifyingGazeParticleEffectData(UUID target,
                                                   UUID looker) implements NetworkedParticleEffectExtraData {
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
        var scaleData = GenericParticleData.create(0.5f).build();
        var pos = positionData.getAsVector();

        LivingEntity theLooker = null;
        LivingEntity theWitness = null;
        if (level instanceof ClientLevel clientLevel) {
            LevelEntityGetter<Entity> entities = clientLevel.getEntities();
            if (entities.get(extraData.looker()) instanceof LivingEntity looker) {
                theLooker = looker;
            }
            if (entities.get(extraData.target()) instanceof LivingEntity target) {
                theWitness = target;
            }
        }
        if (theLooker == null || theWitness == null) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        Entity camera = minecraft.cameraEntity;
        if (camera.getUUID().equals(extraData.looker())) {
            PetrifyingGazeHandler.ClientOnly.tickPetrifyingGazeSound(theLooker, theWitness);
            WorldParticleBuilder.create(ModParticleTypes.PETRIFYING_GAZE_EYE.get())
                    .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                    .setBehavior(BillboardParticleBehavior.INSTANCE)
                    .setTransparencyData(GenericParticleData.create(0.25f, 0.5f, 0.25f))
                    .setColorData(colorData.getColor())
                    .setScaleData(scaleData)
                    .setLifetime(10)
                    .enableForcedSpawn()
                    .enableNoClip()
                    .addRenderActor(particle -> {
                        if (level instanceof ClientLevel clientLevel) {
                            Entity targetEntity = clientLevel.getEntities().get(extraData.target());
                            if (targetEntity instanceof LivingEntity target) {
                                Vec3 targetPos = target.getPosition(particle.partialTicksCache).add(0, target.getHitbox().getYsize() + 0.5f, 0);
                                Vec3 lookerPos = minecraft.gameRenderer.getMainCamera().getPosition();
                                Vec3 lockPos = targetPos.add(lookerPos).scale(0.5f).add(0, -0.5f, 0);
                                particle.setParticlePosition(lockPos);
                                particle.setOldParticlePosition(lockPos);
                            }
                        }
                    })
                    .addTickActor(particle -> {
                        if (particle.getAge() == 5) {
                            if (level instanceof ClientLevel clientLevel) {
                                var entity = clientLevel.getEntities().get(extraData.target());
                                if (entity instanceof LivingEntity target) {
                                    if (target.hasData(ModAttachmentTypes.PETRIFYING_GAZE_DATA)) {
                                        PetrifyingGazeData data = target.getData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
                                        if (data.isBeingWatched()) {
                                            particle.age = 4;
                                        }
                                    }
                                }
                            }
                        }
                    })
                    .spawn(level, pos);
        } else {
            Function<Float, Consumer<LodestoneWorldParticle>> behavior = dist -> particle -> {
                float time = level.getGameTime() + particle.partialTicksCache;
                particle.pickSprite((int) (dist * 2.7f - 0.5f));
                if (level instanceof ClientLevel clientLevel) {
                    Entity entity = clientLevel.getEntities().get(extraData.looker());
                    if (entity instanceof LivingEntity looker) {
                        Vec3 direction = looker.getViewVector(particle.partialTicksCache);
                        Vec3 mainOffset = direction.scale(dist * 2.5f);
                        var ref = Math.abs(direction.x) < 0.9f ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
                        var u = direction.cross(ref);
                        var v = direction.cross(u);
                        double angle = Math.PI * 2f * time * 0.015f + (dist * 5f);
                        double cos = Math.cos(angle);
                        double sin = Math.sin(angle);
                        Vec3 sideOffset = new Vec3(
                                cos * u.x + sin * v.x,
                                cos * u.y + sin * v.y,
                                cos * u.z + sin * v.z
                        ).scale(0.2 * dist);
                        Vec3 offset = mainOffset.add(sideOffset);
                        Vec3 position = looker.getEyePosition(particle.partialTicksCache).add(offset).add(0, 0.1, 0);
                        particle.setParticlePosition(position);
                        particle.setOldParticlePosition(position);
                    }
                }
            };
            for (float dist = 0f; dist < 1f; dist += 0.125f) {
                var offset = behavior.apply(dist + 0.2f);
                WorldParticleBuilder.create(ModParticleTypes.PETRIFYING_GAZE_SIGHT)
                        .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                        .setBehavior(BillboardParticleBehavior.INSTANCE)
                        .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.FIRST_INDEX)
                        .setTransparencyData(GenericParticleData.create(1f))
                        .setColorData(ColorParticleData.create(ColorHelper.colorLerp(Easing.LINEAR, dist, new Color(57, 45, 99), new Color(79, 40, 197))))
                        .setScaleData(GenericParticleData.create(0f, 0.25f, 0f))
                        .setLifetime(10)
                        .enableForcedSpawn()
                        .enableNoClip()
                        .addRenderActor(offset)
                        .addTickActor(particle -> {
                            if (particle.getAge() == 5) {
                                if (level instanceof ClientLevel clientLevel) {
                                    Entity entity = clientLevel.getEntities().get(extraData.target());
                                    if (entity instanceof LivingEntity target) {
                                        if (target.hasData(ModAttachmentTypes.PETRIFYING_GAZE_DATA)) {
                                            PetrifyingGazeData data = target.getData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
                                            if (data.isBeingWatched()) {
                                                particle.age = 4;
                                            }
                                        }
                                    }
                                }
                            }
                        })
                        .spawn(level, theLooker.position());
            }
        }
    }
}