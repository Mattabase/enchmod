package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;

public class EnchantmentBrickButton extends ImageButton {
    private final NewEnchantingTableScreen screen;
    private final EnchantmentBrick brick;

    public EnchantmentBrickButton(NewEnchantingTableScreen screen, EnchantmentBrick brick, int x, int y, OnPress onPress) {
        super(x, y, brick.shapeType().getWidthInPixels(), 16,
                new WidgetSprites(brick.icon(), brick.shapeType().getHighlightTexture()), onPress);
        this.screen = screen;
        this.brick = brick;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.blitSprite(sprites.get(isActive(), false), getX(), getY(), width, height);
        if (isHovered()) {
            guiGraphics.blitSprite(sprites.get(isActive(), true), getX(), getY(), width, height);
            ItemStack stack = brick.asEnchantmentBook(1);
            screen.renderTooltipLater(guiGraphics, stack, mouseX, mouseY);
        }
    }
}