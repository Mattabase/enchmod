package team.lodestar.enchmod.core.handlers.aspect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.attachment.ArrowProjectileData;
import team.lodestar.enchmod.common.data.attachment.AspectProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class FireAspectHandler {

    public static float getBurnDuration(Entity source) {
        AspectProjectileData data = source.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA.get());
        return data.igniteDuration.getValue();
    }

    public static void triggerFireAspect(LivingDamageEvent.Post event) {
        Entity entity = event.getSource().getDirectEntity();
        if (entity == null || entity instanceof AbstractArrow) {
            return;
        }
        float duration = getBurnDuration(entity);
        if (duration > 0) {
            var target = event.getEntity();
            target.igniteForSeconds(duration);
        }
    }
}