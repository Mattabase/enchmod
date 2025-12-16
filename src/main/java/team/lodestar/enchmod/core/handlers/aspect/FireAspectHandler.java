package team.lodestar.enchmod.core.handlers.aspect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.AspectProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class FireAspectHandler {

    public static void triggerFireAspect(LivingDamageEvent.Post event) {
        Entity entity = event.getSource().getDirectEntity();
        if (entity == null || entity instanceof AbstractArrow) {
            return;
        }
        LivingEntity target = event.getEntity();
        triggerFireAspect(entity, target);
    }

    public static boolean triggerFireAspect(Entity source, Entity target) {
        AspectProjectileData data = source.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA.get());
        if (data.fireAspectData == null) {
            return false;
        }
        data.fireAspectData.apply(target);
        return true;
    }
}