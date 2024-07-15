package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;

import java.util.Random;

public class DoodleWidget extends AbstractWidget {

    private static final ResourceLocation DOODLE_TEXTURES = EnchMod.in("doodles");
    private static final Random random = new Random();
    private final int width;
    private final int variant;

    public DoodleWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage, int width) {
        super(pX, pY, pWidth, pHeight, pMessage);

        this.width = width;
        this.variant = random.nextInt(switch (width) {
            case 1 -> 6;
            case 2 -> 3;
            default -> throw new IllegalStateException("Doodles can only have a width of up to 2");
        });
    }

    @Override
    protected void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        pGuiGraphics.blitSprite(DOODLE_TEXTURES, 96, 32, 16 * width * variant, 16 * (width - 1), getX(), getY(), 0, width * 16, 16);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {

    }
}
