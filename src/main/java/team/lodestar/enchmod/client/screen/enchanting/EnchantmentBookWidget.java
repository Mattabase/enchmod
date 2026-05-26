package team.lodestar.enchmod.client.screen.enchanting;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.*;
import org.jetbrains.annotations.*;
import org.joml.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.client.model.BookModel;
import team.lodestar.enchmod.client.renderer.*;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipType;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.enchmod.common.network.payloads.serverbound.EnchantmentTableMoveBrickPayload;
import team.lodestar.enchmod.registry.client.ModModels;
import team.lodestar.lodestone.modules.core.easing.Easing;

import java.awt.*;
import java.lang.Math;
import java.util.*;
import java.util.List;

public class EnchantmentBookWidget extends BrickHolderWidget {

    private static final RandomSource RANDOM = RandomSource.create();
    private static final float OPEN_ANIMATION_RATE = 0.2f;
    private static final int MIN_REROLL_DISTANCE = 6;
    private static final int OPEN_FLIP_DISTANCE = 5;
    private static final int CLOSED_CENTER_X_OFFSET = -33;

    private static final float FLIP_DURATION_BASE_TICKS = 11.0f;
    private static final float FLIP_DURATION_FALLOFF = 1f;
    private static final float FLIP_MIN_DURATION_TICKS = 9.0f;
    private static final float FLIP_MAX_DURATION_TICKS = 26.0f;

    private static final int PAGE_COUNT = NewEnchantingTableMenu.PAGE_COUNT;
    private static final int SLOTS_PER_FACE = BookModel.SLOTS_PER_FACE;

    private List<Optional<EnchantmentBrick>> bricks = new ArrayList<>();
    private int scribbleSeed = 0;

    private final List<List<Optional<EnchantmentBrick>>> leafLeftBricks = new ArrayList<>();
    private final List<List<Optional<EnchantmentBrick>>> leafRightBricks = new ArrayList<>();
    private final List<List<BookPageDecal>> leafLeftDecals = new ArrayList<>();
    private final List<List<BookPageDecal>> leafRightDecals = new ArrayList<>();

    private int currentSpread = 1;
    private int targetSpread = 1;
    private int pendingTargetSpread = 1;
    private float pageTurnProgress = 1.0f;
    private boolean rerollPending = false;

    private int oldSpread = -1;
    private boolean oldSpreadWasSeen = false;

    private boolean isOpen = false;
    private float openProgress = 0.0f;

    private static BlockPos snapshotPos = null;
    private static boolean snapshotOpen = false;
    private static float snapshotOpenProgress = 0.0f;
    private static int snapshotCurrentSpread = 1;
    private static int snapshotScribbleSeed = 0;

    public EnchantmentBookWidget(NewEnchantingTableScreen screen, int x, int y) {
        super(screen, x, y, 69, 71);
        for (int i = 0; i < PAGE_COUNT; i++) {
            leafLeftBricks.add(emptyFace());
            leafRightBricks.add(emptyFace());
            leafLeftDecals.add(new ArrayList<>());
            leafRightDecals.add(new ArrayList<>());
        }

        BlockPos pos = tablePos();
        if (pos != null && pos.equals(snapshotPos)) {
            isOpen = snapshotOpen;
            openProgress = snapshotOpenProgress;
            currentSpread = snapshotCurrentSpread;
            targetSpread = snapshotCurrentSpread;
            scribbleSeed = snapshotScribbleSeed;
        }
    }

    private BlockPos tablePos() {
        return screen.getMenu() instanceof NewEnchantingTableMenu menu ? menu.getEnchantingTablePos() : null;
    }

    private static List<Optional<EnchantmentBrick>> emptyFace() {
        List<Optional<EnchantmentBrick>> face = new ArrayList<>(SLOTS_PER_FACE);
        for (int i = 0; i < SLOTS_PER_FACE; i++) {
            face.add(Optional.empty());
        }
        return face;
    }

    public void setBricks(List<Optional<EnchantmentBrick>> bricks, int scribbleSeed) {
        this.bricks = bricks;
        this.scribbleSeed = scribbleSeed;

        updateBricksFromItem();

        List<Optional<EnchantmentBrick>> normalized = new ArrayList<>(getEnchantmentBricks());

        if (rerollPending && pendingTargetSpread != currentSpread) {
            targetSpread = pendingTargetSpread;
            pageTurnProgress = 0.0f;
            rerollPending = false;

            generateDoodlesForRange(currentSpread, targetSpread, currentSpread);
            writeSpreadBricks(targetSpread, normalized);

            oldSpread = currentSpread;
            oldSpreadWasSeen = false;
        } else if (pageTurnProgress < 1.0f) {
            rerollPending = false;
            writeSpreadBricks(targetSpread, normalized);
        } else {
            rerollPending = false;
            targetSpread = currentSpread;
            pageTurnProgress = 1.0f;
            if (spreadHasNoDoodles(currentSpread)) {
                generateDoodlesForSpread(currentSpread);
            }
            if (isOpen) {
                writeSpreadBricks(currentSpread, normalized);
            } else {
                clearSpreadBricks(currentSpread);
            }
        }
    }

    private boolean spreadHasNoDoodles(int spread) {
        boolean leftEmpty = !validLeaf(spread - 1) || leafLeftDecals.get(spread - 1).isEmpty();
        boolean rightEmpty = !validLeaf(spread) || leafRightDecals.get(spread).isEmpty();
        return leftEmpty && rightEmpty;
    }

    public void setOpen(boolean open) {
        if (open && !this.isOpen) {
            this.isOpen = true;
            startOpenFlip();
            return;
        }
        this.isOpen = open;
        if (!open) {
            clearSnapshot();
        }
    }

    private void saveSnapshot() {
        snapshotPos = tablePos();
        snapshotOpen = isOpen;
        snapshotOpenProgress = openProgress;
        snapshotCurrentSpread = currentSpread;
        snapshotScribbleSeed = scribbleSeed;
    }

    public static void clearSnapshot() {
        snapshotPos = null;
        snapshotOpen = false;
        snapshotOpenProgress = 0.0f;
        snapshotCurrentSpread = 1;
        snapshotScribbleSeed = 0;
    }

    private void startOpenFlip() {
        if (pageTurnProgress < 1.0f) {
            return;
        }

        resetToFront();

        int landing = Math.min(1 + OPEN_FLIP_DISTANCE, PAGE_COUNT - 1);
        if (landing <= currentSpread) {
            return;
        }

        List<Optional<EnchantmentBrick>> live = new ArrayList<>(getEnchantmentBricks());
        generateDoodlesForRange(currentSpread, landing, -1);
        clearSpreadBricks(currentSpread);
        writeSpreadBricks(landing, live);

        targetSpread = landing;
        pageTurnProgress = 0.0f;
        oldSpread = -1;
    }

    public void startRandomPageTurn() {
        if (pageTurnProgress < 1.0f) {
            currentSpread = targetSpread;
            pageTurnProgress = 1.0f;
        }

        resetToFront();
        pendingTargetSpread = pickForwardSpread();
        rerollPending = true;
    }

    private void resetToFront() {
        if (currentSpread != 1) {
            List<Optional<EnchantmentBrick>> live = new ArrayList<>(getEnchantmentBricks());
            List<BookPageDecal> leftDecals = new ArrayList<>(leafLeftDecals.get(currentSpread - 1));
            List<BookPageDecal> rightDecals = new ArrayList<>(leafRightDecals.get(currentSpread));

            clearSpreadBricks(currentSpread);
            writeSpreadBricks(1, live);
            leafLeftDecals.set(0, leftDecals);
            leafRightDecals.set(1, rightDecals);
        }
        currentSpread = 1;
        targetSpread = 1;
        oldSpread = -1;
    }

    private int pickForwardSpread() {
        int lo = 1 + MIN_REROLL_DISTANCE;
        int hi = PAGE_COUNT - 1;
        if (lo > hi) {
            return hi;
        }
        return lo + RANDOM.nextInt(hi - lo + 1);
    }

    private void writeSpreadBricks(int spread, List<Optional<EnchantmentBrick>> normalized) {
        List<Optional<EnchantmentBrick>> left = emptyFace();
        List<Optional<EnchantmentBrick>> right = emptyFace();
        for (int i = 0; i < SLOTS_PER_FACE; i++) {
            left.set(i, slotOrEmpty(normalized, i));
            right.set(i, slotOrEmpty(normalized, i + SLOTS_PER_FACE));
        }
        if (validLeaf(spread - 1)) leafLeftBricks.set(spread - 1, left);
        if (validLeaf(spread)) leafRightBricks.set(spread, right);
    }

    private void clearSpreadBricks(int spread) {
        if (validLeaf(spread - 1)) leafLeftBricks.set(spread - 1, emptyFace());
        if (validLeaf(spread)) leafRightBricks.set(spread, emptyFace());
    }

    private static Optional<EnchantmentBrick> slotOrEmpty(List<Optional<EnchantmentBrick>> list, int index) {
        if (list != null && index >= 0 && index < list.size() && list.get(index) != null) {
            return list.get(index);
        }
        return Optional.empty();
    }

    private boolean validLeaf(int leaf) {
        return leaf >= 0 && leaf < PAGE_COUNT;
    }

    private void generateDoodlesForSpread(int spread) {
        if (validLeaf(spread - 1)) leafLeftDecals.set(spread - 1, createFaceScribbles(spread - 1, true));
        if (validLeaf(spread)) leafRightDecals.set(spread, createFaceScribbles(spread, false));
    }

    private void generateDoodlesForRange(int fromSpread, int toSpread, int preserveSpread) {
        int lo = Math.min(fromSpread, toSpread);
        int hi = Math.max(fromSpread, toSpread);
        for (int s = lo; s <= hi; s++) {
            if (validLeaf(s - 1) && s - 1 != preserveSpread - 1) {
                leafLeftDecals.set(s - 1, createFaceScribbles(s - 1, true));
            }
            if (validLeaf(s) && s != preserveSpread) {
                leafRightDecals.set(s, createFaceScribbles(s, false));
            }
        }
    }

    private List<BookPageDecal> createFaceScribbles(int leaf, boolean leftFace) {
        RandomSource random = RandomSource.create(Objects.hash(scribbleSeed, leaf, leftFace));
        List<BookPageDecal> decals = new ArrayList<>();
        boolean[][] occupied = new boolean[3][3];

        int attempts = random.nextInt(8, 16);
        boolean[] rowHasDoodle = new boolean[3];

        outerLoop:
        for (int i = 0; i < attempts; i++) {
            int y = random.nextInt(3);
            int roll = random.nextInt(10);

            if (roll < 2) {
                int widthInSlots = random.nextInt(1, 3);
                int x = random.nextInt(3 - widthInSlots + 1);

                if (rowHasDoodle[y])
                    continue;
                for (int j = x; j < x + widthInSlots; j++) {
                    if (j >= 3 || occupied[y][j])
                        continue outerLoop;
                }
                for (int j = x; j < x + widthInSlots; j++)
                    occupied[y][j] = true;
                rowHasDoodle[y] = true;

                int doodleWidth = widthInSlots == 1 ? 16 : 34;
                int variant = random.nextInt(widthInSlots == 1 ? 7 : 3);
                int slot = y * 3 + x;
                decals.add(new BookPageDecal(EnchMod.path("doodles"), slot, doodleWidth, 16, 112, 32, doodleWidth * variant, 16 * (widthInSlots - 1)));
            } else {
                int x = random.nextInt(3);
                if (occupied[y][x])
                    continue;
                occupied[y][x] = true;
                int slot = y * 3 + x;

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
                decals.add(BookPageDecal.full(EnchMod.path("empty_scribble"), y * 3 + x, 16, 16));
            }
        }
        return decals;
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
        float deltaTicks = Minecraft.getInstance().getTimer().getRealtimeDeltaTicks();

        tickOpenAnimation(deltaTicks);
        tickPageTurnAnimation(deltaTicks);
        renderBook(guiGraphics, pMouseX, pMouseY, partial);
        if (openProgress > 0.95f && pageTurnProgress >= 1.0f) {
            renderBookTooltips(guiGraphics, pMouseX, pMouseY);
        }
        if (isOpen) {
            saveSnapshot();
        }
    }

    private void tickOpenAnimation(float deltaTicks) {
        float target = isOpen ? 1.0f : 0.0f;
        float rate = 1.0f - (float) Math.exp(-OPEN_ANIMATION_RATE * deltaTicks);
        openProgress = Mth.lerp(rate, openProgress, target);

        if (Math.abs(openProgress - target) < 0.0025f) {
            openProgress = target;
        }
    }

    private void tickPageTurnAnimation(float deltaTicks) {
        if (!isOpen) {
            pageTurnProgress = 1.0f;
            targetSpread = currentSpread;
            pendingTargetSpread = currentSpread;
            rerollPending = false;
            refreshOldSpread();
            return;
        }

        if (pageTurnProgress >= 1.0f) {
            refreshOldSpread();
            return;
        }

        int flips = Math.abs(targetSpread - currentSpread);
        pageTurnProgress = Math.min(1.0f, pageTurnProgress + deltaTicks / flipDurationTicks(flips));

        refreshOldSpread();

        if (pageTurnProgress >= 1.0f) {
            currentSpread = targetSpread;
        }
    }

    private static float flipDurationTicks(int flips) {
        float scaled = FLIP_DURATION_BASE_TICKS * (float) Math.pow(Math.max(1, flips), FLIP_DURATION_FALLOFF);
        return Mth.clamp(scaled, FLIP_MIN_DURATION_TICKS, FLIP_MAX_DURATION_TICKS);
    }

    private void refreshOldSpread() {
        if (oldSpread < 0) {
            return;
        }
        if (BookRenderer.isSpreadVisible(PAGE_COUNT, currentSpread, targetSpread, Mth.clamp(pageTurnProgress, 0.0f, 1.0f), oldSpread)) {
            oldSpreadWasSeen = true;
            return;
        }
        if (oldSpreadWasSeen) {
            generateDoodlesForSpread(oldSpread);
            clearSpreadBricks(oldSpread);
            oldSpread = -1;
            oldSpreadWasSeen = false;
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
        BookModel book = ModModels.BOOK;
        for (int leaf = 0; leaf < PAGE_COUNT; leaf++) {
            book.setLeftFaceBricks(leaf, leafLeftBricks.get(leaf));
            book.setRightFaceBricks(leaf, leafRightBricks.get(leaf));
            book.setLeftFaceDecals(leaf, leafLeftDecals.get(leaf));
            book.setRightFaceDecals(leaf, leafRightDecals.get(leaf));
        }

        BookRenderer.render(openProgress, currentSpread, targetSpread, Mth.clamp(pageTurnProgress, 0.0f, 1.0f));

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

    @Override
    protected Color getSlotHighlightColor() {
        return new Color(135, 120, 84);
    }
}