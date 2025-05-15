package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.*;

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

    public void createBrickWidgets() {
        brickWidgets.clear();
        var data = screen.getMenu().getEnchantItemSlot().getItem().get(ModDataComponents.ENCHANTMENT_BRICKS);
        if (data != null) {
            var itemBricks = data.entries();
            AtomicInteger brickX = new AtomicInteger(getX());
            AtomicInteger brickY = new AtomicInteger(getX());
            EnchantmentBrick previousBrick = null;
            for (int i = 0; i < itemBricks.size(); i++) {
                Optional<EnchantmentBrick> entry = itemBricks.get(i);
                if (entry.isEmpty()) {
                    continue;
                }
                var brick = entry.get();
                setBrickPosition(previousBrick, brickX, brickY, i);
                brickWidgets.add(Optional.of(new BrickWidget(brick, i, brickX.get(), brickY.get())));
                previousBrick = brick;
            }
        }
    }

    public abstract void setBrickPosition(@Nullable EnchantmentBrick previousBrick, AtomicInteger x, AtomicInteger y, int index);

    public List<Optional<BrickWidget>> getBrickWidgets() {
        return brickWidgets;
    }

    public <R> Optional<R> executeForEachBrick(BrickAction<R> action) {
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

    public int getInsertionIndex(int mouseX, int mouseY) {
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

    public boolean trySelectBrick(int mouseX, int mouseY) {
        int focusedBrick = getFocusedIndex(mouseX, mouseY);
        if (focusedBrick != -1) {
            selectBrick(focusedBrick);
            return true;
        }
        return false;
    }

    public void selectBrick(int index) {
        if (index >= 0 && index < getBrickWidgets().size()) {
            selectedBrick = index;
            screen.heldWidget = getBrickWidgets().get(selectedBrick).orElse(null);
        }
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

    @FunctionalInterface
    public interface BrickAction<R> {
        R apply(BrickWidget brick);
    }

    //Shhh, I'm not an actual Widget, but don't tell anyone okay?
    public static class BrickWidget {

        public final EnchantmentBrick brick;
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

        public boolean isFocused(int mouseX, int mouseY) {
            return NewEnchantingTableScreen.isHovering(mouseX, mouseY, getX(), getY(), brick.shapeType().getWidthInPixels(), 16);
        }

        //This method could be more exact
        public boolean isFocused(int mouseX, int mouseY, int extraSpace) {
            return NewEnchantingTableScreen.isHovering(mouseX, mouseY, getX()-extraSpace/2, getY()-4, brick.shapeType().getWidthInPixels()+extraSpace, 24);
        }

        public boolean isHeld(EnchantmentBeltWidget widget) {
            return equals(widget.screen.heldWidget);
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