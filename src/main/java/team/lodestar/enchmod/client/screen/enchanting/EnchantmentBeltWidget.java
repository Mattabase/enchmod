package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.Optional;

public class EnchantmentBeltWidget extends AbstractWidget {

    private static final ResourceLocation ENCHANT_SLOT_DISABLED_TEXTURE = EnchMod.path("enchant_slot_disabled");
    private static final ResourceLocation ENCHANT_SLOT_EMPTY_TEXTURE = EnchMod.path("enchant_slot_empty");

    public final NewEnchantingTableScreen screen;
    public boolean cursed;

    private float scrollFac = 0f;
    private float smoothScrollFac = 0f;
    private float prevSmoothScrollFac = 0f;

    public EnchantmentBeltWidget(NewEnchantingTableScreen screen, boolean cursed, int x, int y) {
        super(x, y, EnchantmentBrickDataComponent.MAX_SLOTS * 18, 18, Component.empty());
        this.screen = screen;
        this.cursed = cursed;
    }

    public void tick() {
        prevSmoothScrollFac = smoothScrollFac;
        smoothScrollFac = Mth.lerp(0.5f, smoothScrollFac, scrollFac);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        scrollFac = Math.clamp((float) (mouseX - getX()) / getWidth(), 0f, 1f);
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        EnchantmentBrickDataComponent bricks = screen.getMenu().getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);

        int leftEdge = getX();
        int rightEdge = leftEdge + getWidth();
        int slotX = leftEdge;

        float renderScrollFac = Mth.lerp(partial, prevSmoothScrollFac, smoothScrollFac);

        int fullWidth = 0;
        for (Optional<EnchantmentBrick> entry : bricks.getEntries()) {
            fullWidth += entry.map(enchantmentBrick -> enchantmentBrick.shapeType().getWidthInPixels() + 2).orElse(18);
        }

        int scroll = (int) (renderScrollFac * Math.max(fullWidth - getWidth(), 0));

        int scrollWrapped = scroll % 18;
        for (int i = 1; i < EnchantmentBrickDataComponent.MAX_SLOTS; i++) {
            ResourceLocation texture = i < bricks.capacity() ? ENCHANT_SLOT_EMPTY_TEXTURE : ENCHANT_SLOT_DISABLED_TEXTURE;
            guiGraphics.blitSprite(texture, leftEdge + i * 18 - scrollWrapped, getY(), 18, 18);
        }
        blitSpriteCropped(guiGraphics, ENCHANT_SLOT_EMPTY_TEXTURE, leftEdge - scrollWrapped, getY(), 18, 18, leftEdge, rightEdge);
        blitSpriteCropped(guiGraphics, ENCHANT_SLOT_EMPTY_TEXTURE, leftEdge + getWidth() - scrollWrapped, getY(), 18, 18, leftEdge, rightEdge);

        for (Optional<EnchantmentBrick> entry : bricks.getEntries()) {
            if (entry.isEmpty()) {
                slotX += 18;
                continue;
            }

            EnchantmentBrick enchantBrick = entry.get();
            int width = enchantBrick.shapeType().getWidthInPixels();
            int xPos = slotX + 1 - scroll;
            int yPos = getY() + 1;
            blitSpriteCropped(guiGraphics, enchantBrick.icon(), xPos, yPos, width, 16, leftEdge + 1, rightEdge - 1);
            if (NewEnchantingTableScreen.isHovering(pMouseX, pMouseY, xPos, yPos, width, 16) && isMouseOver(pMouseX, pMouseY)) {
                ItemStack stack = enchantBrick.asEnchantmentBook(1);
                screen.renderTooltipLater(guiGraphics, stack, pMouseX, pMouseY);
            }
            slotX += width + 2;
        }
    }

    private void blitSpriteCropped(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height, int min, int max) {
        int renderWidth = Math.min(Math.min(width, max - x), (x + width) - min);
        graphics.blitSprite(sprite, width, height, Math.max(0, min - x), 0, Math.max(x, min), y, renderWidth, height);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    @Override
    public boolean isValidClickButton(int button) {
        return false;
    }
}
