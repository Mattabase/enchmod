package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.joml.Vector2i;
import team.lodestar.enchmod.common.enchanting.*;

import java.util.*;
import java.util.stream.*;

public abstract class BrickHolderWidget extends AbstractWidget {

    public final NewEnchantingTableScreen screen;
    public int selectedBrick = -1;

    protected List<Optional<EnchantmentBrick>> bricks = new ArrayList<>();
    public BrickHolderWidget(NewEnchantingTableScreen screen, int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        this.screen = screen;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int focusedBrick = getFocusedBrickIndex(mouseX, mouseY);
        executeForEachBrick((b, i) -> {
            boolean focused = focusedBrick == i;
            Vector2i pos = getSlotPosition(i);
            screen.renderBrick(guiGraphics, b, pos.x, pos.y, focused, focused, mouseX, mouseY);
            return null;
        });
        if (focusedBrick == -1 && screen.heldBrick != null) {
            int focusedSlot = getFocusedSlotIndex(mouseX, mouseY);
            if (canInsertBrick(focusedSlot, screen.heldBrick.shapeType().getWidthInSlots())) {
                Vector2i pos = getSlotPosition(focusedSlot);
                guiGraphics.blitSprite(screen.heldBrick.shapeType().getHighlightTexture(), pos.x, pos.y, screen.heldBrick.shapeType().getWidthInPixels(), 16);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (screen.heldBrick == null) {
            return trySelectBrick((int) mouseX, (int) mouseY);
        } else {
            return false;
        }
    }

    @Override
    protected final void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    protected abstract List<Optional<StoredEnchantmentBrick>> getStoredEnchantmentBricks();

    protected abstract Vector2i getSlotPosition(int index);

    public abstract int getFocusedSlotIndex(int mouseX, int mouseY);

    public abstract int getInsertionIndex(int mouseX, int mouseY);

    public abstract boolean canInsertBrick(int slot, int width);

    public List<Optional<EnchantmentBrick>> getEnchantmentBricks() {
        return bricks;
    }

    public int getFocusedBrickIndex(int mouseX, int mouseY) {
        return getBrickIndexFromSlot(getFocusedSlotIndex(mouseX, mouseY));
    }

    public int getBrickIndexFromSlot(int slot) {
        if (slot == -1 || getEnchantmentBricks().isEmpty()) {
            return -1;
        }

        List<Optional<EnchantmentBrick>> bricks = getEnchantmentBricks();
        if (slot >= bricks.size()) {
            return -1;
        }
        int requiredSize = 1;

        for (int i = slot; i >= 0 && requiredSize <= 3; i--) {
            Optional<EnchantmentBrick> brick = bricks.get(i);
            if (brick.isPresent()) {
                int width = brick.get().shapeType().getWidthInSlots();
                if (width >= requiredSize) {
                    return i;
                } else {
                    return -1;
                }
            }
            requiredSize++;
        }

        return -1;
    }

    public void updateBricks() {
        bricks.clear();
        var itemBricks = getStoredEnchantmentBricks();
        if (itemBricks.isEmpty()) {
            return;
        }
        for (int i = 0; i < itemBricks.size(); i++) {
            Optional<StoredEnchantmentBrick> entry = itemBricks.get(i);
            if (entry.isEmpty()) {
                bricks.add(Optional.empty());
                continue;
            }
            var storedBrick = entry.get();
            if (storedBrick.isEmpty()) {
                bricks.add(Optional.empty());
                continue;
            }
            var enchantment = storedBrick.getEnchantment();
            var curse = storedBrick.getCurse();
            if (enchantment.isPresent()) {
                bricks.add(enchantment);
            }
            else if (curse.isPresent()) {
                // TODO: Add curse here
            }
        }
    }

    protected boolean trySelectBrick(int mouseX, int mouseY) {
        int index = getFocusedBrickIndex(mouseX, mouseY);
        if (index != -1) {
            selectBrick(index);
            return true;
        }
        return false;
    }

    protected void selectBrick(int index) {
        if (index >= 0 && index < getEnchantmentBricks().size()) {
            selectedBrick = index;
            //This is very ugly but we basically wanna remove all empty bricks and then use the index of the selected brick from that list as our held brick slot
            //Also this breaks when there are multiple bricks of the same enchantment type or if there are gaps in between the slots
            screen.heldBrickSlot = getEnchantmentBricks().stream().filter(Optional::isPresent).toList().indexOf(getEnchantmentBricks().get(index));
            screen.heldBrick = getEnchantmentBricks().get(selectedBrick).orElse(null);
        }
    }

    @FunctionalInterface
    public interface BrickAction<R> {
        R apply(EnchantmentBrick brick, int index);
    }

    protected <R> Optional<R> executeForEachBrick(BrickAction<R> action) {
        List<Optional<EnchantmentBrick>> bricks = getEnchantmentBricks();
        for (int i = 0; i < bricks.size(); i++) {
            Optional<EnchantmentBrick> storedBrick = bricks.get(i);
            int index = i;
            Optional<R> result = storedBrick.map(brick -> action.apply(brick, index));
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }
}