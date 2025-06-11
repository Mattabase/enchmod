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
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.network.payloads.EnchantmentTableMoveBrickPayload;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.List;
import java.util.Optional;

import static org.lwjgl.opengl.GL11C.GL_SCISSOR_TEST;

public class EnchantmentBeltWidget extends BrickHolderWidget {

    private static final ResourceLocation ENCHANT_SLOT_DISABLED_TEXTURE = EnchMod.path("enchant_slot_disabled");
    private static final ResourceLocation ENCHANT_SLOT_EMPTY_TEXTURE = EnchMod.path("enchant_slot_empty");
    private static final ResourceLocation BRICK_INSERT_CURSOR = EnchMod.path("brick_insert_cursor");

    private final boolean isCursed;

    private float scrollFac = 0f;
    private float smoothScrollFac = 0f;
    private float prevSmoothScrollFac = 0f;

    public EnchantmentBeltWidget(NewEnchantingTableScreen screen, boolean isCursed, int x, int y) {
        super(screen, x, y, EnchantmentBrickDataComponent.MAX_SLOTS * 18, 18);
        this.isCursed = isCursed;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, float partial) {
        if (isHovered) {
            scrollFac = Math.clamp((float) (pMouseX - getX()) / getWidth(), 0f, 1f);
        }
        var bricks = screen.getMenu().getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
        int capacity = isCursed ? bricks.getCurseCapacity() : bricks.getEnchantmentCapacity();
        int leftEdge = getX();
        int rightEdge = leftEdge + getWidth();

        int scroll = getScroll();
        int scrollWrapped = scroll % 18;
        applyScissorCut();
        for (int i = 0; i <= EnchantmentBrickDataComponent.MAX_SLOTS; i++) {
            ResourceLocation texture = i < capacity ? ENCHANT_SLOT_EMPTY_TEXTURE : ENCHANT_SLOT_DISABLED_TEXTURE;
            guiGraphics.blitSprite(texture, leftEdge + i * 18 - scrollWrapped, getY(), 18, 18);
        }
        super.renderWidget(guiGraphics, pMouseX, pMouseY, partial);
        GL11.glDisable(GL_SCISSOR_TEST);
        renderInsertionCursor(guiGraphics, pMouseX, pMouseY, scroll);
    }


    @Override
    public List<Optional<StoredEnchantmentBrick>> getStoredEnchantmentBricks() {
        var stack = screen.getMenu().getEnchantItemSlot().getItem();
        var bricks = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
        var belt = (isCursed ? bricks.cursedBelt() : bricks.enchantmentBelt());
        return belt.getStoredEnchantments();
    }

    @Override
    public Vector2i getSlotPosition(int index) {
        return new Vector2i(getX() + index * 18 + 1 - getScroll(), getY() + 1);
    }

    @Override
    public int getFocusedSlotIndex(int mouseX, int mouseY) {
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
        int width = brick.shapeType().getWidthInSlots();

        List<Optional<EnchantmentBrick>> enchantmentBricks = getEnchantmentBricks();

        if (slot < 0 || getBrickIndexFromSlot(slot) != -1) {
            return false;
        }

        final ItemStack stack = screen.heldItem;
        Holder<Enchantment> enchantment = brick.enchantment();
        if (stack.getEnchantmentLevel(enchantment) >= enchantment.value().getMaxLevel()) {
            return false;
        }
        if (!EnchantRollProvider.canBeApplied(screen.getMenu().getRegistryAccess(), screen.heldItem, brick.enchantment())) {
            return false;
        }

        boolean canInsert = true;
        int slotCount = Math.max(enchantmentBricks.size(), EnchantmentBrickDataComponent.MAX_SLOTS);
        for (int i = slot; i < slot + width; i++) {
            if (i >= slotCount || (i < enchantmentBricks.size() && enchantmentBricks.get(i).isPresent())) {
                canInsert = false;
                break;
            }
        }
        return canInsert;
    }

    @Override
    public EnchantmentTableMoveBrickPayload.BrickLocation getBrickLocation() {
        return EnchantmentTableMoveBrickPayload.BrickLocation.BELT;
    }

    private void applyScissorCut() {
        GL11.glEnable(GL_SCISSOR_TEST);
        var minecraft = Minecraft.getInstance();
        int scale = (int) minecraft.getWindow().getGuiScale();
        int cutY = 0;
        int cutX = getX() * scale;
        int cutWidth = (18 * EnchantmentBrickDataComponent.MAX_SLOTS) * scale;
        int cutHeight = minecraft.getWindow().getHeight();
        GL11.glScissor(cutX, cutY, cutWidth, cutHeight);
    }

    private int getScroll() {
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        float scrollFac = Mth.lerp(partial, prevSmoothScrollFac, smoothScrollFac);
        List<Optional<EnchantmentBrick>> enchantmentBricks = getEnchantmentBricks();
        if (enchantmentBricks.isEmpty()) {
            return 0;
        }
        int lastBrickSlots = enchantmentBricks.getLast().map(brick -> brick.shapeType().getWidthInSlots()).orElse(1);
        int fullWidth = (enchantmentBricks.size() - 1 + lastBrickSlots) * 18;
        return (int) (scrollFac * Math.max(fullWidth - getWidth(), 0));
    }

    public void tick() {
        prevSmoothScrollFac = smoothScrollFac;
        smoothScrollFac = Mth.lerp(0.5f, smoothScrollFac, scrollFac);
    }

    public void renderInsertionCursor(@NotNull GuiGraphics guiGraphics, int pMouseX, int pMouseY, int scroll) {
        int insertionIndex = getInsertionIndex(pMouseX, pMouseY);
        if (insertionIndex == -1) {
            return;
        }
        if (isHoveredOrFocused() && screen.heldBrick != null) {
            int cursorOffset = insertionIndex * 18;
            guiGraphics.blitSprite(BRICK_INSERT_CURSOR, getX() + cursorOffset - scroll, getY() - 7, 32, 32);
        }
    }
}