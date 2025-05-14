package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.joml.Vector2i;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

public abstract class BrickHolderWidget extends AbstractWidget {

    public final NewEnchantingTableScreen screen;
    public int selectedBrick = -1;

    public BrickHolderWidget(NewEnchantingTableScreen screen, int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        this.screen = screen;
    }

    public abstract List<Optional<EnchantmentBrick>> getBricks();

    public abstract <R> R executeForEachBrick(float scrollFac, BrickAction<R> action);

    public abstract int getFocusedBrick(int mouseX, int mouseY);

    public abstract int getInsertionIndex(int mouseX, int mouseY);

    public boolean trySelectBrick(int mouseX, int mouseY) {
        int focusedBrick = getFocusedBrick(mouseX, mouseY);
        if (focusedBrick != -1) {
            selectBrick(focusedBrick);
            return true;
        }
        return false;
    }

    public void selectBrick(int index) {
        if (index >= 0 && index < getBricks().size()) {
            selectedBrick = index;
            screen.heldBrick = getBricks().get(selectedBrick).orElse(null);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (screen.heldBrick == null) {
            return trySelectBrick((int)mouseX, (int)mouseY);
        }
        else {
            return false;
        }
    }

    @Override
    protected final void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    @FunctionalInterface
    public interface BrickAction<R> {
        R apply(EnchantmentBrick brick, int index, int brickX, int brickY);
    }
}
