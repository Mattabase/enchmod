package team.lodestar.enchmod.common.network.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.codec.*;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.network.particle.*;
import team.lodestar.lodestone.systems.particle.*;
import team.lodestar.lodestone.systems.particle.builder.*;
import team.lodestar.lodestone.systems.particle.data.*;
import team.lodestar.lodestone.systems.particle.render_types.*;
import team.lodestar.lodestone.systems.particle.world.behaviors.*;

import java.util.*;

public class RicochetBounceParticleEffect extends NetworkedParticleEffectType<RicochetBounceParticleEffect.RicochetBounceParticleEffectData> {

    public record RicochetBounceParticleEffectData(Direction direction) implements NetworkedParticleEffectExtraData {
        public static final Codec<RicochetBounceParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Direction.CODEC.fieldOf("direction").forGetter(RicochetBounceParticleEffectData::direction)
        ).apply(instance, RicochetBounceParticleEffectData::new));

        public static final StreamCodec<ByteBuf, RicochetBounceParticleEffectData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }

    public RicochetBounceParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(RicochetBounceParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, RicochetBounceParticleEffectData extraData) {
        Direction direction = extraData.direction();
        Vec3 offset = new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
        Vec3 pos = positionData.getAsVector();
        pos = pos.scale(16f);
        pos = new Vec3(Math.floor(pos.x()), Math.floor(pos.y()), Math.floor(pos.z()));
        pos = pos.scale(1/16f).add(offset.scale(0.001f));
        WorldParticleBuilder.create(ModParticleTypes.SMALL_PULSE)
                .setRenderType(LodestoneWorldParticleRenderType.ADDITIVE)
                .setColorData(colorData.getColor())
                .setLifetime(5)
                .enableNoClip()
                .enableForcedSpawn()
                .setScaleData(GenericParticleData.create(0.5f).build())
                .setTransparencyData(GenericParticleData.create(0.75f, 0.0f).setEasing(Easing.SINE_IN).build())
                .setBehavior(DirectionalParticleBehavior.directional(offset))
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}