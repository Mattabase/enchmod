package team.lodestar.enchmod.core.handlers.aspect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.AspectProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class FrostAspectHandler {


    public static void triggerFrostAspect(LivingDamageEvent.Post event) {
        Entity entity = event.getSource().getDirectEntity();
        if (entity == null) {
            return;
        }
        LivingEntity target = event.getEntity();
        triggerFrostAspect(entity, target);
    }

    public static void triggerFrostAspect(Entity source, Entity target) {
        AspectProjectileData data = source.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA.get());
        if (data.frostAspectData == null) {
            return;
        }
        data.frostAspectData.apply(target);
    }
}