package team.lodestar.enchmod.client.tooltip;

import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.client.tooltip.EnchantmentTooltipConfig.EnchantmentTooltipType;
import team.lodestar.enchmod.registry.ModTags;

import java.util.List;

public class EnchantmentTooltipDataCache {

    private static ItemStack renderedStack = ItemStack.EMPTY;
    private static ItemEnchantmentBricksTooltipComponent renderedComponent = null;
    private static List<Component> renderedTooltip = null;
    private static EnchantmentTooltipType renderedTooltipType;

    public static void cacheStack(ItemStack stack) {
        renderedStack = stack;
    }

    public static ItemStack getRenderedStack() {
        return renderedStack;
    }

    public static boolean isRenderingHolder() {
        return getRenderedStack().is(ModTags.ItemTags.ENCHANTMENT_HOLDER);
    }

    public static void cacheTooltipComponent(List<ClientTooltipComponent> components) {
        for (ClientTooltipComponent component : components) {
            if (component instanceof ItemEnchantmentBricksTooltipComponent enchantmentComponent) {
                cacheTooltipComponent(enchantmentComponent);
            }
        }
    }

    public static void cacheTooltipComponent(ItemEnchantmentBricksTooltipComponent component) {
        renderedComponent = component;
    }

    public static ItemEnchantmentBricksTooltipComponent getRenderedComponent() {
        return renderedComponent;
    }

    public static void cacheRenderedTooltip(List<Component> tooltip) {
        renderedTooltip = tooltip;
    }

    public static List<Component> getRenderedTooltip() {
        return renderedTooltip;
    }

    public static void cacheTooltipType(EnchantmentTooltipType type) {
        renderedTooltipType = type;
    }

    public static boolean isRendering(EnchantmentTooltipType type) {
        return renderedTooltipType.equals(type);
    }
}