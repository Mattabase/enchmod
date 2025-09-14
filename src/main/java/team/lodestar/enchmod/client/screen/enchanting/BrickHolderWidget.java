package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.joml.Vector2i;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.network.payloads.EnchantmentTableMoveBrickPayload;

import java.util.*;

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
            boolean selected = selectedBrick == i;
            Vector2i pos = getSlotPosition(i);
            if (selected) {
                pos.add(0, -2);
            }
            screen.renderBrick(guiGraphics, b, pos.x, pos.y, focused, focused, mouseX, mouseY);
            return null;
        });
        if (focusedBrick == -1 && screen.heldBrick != null) {
            int focusedSlot = getFocusedSlotIndex(mouseX, mouseY);
            if (canInsertBrick(focusedSlot, screen.heldBrick)) {
                Vector2i pos = getSlotPosition(focusedSlot);
                guiGraphics.blitSprite(screen.heldBrick.shapeType().getHighlightTexture(), pos.x, pos.y, screen.heldBrick.shapeType().getWidthInPixels(), 16);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1) {
            deselectBrick();
        }
        else if (screen.heldBrick == null) {
            return trySelectBrick((int) mouseX, (int) mouseY);
        } else {
            return tryPutBrick((int) mouseX, (int) mouseY, screen.heldBrick);
        }
        return false;
    }

    @Override
    protected final void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    protected abstract List<Optional<StoredEnchantmentBrick>> getStoredEnchantmentBricks();

    protected abstract Vector2i getSlotPosition(int index);

    public abstract int getFocusedSlotIndex(int mouseX, int mouseY);

    public abstract int getInsertionIndex(int mouseX, int mouseY);

    public abstract boolean canInsertBrick(int slot, EnchantmentBrick brick);

    public abstract EnchantmentTableMoveBrickPayload.BrickLocation getBrickLocation();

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
        for (Optional<StoredEnchantmentBrick> entry : itemBricks) {
            if (entry.isEmpty()) {
                bricks.add(Optional.empty());
                continue;
            }
            var storedBrick = entry.get();
            if (storedBrick.isInvalid()) {
                bricks.add(Optional.empty());
                continue;
            }
            var enchantment = storedBrick.getEnchantment();
            var curse = storedBrick.getCurse();
            if (enchantment.isPresent()) {
                bricks.add(enchantment);
            } else if (curse.isPresent()) {
                // TODO: Add curse here
            }
        }
    }

    protected boolean trySelectBrick(int mouseX, int mouseY) {
        int index = getFocusedBrickIndex(mouseX, mouseY);
        if (index != -1) {
            if (index >= 0 && index < getEnchantmentBricks().size()) {
                selectBrick(index);
                return true;
            }
        }
        return false;
    }

    protected boolean tryPutBrick(int mouseX, int mouseY, EnchantmentBrick brick) {
        int index = getFocusedSlotIndex(mouseX, mouseY);
        if (index != -1 && canInsertBrick(index, brick)) {
            putBrick(index, brick);
            return true;
        }
        return false;
    }

    protected void selectBrick(int index) {
        if (index >= 0 && index < getEnchantmentBricks().size()) {
            selectedBrick = index;
            screen.heldBrick = getEnchantmentBricks().get(selectedBrick).orElse(null);
            screen.heldBrickSlot = index;
            screen.heldBrickLocation = getBrickLocation();
        }
    }

    protected void deselectBrick() {
        if (screen.heldBrick != null && selectedBrick != -1) {
            selectedBrick = -1;
            screen.heldBrick = null;
            screen.heldBrickSlot = -1;
            screen.heldBrickLocation = null;
        }
    }

    protected void putBrick(int index, EnchantmentBrick brick) {
        screen.moveBrick(brick, screen.heldBrickSlot, screen.heldBrickLocation, index, getBrickLocation());
        selectedBrick = -1;
        screen.heldBrick = null;
        screen.heldBrickSlot = -1;
        screen.heldBrickLocation = null;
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