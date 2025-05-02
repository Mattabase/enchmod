package team.lodestar.enchmod.client;

import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.neoforge.client.event.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;

import java.util.*;

public class ItemEnchantmentBricksTooltipComponent implements ClientTooltipComponent {

    private final EnchantmentBrickDataComponent enchantmentBrickDataComponent;

    private static ItemStack tooltipStackEarlyCache = ItemStack.EMPTY;

    private static final ResourceLocation NOTCH_EMPTY = EnchMod.path("notch_empty");
    private static final ResourceLocation NOTCH_FILLED = EnchMod.path("notch_filled");
    private static final ResourceLocation NOTCH_CURSED_EMPTY = EnchMod.path("notch_cursed_empty");
    private static final ResourceLocation NOTCH_CURSED_FILLED = EnchMod.path("notch_cursed_filled");
    private static final int NOTCH_SIZE = 4;
    private static final int NOTCH_PADDING = 1;
    private static final int CATEGORY_SIZE = 8;
    private static final int CATEGORY_PADDING = 2;

    public ItemEnchantmentBricksTooltipComponent(EnchantmentBrickDataComponent enchantmentBrickDataComponent) {
        this.enchantmentBrickDataComponent = enchantmentBrickDataComponent;
    }

    public static void setTooltipStackEarlyCache(RenderTooltipEvent.Pre event) {
        tooltipStackEarlyCache = event.getItemStack();
    }

    @Override
    public int getWidth(Font pFont) {
        if (isHolder()) {
            return (CATEGORY_SIZE + CATEGORY_PADDING) * getCategories().size();
        }
        return (NOTCH_SIZE + NOTCH_PADDING) * enchantmentBrickDataComponent.capacity();
    }

    @Override
    public int getHeight() {
        if (isHolder()) {
            return CATEGORY_SIZE + 5;
        }
        return NOTCH_SIZE + 5;
    }

    @Override
    public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
        if (isHolder()) {
            Set<EnchantmentCategory> categories = getCategories();
            int i = 0;
            for (EnchantmentCategory category : categories) {
                int x = pX + i * (CATEGORY_SIZE + CATEGORY_PADDING);
                ResourceLocation texture = category.getTexture();
                pGuiGraphics.blitSprite(texture, x, pY, CATEGORY_SIZE, CATEGORY_SIZE);
                i++;
            }
            return;
        }

        for (int i = 0; i < enchantmentBrickDataComponent.capacity(); i++) {
            int x = pX + i * (NOTCH_SIZE + NOTCH_PADDING);
            ResourceLocation texture = i < enchantmentBrickDataComponent.occupiedCount() ? NOTCH_FILLED : NOTCH_EMPTY;
            pGuiGraphics.blitSprite(texture, x, pY, NOTCH_SIZE, NOTCH_SIZE);
        }
    }

    public Set<EnchantmentCategory> getCategories() {
        Set<EnchantmentCategory> categories = new HashSet<>();
        var entries = enchantmentBrickDataComponent.getBricks();

        for (EnchantmentBrick brick : entries) {
            categories.addAll(EnchantmentCategory.getCategories(brick));
        }
        return categories;
    }

    public boolean isHolder() {
        return tooltipStackEarlyCache.is(ModTags.ItemTags.ENCHANTMENT_HOLDER);
    }
}
