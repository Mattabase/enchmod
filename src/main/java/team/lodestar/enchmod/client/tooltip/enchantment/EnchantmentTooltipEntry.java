package team.lodestar.enchmod.client.tooltip.enchantment;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.common.enchanting.value_display.data.EnchantmentModifierDataStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.*;

public final class EnchantmentTooltipEntry {

    private final EnchantmentTooltipConfig config;
    private final Holder<Enchantment> enchantment;
    private final int level;
    private final boolean visible;

    private Component enchantmentName;
    private Component enchantmentDescription;
    private List<Component> enchantmentModifiers;
    private Component enchantmentSubtext;
    private List<Component> enchantmentTechnicalDetails;
    private List<EnchantmentCategory> categories;

    public EnchantmentTooltipEntry(EnchantmentTooltipConfig config, Holder<Enchantment> enchantment, int level, boolean visible) {
        this.config = config;
        this.enchantment = enchantment;
        this.level = level;
        this.visible = visible;
    }

    public EnchantmentTooltipConfig getConfig() {
        return config;
    }

    public Holder<Enchantment> getEnchantment() {
        return enchantment;
    }

    public int getLevel() {
        return level;
    }

    public boolean isVisible() {
        return visible;
    }

    public Component getEnchantmentName() {
        if (enchantmentName == null) {
            enchantmentName = EnchantmentTooltipHelper.getEnchantmentHeaderTooltip(config, enchantment, level);
        }
        return enchantmentName;
    }

    public Component getEnchantmentDescription() {
        if (enchantmentDescription == null) {
            enchantmentDescription = EnchantmentTooltipHelper.getEnchantmentDescriptionTooltip(enchantment);
        }
        return enchantmentDescription;
    }

    public List<Component> getEnchantmentModifiers(EnchantmentModifierDataStack dataStack, ItemStack stack) {
        if (enchantmentModifiers == null) {
            enchantmentModifiers = EnchantmentTooltipHelper.getEnchantmentEffectTooltip(dataStack, config, stack, enchantment, level);
        }
        return enchantmentModifiers;
    }

    public Component getEnchantmentSubtext() {
        if (enchantmentSubtext == null) {
            enchantmentSubtext = EnchantmentTooltipHelper.getEnchantmentSubtextTooltip(enchantment);
        }
        return enchantmentSubtext;
    }

    public List<Component> getEnchantmentTechnicalDetails(ItemStack stack) {
        if (enchantmentTechnicalDetails == null) {
            enchantmentTechnicalDetails = EnchantmentTooltipHelper.getEnchantmentTechnicalDetailsTooltip(stack, config, enchantment);
        }
        return enchantmentTechnicalDetails;
    }

    public List<EnchantmentCategory> getCategories() {
        if (categories == null) {
            categories = EnchantmentCategory.getCategories(enchantment.value());
        }
        return categories;
    }

    public void addToSearchTree(List<Component> tooltip) {
        if (config.hasDescription()) {
            tooltip.add(getEnchantmentName());
        }
        if (config.hasDescription()) {
            tooltip.add(getEnchantmentDescription());
        }
        if (config.hasSubtext()) {
            tooltip.add(getEnchantmentSubtext());
        }
        if (config.hasCategories()) {
            for (EnchantmentCategory category : getCategories()) {
                tooltip.add(category.getCategoryName());
            }
        }
    }

    public void addToTooltip(EnchantmentModifierDataStack dataStack, Consumer<Either<Component, ClientTooltipComponent>> acceptor, ItemStack stack) {
        acceptor.accept(Either.right(new EnchantmentTooltipComponent(this)));
        if (config.hasDescription()) {
            acceptor.accept(Either.left(getEnchantmentDescription()));
        }
        if (config.hasModifiers()) {
            var modifiers = getEnchantmentModifiers(dataStack, stack);
            for (Component modifier : modifiers) {
                acceptor.accept(Either.left(modifier));
            }
        }
        if (config.hasSubtext()) {
            acceptor.accept(Either.left(getEnchantmentSubtext()));
        }
        if (Minecraft.getInstance().options.advancedItemTooltips) {
            var technicalDetails = getEnchantmentTechnicalDetails(stack);
            for (Component info : technicalDetails) {
                acceptor.accept(Either.left(info));
            }
        }
    }

    public boolean shouldTrimCategories() {
        if (Screen.hasShiftDown()) {
            return false;
        }
        return getCategories().size() >= 8;
    }

    public List<EnchantmentCategory> trimCategories() {
        var level = Minecraft.getInstance().level;
        int size = getCategories().size();
        List<EnchantmentCategory> trimmed = new ArrayList<>(4);
        int startingIndex = (int) ((level.getGameTime() / 30L) % size);
        for (int i = 0; i < 4; i++) {
            int wrapped = (startingIndex + i) % size;
            trimmed.add(getCategories().get(wrapped));
        }
        return trimmed;
    }
}
