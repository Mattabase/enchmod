package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.SuplexData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.util.UUID;

public class SuplexHandler {

    public static void applySuplex(ServerLevel level, LivingEntity attacker, LivingEntity target, float force, int duration) {
        var movement = attacker.getDeltaMovement();
        if (attacker instanceof ServerPlayer player) {
            movement = player.getKnownMovement();
        }
        float horizontal = (float) Math.sqrt(movement.x * movement.x + movement.z * movement.z) + attacker.getSpeed();
        float vertical = (float) Math.sqrt(movement.y * movement.y);
        float speed = horizontal * 0.6f + vertical * 0.4f;
        var direction = attacker.getLookAngle();
        if (vertical > 0.1f) {
            float change = movement.y > 0 ? 0.5f : -0.5f;
            direction = direction.add(0, change, 0).normalize();
        }
        float suplexStrength = force * speed;
        if (target.isBaby()) {
            suplexStrength *= 3;
        }
        SuplexData data = new SuplexData(suplexStrength, duration, direction, attacker.getUUID());
        target.setData(ModAttachmentTypes.SUPLEX_DATA, data);
    }

    public static void handleSuplex(LivingEntity entity) {
        if (!entity.hasData(ModAttachmentTypes.SUPLEX_DATA)) return;

        var data = entity.getData(ModAttachmentTypes.SUPLEX_DATA);
        var level = entity.level();
        var uuid = data.getAttacker();
        var attacker = level instanceof ServerLevel serverLevel ? serverLevel.getEntity(uuid) : level.getPlayerByUUID(uuid);
        if (attacker != null && attacker.isAlive()) {
            data.interpolateDirection(attacker.getLookAngle());
        }

        var suplexVelocity = data.getVelocity();
        var entityVelocity = entity.getDeltaMovement();
        double scale = Math.max(suplexVelocity.length(), entityVelocity.length());
        entityVelocity = entityVelocity.add(suplexVelocity);
        entityVelocity = entityVelocity.normalize().scale(scale);
        entity.setDeltaMovement(entityVelocity);

        if (data.decrementDuration()) {
            entity.removeData(ModAttachmentTypes.SUPLEX_DATA);
        }
    }
}