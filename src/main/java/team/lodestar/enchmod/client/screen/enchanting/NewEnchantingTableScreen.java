package team.lodestar.enchmod.client.screen.enchanting;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.*;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.screen.enchanting.button.TooltipImageButton;
import team.lodestar.enchmod.client.screen.enchanting.button.UpgradeButton;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipRenderer;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipType;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.data.component.ItemExperienceDataComponent;
import team.lodestar.enchmod.common.menu.*;
import team.lodestar.enchmod.common.network.payloads.serverbound.EnchantmentTableMoveBrickPayload;
import team.lodestar.enchmod.mixin_extras.EnchantingTableAccessor;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.registry.common.tag.*;
import team.lodestar.lodestone.systems.particle.builder.ScreenParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneScreenParticleRenderType;
import team.lodestar.lodestone.systems.particle.screen.ScreenParticleHolder;
import team.lodestar.lodestone.systems.particle.screen.ScreenParticleType;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static team.lodestar.enchmod.client.screen.enchanting.EnchantmentRenderHelper.*;

public class NewEnchantingTableScreen extends AbstractContainerScreen<NewEnchantingTableMenu> {

    private static final ResourceLocation BACKGROUND_1_TEXTURE = EnchMod.path("textures/gui/container/new_enchantment_table.png");
    private static final ResourceLocation LAPIS_SLOT_TEXTURE = EnchMod.path("lapis_slot");
    private static final ResourceLocation BOOK_CLOSED_TEXTURE = EnchMod.path("book_closed");
    private static final ResourceLocation BOOK_OPEN_TEXTURE = EnchMod.path("book_open");
    private static final ResourceLocation XP_BAR_DISABLED_TEXTURE = EnchMod.path("xp_bar_disabled");
    private static final ResourceLocation XP_BAR_BACKGROUND_TEXTURE = EnchMod.path("xp_bar_background");
    private static final ResourceLocation XP_BAR_BLINK_TEXTURE = EnchMod.path("xp_bar_blink");
    private static final ResourceLocation EMPTY_SCRIBBLE_TEXTURE = EnchMod.path("empty_scribble");
    private static final ResourceLocation XP_BAR_FILL_TEXTURE = EnchMod.path("xp_bar_fill");
    private static final ResourceLocation XP_BAR_PREVIEW_TEXTURE = EnchMod.path("xp_bar_preview");
    private static final WidgetSprites UPGRADE_BUTTON_SPRITES = new WidgetSprites(
            EnchMod.path("upgrade_button"),
            EnchMod.path("upgrade_button_highlight")
    );
    private static final ResourceLocation UPGRADE_BUTTON_HELD = EnchMod.path("upgrade_button_held");
    private static final WidgetSprites REROLL_BUTTON_SPRITES = new WidgetSprites(
            EnchMod.path("reroll_button"),
            EnchMod.path("reroll_button_disabled"),
            EnchMod.path("reroll_button_highlight"),
            EnchMod.path("reroll_button_disabled")
    );
    private static final List<Component> REROLL_SLOT_TOOLTIP = List.of(
            Component.translatable("enchmod.container.enchant.reroll"),
            Component.translatable("enchmod.container.enchant.reroll.bookshelves")
    );

    private final ScreenParticleHolder curseInkParticleHolderBack = new ScreenParticleHolder();
    private final ScreenParticleHolder curseInkParticleHolderFront = new ScreenParticleHolder();

    private Button upgradeButton;
    private Button rerollButton;

    private EnchantmentBookWidget enchantmentBook;
    private EnchantmentBeltWidget enchantmentBelt;
    private EnchantmentBeltWidget cursedBelt;

    protected ItemStack heldItem = ItemStack.EMPTY;

    private EnchantmentBrick heldBrick = null;
    protected int heldBrickSlot = -1;
    protected EnchantmentTableMoveBrickPayload.BrickLocation heldBrickLocation;
    protected BrickHolderWidget selectedHolder = null;
    public boolean upgradeButtonHeld = false;

    private Runnable tooltipDraw;

    private float itemXpFill = 0;
    private float oldItemXpFill = -1;
    private float itemXpPreview = 0;
    private boolean itemXpPreviewCalculated = false;
    private int xpBarBlinkTimer = 0;

    public PoseStack cachedGuiGraphicsPose = null;
    public double cachedMouseX = 0;
    public double cachedMouseY = 0;

    public NewEnchantingTableScreen(NewEnchantingTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 242;
        inventoryLabelY = 149;
    }

    @Override
    protected void init() {
        super.init();
        var itemSlot = menu.getEnchantItemSlot();
        var lapisSlot = menu.getLapisSlot();
        int beltX = leftPos + 7;
        int beltY = itemSlot.y;

        enchantmentBook = addRenderableWidget(new EnchantmentBookWidget(this, leftPos + 22, topPos + 15));
        enchantmentBelt = addRenderableWidget(new EnchantmentBeltWidget(this, beltX, topPos + beltY + 18));
        cursedBelt = addRenderableWidget(new CursedBeltWidget(this, beltX, topPos + beltY + 36));

        upgradeButton = addRenderableWidget(new UpgradeButton(
                this,
                0,
                topPos + itemSlot.y + 18,
                18,
                18,
                UPGRADE_BUTTON_SPRITES,
                UPGRADE_BUTTON_HELD,
                this::upgradeButtonClicked
        ));
        rerollButton = addRenderableWidget(new TooltipImageButton(
                this,
                REROLL_SLOT_TOOLTIP,
                leftPos + lapisSlot.x + 19,
                topPos + lapisSlot.y,
                18,
                18,
                REROLL_BUTTON_SPRITES,
                this::rerollButtonClicked
        ));
        createNewBookWidgets(menu.getBricks());
        enchantmentBelt.updateBricksFromItem();
        cursedBelt.updateBricksFromItem();
        heldItem = menu.getEnchantItemSlot().getItem();
        containerTick();
    }

    @Override
    protected void containerTick() {
        //TODO: This method is a mess! Sobs
        var lapisSlot = menu.getLapisSlot();
        boolean hasLapis = lapisSlot.hasItem();
        var itemSlot = menu.getEnchantItemSlot();
        var item = itemSlot.getItem();
        boolean hasItem = !item.isEmpty();
        boolean hasBook = item.is(LodestoneItemTags.ENCHANTMENT_HOLDER);
        var player = getMinecraft().player;
        boolean isCreative = player != null && player.isCreative();
        var bricks = item.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        int capacity = bricks.enchantments().getCapacity();
        boolean isMaxLevel = capacity >= WaywardItemEnchantmentsDataComponent.MAX_SLOTS;

        lapisSlot.setActive(hasItem);

        upgradeButton.setFocused(false);
        rerollButton.setFocused(false);
        enchantmentBook.setFocused(false);
        enchantmentBelt.setFocused(false);
        cursedBelt.setFocused(false);

        enchantmentBook.setOpen(hasItem);

        upgradeButton.active = hasItem && !hasBook && !isMaxLevel;
        upgradeButton.visible = upgradeButton.active;
        upgradeButton.setX(leftPos + 7 + capacity * 18);

        rerollButton.visible = rerollButton.active = (hasLapis || isCreative) && hasItem;

        enchantmentBelt.active = hasItem;
        enchantmentBelt.visible = enchantmentBelt.active;
        enchantmentBelt.tick();
        cursedBelt.active = isMaxLevel;
        cursedBelt.visible = cursedBelt.active;
        cursedBelt.tick();

        var oldHeldItem = heldItem;
        heldItem = menu.getEnchantItemSlot().getItem();
        if (heldItem != oldHeldItem) {
            enchantmentBelt.updateBricksFromItem();
            cursedBelt.updateBricksFromItem();
        }

        updateExperienceBarFill();

        if (upgradeButtonHeld) {
            if (player != null) {
                if (ModUtils.getTotalExperience(player) <= 0 && !player.isCreative()) {
                    releaseUpgradeButtonIfHeld();
                }
                else {
                    float pitch = (float) Math.pow(itemXpFill, 3f) * 0.5f + 0.75f;
                    player.playSound(ModSoundEvents.ENCHANTMENT_TABLE_FILL.get(), 1.0f, pitch);
                }
            }
        }
        curseInkParticleHolderBack.tick();
        curseInkParticleHolderFront.tick();
    }

    @Override
    public void render(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
        cachedGuiGraphicsPose = graphics.pose();
        super.render(graphics, pMouseX, pMouseY, pPartialTick);
        if ((heldBrick != null) && (!heldBrick.isCurse())) {
            int x = pMouseX - 8;
            int y = pMouseY - 10;
            renderBrick(graphics, heldBrick, x, y, false, false);
        }
        this.renderTooltip(graphics, pMouseX, pMouseY);
        curseInkParticleHolderBack.render();
        curseInkParticleHolderFront.render();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        releaseUpgradeButtonIfHeld();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);
        cachedMouseX = mouseX;
        cachedMouseY = mouseY;
    }

    @Override
    public void onClose() {
        releaseUpgradeButtonIfHeld();
        super.onClose();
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
        }
    }

    public void moveBrick(EnchantmentBrick brick, int oldSlot, EnchantmentTableMoveBrickPayload.BrickLocation oldLocation, int newSlot, EnchantmentTableMoveBrickPayload.BrickLocation newLocation) {
        BlockPos pos = menu.getEnchantingTablePos();
        PacketDistributor.sendToServer(new EnchantmentTableMoveBrickPayload(pos, brick, oldSlot, oldLocation, newSlot, newLocation));
    }

    public void confirmMove() {
        heldBrick = null;
        heldBrickSlot = -1;
    }

    public void createNewBookWidgets(List<Optional<EnchantmentBrick>> bricks) {
        Optional<EnchantingTableAccessor> table = getMenu().getEnchantingTable();
        int scribbleSeed = 0;
        if (table.isPresent()) {
            scribbleSeed = table.get().enchmod$getScribbleSeed();
        }
        enchantmentBook.setBricks(bricks, scribbleSeed);
    }

    @SuppressWarnings("DataFlowIssue")
    private void upgradeButtonClicked(Button button) {
        upgradeButtonHeld = true;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, NewEnchantingTableMenu.UPGRADE_BUTTON_PRESS);
    }

    @SuppressWarnings("DataFlowIssue")
    private void releaseUpgradeButtonIfHeld() {
        if (upgradeButtonHeld) {
            upgradeButtonHeld = false;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, NewEnchantingTableMenu.UPGRADE_BUTTON_RELEASE);
        }
    }

    public void onItemUpgrade() {
        upgradeButtonHeld = false;
        xpBarBlinkTimer = 4;
        itemXpPreviewCalculated = false;
    }

    @SuppressWarnings("DataFlowIssue")
    private void rerollButtonClicked(Button button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, NewEnchantingTableMenu.REROLL_BUTTON);
    }

    private void updateExperienceBarFill() {
        if (xpBarBlinkTimer > 0) xpBarBlinkTimer--;

        int playerXp = 0;
        if (getMinecraft().player != null) {
            playerXp = ModUtils.getTotalExperience(getMinecraft().player);
        }

        float xpFill = menu.getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(0)).xp();
        int slots = menu.getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), WaywardItemEnchantmentsDataComponent.EMPTY).getEnchantmentBeltCapacity();

        if (!menu.getEnchantItemSlot().hasItem() || slots >= WaywardItemEnchantmentsDataComponent.MAX_SLOTS) {
            itemXpFill = 0;
            oldItemXpFill = -1;
            itemXpPreview = 0;
            itemXpPreviewCalculated = false;
            return;
        }

        float neededXp = Config.slotUpgradeCosts[slots];

        float prevItemXpFill = itemXpFill;
        itemXpFill = xpFill / neededXp;
        if (oldItemXpFill == -1) {
            oldItemXpFill = itemXpFill;
        } else {
            oldItemXpFill = prevItemXpFill;
        }

        if (upgradeButton.isHovered() || upgradeButtonHeld) {
            if (!itemXpPreviewCalculated) {
                itemXpPreviewCalculated = true;
                float xpPreview = xpFill + playerXp;
                itemXpPreview = Math.min(xpPreview / neededXp, 1);
            }
        }
        else {
            itemXpPreviewCalculated = false;
        }
    }

    private void renderItemExperienceBar(GuiGraphics graphics) {
        Player player = getMinecraft().player;
        if (player == null) return;
        
        int x = leftPos + 7;
        int y = topPos + menu.getEnchantItemSlot().y + 39;
        int slots = menu.getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), WaywardItemEnchantmentsDataComponent.EMPTY).getEnchantmentBeltCapacity();

        if (!menu.getEnchantItemSlot().hasItem() || slots >= WaywardItemEnchantmentsDataComponent.MAX_SLOTS) {
            graphics.blitSprite(XP_BAR_DISABLED_TEXTURE, x, y, 162, 5);
            return;
        }
        if (xpBarBlinkTimer > 0) {
            graphics.blitSprite(XP_BAR_BLINK_TEXTURE, x, y, 162, 5);
            return;
        }

        graphics.blitSprite(XP_BAR_BACKGROUND_TEXTURE, x, y, 162, 5);
        float partial = getMinecraft().getTimer().getGameTimeDeltaPartialTick(false);
        if ((upgradeButton.isHovered() || upgradeButtonHeld) && itemXpPreviewCalculated && (!player.isCreative())) {
            graphics.blitSprite(XP_BAR_PREVIEW_TEXTURE, 162, 5, 0, 0, x, y, (int) (itemXpPreview * 162), 5);
        }
        float smoothItemXpFill = Mth.lerp(partial, oldItemXpFill, itemXpFill);
        graphics.blitSprite(XP_BAR_FILL_TEXTURE, 162, 5, 0, 0, x, y, (int) (smoothItemXpFill * 162), 5);
    }

    public void renderTooltip(GuiGraphics guiGraphics, EnchantmentBrick brick, EnchantmentTooltipType type, int displayedBrickLevel, int x, int y) {
        var stack = brick.asEnchantmentBook(displayedBrickLevel);
        tooltipDraw = () -> EnchantmentTooltipRenderer.renderTooltip(guiGraphics, stack, x, y, type, c -> c.withReferencedStack(heldItem).withDisplayLimit(brick.enchantment()));
    }

    public void renderTooltip(GuiGraphics guiGraphics, List<Component> components, int x, int y) {
        renderTooltip(guiGraphics, components, Optional.empty(), x, y);
    }

    public void renderTooltip(GuiGraphics guiGraphics, List<Component> components, Optional<TooltipComponent> tooltipComponent, int x, int y) {
        tooltipDraw = () -> guiGraphics.renderTooltip(font, components, tooltipComponent, x, y);
    }

    public int getDisplayedEnchantmentLevel(Holder<Enchantment> enchantment, int limitingIndex) {
        var bricks = new ArrayList<>(enchantmentBelt.bricks);
        bricks.addAll(cursedBelt.bricks);
        return getDisplayedEnchantmentLevel(bricks, enchantment, limitingIndex);
    }

    public static int getDisplayedEnchantmentLevel(List<Optional<EnchantmentBrick>> bricks, Holder<Enchantment> enchantment, int limitingIndex) {
        int level = 0;
        for (int i = 0; i < bricks.size(); i++) {
            if (limitingIndex != -1 && i > limitingIndex) {
                break;
            }
            var optional = bricks.get(i);
            if (optional.isEmpty()) {
                continue;
            }
            var otherBrick = optional.get();
            if (otherBrick.enchantment().equals(enchantment)) {
                level++;
            }
        }
        return level;
    }

    public BlockPos getEnchantingTablePos() {
        return menu.getEnchantingTablePos();
    }

    EnchantmentBrick getHeldBrick() {
        return heldBrick;
    }

    void setHeldBrick(EnchantmentBrick brick) {
        heldBrick = brick;
        if ((heldBrick != null) && heldBrick.isCurse()) {
            spawnCurseCursor();
        }
    }

    public void spawnCurseCursor() {
        spawnInkParticle(ModParticleTypes.CURSE_INK_BASE, new Color(183, 34, 27), 10, 2, false);
        spawnInkParticle(ModParticleTypes.CURSE_INK_CURSOR, new Color(249, 46, 37), 5, 1, true);
    }

    public void spawnInkParticle(ScreenParticleType<?> type, Color color, float width, float length, boolean front) {
        List<Vec2> trailPoints = new LinkedList<>();
        AtomicBoolean death = new AtomicBoolean(false);
        ScreenParticleBuilder.create(type, front ? curseInkParticleHolderFront : curseInkParticleHolderBack)
                .setRenderType(LodestoneScreenParticleRenderType.TRANSPARENT)
                .setTransparencyData(GenericParticleData.create(1))
                .setScaleData(GenericParticleData.create(0.4f))
                .setLifetime(15)
                .addRenderActor(particle -> {
                    NewEnchantingTableScreen screen = this;
                    particle.x = screen.cachedMouseX;
                    particle.y = screen.cachedMouseY;

                    trailPoints.addFirst(new Vec2((float) particle.x, (float) particle.y));
                    while (trailPoints.size() > length / Minecraft.getInstance().timer.getGameTimeDeltaTicks()) {
                        trailPoints.removeLast();
                    }

                    float widthMul = 1.0f - Math.abs((particle.age - 7f) / 7f);

                    var shader = RenderSystem.getShader();
                    int prevTex = RenderSystem.getShaderTexture(0);
                    drawScreenTrail(cachedGuiGraphicsPose, trailPoints, GenericParticleData.create(width * widthMul, 0), color, 1f);
                    RenderSystem.setShader(() -> shader);
                    RenderSystem.setShaderTexture(0, prevTex);
                })
                .addTickActor(particle -> {
                    NewEnchantingTableScreen screen = this;
                    if (!death.get()) {
                        if ((screen.getHeldBrick() == null) || !screen.getHeldBrick().isCurse()) {
                            particle.age = 8;
                            death.set(true);
                        }
                        else if (particle.age > 7) {
                            particle.age = 7;
                        }
                    }
                })
                .spawn(cachedMouseX, cachedMouseY);
    }

}