package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.projectile.AbstractArrow;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.util.*;

public class ArrowGravityHandler {

    //TODO: Put this in a GravityHandler class, the trident will need to mirror this behavior
    public static Optional<Float> modifyArrowGravity(AbstractArrow arrow) {
        if (arrow.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) {
            var data = arrow.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            return Optional.of(data.gravity.getValue());
        }
        return Optional.empty();
    }
}
