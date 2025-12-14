package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.HeadStomperData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class HeadStomperHandler {
    public static void handleHeadStomper(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!entity.hasData(ModAttachmentTypes.HEADSTOMPER_DATA)) return;
        HeadStomperData data = entity.getData(ModAttachmentTypes.HEADSTOMPER_DATA);
        boolean remove = data.updateSquish();
        if (remove) {
            entity.removeData(ModAttachmentTypes.HEADSTOMPER_DATA);
        }
        else {
            entity.setData(ModAttachmentTypes.HEADSTOMPER_DATA, data);
        }
    }
}
