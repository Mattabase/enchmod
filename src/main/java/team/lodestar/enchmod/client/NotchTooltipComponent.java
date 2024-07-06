package team.lodestar.enchmod.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.NotchInfo;

public class NotchTooltipComponent implements ClientTooltipComponent {

    private final NotchInfo notchInfo;

    private static final ResourceLocation NOTCH_EMPTY = EnchMod.in("notch_empty");
    private static final ResourceLocation NOTCH_FILLED = EnchMod.in("notch_filled");
    private static final ResourceLocation NOTCH_CURSED_EMPTY = EnchMod.in("notch_cursed_empty");
    private static final ResourceLocation NOTCH_CURSED_FILLED = EnchMod.in("notch_cursed_filled");
    private static final int NOTCH_SIZE = 8;

    public NotchTooltipComponent(NotchInfo notchInfo) {
        this.notchInfo = notchInfo;
    }

    @Override
    public int getWidth(Font pFont) {
        return NOTCH_SIZE * notchInfo.getCapacity();
    }

    @Override
    public int getHeight() {
        return NOTCH_SIZE + 5; // to space the next tooltipcomponent a bit
    }

    @Override
    public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
        for (int i = 0; i < notchInfo.getCapacity(); i++) {
            int x = pX + i * NOTCH_SIZE;
            ResourceLocation texture = i < notchInfo.getUsed() ? NOTCH_FILLED : NOTCH_EMPTY;
            pGuiGraphics.blitSprite(texture, x, pY, NOTCH_SIZE, NOTCH_SIZE);
        }
    }
}
