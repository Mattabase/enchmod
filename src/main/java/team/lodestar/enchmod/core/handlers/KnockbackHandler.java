package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public class KnockbackHandler {

    /**
     * Applies knockback to a given target.
     * Knockback strength is proportional to knockback enchantments and knockback resistance of the target
     * @param attacker The knockback inflicter
     * @param target The target affected
     * @param source The damage source responsible for the knockback
     * @param force How much knockback force should we apply
     * @param lookAngleDelta How strongly should the knockback direction bend towards the player's look angle
     * @return Three-Dimensional knockback vector
     */
    public static Vec3 getAppliedKnockback(LivingEntity attacker, LivingEntity target, DamageSource source, float force, float lookAngleDelta) {
        return getAppliedKnockback(attacker, target, source, force, lookAngleDelta, false);
    }

    /**
     * Applies knockback to a given target.
     * Knockback strength is proportional to knockback enchantments and knockback resistance of the target
     * @param attacker The knockback inflicter
     * @param target The target affected
     * @param source The damage source responsible for the knockback
     * @param force How much knockback force should we apply
     * @param lookAngleDelta How strongly should the knockback direction bend towards the player's look angle
     * @param ignoreResistance Should knockback resistance be ignored?
     * @return Three-Dimensional knockback vector
     */
    public static Vec3 getAppliedKnockback(LivingEntity attacker, LivingEntity target, DamageSource source,
                                           float force, float lookAngleDelta, boolean ignoreResistance) {
        Vec3 direction = target.position().subtract(attacker.position()).normalize();
        double appliedForce = force
                * (ignoreResistance ? 1 : 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE))
                * (0.6f + attacker.getKnockback(target, source) * 0.4f);
        var lookAngle = attacker.getLookAngle();
        return direction.lerp(new Vec3(lookAngle.x, 0, lookAngle.z), lookAngleDelta).scale(appliedForce);
    }

    public static Predicate<LivingEntity> knockbackPredicate(LivingEntity attacker) {
        return entity -> {
            if (entity.isSpectator()) {
                return false;
            }
            if (entity == attacker) {
                return false;
            }
            if (attacker.isAlliedTo(entity)) {
                return false;
            }
            if (entity instanceof TamableAnimal tamableanimal && tamableanimal.isTame() && attacker.getUUID().equals(tamableanimal.getOwnerUUID())) {
                return false;
            }
            if (entity instanceof ArmorStand armorstand && armorstand.isMarker()) {
                return false;
            }
            return attacker.distanceTo(entity) <= 3.5;
        };
    }
}
