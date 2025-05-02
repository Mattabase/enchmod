package team.lodestar.enchmod.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;

public class ItemEnchantmentBricksTooltipComponent implements ClientTooltipComponent {

    private final EnchantmentBrickDataComponent enchantmentBrickDataComponent;

    private static final ResourceLocation NOTCH_EMPTY = EnchMod.path("notch_empty");
    private static final ResourceLocation NOTCH_FILLED = EnchMod.path("notch_filled");
    private static final ResourceLocation NOTCH_CURSED_EMPTY = EnchMod.path("notch_cursed_empty");
    private static final ResourceLocation NOTCH_CURSED_FILLED = EnchMod.path("notch_cursed_filled");
    private static final int NOTCH_SIZE = 4;
    private static final int NOTCH_PADDING = 1; // horizontal padding between notches

    public ItemEnchantmentBricksTooltipComponent(EnchantmentBrickDataComponent enchantmentBrickDataComponent) {
        this.enchantmentBrickDataComponent = enchantmentBrickDataComponent;
    }
    @Override
    public int getWidth(Font pFont) {
        return (NOTCH_SIZE + NOTCH_PADDING) * enchantmentBrickDataComponent.capacity();
    }

    @Override
    public int getHeight() {
        return NOTCH_SIZE + 5; // to space the next tooltipcomponent a bit
    }

    @Override
    public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
        for (int i = 0; i < enchantmentBrickDataComponent.capacity(); i++) {
            int x = pX + i * (NOTCH_SIZE + NOTCH_PADDING);
            ResourceLocation texture = i < enchantmentBrickDataComponent.occupiedCount() ? NOTCH_FILLED : NOTCH_EMPTY;
            pGuiGraphics.blitSprite(texture, x, pY, NOTCH_SIZE, NOTCH_SIZE);
        }
    }
}
