package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.ModContent;
import team.lodestar.enchmod.common.EnchantmentBrick;
import team.lodestar.enchmod.common.item.component.ItemEnchantmentBricks;
import team.lodestar.enchmod.common.item.component.ItemExperience;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.enchmod.listeners.NewEnchantmentDataReloadListener;

import java.util.*;

public class NewEnchantingTableScreen extends AbstractContainerScreen<NewEnchantingTableMenu> {

    private static final ResourceLocation BACKGROUND_1_TEXTURE = EnchMod.in("textures/gui/container/new_enchantment_table_1.png");
    private static final ResourceLocation LAPIS_SLOT_TEXTURE = EnchMod.in("lapis_slot");
    private static final ResourceLocation BOOK_CLOSED_TEXTURE = EnchMod.in("book_closed");
    private static final ResourceLocation BOOK_OPEN_TEXTURE = EnchMod.in("book_open");
    private static final ResourceLocation ENCHANT_SLOT_DISABLED_TEXTURE = EnchMod.in("enchant_slot_disabled");
    private static final ResourceLocation ENCHANT_SLOT_EMPTY_TEXTURE = EnchMod.in("enchant_slot_empty");
    private static final ResourceLocation XP_BAR_DISABLED_TEXTURE = EnchMod.in("xp_bar_disabled");
    private static final ResourceLocation XP_BAR_BACKGROUND_TEXTURE = EnchMod.in("xp_bar_background");
    private static final ResourceLocation EMPTY_SCRIBBLE_TEXTURE = EnchMod.in("empty_scribble");
    private static final ResourceLocation XP_BAR_FILL_TEXTURE = EnchMod.in("xp_bar_fill");
    private static final WidgetSprites ENCHANT_SLOT_UPGRADE_SPRITES = new WidgetSprites(
        EnchMod.in("upgrade_button"),
        EnchMod.in("upgrade_button_highlight")
    );
    private static final WidgetSprites REROLL_BUTTON_SPRITES = new WidgetSprites(
        EnchMod.in("reroll_button"),
        EnchMod.in("reroll_button_disabled"),
        EnchMod.in("reroll_button"),
        EnchMod.in("reroll_button_disabled")
    );
    private static final Random rand = new Random();

    private final Button upgradeButton;
    private final Button rerollButton;
    private List<AbstractWidget> bookGridWidgets = new ArrayList<>();
    private Deque<AbstractWidget> lastClickedBricks = new ArrayDeque<>();

    private final NewEnchantingTableMenu menu;
    private int clientSideSyncCounter = 0;

    public NewEnchantingTableScreen(NewEnchantingTableMenu container, Inventory inventory, Component title) {
        super(container, inventory, title);

        title = Component.literal("the better enchanting screen");
        imageWidth = 176;
        imageHeight = 235;
        inventoryLabelY = 142;
        menu = container;

        upgradeButton = addRenderableWidget(new ImageButton(
            0,
            0,
            18,
            18,
            ENCHANT_SLOT_UPGRADE_SPRITES,
            button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, NewEnchantingTableMenu.UPGRADE_BUTTON)
        ));

        rerollButton = addRenderableWidget(new ImageButton(
            0,
            0,
            18,
            18,
            REROLL_BUTTON_SPRITES,
            button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, NewEnchantingTableMenu.REROLL_BUTTON)
        ));

        containerTick(); // tick the screen once, otherwise we get a single frame where everything looks out of place
    }

    @Override
    public void render(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(graphics, pMouseX, pMouseY, pPartialTick);
        super.render(graphics, pMouseX, pMouseY, pPartialTick);

        this.renderTooltip(graphics, pMouseX, pMouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float pPartialTick, int pMouseX, int pMouseY) {
        graphics.blit(BACKGROUND_1_TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        renderItemExperienceBar(graphics);

        if (menu.getEnchantItemSlot().hasItem()) {
            graphics.blitSprite(LAPIS_SLOT_TEXTURE, leftPos + menu.getLapisSlot().x - 1, topPos + menu.getLapisSlot().y, 18, 23);
            graphics.blitSprite(BOOK_OPEN_TEXTURE, leftPos + 22, topPos + 8, 132, 69);
            renderItemEnchantBricks(graphics);
        }
        else {
            graphics.blitSprite(BOOK_CLOSED_TEXTURE, leftPos + 53, topPos + 10, 69, 71);
            removeBookWidgets();
        }
    }

    private void renderItemEnchantBricks(GuiGraphics graphics) {
        ItemEnchantmentBricks bricks = menu.getEnchantItemSlot().getItem().getOrDefault(ModContent.ENCHANTMENT_BRICKS, ItemEnchantmentBricks.EMPTY);

        int slotX = leftPos + 7;
        int y = topPos + menu.getEnchantItemSlot().y + 20;

        for (int i = 0; i < ItemEnchantmentBricks.MAX_SLOTS; i++) {
            ResourceLocation texture = i < bricks.capacity() ? ENCHANT_SLOT_EMPTY_TEXTURE : ENCHANT_SLOT_DISABLED_TEXTURE;
            graphics.blitSprite(texture, leftPos + 7 + i * 18, y, 18, 18);
        }

        for (int i = 0; i < bricks.capacity(); i++) {
            Optional<EnchantmentBrick> brick = bricks.entries().get(i);
            if (brick.isEmpty()) {
                slotX += 18;
                continue;
            }

            EnchantmentBrick enchantBrick = brick.get();
            int width = enchantBrick.shapeType().getWidthInPixels();
            graphics.blitSprite(enchantBrick.icon(), slotX + 1, y + 1, width, 16);
            slotX += width + 2;
        }
    }

    private void renderItemExperienceBar(GuiGraphics graphics) {
        int x = leftPos + 7;
        int y = topPos + menu.getEnchantItemSlot().y + 39;
        float itemXp = menu.getEnchantItemSlot().getItem().getOrDefault(ModContent.ITEM_EXPERIENCE.get(), new ItemExperience(0)).xp();
        int slots = menu.getEnchantItemSlot().getItem().getOrDefault(ModContent.ENCHANTMENT_BRICKS.get(), ItemEnchantmentBricks.EMPTY).capacity();

        if (!menu.getEnchantItemSlot().hasItem() || slots == ItemEnchantmentBricks.MAX_SLOTS) {
            graphics.blitSprite(XP_BAR_DISABLED_TEXTURE, x, y, 162, 5);
            return;
        }

        float neededXp = Config.slotUpgradeCosts[slots];
        graphics.blitSprite(XP_BAR_BACKGROUND_TEXTURE, x, y, 162, 5);
        graphics.blitSprite(XP_BAR_FILL_TEXTURE, 162, 5, 0, 0, x, y, (int) (itemXp / neededXp * 162), 5);
    }

    @Override
    protected void containerTick() {
        menu.getLapisSlot().setActive(menu.getEnchantItemSlot().hasItem());

        ItemEnchantmentBricks bricks = menu.getEnchantItemSlot().getItem().getOrDefault(ModContent.ENCHANTMENT_BRICKS, new ItemEnchantmentBricks(null, 0));
        upgradeButton.active = upgradeButton.visible = menu.getEnchantItemSlot().hasItem() && bricks.capacity() < ItemEnchantmentBricks.MAX_SLOTS;
        upgradeButton.setX(leftPos + 7 + bricks.capacity() * 18);
        upgradeButton.setY(topPos + menu.getEnchantItemSlot().y + 20);

        rerollButton.visible = menu.getLapisSlot().isActive();
        rerollButton.active = rerollButton.visible && menu.getLapisSlot().hasItem();
        rerollButton.setX(leftPos + menu.getLapisSlot().x + 19);
        rerollButton.setY(topPos + menu.getLapisSlot().y);

        handleMessagesFromServer();
    }

    private void handleMessagesFromServer() {
        int syncDiff = menu.getSyncCounter() - clientSideSyncCounter;

        switch (syncDiff) {
            case 1 -> onReroll();
            case 2 -> onEnchantSuccess();
        }

        clientSideSyncCounter = menu.getSyncCounter();
    }

    private void onReroll() {
        createNewBookWidgets();
    }

    private void onEnchantSuccess() {
        removeWidget(lastClickedBricks.removeFirst());
    }

    private void removeBookWidgets() {
        for (AbstractWidget widget : bookGridWidgets)
            removeWidget(widget);

        bookGridWidgets.clear();
    }

    private void createNewBookWidgets() {
        removeBookWidgets();

        int[] bookRows = menu.getBookRows();
        boolean[][] occupied = new boolean[3][6];

        for (int i = 0; i < bookRows.length; i++) {
            if (bookRows[i] < 0)
                continue;

            int enchantmentId = bookRows[i];
            RegistryAccess registryAccess = getMinecraft().player.registryAccess();
            EnchantmentBrick enchantmentBrick = NewEnchantmentDataReloadListener.getEnchantmentShape(registryAccess, enchantmentId);
            int x = leftPos + (i < bookRows.length / 2 ? 29 : 95);
            int y = topPos + 14 + (i % (bookRows.length / 2) * 18);

            int offset = rand.nextInt(0, 1 + (EnchantmentBrick.MAX_WIDTH - enchantmentBrick.shapeType().getWidthInSlots()));

            for (int j = offset; j < offset + enchantmentBrick.shapeType().getWidthInSlots(); j++)
                occupied[i % (bookRows.length / 2)][j + (i < bookRows.length / 2 ? 0 : 3)] = true;

            x += 18 * offset;

            int finalI = i;
            bookGridWidgets.add(
                new ImageButton(
                    x,
                    y,
                    enchantmentBrick.shapeType().getWidthInPixels(),
                    16,
                    new WidgetSprites(enchantmentBrick.icon(), enchantmentBrick.icon()),
                    button -> enchantBrickClicked(finalI, button)
                )
            );
        }

        fillWithScribbles(occupied);

        for (AbstractWidget widget : bookGridWidgets)
            addRenderableWidget(widget);
    }

    private void fillWithScribbles(boolean[][] occupied) {
        int attempts = rand.nextInt(15, 30);
        boolean[] rowHasDoodle = new boolean[menu.getBookRows().length];

        outerLoop:
        for (int i = 0; i < attempts; i++) {
            int y = rand.nextInt(3);
            int roll = rand.nextInt(10);

            if (roll < 2) {
                int width = rand.nextInt(1, 3);
                int x = switch (width) {
                    case 1 -> new int[] { 0, 2, 3, 5 }[rand.nextInt(4)];
                    case 2 -> new int[] { 0, 1, 3, 4 }[rand.nextInt(4)];
                    case 3 -> rand.nextBoolean() ? 0 : 3;
                    default -> throw new IllegalStateException("Illegal width: " + width);
                };

                if (rowHasDoodle[(x < 3 ? 0 : 3) + y])
                    continue;

                for (int j = x; j < x + width; j++) {
                    if (j >= 6 || occupied[y][j])
                        continue outerLoop;
                }

                for (int j = x; j < x + width; j++)
                    occupied[y][j] = true;

                rowHasDoodle[(x < 3 ? 0 : 3) + y] = true;
                bookGridWidgets.add(new DoodleWidget(
                    leftPos + (x < 3 ? 29 : 95) + (x % 3) * 18,
                    topPos + 14 + y * 18,
                    width * 18,
                    16,
                    width
                ));
            }
            else {
                int x = rand.nextInt(6);
                if (occupied[y][x])
                    continue;

                occupied[y][x] = true;

                bookGridWidgets.add(new RuneScribbleWidget(
                    leftPos + 1 + (x < 3 ? 29 : 95) + (x % 3) * 18,
                    topPos + 15 + y * 18,
                    width * 18,
                    16
                ));
            }
        }

        for (int y = 0; y < occupied.length; y++) {
            for (int x = 0; x < occupied[y].length; x++) {
                if (occupied[y][x])
                    continue;

                ImageWidget empty = ImageWidget.sprite(16, 16, EMPTY_SCRIBBLE_TEXTURE);
                empty.setX(leftPos + (x < 3 ? 29 : 95) + (x % 3) * 18);
                empty.setY(topPos + 14 + y * 18);
                bookGridWidgets.add(empty);
            }
        }
    }

    private void enchantBrickClicked(int row, Button brickButton) {
        // first 2 buttons are reserved, so handle 2 + row
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 2 + row);
        lastClickedBricks.push(brickButton);
    }
}
