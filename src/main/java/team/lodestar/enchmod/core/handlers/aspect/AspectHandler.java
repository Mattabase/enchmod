package team.lodestar.enchmod.core.handlers.aspect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.EnchantedAspectData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class AspectHandler {

    public static void triggerAspects(LivingDamageEvent.Post event, ServerLevel level) {
        Entity entity = event.getSource().getDirectEntity();
        if (entity == null) {
            return;
        }
        LivingEntity target = event.getEntity();
        tryTriggerAspects(entity, target);
    }

    public static void tryTriggerAspects(Entity source, Entity target) {
        EnchantedAspectData data = source.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA.get());
        if (data.canNaturallyTrigger) {
            data.apply(target);
        }
    }

    public static boolean cancelRegularArrowBurn(AbstractArrow source) {
        EnchantedAspectData data = source.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA.get());
        return data.fireAspectData != null;
    }
}