package team.lodestar.enchmod.core.handlers.aspect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.AspectProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class FluxAspectHandler {

    public static void triggerFluxAspect(LivingDamageEvent.Post event) {
        Entity entity = event.getSource().getDirectEntity();
        if (entity == null) {
            return;
        }
        LivingEntity target = event.getEntity();
        triggerFluxAspect(entity, target);
    }

    public static void triggerFluxAspect(Entity source, Entity target) {
        AspectProjectileData data = source.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA.get());
        if (data.fluxAspectData == null) {
            return;
        }
        data.fluxAspectData.apply(target);
    }
}