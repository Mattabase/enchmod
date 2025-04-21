package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.data.component.ItemExperienceDataComponent;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.*;

public class NewEnchantingTableScreen extends AbstractContainerScreen<NewEnchantingTableMenu> {

    private static final ResourceLocation BACKGROUND_1_TEXTURE = EnchMod.path("textures/gui/container/new_enchantment_table_1.png");
    private static final ResourceLocation LAPIS_SLOT_TEXTURE = EnchMod.path("lapis_slot");
    private static final ResourceLocation BOOK_CLOSED_TEXTURE = EnchMod.path("book_closed");
    private static final ResourceLocation BOOK_OPEN_TEXTURE = EnchMod.path("book_open");
    private static final ResourceLocation ENCHANT_SLOT_DISABLED_TEXTURE = EnchMod.path("enchant_slot_disabled");
    private static final ResourceLocation ENCHANT_SLOT_EMPTY_TEXTURE = EnchMod.path("enchant_slot_empty");
    private static final ResourceLocation XP_BAR_DISABLED_TEXTURE = EnchMod.path("xp_bar_disabled");
    private static final ResourceLocation XP_BAR_BACKGROUND_TEXTURE = EnchMod.path("xp_bar_background");
    private static final ResourceLocation EMPTY_SCRIBBLE_TEXTURE = EnchMod.path("empty_scribble");
    private static final ResourceLocation XP_BAR_FILL_TEXTURE = EnchMod.path("xp_bar_fill");
    private static final WidgetSprites UPGRADE_BUTTON_SPRITES = new WidgetSprites(
            EnchMod.path("upgrade_button"),
            EnchMod.path("upgrade_button_highlight")
    );
    private static final WidgetSprites REROLL_BUTTON_SPRITES = new WidgetSprites(
            EnchMod.path("reroll_button"),
            EnchMod.path("reroll_button_disabled"),
            EnchMod.path("reroll_button_highlight"),
            EnchMod.path("reroll_button_disabled")
    );
    private static final List<Component> UPGRADE_SLOT_TOOLTIP = List.of(
            Component.translatable("enchmod.container.enchant.upgrade")
    );
    private static final List<Component> REROLL_SLOT_TOOLTIP = List.of(
            Component.translatable("enchmod.container.enchant.reroll"),
            Component.translatable("enchmod.container.enchant.reroll.bookshelves")
    );
    private static final RandomSource random = RandomSource.create();

    private final Button upgradeButton;
    private final Button rerollButton;
    private final List<AbstractWidget> bookGridWidgets = new ArrayList<>();
    private final Deque<AbstractWidget> lastClickedBricks = new ArrayDeque<>();

    private final NewEnchantingTableMenu menu;
    private int clientSideSyncCounter = 0;

    private Runnable tooltipDraw;

    public NewEnchantingTableScreen(NewEnchantingTableMenu container, Inventory inventory, Component title) {
        super(container, inventory, Component.translatable("container.enchant"));
        imageWidth = 176;
        imageHeight = 242;
        inventoryLabelY = 149;
        menu = container;

        upgradeButton = addRenderableWidget(new TooltipImageButton(
                this,
                UPGRADE_SLOT_TOOLTIP,
                0,
                0,
                18,
                18,
                UPGRADE_BUTTON_SPRITES,
                this::upgradeButtonClicked
        ));
        rerollButton = addRenderableWidget(new TooltipImageButton(
                this,
                REROLL_SLOT_TOOLTIP,
                0,
                0,
                18,
                18,
                REROLL_BUTTON_SPRITES,
                this::rerollButtonClicked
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
    protected void renderTooltip(GuiGraphics guiGraphics, int x, int y) {
        super.renderTooltip(guiGraphics, x, y);
        if (tooltipDraw != null) {
            tooltipDraw.run();
            tooltipDraw = null;
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float pPartialTick, int pMouseX, int pMouseY) {
        graphics.blit(BACKGROUND_1_TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        renderItemExperienceBar(graphics);

        if (menu.getEnchantItemSlot().hasItem()) {
            graphics.blitSprite(LAPIS_SLOT_TEXTURE, leftPos + menu.getLapisSlot().x - 1, topPos + menu.getLapisSlot().y, 18, 23);
            graphics.blitSprite(BOOK_OPEN_TEXTURE, leftPos + 22, topPos + 15, 132, 69);
            renderItemEnchantBricks(graphics, pMouseX, pMouseY);
        } else {
            graphics.blitSprite(BOOK_CLOSED_TEXTURE, leftPos + 53, topPos + 17, 69, 71);
            removeBookWidgets();
        }
    }

    @Override
    protected void containerTick() {
        menu.getLapisSlot().setActive(menu.getEnchantItemSlot().hasItem());

        EnchantmentBrickDataComponent bricks = menu.getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, new EnchantmentBrickDataComponent(null, 0));
        upgradeButton.setFocused(false);
        upgradeButton.active = upgradeButton.visible = menu.getEnchantItemSlot().hasItem() && bricks.capacity() < EnchantmentBrickDataComponent.MAX_SLOTS;
        upgradeButton.setX(leftPos + 7 + bricks.capacity() * 18);
        upgradeButton.setY(topPos + menu.getEnchantItemSlot().y + 27);

        rerollButton.setFocused(false);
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

    @SuppressWarnings("DataFlowIssue")
    private void upgradeButtonClicked(Button button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, NewEnchantingTableMenu.UPGRADE_BUTTON);
    }

    @SuppressWarnings("DataFlowIssue")
    private void rerollButtonClicked(Button button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, NewEnchantingTableMenu.REROLL_BUTTON);
    }

    @SuppressWarnings("DataFlowIssue")
    private void enchantBrickClicked(int row, Button brickButton) {
        // first 2 buttons are reserved, so handle 2 + row
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 2 + row);
        lastClickedBricks.push(brickButton);
    }

    private void renderItemEnchantBricks(GuiGraphics graphics, int pMouseX, int pMouseY) {
        EnchantmentBrickDataComponent bricks = menu.getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);

        int slotX = leftPos + 7;
        int y = topPos + menu.getEnchantItemSlot().y + 27;

        for (int i = 0; i < EnchantmentBrickDataComponent.MAX_SLOTS; i++) {
            ResourceLocation texture = i < bricks.capacity() ? ENCHANT_SLOT_EMPTY_TEXTURE : ENCHANT_SLOT_DISABLED_TEXTURE;
            graphics.blitSprite(texture, leftPos + 7 + i * 18, y, 18, 18);
        }

        for (Optional<EnchantmentBrick> entry : bricks.entries()) {
            if (entry.isEmpty()) {
                slotX += 18;
                continue;
            }

            EnchantmentBrick enchantBrick = entry.get();
            int width = enchantBrick.shapeType().getWidthInPixels();
            int xPos = slotX + 1;
            int yPos = y + 1;
            graphics.blitSprite(enchantBrick.icon(), xPos, yPos, width, 16);
            if (isHovering(pMouseX, pMouseY, xPos, yPos, width, 16)) {
                ItemStack stack = enchantBrick.asEnchantmentBook(1);
                renderTooltipLater(graphics, stack, pMouseX, pMouseY);
            }
            slotX += width + 2;
        }
    }

    private void renderItemExperienceBar(GuiGraphics graphics) {
        int x = leftPos + 7;
        int y = topPos + menu.getEnchantItemSlot().y + 39;
        float itemXp = menu.getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(0)).xp();
        int slots = menu.getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), EnchantmentBrickDataComponent.EMPTY).capacity();

        if (!menu.getEnchantItemSlot().hasItem() || slots == EnchantmentBrickDataComponent.MAX_SLOTS) {
            graphics.blitSprite(XP_BAR_DISABLED_TEXTURE, x, y, 162, 5);
            return;
        }

        float neededXp = Config.slotUpgradeCosts[slots];
        graphics.blitSprite(XP_BAR_BACKGROUND_TEXTURE, x, y, 162, 5);
        graphics.blitSprite(XP_BAR_FILL_TEXTURE, 162, 5, 0, 0, x, y, (int) (itemXp / neededXp * 162), 5);
    }

    protected void renderTooltipLater(GuiGraphics guiGraphics, ItemStack stack, int x, int y) {
        renderTooltipLater(guiGraphics, getTooltipFromContainerItem(stack), stack.getTooltipImage(), x, y);
    }

    protected void renderTooltipLater(GuiGraphics guiGraphics, List<Component> components, int x, int y) {
        renderTooltipLater(guiGraphics, components, Optional.empty(), x, y);
    }

    protected void renderTooltipLater(GuiGraphics guiGraphics, List<Component> components, Optional<TooltipComponent> tooltipComponent, int x, int y) {
        tooltipDraw = () -> guiGraphics.renderTooltip(font, components, tooltipComponent, x, y);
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
            EnchantmentBrick enchantmentBrick = EnchantmentBrick.getEnchantmentNetworkedBrick(registryAccess, enchantmentId);
            int x = leftPos + (i < bookRows.length / 2 ? 29 : 95);
            int y = topPos + 21 + (i % (bookRows.length / 2) * 18);

            int offset = random.nextInt(0, 1 + (EnchantmentBrick.MAX_WIDTH - enchantmentBrick.shapeType().getWidthInSlots()));

            for (int j = offset; j < offset + enchantmentBrick.shapeType().getWidthInSlots(); j++)
                occupied[i % (bookRows.length / 2)][j + (i < bookRows.length / 2 ? 0 : 3)] = true;

            x += 18 * offset;

            int finalI = i;
            bookGridWidgets.add(
                    new EnchantmentBrickButton(
                            this, enchantmentBrick, x, y,
                            button -> enchantBrickClicked(finalI, button)
                    )
            );
        }
        fillWithScribbles(occupied);

        for (AbstractWidget widget : bookGridWidgets)
            addRenderableWidget(widget);
    }

    private void fillWithScribbles(boolean[][] occupied) {
        int attempts = random.nextInt(15, 30);
        boolean[] rowHasDoodle = new boolean[menu.getBookRows().length];

        outerLoop:
        for (int i = 0; i < attempts; i++) {
            int y = random.nextInt(3);
            int roll = random.nextInt(10);

            if (roll < 2) {
                int width = random.nextInt(1, 3);
                int x = switch (width) {
                    case 1 -> new int[] { 0, 2, 3, 5 }[random.nextInt(4)];
                    case 2 -> new int[] { 0, 1, 3, 4 }[random.nextInt(4)];
                    case 3 -> random.nextBoolean() ? 0 : 3;
                    default -> throw new IllegalStateException("Illegal width: " + width);
                };

                int doodleIndex = (x < 3 ? 0 : 3) + y;
                if (rowHasDoodle[doodleIndex])
                    continue;

                for (int j = x; j < x + width; j++) {
                    if (j >= 6 || occupied[y][j])
                        continue outerLoop;
                }

                for (int j = x; j < x + width; j++)
                    occupied[y][j] = true;

                rowHasDoodle[doodleIndex] = true;
                bookGridWidgets.add(new DoodleWidget(
                    leftPos + (x < 3 ? 29 : 95) + (x % 3) * 18,
                    topPos + 21 + y * 18,
                    width * 18,
                    16,
                    width
                ));
            }
            else {
                int x = random.nextInt(6);
                if (occupied[y][x])
                    continue;

                occupied[y][x] = true;

                bookGridWidgets.add(new RuneScribbleWidget(
                    leftPos + 1 + (x < 3 ? 29 : 95) + (x % 3) * 18,
                    topPos + 22 + y * 18,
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
                empty.setY(topPos + 21 + y * 18);
                bookGridWidgets.add(empty);
            }
        }
    }
    public static boolean isHovering(int mouseX, int mouseY, int posX, int posY, int width, int height) {
        return mouseX > posX && mouseX < posX + width && mouseY > posY && mouseY < posY + height;
    }
}
