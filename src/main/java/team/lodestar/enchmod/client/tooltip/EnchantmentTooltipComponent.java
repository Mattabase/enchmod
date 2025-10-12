package team.lodestar.enchmod.client.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

import static team.lodestar.enchmod.common.enchanting.EnchantmentCategory.LEFT_BRACKET;
import static team.lodestar.enchmod.common.enchanting.EnchantmentCategory.RIGHT_BRACKET;

@OnlyIn(Dist.CLIENT)
public class EnchantmentTooltipComponent implements ClientTooltipComponent {

    private static final int CATEGORY_SIZE = 8;
    private static final int CATEGORY_PADDING = 1;
    private static final int CATEGORY_OFFSET = 5;

    public final FormattedCharSequence text;
    public final EnchantmentTooltipEntry entry;
 
    public EnchantmentTooltipComponent(EnchantmentTooltipEntry entry) {
        this.text = entry.getEnchantmentName().getVisualOrderText();
        this.entry = entry;
    }
    
    @Override
    public int getWidth(Font font) {
        int categoryWidth = 0;
        if (entry.getConfig().hasCategories()) {
            boolean shouldTrim = entry.shouldTrimCategories();
            var categories = shouldTrim ? entry.trimCategories() : entry.getCategories();
            int size = font.width(entry.getEnchantmentName()) + (CATEGORY_SIZE + CATEGORY_PADDING) * categories.size();
            if (shouldTrim) {
                size += CATEGORY_SIZE * 2 + CATEGORY_PADDING;
            }
            if (categoryWidth < size) {
                categoryWidth = size;
            }
        }
        return font.width(this.text) + categoryWidth;
    }

    @Override
    public int getHeight() {
        return 10;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
        if (entry.getConfig().hasCategories()) {
            var categories = entry.getCategories();
            int xStart = x + font.width(entry.getEnchantmentName()) + CATEGORY_OFFSET;
            int unit = CATEGORY_SIZE + CATEGORY_PADDING;
            if (entry.shouldTrimCategories()) {
                categories = entry.trimCategories();
                for (int j = 0; j < 2; j++) {
                    int left = xStart - CATEGORY_PADDING;
                    int right = xStart + categories.size() * unit + CATEGORY_SIZE;
                    guiGraphics.blitSprite(LEFT_BRACKET, left, y, CATEGORY_SIZE, CATEGORY_SIZE);
                    guiGraphics.blitSprite(RIGHT_BRACKET, right, y, CATEGORY_SIZE, CATEGORY_SIZE);
                }
                xStart += CATEGORY_SIZE;
            }
            for (int j = 0; j < categories.size(); j++) {
                var category = categories.get(j);
                int categoryX = xStart + j * unit;
                var texture = category.getTexture();
                guiGraphics.blitSprite(texture, categoryX, y, CATEGORY_SIZE, CATEGORY_SIZE);
            }
        }
    }

    @Override
    public void renderText(Font font, int mouseX, int mouseY, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource) {
        font.drawInBatch(this.text, (float)mouseX, (float)mouseY, -1, true, matrix, bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
    }
}