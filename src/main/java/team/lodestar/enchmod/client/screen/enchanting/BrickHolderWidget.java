package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import org.joml.Vector2i;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipType;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.network.payloads.serverbound.EnchantmentTableMoveBrickPayload;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.*;
import java.util.*;
import java.util.List;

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
            screen.renderBrick(guiGraphics, b, pos.x, pos.y, focused, selected ? 0.5f : 1f);
            if (focused && !selected) {
                screen.renderTooltip(guiGraphics, b, getBrickTooltipType(), getDisplayedEnchantmentLevel(b, i), mouseX, mouseY);
            }
            return null;
        });
        if (screen.heldBrick != null) {
            int focusedSlot = getFocusedSlot(mouseX, mouseY);
            if (focusedBrick != focusedSlot) {
                var heldBrick = replaceInsertedEnchantment(focusedSlot, screen.heldBrick);
                if (canInsertBrick(focusedSlot, heldBrick)) {
                    Vector2i pos = getSlotPosition(focusedSlot);
                    var highlightTexture = heldBrick.shape().getHighlightTexture().withPrefix("textures/gui/sprites/").withSuffix(".png");
                    VFXBuilders.createScreen()
                            .setShader(GameRenderer::getPositionTexColorShader)
                            .setTexture(highlightTexture)
                            .setColor(getSlotHighlightColor())
                            .setPositionWithWidth(pos.x, pos.y, heldBrick.shape().getWidthInPixels(), 16)
                            .blit(guiGraphics);
                }
            }
        }
    }

    protected Color getSlotHighlightColor() {
        return Color.WHITE;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1) {
            deselectBrick();
        } else if (screen.heldBrick == null) {
            return trySelectBrick((int) mouseX, (int) mouseY);
        } else {
            return tryInsertBrick((int) mouseX, (int) mouseY, screen.heldBrick);
        }
        return false;
    }

    @Override
    protected final void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    protected abstract List<Optional<EnchantmentBrickStorage>> getStoredEnchantmentBricks();

    protected abstract Vector2i getSlotPosition(int index);

    public abstract int getFocusedSlot(int mouseX, int mouseY);

    public abstract int getInsertionIndex(int mouseX, int mouseY);

    public abstract boolean canInsertBrick(int slot, EnchantmentBrick brick);

    public abstract EnchantmentTableMoveBrickPayload.BrickLocation getBrickLocation();

    public abstract int getDisplayedEnchantmentLevel(EnchantmentBrick brick, int index);

    public abstract EnchantmentTooltipType getBrickTooltipType();

    public EnchantmentBrick replaceInsertedEnchantment(int slot, EnchantmentBrick brick) {
        return brick;
    }

    public List<Optional<EnchantmentBrick>> getEnchantmentBricks() {
        return bricks;
    }

    public int getFocusedBrickIndex(int mouseX, int mouseY) {
        return getBrickIndexFromSlot(getFocusedSlot(mouseX, mouseY));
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
                int width = brick.get().shape().getWidthInSlots();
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

    /**
     * Ensures parity between displayed bricks and the item's stored bricks
     * Called after any change in data
     */
    public void updateBricksFromItem() {
        bricks.clear();
        var itemBricks = getStoredEnchantmentBricks();
        if (itemBricks.isEmpty()) {
            return;
        }
        for (Optional<EnchantmentBrickStorage> entry : itemBricks) {
            if (entry.isEmpty()) {
                bricks.add(Optional.empty());
                continue;
            }
            var storedBrick = entry.get();
            if (storedBrick.isInvalid()) { //Safeguard against empty enchantment holders
                bricks.add(Optional.empty());
                continue;
            }
            var enchantment = storedBrick.getEnchantmentBrick();
            bricks.add(enchantment);
        }
    }

    /**
     * Tries to grab a brick from the widget
     * @param mouseX self-explanatory
     * @param mouseY self-explanatory
     * @return whether a brick was selected or not
     */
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

    /**
     * Tries to insert the specified brick into the appropriate slot based on mouse coordinates
     * @param mouseX self-explanatory
     * @param mouseY self-explanatory
     * @param brick The brick to insert
     * @return whether a brick was inserted or not
     */
    protected boolean tryInsertBrick(int mouseX, int mouseY, EnchantmentBrick brick) {
        int index = getFocusedSlot(mouseX, mouseY);
        if (index == -1) {
            return false;
        }
        var modified = replaceInsertedEnchantment(index, brick);
        if (canInsertBrick(index, modified)) {
            insertBrick(index, modified);
            return true;
        }
        return false;
    }

    /**
     * Selects a brick from the given brick index
     * @param index The index of the brick
     */
    protected void selectBrick(int index) {
        if (index >= 0 && index < getEnchantmentBricks().size()) {
            selectedBrick = index;
            screen.heldBrick = getEnchantmentBricks().get(selectedBrick).orElse(null);
            screen.heldBrickSlot = index;
            screen.heldBrickLocation = getBrickLocation();
        }
    }

    /**
     * Inserts a brick into the given brick index
     * @param index The index to insert the brick at
     * @param brick The brick to insert
     */
    protected void insertBrick(int index, EnchantmentBrick brick) {
        screen.moveBrick(brick, screen.heldBrickSlot, screen.heldBrickLocation, index, getBrickLocation());
        deselectBrick();
    }

    /**
     * Deselects the held brick assuming one is grabbed
     */
    protected void deselectBrick() {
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