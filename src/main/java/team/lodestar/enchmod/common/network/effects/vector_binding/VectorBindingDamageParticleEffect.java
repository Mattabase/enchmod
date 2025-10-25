package team.lodestar.enchmod.common.network.effects.vector_binding;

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
import team.lodestar.enchmod.common.data.attachment.VectorBindingData;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

import java.util.List;
import java.util.Optional;

public class VectorBindingDamageParticleEffect extends WeaponParticleEffectType<WeaponParticleEffectType.WeaponParticleEffectData> {

    public VectorBindingDamageParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WeaponParticleEffectData extraData) {
        var direction = extraData.getDirection();
        Vec3 pos = positionData.getAsVector();

        for (int i = 0; i < 2; i++) {
            var renderType = i == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.TRANSPARENT;
            var velocity = direction.scale(RandomHelper.randomBetween(random, 0.05f, 0.1f));
            float alpha = i == 0 ? 0.2f : 0.7f;
            WorldParticleBuilder.create(ModParticleTypes.SMALL_PULSE)
                    .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 0.6f, 0.7f)))
                    .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                    .setTransparencyData(GenericParticleData.create(alpha).build())
                    .setBehavior(DirectionalParticleBehavior.directional(direction))
                    .setColorData(colorData.getColor())
                    .setRenderType(renderType)
                    .setMotion(velocity)
                    .enableForcedSpawn()
                    .setLifetime(6)
                    .enableNoClip()
                    .spawn(level, pos);
        }
    }
}