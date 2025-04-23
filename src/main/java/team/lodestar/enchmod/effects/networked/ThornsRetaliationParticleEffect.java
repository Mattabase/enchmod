package team.lodestar.enchmod.effects.networked;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.effects.client.WeaponParticleEffects;
import team.lodestar.enchmod.registry.client.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.world.behaviors.SparkParticleBehavior;

public class ThornsRetaliationParticleEffect extends WeaponParticleEffectType {

    public ThornsRetaliationParticleEffect(String id) {
        super(id);
    }

    public static NetworkedParticleEffectExtraData createData(Vec3 direction, boolean mirror, float angle, int thornCount) {
        NetworkedParticleEffectExtraData data = WeaponParticleEffectType.createData(direction, mirror, angle);
        CompoundTag compoundTag = data.compoundTag;
        compoundTag.putInt("thornCount", thornCount);
        return data;
    }

    @Override
    public void spawnParticles(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, NetworkedParticleEffectColorData colorData, NetworkedParticleEffectExtraData nbtData, Vec3 direction, float angle, boolean mirror, float spinOffset) {
        float thornsCount = nbtData.compoundTag.getInt("thornCount");
        float yRot = ((float) (Mth.atan2(direction.x, direction.z) * (double) (180F / (float) Math.PI)));
        float yaw = (float) Math.toRadians(yRot);
        Vec3 left = new Vec3(-Math.cos(yaw), 0, Math.sin(yaw));
        for (int i = 0; i < thornsCount; i++) {
            Vec3 thornDirection = direction;
            if (thornsCount > 1) {
                float thornAngle = i / thornsCount * 0.8f - 0.4f;
                thornDirection = direction
                        .add(left.scale(Math.sin(thornAngle)))
                        .normalize();
            }
            var slash = WeaponParticleEffects.spawnSlashParticle(level, positionData.getAsVector(), ModParticleTypes.THORNS_THORN, colorData);
            slash.getBuilder()
                    .setSpinData(SpinParticleData.create(0).setSpinOffset(spinOffset+1.57f).build())
                    .setScaleData(GenericParticleData.create(RandomHelper.randomBetween(random, 0.2f, 0.4f)).build())
                    .setMotion(thornDirection.scale(RandomHelper.randomBetween(random, 0.2f, 0.3f)))
                    .setBehavior(SparkParticleBehavior.sparkBehavior());
            slash.spawnParticles();
        }

    }
}