package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class TooltipImageButton extends ImageButton {
    private final NewEnchantingTableScreen screen;
    private final List<Component> tooltip;
    public TooltipImageButton(NewEnchantingTableScreen screen, List<Component> tooltip, int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress) {
        super(x, y, width, height, sprites, onPress);
        this.screen = screen;
        this.tooltip = tooltip;
    }
    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        if (isHovered()) {
            screen.renderTooltipLater(guiGraphics, tooltip, mouseX, mouseY);
        }
    }
}
