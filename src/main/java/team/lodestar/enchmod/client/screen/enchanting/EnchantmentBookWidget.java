package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.*;
import net.minecraft.resources.*;
import net.minecraft.util.*;
import org.jetbrains.annotations.*;
import org.joml.Vector2i;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.lodestone.helpers.RandomHelper;

import java.util.*;

public class EnchantmentBookWidget extends BrickHolderWidget {

    private static final ResourceLocation BOOK_CLOSED_TEXTURE = EnchMod.path("book_closed");
    private static final ResourceLocation BOOK_OPEN_TEXTURE = EnchMod.path("book_open");
    private static final RandomSource RANDOM = RandomSource.create();

    private List<Optional<EnchantmentBrick>> bricks = new ArrayList<>();
    private final List<BookDecal> decals = new ArrayList<>();
    private final boolean[][] occupied = new boolean[3][6];

    private boolean isOpen = false;

    public EnchantmentBookWidget(NewEnchantingTableScreen screen, int x, int y) {
        super(screen, x, y, 69, 71);
    }

    public void setBricks(List<Optional<EnchantmentBrick>> rowBricks) {
        bricks = new ArrayList<>(18);
        for (int i = 0; i < 18; i++) {
            bricks.add(Optional.empty());
        }

        int seed = rowBricks.stream()
                .map(opt -> opt.map(Object::hashCode).orElse(0))
                .reduce(1, (a, b) -> 31 * a + b);

        for (int row = 0; row < rowBricks.size(); row++) {
            if (rowBricks.get(row).isPresent()) {
                EnchantmentBrick brick = rowBricks.get(row).get();
                RANDOM.setSeed(Objects.hash(seed, row));
                int column = RandomHelper.randomBetween(RANDOM, 0, 3 - brick.shapeType().getWidthInSlots());
                bricks.set(row * 3 + column, Optional.of(brick));
            }
        }

        for (boolean[] booleans : occupied) {
            Arrays.fill(booleans, false);
        }
        decals.clear();
        updateBricks();
        fillWithScribbles();
    }

    public void setOpen(boolean open) {
        this.isOpen = open;
    }

    @Override
    public List<Optional<StoredEnchantmentBrick>> getStoredEnchantmentBricks() {
        return bricks.stream().map(o -> o.map(StoredEnchantmentBrick::new)).toList();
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
    public int getFocusedSlotIndex(int mouseX, int mouseY) {
        int localX = mouseX - (getX() + 6);
        int localY = mouseY - (getY() + 6);

        if (localY >= 54) {
            return -1;
        }
        else if (localX >= 68) {
            localX -= 68;
            localY += 54;
        }

        int column = localX / 18;
        int row = localY / 18;

        if (column < 0 || column >= 3 || row < 0 || row >= 6) {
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
    public boolean canInsertBrick(int slot, int width) {
        if (slot < 0 || slot >= 18) {
            return false;
        }
        int row = slot / 3;

        List<Optional<EnchantmentBrick>> enchantmentBricks = getEnchantmentBricks();
        boolean canInsert = true;
        for (int i = slot; i < slot + width; i++) {
            if (i >= 18 || enchantmentBricks.get(i).isPresent() || row != i / 3) {
                canInsert = false;
                break;
            }
        }
        return canInsert;
    }

    @Override
    protected void selectBrick(int index) {
        selectedBrick = index;
        screen.heldBrickSlot = index / 3;
        screen.heldBrick = getEnchantmentBricks().get(selectedBrick).orElse(null);
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        if (isOpen) {
            guiGraphics.blitSprite(BOOK_OPEN_TEXTURE, getX(), getY(), 132, 69);
            for (BookDecal decal : decals) {
                decal.render(guiGraphics);
            }
            super.renderWidget(guiGraphics, pMouseX, pMouseY, partial);
        } else {
            guiGraphics.blitSprite(BOOK_CLOSED_TEXTURE, getX() + 31, getY() + 2, 69, 71);
        }
    }

    private void fillWithScribbles() {
        int attempts = RANDOM.nextInt(15, 30);
        boolean[] rowHasDoodle = new boolean[6];

        outerLoop:
        for (int i = 0; i < attempts; i++) {
            int y = RANDOM.nextInt(3);
            int roll = RANDOM.nextInt(10);

            if (roll < 2) {
                int widthInSlots = RANDOM.nextInt(1, 3);
                int x = switch (widthInSlots) {
                    case 1 -> new int[]{0, 2, 3, 5}[RANDOM.nextInt(4)];
                    case 2 -> new int[]{0, 1, 3, 4}[RANDOM.nextInt(4)];
                    case 3 -> RANDOM.nextBoolean() ? 0 : 3;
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
                decals.add(new BookDoodle(
                        getX() + (x < 3 ? 6 : 74) + (x % 3) * 18,
                        getY() + 6 + y * 18, widthInSlots
                ));
            } else {
                int x = RANDOM.nextInt(6);
                if (occupied[y][x])
                    continue;

                occupied[y][x] = true;
                decals.add(new BookRune(
                        getX() + (x < 3 ? 6 : 74) + (x % 3) * 18,
                        getY() + 6 + y * 18
                ));
            }
        }

        for (int y = 0; y < occupied.length; y++) {
            for (int x = 0; x < occupied[y].length; x++) {
                if (occupied[y][x])
                    continue;
                decals.add(new BookDecal(EnchMod.path("empty_scribble"),
                        getX() + (x < 3 ? 6 : 74) + (x % 3) * 18,
                        getY() + 6 + y * 18
                ));
            }
        }
    }

    public static class BookDecal {
        protected final ResourceLocation texture;
        protected final int x;
        protected final int y;

        public BookDecal(ResourceLocation texture, int x, int y) {
            this.texture = texture;
            this.x = x;
            this.y = y;
        }

        public void render(GuiGraphics guiGraphics) {
            guiGraphics.blitSprite(texture, x, y, 16, 16);
        }
    }

    public static class BookDoodle extends BookDecal {
        private final int widthInSlots;
        private final int variant;

        public BookDoodle(int x, int y, int widthInSlots, int variant) {
            super(EnchMod.path("doodles"), x, y);
            this.widthInSlots = widthInSlots;
            this.variant = variant;
        }

        public BookDoodle(int x, int y, int widthInSlots) {
            this(x, y, widthInSlots, RANDOM.nextInt(widthInSlots == 1 ? 7 : 3));
        }

        @Override
        public void render(GuiGraphics guiGraphics) {
            int doodleWidth = (widthInSlots == 1 ? 16 : 34);
            guiGraphics.blitSprite(texture, 112, 32, doodleWidth * variant, 16 * (widthInSlots - 1), x, y, 0, doodleWidth, 16);
        }
    }

    public static class BookRune extends BookDecal {
        private final int[] variants = new int[4];

        public BookRune(int x, int y) {
            super(EnchMod.path("runes"), x, y);
            Arrays.fill(variants, -1);
            int scribbles = RANDOM.nextInt(2, variants.length + 1);

            for (int i = 0; i < scribbles; i++)
                variants[i] = RANDOM.nextInt(25);
        }

        @Override
        public void render(GuiGraphics guiGraphics) {
            for (int i = 0; i < variants.length; i++) {
                if (variants[i] == -1)
                    continue;

                int scribbleX = x + i % 2 * 8;
                int scribbleY = y + i / 2 * 8;
                guiGraphics.blitSprite(texture, 150, 7, variants[i] * 6, 0, scribbleX, scribbleY, 0, 5, 7);
            }
        }
    }
}