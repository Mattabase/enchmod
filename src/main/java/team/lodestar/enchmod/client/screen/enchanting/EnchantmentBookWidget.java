package team.lodestar.enchmod.client.screen.enchanting;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.*;
import org.jetbrains.annotations.*;
import org.joml.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.client.renderer.*;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipType;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.enchmod.common.network.payloads.serverbound.EnchantmentTableMoveBrickPayload;
import team.lodestar.lodestone.modules.core.easing.Easing;

import java.awt.*;
import java.lang.Math;
import java.util.*;
import java.util.List;

public class EnchantmentBookWidget extends BrickHolderWidget {

    private static final RandomSource RANDOM = RandomSource.create();
    private static final float OPEN_ANIMATION_SPEED = 0.03f;
    private static final float PAGE_TURN_SPEED = 0.0045f;
    private static final int CLOSED_CENTER_X_OFFSET = -33;

    private List<Optional<EnchantmentBrick>> bricks = new ArrayList<>();
    private final List<List<BookPageDecal>> pageDecals = new ArrayList<>();

    private final List<Optional<EnchantmentBrick>> currentDisplayBricks = new ArrayList<>();
    private final List<Optional<EnchantmentBrick>> targetDisplayBricks = new ArrayList<>();

    private int currentSpread = 1;
    private int targetSpread = 1;
    private int pendingTargetSpread = 1;
    private float pageTurnProgress = 1.0f;
    private boolean waitingForRerollBricks = false;

    private boolean isOpen = false;
    private float openProgress = 0.0f;

    public EnchantmentBookWidget(NewEnchantingTableScreen screen, int x, int y) {
        super(screen, x, y, 69, 71);
    }

    public void setBricks(List<Optional<EnchantmentBrick>> bricks, int scribbleSeed) {
        this.bricks = bricks;

        pageDecals.clear();
        updateBricksFromItem();
        fillWithScribbles(scribbleSeed);

        List<Optional<EnchantmentBrick>> normalized = new ArrayList<>(getEnchantmentBricks());

        if (waitingForRerollBricks) {
            targetDisplayBricks.clear();
            targetDisplayBricks.addAll(normalized);

            targetSpread = pendingTargetSpread;
            pageTurnProgress = 0.0f;
            waitingForRerollBricks = false;
        } else if (pageTurnProgress < 1.0f) {
            targetDisplayBricks.clear();
            targetDisplayBricks.addAll(normalized);
        } else {
            currentDisplayBricks.clear();
            currentDisplayBricks.addAll(normalized);

            targetDisplayBricks.clear();
            targetDisplayBricks.addAll(normalized);
        }
    }

    public void setOpen(boolean open) {
        this.isOpen = open;
    }

    public void startRandomPageTurn() {
        int maxSpread = Math.max(1, NewEnchantingTableMenu.PAGE_COUNT - 1);

        if (pageTurnProgress < 1.0f) {
            currentSpread = targetSpread;
            currentDisplayBricks.clear();
            currentDisplayBricks.addAll(new ArrayList<>(targetDisplayBricks));
            pageTurnProgress = 1.0f;
        }

        int nextSpread = currentSpread;
        while (nextSpread == currentSpread) {
            nextSpread = RANDOM.nextInt(1, maxSpread + 1);
        }

        pendingTargetSpread = nextSpread;
        waitingForRerollBricks = true;
    }

    @Override
    public List<Optional<EnchantmentBrickStorage>> getStoredEnchantmentBricks() {
        return bricks.stream().map(o -> o.map(EnchantmentBrickStorage::new)).toList();
    }

    @Override
    public Vector2i getSlotPosition(int index) {
        int row = index / 3;
        int column = index % 3;
        var pos = new Vector2i(getX() + 6 + column * 18, getY() + 6 + row * 18);
        if (row >= 3) {
            pos.add(68, -54);
        }
        return pos;
    }

    @Override
    public int getFocusedSlot(int mouseX, int mouseY) {
        int localX = mouseX - (getX() + 6);
        int localY = mouseY - (getY() + 6);

        if (localY >= 54 || localY < 0) {
            return -1;
        }
        else if (localX >= 68) {
            localX -= 68;
            localY += 54;
        }

        int column = localX / 18;
        int row = localY / 18;

        if (column < 0 || column >= 3 || row < 0) {
            return -1;
        }

        int index = row * 3 + column;

        int slotX = column * 18;
        int slotY = row * 18;
        if (localX >= slotX && localX < slotX + 18 && localY >= slotY && localY < slotY + 18) {
            return index;
        }

        return -1;
    }

    @Override
    public int getInsertionIndex(int mouseX, int mouseY) {
        return -1;
    }

    @Override
    public boolean canInsertBrick(int slot, EnchantmentBrick brick) {
        int width = brick.shape().getWidthInSlots();

        if (slot < 0 || slot >= 18) {
            return false;
        }
        int insertionIndex = getBrickIndexFromSlot(slot);
        if (insertionIndex != screen.heldBrickSlot && insertionIndex != -1) {
            return false;
        }
        int row = slot / 3;

        List<Optional<EnchantmentBrick>> enchantmentBricks = getEnchantmentBricks();
        if (enchantmentBricks.isEmpty()) {
            return false;
        }

        for (int i = slot; i < slot + width; i++) {
            if (i >= 18 || row != i / 3) {
                return false;
            }
            Optional<EnchantmentBrick> optional = enchantmentBricks.get(i);
            if (optional.isPresent() && !optional.get().equals(screen.getHeldBrick())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public EnchantmentTableMoveBrickPayload.BrickLocation getBrickLocation() {
        return EnchantmentTableMoveBrickPayload.BrickLocation.BOOK;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        tickOpenAnimation();
        tickPageTurnAnimation();
        renderBook(guiGraphics, pMouseX, pMouseY, partial);
        if (openProgress > 0.95f && pageTurnProgress >= 1.0f) {
            renderBookTooltips(guiGraphics, pMouseX, pMouseY);
        }
    }

    private void tickOpenAnimation() {
        float target = isOpen ? 1.0f : 0.0f;
        openProgress = Mth.lerp(OPEN_ANIMATION_SPEED, openProgress, target);

        if (Math.abs(openProgress - target) < 0.0025f) {
            openProgress = target;
        }
    }

    private void tickPageTurnAnimation() {
        if (!isOpen) {
            pageTurnProgress = 1.0f;
            targetSpread = currentSpread;
            pendingTargetSpread = currentSpread;
            waitingForRerollBricks = false;
            return;
        }

        if (pageTurnProgress >= 1.0f) {
            return;
        }

        pageTurnProgress = Math.min(1.0f, pageTurnProgress + PAGE_TURN_SPEED);

        if (pageTurnProgress >= 1.0f) {
            currentSpread = targetSpread;
            currentDisplayBricks.clear();
            currentDisplayBricks.addAll(new ArrayList<>(targetDisplayBricks));
            pageTurnProgress = 1.0f;
        }
    }

    private void renderBookTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int focusedBrick = getFocusedBrickIndex(mouseX, mouseY);

        executeForEachBrick((brick, index) -> {
            boolean focused = focusedBrick == index;
            boolean selected = selectedBrick == index;

            if (focused && !selected) {
                screen.renderTooltip(guiGraphics, brick, getBrickTooltipType(), getDisplayedEnchantmentLevel(brick, index), mouseX, mouseY);
            }

            return null;
        });
    }

    @Override
    public int getDisplayedEnchantmentLevel(EnchantmentBrick brick, int index) {
        return screen.getDisplayedEnchantmentLevel(brick.enchantment(), -1)+1;
    }

    @Override
    public EnchantmentTooltipType getBrickTooltipType() {
        return EnchantmentTooltipType.BOOK_RUNE;
    }

    private void renderBook(@NotNull GuiGraphics gui, int pMouseX, int pMouseY, float partial) {
        BookRenderer.render(currentDisplayBricks, targetDisplayBricks, pageDecals, openProgress, currentSpread, targetSpread, pageTurnProgress);

        RenderSystem.setShaderTexture(0, BookRenderer.getTarget().getColorTextureId());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        BufferBuilder bufferbuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        PoseStack.Pose last = gui.pose().last();
        Vector2ic size = BookRenderer.getTargetSize();
        int animatedXOffset = Mth.floor(Easing.LINEAR.lerp(openProgress, CLOSED_CENTER_X_OFFSET, 0));
        Vector2ic offset = new Vector2i(1+animatedXOffset, 5-BookRenderer.TARGET_PADDING_ABOVE);
        bufferbuilder.addVertex(last, getX() + offset.x(), getY() + offset.y(), 0).setUv(0,1);
        bufferbuilder.addVertex(last, getX() + offset.x(), getY() + size.y() + offset.y(), 0).setUv(0,0);
        bufferbuilder.addVertex(last, getX() + size.x() + offset.x(), getY() + size.y() + offset.y(), 0).setUv(1,0);
        bufferbuilder.addVertex(last, getX() + size.x() + offset.x(), getY() + offset.y(), 0).setUv(1,1);

        BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
    }

    private void fillWithScribbles(int scribbleSeed) {
        pageDecals.clear();

        for (int page = 0; page < NewEnchantingTableMenu.PAGE_COUNT; page++) {
            pageDecals.add(createPageScribbles(scribbleSeed, page));
        }
    }

    private List<BookPageDecal> createPageScribbles(int scribbleSeed, int pageIndex) {
        RandomSource random = RandomSource.create(Objects.hash(scribbleSeed, pageIndex));
        List<BookPageDecal> decals = new ArrayList<>();
        boolean[][] occupied = new boolean[3][6];

        int attempts = random.nextInt(15, 30);
        boolean[] rowHasDoodle = new boolean[6];

        outerLoop:
        for (int i = 0; i < attempts; i++) {
            int y = random.nextInt(3);
            int roll = random.nextInt(10);

            if (roll < 2) {
                int widthInSlots = random.nextInt(1, 3);
                int x = switch (widthInSlots) {
                    case 1 -> new int[]{0, 2, 3, 5}[random.nextInt(4)];
                    case 2 -> new int[]{0, 1, 3, 4}[random.nextInt(4)];
                    case 3 -> random.nextBoolean() ? 0 : 3;
                    default -> throw new IllegalStateException("Illegal width: " + widthInSlots);
                };

                int doodleIndex = (x < 3 ? 0 : 3) + y;
                if (rowHasDoodle[doodleIndex])
                    continue;

                for (int j = x; j < x + widthInSlots; j++) {
                    if (j >= 6 || occupied[y][j])
                        continue outerLoop;
                }

                for (int j = x; j < x + widthInSlots; j++)
                    occupied[y][j] = true;

                rowHasDoodle[doodleIndex] = true;

                int doodleWidth = widthInSlots == 1 ? 16 : 34;
                int variant = random.nextInt(widthInSlots == 1 ? 7 : 3);
                int slot = getBookSlotFromDecalGrid(x, y);
                decals.add(new BookPageDecal(EnchMod.path("doodles"), slot, doodleWidth, 16, 112, 32, doodleWidth * variant, 16 * (widthInSlots - 1)));
            } else {
                int x = random.nextInt(6);
                if (occupied[y][x])
                    continue;

                occupied[y][x] = true;
                int slot = getBookSlotFromDecalGrid(x, y);

                int[] variants = new int[]{-1, -1, -1, -1};
                int scribbles = random.nextInt(2, variants.length + 1);

                for (int j = 0; j < scribbles; j++) {
                    variants[j] = random.nextInt(25);
                }

                for (int j = 0; j < variants.length; j++) {
                    if (variants[j] == -1) {
                        continue;
                    }

                    int localX = j % 2 * 8;
                    int localY = j / 2 * 8;
                    decals.add(new BookPageDecal(EnchMod.path("runes"), slot, 5, 7, 150, 7, variants[j] * 6, 0, localX, localY));
                }
            }
        }

        for (int y = 0; y < occupied.length; y++) {
            for (int x = 0; x < occupied[y].length; x++) {
                if (occupied[y][x])
                    continue;
                decals.add(BookPageDecal.full(EnchMod.path("empty_scribble"), getBookSlotFromDecalGrid(x, y), 16, 16));
            }
        }
        return decals;
    }

    private static int getBookSlotFromDecalGrid(int x, int y) {
        return (x < 3 ? 0 : 9) + y * 3 + x % 3;
    }

    @Override
    protected Color getSlotHighlightColor() {
        return new Color(135, 120, 84);
    }
}