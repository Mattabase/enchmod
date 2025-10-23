package team.lodestar.enchmod.core.handlers;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.SomersaultData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class SomersaultHandler {
    public static void doSomersaultFlip(Entity entity, float force) {
        Vec3 vel = entity.getDeltaMovement();
        float yaw = (float) Math.toRadians(-entity.getYRot());
        vel = new Vec3(vel.x() - (Mth.sin(yaw) * force * 0.3), force, vel.z() - (Mth.cos(yaw) * force * 0.3));
        entity.setDeltaMovement(vel);
        entity.hurtMarked = true;
        entity.setData(ModAttachmentTypes.SOMERSAULT_DATA, new SomersaultData(0));
    }

    public static void handleSomersault(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!entity.hasData(ModAttachmentTypes.SOMERSAULT_DATA)) return;
        if (entity.onGround()) {
            entity.removeData(ModAttachmentTypes.SOMERSAULT_DATA);
            return;
        }
        SomersaultData data = entity.getData(ModAttachmentTypes.SOMERSAULT_DATA);
        data.incrementAirtime();
        entity.setData(ModAttachmentTypes.SOMERSAULT_DATA, data);
    }
}
