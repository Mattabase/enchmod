package team.lodestar.enchmod.common.network.effects.vector_reading;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

public class VectorReadingDamageParticleEffect extends WeaponParticleEffectType<WeaponParticleEffectType.WeaponParticleEffectData> {

    public VectorReadingDamageParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WeaponParticleEffectData extraData) {
        var direction = extraData.getDirection();
        Vec3 pos = positionData.getAsVector();
        for (int i = 0; i < 2; i++) {
            var renderType = i == 0 ? LodestoneWorldParticleRenderType.ADDITIVE : LodestoneWorldParticleRenderType.LUMITRANSPARENT;
            float alpha = i == 0 ? 0.4f : 0.9f;
            WorldParticleBuilder.create(ModParticleTypes.SMALL_PULSE)
                    .setRenderType(renderType)
                    .setBehavior(DirectionalParticleBehavior.directional(direction))
                    .setTransparencyData(GenericParticleData.create(alpha).build())
                    .setScaleData(GenericParticleData.create(0.55f).build())
                    .setColorData(colorData.getColor())
                    .setNaturalLighting()
                    .setLifetime(6)
                    .enableNoClip()
                    .spawn(level, pos.x(), pos.y(), pos.z());
        }
    }
}