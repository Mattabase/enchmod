package team.lodestar.enchmod.client.screen.enchanting.button;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.enchanting.value_display.data.EnchantmentModifierDataStack;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.ArrayList;
import java.util.List;

public class UpgradeButton extends ImageButton {
    private final NewEnchantingTableScreen screen;
    private ResourceLocation heldSprite;

    public static final String UPGRADE = "enchmod.container.enchant.upgrade";

    private static final Component HEADER = Component.translatable(UPGRADE).withStyle(ChatFormatting.YELLOW);

    public UpgradeButton(NewEnchantingTableScreen screen, int x, int y, int width, int height, WidgetSprites sprites, ResourceLocation heldSprite, OnPress onPress) {
        super(x, y, width, height, sprites, onPress);
        this.screen = screen;
        this.heldSprite = heldSprite;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (screen.upgradeButtonHeld) {
            guiGraphics.blitSprite(heldSprite, this.getX(), this.getY(), this.width, this.height);
        }
        else {
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        }
        if (isHovered()) {
            var menu = screen.getMenu();
            var oldStack = menu.getEnchantItemSlot().getItem();
            var component = oldStack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
            var newStack = EnchantmentComponentHandler.raiseCapacity(oldStack.copy());
            int capacity = component.getEnchantmentBeltCapacity();
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(HEADER);
            EnchantmentModifierDataStack dataStack = new EnchantmentModifierDataStack();
            tooltip.addAll(EnchantmentTooltipHelper.getEnchantmentComparisonTooltip(dataStack, oldStack, newStack, capacity));

            screen.renderTooltip(guiGraphics, tooltip, mouseX, mouseY-12);
        }
    }
}