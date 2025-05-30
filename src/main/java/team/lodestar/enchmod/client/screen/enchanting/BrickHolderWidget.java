package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import team.lodestar.enchmod.common.enchanting.*;

import javax.annotation.*;
import java.util.*;
import java.util.concurrent.atomic.*;

public abstract class BrickHolderWidget extends AbstractWidget {

    public final NewEnchantingTableScreen screen;
    public int selectedBrick = -1;

    protected List<Optional<BrickWidget>> brickWidgets = new ArrayList<>();

    public BrickHolderWidget(NewEnchantingTableScreen screen, int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        this.screen = screen;
    }

    protected abstract List<Optional<StoredEnchantmentBrick>> getStoredEnchantmentBricks();

    protected abstract void setBrickPosition(@Nullable StoredEnchantmentBrick previousBrick, StoredEnchantmentBrick brick, AtomicInteger x, AtomicInteger y, int index);

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        executeForEachBrick(b -> {
            screen.renderBrick(guiGraphics, b, true, mouseX, mouseY);
            return null;
        });
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (screen.heldWidget == null) {
            return trySelectBrick((int) mouseX, (int) mouseY);
        } else {
            return false;
        }
    }

    @Override
    protected final void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    public void updateBrickWidgets() {
        brickWidgets.clear();
        var itemBricks = getStoredEnchantmentBricks();
        if (itemBricks.isEmpty()) {
            return;
        }
        AtomicInteger brickX = new AtomicInteger(getX());
        AtomicInteger brickY = new AtomicInteger(getX());
        StoredEnchantmentBrick previousBrick = null;
        for (int i = 0; i < itemBricks.size(); i++) {
            Optional<StoredEnchantmentBrick> entry = itemBricks.get(i);
            if (entry.isEmpty()) {
                brickWidgets.add(Optional.empty());
                continue;
            }
            var brick = entry.get();
            if (brick.isEmpty()) {
                brickWidgets.add(Optional.empty());
                continue;
            }
            var enchantment = brick.getEnchantment();
            var curse = brick.getCurse();

            setBrickPosition(previousBrick, brick, brickX, brickY, i);
            if (enchantment.isPresent()) {
                BrickWidget widget = new BrickWidget(enchantment.get(), i, brickX.get(), brickY.get());
                curse.ifPresent(widget::addCurse);
                brickWidgets.add(Optional.of(widget));
            }
            else if (curse.isPresent()) {
                brickWidgets.add(Optional.of(new BrickWidget(curse.get(), i, brickX.get(), brickY.get())));
            }
            previousBrick = brick;
        }
    }

    protected final List<Optional<BrickWidget>> getBrickWidgets() {
        return brickWidgets;
    }

    protected <R> Optional<R> executeForEachBrick(BrickAction<R> action) {
        List<Optional<BrickWidget>> bricks = getBrickWidgets();
        for (Optional<BrickWidget> storedBrick : bricks) {
            final Optional<R> result = storedBrick.map(action::apply);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    public int getFocusedIndex(int mouseX, int mouseY) {
        return executeForEachBrick(b -> {
            if (b.isFocused(mouseX, mouseY)) {
                return b.index;
            }
            return null;
        }).orElse(-1);
    }

    protected int getInsertionIndex(int mouseX, int mouseY) {
        //TODO: this goes into the enchantmentBelt widget
        Optional<Integer> index = executeForEachBrick(b -> {
            if (b.isFocused(mouseX, mouseY, 8)) {
                boolean right = mouseX > b.getX() + (b.brick.shapeType().getWidthInPixels() * 0.7f);
                return b.index + (right ? 1 : 0);
            }
            return null;
        });
        if (index.isEmpty() && !getBrickWidgets().isEmpty()) {
            index = getBrickWidgets().getLast().map(b -> b.index +1);
        }
        return index.orElse(-1);
    }

    protected boolean trySelectBrick(int mouseX, int mouseY) {
        int focusedBrick = getFocusedIndex(mouseX, mouseY);
        if (focusedBrick != -1) {
            selectBrick(focusedBrick);
            return true;
        }
        return false;
    }

    protected void selectBrick(int index) {
        if (index >= 0 && index < getBrickWidgets().size()) {
            selectedBrick = index;
            screen.heldWidget = getBrickWidgets().get(selectedBrick).orElse(null);
        }
    }

    @FunctionalInterface
    public interface BrickAction<R> {
        R apply(BrickWidget brick);
    }

    //Shhh, I'm not an actual Widget, but don't tell anyone okay?
    public static class BrickWidget {

        public final EnchantmentBrick brick;
        public EnchantmentBrick curse;
        public final int index;
        private final int x;
        private final int y;
        public int relativeX = 0;
        public int relativeY = 0;

        public BrickWidget(EnchantmentBrick brick, int index, int x, int y) {
            this.brick = brick;
            this.index = index;
            this.x = x;
            this.y = y;
        }

        public BrickWidget addCurse(EnchantmentBrick curse) {
            this.curse = curse;
            return this;
        }

        public boolean isFocused(int mouseX, int mouseY) {
            return NewEnchantingTableScreen.isHovering(mouseX, mouseY, getX(), getY(), brick.shapeType().getWidthInPixels(), 16);
        }

        //This method could be more exact
        public boolean isFocused(int mouseX, int mouseY, int extraSpace) {
            return NewEnchantingTableScreen.isHovering(mouseX, mouseY, getX()-extraSpace/2, getY()-4, brick.shapeType().getWidthInPixels()+extraSpace, 24);
        }

        public boolean isHeld(BrickHolderWidget widget) {
            return isHeld(widget.screen);
        }

        public boolean isHeld(NewEnchantingTableScreen screen) {
            return equals(screen.heldWidget);
        }

        public int getWidth() {
            return brick.shapeType().getWidthInPixels();
        }

        public int getWidthAndOffset() {
            return getWidth() + 2;
        }

        public int getX() {
            return x + relativeX;
        }

        public int getY() {
            return y + relativeY;
        }
    }
}