package team.lodestar.enchmod.client.screen.enchanting;

import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.*;
import org.joml.Vector2i;
import org.lwjgl.opengl.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipType;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.common.network.payloads.serverbound.EnchantmentTableMoveBrickPayload;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.awt.*;
import java.util.List;
import java.util.Optional;

import static org.lwjgl.opengl.GL11C.GL_SCISSOR_TEST;

public class EnchantmentBeltWidget extends BrickHolderWidget {

    private static final ResourceLocation ENCHANT_SLOT_DISABLED_TEXTURE = EnchMod.path("enchant_slot_disabled");
    private static final ResourceLocation ENCHANT_SLOT_TEXTURE = EnchMod.path("enchant_slot");
    private static final ResourceLocation ENCHANT_SLOT_CURSED_TEXTURE = EnchMod.path("enchant_slot_cursed");

    protected float scrollFac = 0f;
    private float smoothScrollFac = 0f;
    private float prevSmoothScrollFac = 0f;

    public EnchantmentBeltWidget(NewEnchantingTableScreen screen, int x, int y) {
        super(screen, x, y, WaywardItemEnchantmentsDataComponent.MAX_SLOTS * 18, 18);
    }

    public boolean isCursed() {
        return false;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        if (isHovered) {
            scrollFac = Math.clamp((float) (pMouseX - getX()) / getWidth(), 0f, 1f);
        }
        var bricks = screen.getMenu().getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        int capacity = isCursed() ? bricks.getCursedBeltCapacity() : bricks.getEnchantmentBeltCapacity();
        int leftEdge = getX();

        int scroll = getScroll();
        applyScissorCut();
        renderBackground(guiGraphics, capacity, leftEdge, scroll);
        executeForEachBrick((b, i) -> {
            Vector2i pos = getSlotPosition(i);
            var texture = b.shape().getUnderlyingSlotTexture(isCursed());
            guiGraphics.blitSprite(texture, pos.x() - 1, pos.y() - 1, b.shape().getWidthInPixels() + 2, 18);
            return null;
        });
        super.renderWidget(guiGraphics, pMouseX, pMouseY, partial);
        GL11.glDisable(GL_SCISSOR_TEST);
    }

    protected void renderBackground(@NotNull GuiGraphics guiGraphics, int capacity, int leftEdge, int scroll) {
        int scrollWrapped = scroll % 18;
        for (int i = 0; i <= WaywardItemEnchantmentsDataComponent.MAX_SLOTS; i++) {
            ResourceLocation texture = i < capacity ? (isCursed() ? ENCHANT_SLOT_CURSED_TEXTURE : ENCHANT_SLOT_TEXTURE) : ENCHANT_SLOT_DISABLED_TEXTURE;
            guiGraphics.blitSprite(texture, leftEdge + i * 18 - scrollWrapped, getY(), 18, 18);
        }
    }

    @Override
    public List<Optional<EnchantmentBrickStorage>> getStoredEnchantmentBricks() {
        var stack = screen.getMenu().getEnchantItemSlot().getItem();
        var bricks = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        var belt = isCursed() ? bricks.cursedEnchantments() : bricks.enchantments();
        return belt.getStoredEnchantments();
    }

    @Override
    public Vector2i getSlotPosition(int index) {
        return new Vector2i(getX() + index * 18 + 1 - getScroll(), getY() + 1);
    }

    @Override
    public int getFocusedSlot(int mouseX, int mouseY) {
        if (!this.isHoveredOrFocused()) {
            return -1;
        }
        return (mouseX - getX() + getScroll()) / 18;
    }

    @Override
    public int getInsertionIndex(int mouseX, int mouseY) {
        if (!this.isHoveredOrFocused()) {
            return -1;
        }
        return -1;
    }

    @Override
    public boolean canInsertBrick(int slot, EnchantmentBrick brick) {
        if (brick.isCurse()) {
            return false;
        }

        int width = brick.shape().getWidthInSlots();

        List<Optional<EnchantmentBrick>> enchantmentBricks = getEnchantmentBricks();

        if (slot < 0) {
            return false;
        }
        int insertionIndex = getBrickIndexFromSlot(slot);
        if (insertionIndex != screen.heldBrickSlot && insertionIndex != -1) {
            return false;
        }

        ItemStack stack = screen.heldItem;
        Holder<Enchantment> enchantment = brick.enchantment();
        int enchantmentLevel = stack.getEnchantmentLevel(enchantment);
        if (screen.heldBrickLocation == getBrickLocation()) {
            //When reorganizing a brick in the belt, we subtract one from the perceived enchantment level as if the enchantment was temporarily removed
            enchantmentLevel--;
        }

        if (enchantmentLevel >= enchantment.value().getMaxLevel()) {
            return false;
        }
        if (!EnchantRollProvider.canBeApplied(screen.getMenu().getRegistryAccess(), stack, enchantment)) {
            return false;
        }

        boolean canInsert = true;
        var bricks = screen.heldItem.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        final StoredEnchantmentBelt enchantments = isCursed() ? bricks.cursedEnchantments() : bricks.enchantments();
        int capacity = enchantments.getCapacity();
        for (int i = slot; i < slot + width; i++) {
            if (i > capacity - 1) {
                canInsert = false;
                break;
            }
            if (i < enchantmentBricks.size()) {
                Optional<EnchantmentBrick> otherBrick = enchantmentBricks.get(i);
                if (otherBrick.isPresent() && screen.getHeldBrick() != otherBrick.get()) {
                    canInsert = false;
                    break;
                }
            }
        }
        return canInsert;
    }

    @Override
    public EnchantmentTableMoveBrickPayload.BrickLocation getBrickLocation() {
        return isCursed() ? EnchantmentTableMoveBrickPayload.BrickLocation.CURSED_ENCHANTMENTS : EnchantmentTableMoveBrickPayload.BrickLocation.ENCHANTMENTS;
    }

    @Override
    public int getDisplayedEnchantmentLevel(EnchantmentBrick brick, int index) {
        Holder<Enchantment> enchantment = brick.enchantment();
        return screen.getDisplayedEnchantmentLevel(enchantment, isCursed() ? index + 9 : index);
    }

    @Override
    public EnchantmentTooltipType getBrickTooltipType() {
        return EnchantmentTooltipType.BELT_RUNE;
    }

    @Override
    public EnchantmentBrick replaceInsertedEnchantment(int slot, EnchantmentBrick brick) {
        ItemStack stack = screen.heldItem;
        Holder<Enchantment> enchantment = brick.enchantment();
        if (!EnchantRollProvider.canBeApplied(screen.getMenu().getRegistryAccess(), stack, enchantment)) {
            var optional = EnchantmentConversion.tryFindAppropriateEnchantment(stack, enchantment);
            if (optional.isEmpty()) {
                return brick;
            }
            var modified = optional.get();
            if (EnchantRollProvider.canBeApplied(screen.getMenu().getRegistryAccess(), stack, modified)) {
                return EnchantmentBrickDataReloadListener.getEnchantmentBrickSafe(modified);
            }
        }
        return brick;
    }

    protected void applyScissorCut() {
        GL11.glEnable(GL_SCISSOR_TEST);
        var minecraft = Minecraft.getInstance();
        int scale = (int) minecraft.getWindow().getGuiScale();
        int cutY = 0;
        int cutX = getX() * scale;
        int cutWidth = (18 * WaywardItemEnchantmentsDataComponent.MAX_SLOTS) * scale;
        int cutHeight = minecraft.getWindow().getHeight();
        GL11.glScissor(cutX, cutY, cutWidth, cutHeight);
    }

    protected int getScroll() {
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        float scrollFac = Mth.lerp(partial, prevSmoothScrollFac, smoothScrollFac);
        var enchantmentBricks = getEnchantmentBricks();
        if (enchantmentBricks.isEmpty()) {
            return 0;
        }
        int lastBrickSlots = enchantmentBricks.getLast().map(brick -> brick.shape().getWidthInSlots()).orElse(1);
        int fullWidth = (enchantmentBricks.size() - 1 + lastBrickSlots) * 18;
        return (int) (scrollFac * Math.max(fullWidth - getWidth(), 0));
    }

    public void tick() {
        prevSmoothScrollFac = smoothScrollFac;
        smoothScrollFac = Mth.lerp(0.5f, smoothScrollFac, scrollFac);
    }

    @Override
    protected Color getSlotHighlightColor() {
        return new Color(236, 213, 169);
    }
}