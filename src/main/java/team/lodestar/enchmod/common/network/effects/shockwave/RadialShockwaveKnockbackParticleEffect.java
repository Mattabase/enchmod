package team.lodestar.enchmod.common.network.effects.shockwave;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.enchmod.client.particle.effects.WeaponParticleEffects;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType.WeaponParticleEffectData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

public class RadialShockwaveKnockbackParticleEffect extends ShockwaveKnockbackParticleEffect {

    public RadialShockwaveKnockbackParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, WeaponParticleEffectData extraData) {
        for (int i = 0; i < 8; i++) {
            float angle = i/8f * 6.28f;
            float sin = Mth.sin(angle);
            float cos = Mth.cos(angle);
            Vec3 direction = new Vec3(sin, 0.25f, cos);
            ShockwaveKnockbackParticleEffect.spawnShockwaveGust(level, random, positionData, colorData, direction);
        }
    }
}