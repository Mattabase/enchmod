package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;

import java.util.Arrays;
import java.util.Random;

public class RuneScribbleWidget extends AbstractWidget {

    private final int[] variants = new int[4];
    private static final Random rand = new Random();
    private static final ResourceLocation RUNE_SCRIBBLES_TEXTURES = EnchMod.path("runes");

    public RuneScribbleWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());

        Arrays.fill(variants, -1);
        int scribbles = rand.nextInt(2, variants.length + 1);

        for (int i = 0; i < scribbles; i++)
            variants[i] = rand.nextInt(25);
    }


    @Override
    protected void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        for (int i = 0; i < variants.length; i++) {
            if (variants[i] == -1)
                continue;

            int x = getX() + i % 2 * 8;
            int y = getY() + i / 2 * 8;
            pGuiGraphics.blitSprite(RUNE_SCRIBBLES_TEXTURES, 150, 7, variants[i] * 6, 0, x, y, 0, 5, 7);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {
    }

    @Override
    public void playDownSound(SoundManager pHandler) {
    }

    @Override
    public boolean isActive() {
        return false;
    }
}
