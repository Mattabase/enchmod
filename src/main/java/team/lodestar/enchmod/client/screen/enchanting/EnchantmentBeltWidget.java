package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.*;
import org.lwjgl.opengl.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.*;

import static org.lwjgl.opengl.GL11C.GL_SCISSOR_TEST;

public class EnchantmentBeltWidget extends BrickHolderWidget {

    private static final ResourceLocation ENCHANT_SLOT_DISABLED_TEXTURE = EnchMod.path("enchant_slot_disabled");
    private static final ResourceLocation ENCHANT_SLOT_EMPTY_TEXTURE = EnchMod.path("enchant_slot_empty");
    private static final ResourceLocation BRICK_INSERT_CURSOR = EnchMod.path("brick_insert_cursor");

    private float scrollFac = 0f;
    private float smoothScrollFac = 0f;
    private float prevSmoothScrollFac = 0f;

    public EnchantmentBeltWidget(NewEnchantingTableScreen screen, int x, int y) {
        super(screen, x, y, EnchantmentBrickDataComponent.MAX_SLOTS * 18, 18);
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        if (isHovered) {
            scrollFac = Math.clamp((float) (pMouseX - getX()) / getWidth(), 0f, 1f);
        }
        var bricks = screen.getMenu().getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);

        int leftEdge = getX();
        int rightEdge = leftEdge + getWidth();

        int scroll = getScroll();
        int scrollWrapped = scroll % 18;
        for (int i = 1; i < EnchantmentBrickDataComponent.MAX_SLOTS; i++) {
            ResourceLocation texture = i < bricks.capacity() ? ENCHANT_SLOT_EMPTY_TEXTURE : ENCHANT_SLOT_DISABLED_TEXTURE;
            guiGraphics.blitSprite(texture, leftEdge + i * 18 - scrollWrapped, getY(), 18, 18);
        }
        blitSpriteCropped(guiGraphics, ENCHANT_SLOT_EMPTY_TEXTURE, leftEdge - scrollWrapped, getY(), 18, 18, leftEdge, rightEdge);
        blitSpriteCropped(guiGraphics, ENCHANT_SLOT_EMPTY_TEXTURE, leftEdge + getWidth() - scrollWrapped, getY(), 18, 18, leftEdge, rightEdge);

        applyScissorCut();
        executeForEachBrick(b -> {
            b.relativeX = -scroll;
            return null;
        });
        super.renderWidget(guiGraphics, pMouseX, pMouseY, partial);
        GL11.glDisable(GL_SCISSOR_TEST);
        renderInsertionCursor(guiGraphics, pMouseX, pMouseY, scroll);
    }

    @Override
    public List<Optional<EnchantmentBrick>> getEnchantmentBricks() {
        ItemStack stack = screen.getMenu().getEnchantItemSlot().getItem();
        return stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY).entries();
    }

    @Override
    public void setBrickPosition(@Nullable EnchantmentBrick previousBrick, EnchantmentBrick brick, AtomicInteger x, AtomicInteger y, int index) {
        if (previousBrick != null) {
            int width = previousBrick.shapeType().getWidthInPixels();
            x.set(x.get() + width + 2);
        }
        else {
            x.set(getX() + 1);
            y.set(getY() + 1);
        }
    }

    private void applyScissorCut() {
        GL11.glEnable(GL_SCISSOR_TEST);
        var minecraft = Minecraft.getInstance();
        int scale = (int) minecraft.getWindow().getGuiScale();
        int cutY = minecraft.getWindow().getHeight() - (getY() + 18) * scale;
        int cutX = (getX() + 1) * scale;
        int cutWidth = (18 * EnchantmentBrickDataComponent.MAX_SLOTS - 2) * scale;
        int cutHeight = 18 * scale;
        GL11.glScissor(cutX, cutY, cutWidth, cutHeight);
    }

    private int getScroll() {
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        float scrollFac = Mth.lerp(partial, prevSmoothScrollFac, smoothScrollFac);
        int fullWidth = 0;
        for (Optional<BrickWidget> entry : getBrickWidgets()) {
            fullWidth += entry.map(BrickWidget::getWidthAndOffset).orElse(18);
        }
        return (int) (scrollFac * Math.max(fullWidth - getWidth(), 0));
    }

    public void tick() {
        prevSmoothScrollFac = smoothScrollFac;
        smoothScrollFac = Mth.lerp(0.5f, smoothScrollFac, scrollFac);
    }

    public void renderInsertionCursor(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, int scroll) {
        int insertionIndex = getInsertionIndex(pMouseX, pMouseY);
        if (insertionIndex == -1) {
            return;
        }
        if (isHoveredOrFocused() && screen.heldWidget != null) {
            int cursorOffset = -16;
            for (Optional<BrickWidget> entry : getBrickWidgets()) {
                if (entry.isPresent()) {
                    if (entry.get().index >= insertionIndex) {
                        break;
                    }
                }
                cursorOffset += entry.map(BrickWidget::getWidthAndOffset).orElse(0);
            }
            guiGraphics.blitSprite(BRICK_INSERT_CURSOR, getX() + cursorOffset - scroll, getY() - 7, 32, 32);
        }
    }

    private void blitSpriteCropped(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, int min, int max) {
        int renderWidth = Math.min(Math.min(width, max - x), (x + width) - min);
        graphics.blitSprite(sprite, width, height, Math.max(0, min - x), 0, Math.max(x, min), y, renderWidth, height);
    }
}