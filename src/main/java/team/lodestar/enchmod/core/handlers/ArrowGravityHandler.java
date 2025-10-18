package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.projectile.AbstractArrow;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.util.*;

public class ArrowGravityHandler {

    public static Optional<Float> modifyArrowGravity(AbstractArrow arrow) {
        if (arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            return Optional.of(data.gravity.getValue());
        }
        return Optional.empty();
    }
}
