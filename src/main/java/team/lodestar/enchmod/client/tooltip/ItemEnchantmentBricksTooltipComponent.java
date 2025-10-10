package team.lodestar.enchmod.client.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.*;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jetbrains.annotations.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.registry.ModTags;

import java.lang.Math;
import java.util.List;
import java.util.function.*;

import static team.lodestar.enchmod.common.enchanting.EnchantmentCategory.LEFT_BRACKET;
import static team.lodestar.enchmod.common.enchanting.EnchantmentCategory.RIGHT_BRACKET;

public class ItemEnchantmentBricksTooltipComponent implements ClientTooltipComponent {

    private static final Component EMPTY = Component.translatable("enchmod.container.empty_tome").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
    private static final ResourceLocation NOTCH_EMPTY = EnchMod.path("notch_empty");
    private static final ResourceLocation NOTCH_FILLED = EnchMod.path("notch_filled");
    private static final ResourceLocation NOTCH_CURSED_EMPTY = EnchMod.path("notch_cursed_empty");
    private static final ResourceLocation NOTCH_CURSED_FILLED = EnchMod.path("notch_cursed_filled");
    private static final int NOTCH_SIZE = 4;
    private static final int NOTCH_PADDING = 1;
    private static final int CATEGORY_SIZE = 8;
    private static final int CATEGORY_PADDING = 1;
    private static final int CATEGORY_OFFSET = 4;
    private static final int CATEGORY_LIST_PADDING = 2;

    private static ItemStack renderedItem = ItemStack.EMPTY;
    /**
     * The order of operations is as follows:
     * 1. {@link ItemEnchantmentBricksTooltipComponent#addToTooltip(Consumer)}
     * 2. {@link ItemEnchantmentBricksTooltipComponent#ItemEnchantmentBricksTooltipComponent(EnchantmentBrickDataComponent)}
     * 3. {@link ItemEnchantmentBricksTooltipComponent#renderImage(Font, int, int, GuiGraphics)}
     * The constructor runs after the addToTooltip method, meaning that the caches defined here is a different object in the two relevant methods.
     * Just something to remember.
     */
    private static ItemEnchantmentBricksTooltipComponent renderedComponent;
    private static List<Component> renderedTooltip;

    private final EnchantmentBrickDataComponent component;
    private final EnchantmentTooltipData tooltipData;

    public ItemEnchantmentBricksTooltipComponent(EnchantmentBrickDataComponent component) {
        this.component = component;
        this.tooltipData = new EnchantmentTooltipData(component);
        tooltipData.figureOutTooltipIndices(renderedTooltip);
        renderedComponent = this;
    }

    public static void processTooltip(ItemTooltipEvent event) {
        renderedItem = event.getItemStack();
        renderedTooltip = event.getToolTip();
    }

    public static void addToTooltip(Consumer<Component> tooltipAdder) {
        var tooltip = renderedComponent;
        if (tooltip == null) {
            return;
        }
        var tooltipData = tooltip.tooltipData;
        var entries = tooltipData.getTooltipEntries();
        boolean isHolder = tooltip.isHolder();
        if (isHolder && entries.isEmpty()) {
            tooltipAdder.accept(EMPTY);
        }
        for (EnchantmentTooltipData.EnchantmentTooltipEntry entry : entries) {
            if (entry.level() > 0) {
                entry.addToTooltip(tooltipAdder, isHolder);
            }
        }
    }

    @Override
    public int getWidth(Font pFont) {
        int notchWidth = areNotchesVisible() ? (NOTCH_SIZE + NOTCH_PADDING) * component.getTotalCapacity() : 0;
        int categoryWidth = 0;
        if (isHolder()) {
            var entries = tooltipData.getTooltipEntries();
            for (EnchantmentTooltipData.EnchantmentTooltipEntry tooltipData : entries) {
                boolean shouldTrim = tooltipData.shouldTrim();
                var categories = shouldTrim ? tooltipData.trimCategories() : tooltipData.categories();
                int size = pFont.width(tooltipData.text()) + (CATEGORY_SIZE + CATEGORY_PADDING) * categories.size();
                if (shouldTrim) {
                    size += CATEGORY_SIZE * 2 + CATEGORY_PADDING;
                }
                if (categoryWidth < size) {
                    categoryWidth = size;
                }
            }
        }
        return Math.max(notchWidth, categoryWidth + 2);
    }

    @Override
    public int getHeight() {
        return areNotchesVisible() ? NOTCH_SIZE + 5 : 0;
    }

    @Override
    public void renderImage(Font font, int pX, int pY, GuiGraphics pGuiGraphics) {
        int regularNotches = component.getEnchantmentCapacity();
        int totalNotches = component.getTotalCapacity();
        int yStart = pY;
        if (areNotchesVisible()) {
            for (int i = 0; i < totalNotches; i++) {
                int x = pX + i * (NOTCH_SIZE + NOTCH_PADDING);
                ResourceLocation texture = getNotchTexture(i, regularNotches);
                pGuiGraphics.blitSprite(texture, x, pY, NOTCH_SIZE, NOTCH_SIZE);
            }
            yStart += getHeight();
        }
        if (isHolder()) {
            var entries = tooltipData.getTooltipEntries();
            for (int i = 0; i < entries.size(); i++) {
                var entry = entries.get(i);
                var index = tooltipData.getTooltipIndex(entry, i);
                int xStart = pX + font.width(entry.text()) + CATEGORY_OFFSET - 1;
                int y = yStart + index * (font.lineHeight + 1);
                var categories = entry.categories();
                int unit = CATEGORY_SIZE + CATEGORY_PADDING;
                if (entry.shouldTrim()) {
                    categories = entry.trimCategories();
                    for (int j = 0; j < 2; j++) {
                        int left = xStart - CATEGORY_PADDING;
                        int right = xStart + categories.size() * unit + CATEGORY_SIZE;
                        pGuiGraphics.blitSprite(LEFT_BRACKET, left, y, CATEGORY_SIZE, CATEGORY_SIZE);
                        pGuiGraphics.blitSprite(RIGHT_BRACKET, right, y, CATEGORY_SIZE, CATEGORY_SIZE);
                    }
                    xStart += CATEGORY_SIZE;
                }
                for (int j = 0; j < categories.size(); j++) {
                    var category = categories.get(j);
                    int x = xStart + j * unit;
                    var texture = category.getTexture();
                    pGuiGraphics.blitSprite(texture, x, y, CATEGORY_SIZE, CATEGORY_SIZE);
                }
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
        if (isHolder()) {
            return !isFull();
        }
        return true;
    }

    public boolean isHolder() {
        return renderedItem.is(ModTags.ItemTags.ENCHANTMENT_HOLDER);
    }

    public boolean isFull() {
        return component.getTotalCapacity() == component.getOccupiedEnchantmentSlotCount();
    }
}