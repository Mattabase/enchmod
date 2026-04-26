package team.lodestar.enchmod.client;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.enchmod.registry.client.ModShaders;
import team.lodestar.lodestone.helpers.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.registry.client.*;
import team.lodestar.lodestone.systems.particle.world.*;
import team.lodestar.lodestone.systems.rendering.*;
import team.lodestar.lodestone.systems.rendering.rendeertype.*;

public class BubblePreservationRenderer {

    private static final RenderTypeToken BUBBLE = RenderTypeToken.createToken(EnchMod.path("textures/vfx/item_bubble.png"));
    private static final VFXBuilders.WorldVFXBuilder BUILDER = VFXBuilders.createWorld();

    public static void renderBubble(ItemEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BubbleItemData data = entity.getData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
        if (data.isBubbled()) {
            var minecraft = Minecraft.getInstance();
            var level = minecraft.level;

            var bubble = ModRenderTypes.CAMERA_OFFSET_ADDITIVE_TEXTURE.apply(BUBBLE);

            float gameTime = level.getGameTime() + partialTicks;
            double sine = Math.abs(((Math.sin((gameTime / 80f) % 360)) * 0.1f));
            float time = (gameTime % 20) / 20f;
            float bounce = Easing.BOUNCE_IN_OUT.asValueDistribution(time, 0.025f, 0.05f, 0.025f);
            float scale = (float) ((0.35f + sine + bounce));
            float offset = entity.getItem().getItem() instanceof BlockItem ? 0.2f : 0.1f;

            poseStack.pushPose();
            poseStack.translate(0, offset, 0.0f);
            poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());

            ModShaders.CAMERA_OFFSET_TEXTURE.getShaderInstance().safeGetUniform("VertexOffset").set(0.25f);
            BUILDER.setRenderType(bubble).setLight(packedLight).renderQuad(poseStack, scale);

            poseStack.popPose();
        }
    }
}
