package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;

import java.util.Random;

public class DoodleWidget extends AbstractWidget {

    private static final ResourceLocation DOODLE_TEXTURES = EnchMod.path("doodles");
    private static final Random random = new Random();
    private final int widthInSlots;
    private final int variant;

    public DoodleWidget(int pX, int pY, int pWidth, int pHeight, int widthInSlots) {
        super(pX, pY, pWidth, pHeight, Component.empty());

        this.widthInSlots = widthInSlots;
        this.variant = random.nextInt(switch (widthInSlots) {
            case 1 -> 7;
            case 2 -> 3;
            default -> throw new IllegalStateException("Doodles can only have a width of up to 2");
        });
    }

    @Override
    protected void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        int doodleWidth = (widthInSlots == 1 ? 16 : 34);
        pGuiGraphics.blitSprite(DOODLE_TEXTURES, 112, 32, doodleWidth * variant, 16 * (widthInSlots - 1), getX(), getY(), 0, doodleWidth, 16);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {
    }

    @Override
    public boolean isValidClickButton(int button) {
        return false;
    }

    @Override
    public boolean isActive() {
        return false;
    }
}
