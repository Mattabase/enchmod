package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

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

    private int getScroll(float scrollFac) {
        int fullWidth = 0;
        for (Optional<EnchantmentBrick> entry : getBricks()) {
            fullWidth += entry.map(enchantmentBrick -> enchantmentBrick.shapeType().getWidthInPixels() + 2).orElse(18);
        }

        return  (int) (scrollFac * Math.max(fullWidth - getWidth(), 0));
    }

    @Override
    public List<Optional<EnchantmentBrick>> getBricks() {
        EnchantmentBrickDataComponent bricks = screen.getMenu().getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
        return bricks.entries();
    }

    @Override
    public <R> R executeForEachBrick(float scrollFac, BrickAction<R> action) {
        int scroll = getScroll(scrollFac);
        int slotX = getX();

        List<Optional<EnchantmentBrick>> bricks = getBricks();
        for (int i = 0; i < bricks.size(); i++) {
            Optional<EnchantmentBrick> entry = bricks.get(i);
            if (entry.isEmpty()) {
                continue;
            }
            EnchantmentBrick enchantBrick = entry.get();
            int width = enchantBrick.shapeType().getWidthInPixels();
            int xPos = slotX + 1 - scroll;
            int yPos = getY() + 1;
            R result = action.apply(enchantBrick, i, xPos, yPos);
            if (result != null) {
                return result;
            }
            slotX += width + 2;
        }

        return null;
    }

    @Override
    public int getFocusedBrick(int mouseX, int mouseY) {
        Integer focusedBrick = executeForEachBrick(smoothScrollFac, (brick, index, brickX, brickY) -> {
            if (isHovered && NewEnchantingTableScreen.isHovering(mouseX, mouseY, brickX, brickY, brick.shapeType().getWidthInPixels(), 16)) {
                return index;
            }
            return null;
        });
        return focusedBrick != null ? focusedBrick : -1;
    }

    @Override
    public int getInsertionIndex(int mouseX, int mouseY) {
        Integer insertionIndex =  executeForEachBrick(smoothScrollFac, (brick, index, brickX, brickY) -> {
            if (isHovered && NewEnchantingTableScreen.isHovering(mouseX, mouseY, brickX - 4, brickY, brick.shapeType().getWidthInPixels() + 8, 16)) {
                boolean right = mouseX > brickX + (brick.shapeType().getWidthInPixels() / 2);
                return index + (right ? 1 : 0);
            }
            return null;
        });
        return insertionIndex != null ? insertionIndex : -1;
    }

    public void tick() {
        prevSmoothScrollFac = smoothScrollFac;
        smoothScrollFac = Mth.lerp(0.5f, smoothScrollFac, scrollFac);
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        if (isHovered) {
            scrollFac = Math.clamp((float) (pMouseX - getX()) / getWidth(), 0f, 1f);
        }

        EnchantmentBrickDataComponent bricks = screen.getMenu().getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);

        int leftEdge = getX();
        int rightEdge = leftEdge + getWidth();

        float renderScrollFac = Mth.lerp(partial, prevSmoothScrollFac, smoothScrollFac);
        int scroll = getScroll(renderScrollFac);

        int scrollWrapped = scroll % 18;
        for (int i = 1; i < EnchantmentBrickDataComponent.MAX_SLOTS; i++) {
            ResourceLocation texture = i < bricks.capacity() ? ENCHANT_SLOT_EMPTY_TEXTURE : ENCHANT_SLOT_DISABLED_TEXTURE;
            guiGraphics.blitSprite(texture, leftEdge + i * 18 - scrollWrapped, getY(), 18, 18);
        }
        blitSpriteCropped(guiGraphics, ENCHANT_SLOT_EMPTY_TEXTURE, leftEdge - scrollWrapped, getY(), 18, 18, leftEdge, rightEdge);
        blitSpriteCropped(guiGraphics, ENCHANT_SLOT_EMPTY_TEXTURE, leftEdge + getWidth() - scrollWrapped, getY(), 18, 18, leftEdge, rightEdge);

        int focusedBrick = getFocusedBrick(pMouseX, pMouseY);
        int insertionIndex = getInsertionIndex(pMouseX, pMouseY);
        executeForEachBrick(renderScrollFac, (enchantBrick, index, brickX, brickY) -> {
            int width = enchantBrick.shapeType().getWidthInPixels();
            blitSpriteCropped(guiGraphics, enchantBrick.icon(), brickX, brickY - (index == selectedBrick ? 2 : 0), width, 16, leftEdge + 1, rightEdge - 1);
            if (screen.heldBrick == null) {
                if (index == focusedBrick) {
                    ItemStack stack = enchantBrick.asEnchantmentBook(1);
                    screen.renderTooltipLater(guiGraphics, stack, pMouseX, pMouseY);
                    blitSpriteCropped(guiGraphics, enchantBrick.shapeType().getHighlightTexture(), brickX, brickY, width, 16, leftEdge + 1, rightEdge - 1);
                }
            }
            else if (index == insertionIndex) {
                guiGraphics.blitSprite(BRICK_INSERT_CURSOR, brickX - 9, brickY, 16, 16);
            }
            return null;
        });
        if (insertionIndex == bricks.entries().size()) {
            guiGraphics.blitSprite(BRICK_INSERT_CURSOR, getX() + width - 9, getY(), 16, 16);
        }
    }

    private void blitSpriteCropped(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, int min, int max) {
        int renderWidth = Math.min(Math.min(width, max - x), (x + width) - min);
        graphics.blitSprite(sprite, width, height, Math.max(0, min - x), 0, Math.max(x, min), y, renderWidth, height);
    }
}
