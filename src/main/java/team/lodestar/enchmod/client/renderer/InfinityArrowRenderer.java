package team.lodestar.enchmod.client.renderer;

import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.*;
import net.minecraft.world.entity.projectile.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.entity.*;

public class InfinityArrowRenderer extends ArrowRenderer<InfinityArrow> {
    public static final ResourceLocation INFINITY_ARROW_LOCATION = EnchMod.path("textures/entity/projectiles/infinity_arrow.png");

    public InfinityArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public ResourceLocation getTextureLocation(InfinityArrow entity) {
        return INFINITY_ARROW_LOCATION;
    }
}