package team.lodestar.enchmod.client.screen.enchanting;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantRollProvider;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrickStorage;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.lwjgl.opengl.GL11C.GL_SCISSOR_TEST;

public class CursedBeltWidget extends EnchantmentBeltWidget {

    public CursedBeltWidget(NewEnchantingTableScreen screen, int x, int y) {
        super(screen, x, y);
    }

    @Override
    public boolean isCursed() {
        return true;
    }

    @Override
    protected void renderBackground(@NotNull GuiGraphics guiGraphics, int capacity, int leftEdge, int scroll) {
        super.renderBackground(guiGraphics, capacity, leftEdge, scroll);
        var curses = getStoredCurseBricks();
        int offset = 0;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : curses.object2IntEntrySet()) {
            ResourceKey<Enchantment> enchant = entry.getKey().getKey();
            int level = entry.getIntValue();
            for (int i = 0; i < level; i++) {
                var curse = ModEnchantmentData.ENCHANTMENT_BRICKS.get(enchant);
                int width = curse.shape().getWidthInPixels() + 2;
                var texture = curse.icon().withPrefix("textures/gui/sprites/").withSuffix(".png");
                VFXBuilders.createScreen()
                        .setShader(GameRenderer::getPositionTexColorShader)
                        .setTexture(texture)
                        .setUVWithWidth(0, 96, width, 18, 128)
                        .setPositionWithWidth(leftEdge + offset - scroll, getY(), width, 18)
                        .blit(guiGraphics);
                offset += width;
            }
        }
    }

    public Object2IntOpenHashMap<Holder<Enchantment>> getStoredCurseBricks() {
        var stack = screen.getMenu().getEnchantItemSlot().getItem();
        var bricks = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        return bricks.curses();
    }

    @Override
    public boolean canInsertBrick(int slot, EnchantmentBrick brick) {
        if (brick.isCurse()) {
            ItemStack stack = screen.heldItem;
            Holder<Enchantment> enchantment = brick.enchantment();
            int enchantmentLevel = stack.getEnchantmentLevel(enchantment);
            if (enchantmentLevel >= enchantment.value().getMaxLevel()) {
                return false;
            }
            if (!EnchantRollProvider.canBeApplied(screen.getMenu().getRegistryAccess(), stack, enchantment)) {
                return false;
            }
            var bricks = screen.getMenu().getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
            if (bricks.getCursedBeltCapacity() + brick.shape().getWidthInSlots() > WaywardItemEnchantmentsDataComponent.MAX_SLOTS) {
                return false;
            }
            return true;
        }
        return super.canInsertBrick(slot, brick);
    }
}