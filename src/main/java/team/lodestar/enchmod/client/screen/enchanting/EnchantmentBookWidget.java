package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.*;
import net.minecraft.resources.*;
import net.minecraft.util.*;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.enchanting.*;

import java.util.*;
import java.util.concurrent.atomic.*;

public class EnchantmentBookWidget extends BrickHolderWidget {

    private static final ResourceLocation BOOK_CLOSED_TEXTURE = EnchMod.path("book_closed");
    private static final ResourceLocation BOOK_OPEN_TEXTURE = EnchMod.path("book_open");
    private static final RandomSource RANDOM = RandomSource.create();

    private List<Optional<EnchantmentBrick>> bricks = new ArrayList<>();
    private final boolean[][] occupied = new boolean[3][6];
    private final List<BookDecal> decals = new ArrayList<>();

    public EnchantmentBookWidget(NewEnchantingTableScreen screen, int x, int y) {
        super(screen, x, y, 69, 71);
    }

    public void setBricks(List<Optional<EnchantmentBrick>> bricks) {
        this.bricks = bricks;

        for (boolean[] booleans : occupied) {
            Arrays.fill(booleans, false);
        }
        decals.clear();
        updateBrickWidgets();
        fillWithScribbles();
    }

    @Override
    public List<Optional<EnchantmentBrick>> getEnchantmentBricks() {
        return bricks;
    }

    @Override
    public void setBrickPosition(@Nullable EnchantmentBrick previousBrick, EnchantmentBrick brick, AtomicInteger x, AtomicInteger y, int index) {
        RANDOM.setSeed(Objects.hash(brick, index));
        int offset = RANDOM.nextInt(0, 1 + (EnchantmentBrick.MAX_WIDTH - brick.shapeType().getWidthInSlots()));
        x.set(getX() + (index < 3 ? 6 : 74) + offset * 18);
        y.set(getY() + 6 + (index % 3) * 18);

        for (int j = offset; j < offset + brick.shapeType().getWidthInSlots(); j++)
            occupied[index % 3][j + (index < 3 ? 0 : 3)] = true;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        if (isFocused()) {
            guiGraphics.blitSprite(BOOK_OPEN_TEXTURE, getX(), getY(), 132, 69);
            //TODO: abstract this to a method in BrickHolderWidget
            executeForEachBrick(b -> {
                var brick = b.brick;
                int width = brick.shapeType().getWidthInPixels();
                int x = b.getX();
                int y = b.getY();
                boolean isHeld = b.isHeld(this);
                boolean isFocused = b.isFocused(pMouseX, pMouseY);
                boolean canGrabBrick = screen.heldWidget == null;

                if (isHeld) {
                    y -= 2;
                } else if (canGrabBrick && isFocused) {
                    y -= 1;
                }
                guiGraphics.blitSprite(brick.icon(), x, y, width, 16);
                if (isFocused && canGrabBrick) {
                    ItemStack stack = brick.asEnchantmentBook(1);
                    screen.renderTooltipLater(guiGraphics, stack, pMouseX, pMouseY);
                }
                if (isHeld || canGrabBrick && isFocused) {
                    guiGraphics.blitSprite(brick.shapeType().getHighlightTexture(), x, y, width, 16);
                }
                return null;
            });
            for (BookDecal decal : decals) {
                decal.render(guiGraphics);
            }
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