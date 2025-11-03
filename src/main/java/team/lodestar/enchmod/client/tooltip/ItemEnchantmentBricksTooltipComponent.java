package team.lodestar.enchmod.client.tooltip;

import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.*;
import net.minecraft.resources.*;
import net.minecraft.world.item.enchantment.*;
import org.jetbrains.annotations.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipEntries;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.registry.*;

public class ItemEnchantmentBricksTooltipComponent implements ClientTooltipComponent {

    private static final ResourceLocation NOTCH_EMPTY = EnchMod.path("notch_empty");
    private static final ResourceLocation NOTCH_FILLED = EnchMod.path("notch_filled");
    private static final ResourceLocation NOTCH_CURSED_EMPTY = EnchMod.path("notch_cursed_empty");
    private static final ResourceLocation NOTCH_CURSED_FILLED = EnchMod.path("notch_cursed_filled");
    private static final int NOTCH_SIZE = 4;
    private static final int NOTCH_PADDING = 1;

    private final EnchantmentBrickDataComponent component;
    private final EnchantmentTooltipConfig config;
    private final EnchantmentTooltipEntries tooltipEntries;

    public ItemEnchantmentBricksTooltipComponent(EnchantmentBrickDataComponent component, EnchantmentTooltipConfig config) {
        this.component = component;
        this.config = config;
        this.tooltipEntries = new EnchantmentTooltipEntries(component, config);
    }

    @Override
    public int getWidth(Font pFont) {
        return areNotchesVisible() ? (NOTCH_SIZE + NOTCH_PADDING) * component.getTotalCapacity() : 0;
    }

    @Override
    public int getHeight() {
        return areNotchesVisible() ? NOTCH_SIZE + 5 : 0;
    }

    @Override
    public void renderImage(Font font, int pX, int pY, GuiGraphics pGuiGraphics) {
        int regularNotches = component.getEnchantmentCapacity();
        int totalNotches = component.getTotalCapacity();
        if (areNotchesVisible()) {
            for (int i = 0; i < totalNotches; i++) {
                int x = pX + i * (NOTCH_SIZE + NOTCH_PADDING);
                ResourceLocation texture = getNotchTexture(i, regularNotches);
                pGuiGraphics.blitSprite(texture, x, pY, NOTCH_SIZE, NOTCH_SIZE);
            }
        }
    }

    private @NotNull ResourceLocation getNotchTexture(int i, int regularNotches) {
        ResourceLocation texture;
        if (i >= regularNotches) {
            boolean isCursedAndEmpty = (i - regularNotches) < component.getOccupiedCursedSlotCount();
            texture = isCursedAndEmpty ? NOTCH_CURSED_FILLED : NOTCH_CURSED_EMPTY;
        } else {
            boolean isEmpty = i < component.getOccupiedEnchantmentSlotCount();
            texture = isEmpty ? NOTCH_FILLED : NOTCH_EMPTY;
        }
        return texture;
    }

    public boolean areNotchesVisible() {
        return config.hasNotches(this);
    }

    public EnchantmentTooltipEntries getTooltipEntries() {
        return tooltipEntries;
    }

    public boolean isFull() {
        return component.getTotalCapacity() == component.getOccupiedEnchantmentSlotCount();
    }
}