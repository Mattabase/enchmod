package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.*;
import net.minecraft.util.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.entity.*;
import team.lodestar.lodestone.helpers.*;
import team.lodestar.lodestone.registry.client.*;
import team.lodestar.lodestone.systems.easing.*;
import team.lodestar.lodestone.systems.rendering.*;
import team.lodestar.lodestone.systems.rendering.rendeertype.*;
import team.lodestar.lodestone.systems.rendering.trail.*;

import java.awt.*;

public class RupturingSoulRenderer extends EntityRenderer<RupturingSoul> {

    public RupturingSoulRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(RupturingSoul entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(RupturingSoul entity) {
        return null;
    }
}