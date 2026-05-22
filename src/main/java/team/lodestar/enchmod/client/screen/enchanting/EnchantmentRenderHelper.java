package team.lodestar.enchmod.client.screen.enchanting;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.GenericParticleDataWrapper;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.*;
import java.util.List;

public class EnchantmentRenderHelper {
    public static void renderBrick(GuiGraphics guiGraphics, EnchantmentBrick brick, int x, int y, boolean hasOverlay, boolean ghost) {
        var builder = VFXBuilders.createScreen();
        int width = brick.shape().getWidthInPixels();
        var brickTexture = brick.icon().withPrefix("textures/gui/sprites/").withSuffix(".png");
        if (!brick.isCurse()) {
            builder.setShader(GameRenderer::getPositionTexColorShader)
                    .setTexture(brickTexture)
                    .setAlpha(ghost ? 0.5f : 1f)
                    .setPositionWithWidth(x, y, width, 16)
                    .blit(guiGraphics);
            if (hasOverlay) {
                var highlightTexture = brick.shape().getHighlightTexture().withPrefix("textures/gui/sprites/").withSuffix(".png");
                builder.setTexture(highlightTexture)
                        .blit(guiGraphics);
            }
        }
        else {
            if (ghost) return;

            float time = Minecraft.getInstance().level.getGameTime() + Minecraft.getInstance().getTimer().getGameTimeDeltaTicks();
            float localTime = time - ((x + y) / 16f);

            float alpha1 = getCurseAlphaValue(localTime, 0f);
            float alpha2 = getCurseAlphaValue(localTime, 0.75f);
            Color red = new Color(183, 34, 27);
            Color orange = new Color(255, 163, 132);
            Color color1 = ColorHelper.colorLerp(Easing.LINEAR, getCurseColorValue(localTime, 0f), red, orange);
            Color color2 = ColorHelper.colorLerp(Easing.LINEAR, getCurseColorValue(localTime, 0.75f), red, orange);

            boolean swap = localTime % 30f > 15f;
            int vBack = swap ? 64 : 32;
            int vFront = swap ? 32 : 64;
            float alphaBack = swap ? alpha1 : alpha2;
            float alphaFront = swap ? alpha2 : alpha1;
            Color colorBack = swap ? color1 : color2;
            Color colorFront = swap ? color2 : color1;

            builder.setShader(GameRenderer::getPositionTexColorShader)
                    .setTexture(brickTexture)
                    .setColor(new Color(183, 34, 27))
                    .setPositionWithWidth(x - 8, y - 8, width + 16, 32);
            builder.setUVWithWidth(0, 0, width + 16, 32, 128)
                    .blit(guiGraphics);
            builder.setUVWithWidth(0, vBack, width + 16, 32, 128)
                    .setAlpha(alphaBack)
                    .setColor(colorBack)
                    .blit(guiGraphics);
            builder.setUVWithWidth(0, vFront, width + 16, 32, 128)
                    .setAlpha(alphaFront)
                    .setColor(colorFront)
                    .blit(guiGraphics);
        }
    }

    public static float getCurseAlphaValue(float time, float offsetSecond) {
        float second = ((time / 20f) + offsetSecond) % 1.5f;
        if (second < 0.025f) {
            return (second / 0.025f);
        }
        else if (second < 0.75f) {
            return 1f;
        }
        else if (second < 1.125f) {
            return 1f - ((second - 0.75f) / 0.375f);
        }
        else {
            return 0f;
        }
    }

    public static float getCurseColorValue(float time, float offsetSecond) {
        float second = ((time / 20f) + offsetSecond) % 1.5f;
        if (second < 0.025f) {
            return (second / 0.025f);
        }
        else if (second < 0.250f) {
            return 1f - ((second - 0.025f) / 0.225f);
        }
        else {
            return 0f;
        }
    }

    public static void drawScreenTrail(PoseStack stack, List<Vec2> points, GenericParticleDataWrapper width, Color color, float alpha) {
        int size = points.size();
        if (size < 2) return;

        var builder = VFXBuilders.createScreen()
                .setShader(GameRenderer::getPositionColorShader)
                .setColor(color)
                .setAlpha(alpha)
                .setZLevel(1000);

        var unwrappedWidth = width.unwrap();

        Vec2[] leftPos = new Vec2[size];
        Vec2[] rightPos = new Vec2[size];

        for (int i = 0; i < size; i++) {
            Vec2 current = points.get(i);
            Vec2 dir;

            if (i == 0) {
                dir = points.get(i + 1).add(current.negated()).normalized();
            } else if (i == size - 1) {
                dir = current.add(points.get(i - 1).negated()).normalized();
            } else {
                Vec2 toPrev = current.add(points.get(i - 1).negated()).normalized();
                Vec2 toNext = points.get(i + 1).add(current.negated()).normalized();
                dir = toPrev.add(toNext).normalized();
            }

            float nx = -dir.y;
            float ny = dir.x;

            float progress = (float) i / (size - 1);
            float hW = unwrappedWidth.getValue(progress, 1f) / 2.0f;

            leftPos[i] = new Vec2(current.x - nx * hW, current.y - ny * hW);
            rightPos[i] = new Vec2(current.x + nx * hW, current.y + ny * hW);
        }

        for (int i = 0; i < size - 1; i++) {
            builder.vertex(stack, leftPos[i].x,   leftPos[i].y,   0, 0);
            builder.vertex(stack, rightPos[i].x,  rightPos[i].y,  1, 0);
            builder.vertex(stack, rightPos[i+1].x, rightPos[i+1].y, 1, 1);
            builder.vertex(stack, leftPos[i+1].x,  leftPos[i+1].y,  0, 1);
        }
    }
}