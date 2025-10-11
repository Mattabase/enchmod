package team.lodestar.enchmod.client.screen.enchanting.button;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.client.tooltip.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.core.listeners.EnchantmentComponentDisplayDataReloadListener;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;
import static team.lodestar.enchmod.core.listeners.EnchantmentComponentDisplayDataReloadListener.createModifierLangKey;

public class UpgradeButton extends ImageButton {
    private final NewEnchantingTableScreen screen;

    public static final String UPGRADE = "enchmod.container.enchant.upgrade";

    private static final Component HEADER = Component.translatable(UPGRADE).withStyle(ChatFormatting.YELLOW);

    public UpgradeButton(NewEnchantingTableScreen screen, int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress) {
        super(x, y, width, height, sprites, onPress);
        this.screen = screen;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        if (isHovered()) {
            var minecraft = Minecraft.getInstance();
            var player = minecraft.player;
            var menu = screen.getMenu();
            var oldStack = menu.getEnchantItemSlot().getItem();
            var component = oldStack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
            var newStack = oldStack.copy();
            newStack.set(ModDataComponents.ENCHANTMENT_BRICKS, component.increaseCapacity(false, 1).applyBoons(oldStack));
            int capacity = component.getEnchantmentCapacity();
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(HEADER);
            tooltip.addAll(EnchantmentTooltipHelper.getEnchantmentComparisonTooltip(oldStack, newStack, capacity));

            screen.renderTooltip(guiGraphics, tooltip, mouseX, mouseY);
        }
    }
}