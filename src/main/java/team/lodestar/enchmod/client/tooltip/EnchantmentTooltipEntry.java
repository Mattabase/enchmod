package team.lodestar.enchmod.client.tooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.common.enchanting.EnchantmentCategory;

import java.util.ArrayList;
import java.util.List;

public final class EnchantmentTooltipEntry {

    private final Holder<Enchantment> enchantment;
    private final int level;

    private Component enchantmentName;
    private Component enchantmentDescription;
    private List<Component> enchantmentModifiers;
    private Component enchantmentSubtext;
    private List<EnchantmentCategory> categories;

    public EnchantmentTooltipEntry(Holder<Enchantment> enchantment, int level) {
        this.enchantment = enchantment;
        this.level = level;
    }

    public Holder<Enchantment> getEnchantment() {
        return enchantment;
    }

    public int getLevel() {
        return level;
    }

    public Component getEnchantmentName() {
        if (enchantmentName == null) {
            enchantmentName = EnchantmentTooltipHelper.getEnchantmentHeaderTooltip(enchantment, level);
        }
        return enchantmentName;
    }

    public Component getEnchantmentDescription() {
        if (enchantmentDescription == null) {
            enchantmentDescription = EnchantmentTooltipHelper.getEnchantmentDescriptionTooltip(enchantment);
        }
        return enchantmentDescription;
    }

    public List<Component> getEnchantmentModifiers(ItemStack stack) {
        if (enchantmentModifiers == null) {
            enchantmentModifiers = EnchantmentTooltipHelper.getEnchantmentEffectTooltip(stack, enchantment, level);
        }
        return enchantmentModifiers;
    }

    public Component getEnchantmentSubtext() {
        if (enchantmentSubtext == null) {
            enchantmentSubtext = EnchantmentTooltipHelper.getEnchantmentSubtextTooltip(enchantment);
        }
        return enchantmentSubtext;
    }

    public List<EnchantmentCategory> getCategories() {
        if (categories == null) {
            categories = EnchantmentCategory.getCategories(enchantment.value());
        }
        return categories;
    }

    public void addToTooltip(List<Component> tooltip, EnchantmentTooltipConfig config, ItemStack stack) {
        if (config.hasName()) {
            tooltip.add(getEnchantmentName());
        }
        if (config.hasDescription()) {
            tooltip.add(getEnchantmentDescription());
        }
        if (config.hasModifiers()) {
            var modifiers = getEnchantmentModifiers(stack);
            for (Component modifier : modifiers) {
                tooltip.add(modifier);
            }
        }
        if (config.hasSubtext()) {
            tooltip.add(getEnchantmentSubtext());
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
