package team.lodestar.enchmod.effects.networked;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.codec.*;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.registry.client.*;
import team.lodestar.lodestone.systems.easing.*;
import team.lodestar.lodestone.systems.network.particle.*;
import team.lodestar.lodestone.systems.particle.*;
import team.lodestar.lodestone.systems.particle.builder.*;
import team.lodestar.lodestone.systems.particle.data.*;
import team.lodestar.lodestone.systems.particle.render_types.*;
import team.lodestar.lodestone.systems.particle.world.behaviors.*;

import java.util.*;

public class RicochetBounceParticleEffect extends NetworkedParticleEffectType<RicochetBounceParticleEffect.RecoilRingParticleEffectData> {

    public record RecoilRingParticleEffectData(Direction direction) implements NetworkedParticleEffectExtraData {
        public static final Codec<RecoilRingParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Direction.CODEC.fieldOf("direction").forGetter(RecoilRingParticleEffectData::direction)
        ).apply(instance, RecoilRingParticleEffectData::new));

        public static final StreamCodec<ByteBuf, RecoilRingParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public RicochetBounceParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(RecoilRingParticleEffectData.STREAM_CODEC);
    }

    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, RecoilRingParticleEffectData extraData) {
        Direction direction = extraData.direction();
        Vec3 offset = new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
        Vec3 pos = positionData.getAsVector();
        pos = pos.scale(16f);
        pos = new Vec3(Math.floor(pos.x()), Math.floor(pos.y()), Math.floor(pos.z()));
        pos = pos.scale(1/16f).add(offset.scale(0.001f));
        WorldParticleBuilder.create(ModParticleTypes.RICOCHET_BOUNCE)
                .setRenderType(LodestoneWorldParticleRenderType.ADDITIVE)
                .setColorData(colorData.getColor())
                .setLifetime(5)
                .enableNoClip()
                .enableForcedSpawn()
                .setScaleData(GenericParticleData.create(0.5f).build())
                .setTransparencyData(GenericParticleData.create(0.75f, 0.25f).setEasing(Easing.QUAD_IN).build())
                .setBehavior(DirectionalParticleBehavior.directional(offset))
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}