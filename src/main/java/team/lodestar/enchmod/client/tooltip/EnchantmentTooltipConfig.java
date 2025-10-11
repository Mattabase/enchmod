package team.lodestar.enchmod.client.tooltip;

import net.minecraft.client.gui.screens.Screen;

public final class EnchantmentTooltipConfig {

    public enum EnchantmentTooltipType {
        ITEM,
        BOOK,
        TOME,
        RUNE
    }

    private final EnchantmentTooltipType type;
    private final boolean hasName, hasDescription, hasModifiers, hasSubtext;

    public static EnchantmentTooltipConfig createItem() {
        boolean shift = Screen.hasShiftDown();
        return new EnchantmentTooltipConfig(EnchantmentTooltipType.ITEM, true, shift, false, shift);
    }

    public static EnchantmentTooltipConfig createRune() {
        return new EnchantmentTooltipConfig(EnchantmentTooltipType.RUNE, true, false, true, true);
    }

    public static EnchantmentTooltipConfig createBook() {
        boolean hasDescription = Screen.hasShiftDown();
        return new EnchantmentTooltipConfig(EnchantmentTooltipType.BOOK, true, hasDescription, true, true);
    }

    public static EnchantmentTooltipConfig create(EnchantmentTooltipType type, boolean hasName, boolean hasDescription, boolean hasSubtext, boolean hasModifiers) {
        return new EnchantmentTooltipConfig(type, hasName, hasDescription, hasSubtext, hasModifiers);
    }

    private EnchantmentTooltipConfig(EnchantmentTooltipType type, boolean hasName, boolean hasDescription, boolean hasSubtext, boolean hasModifiers) {
        this.type = type;
        this.hasName = hasName;
        this.hasDescription = hasDescription;
        this.hasSubtext = hasSubtext;
        this.hasModifiers = hasModifiers;
        EnchantmentTooltipDataCache.cacheTooltipType(type);
    }

    public boolean hasName() {
        return hasName;
    }

    public boolean hasDescription() {
        return hasDescription;
    }

    public boolean hasSubtext() {
        return hasSubtext;
    }

    public boolean hasModifiers() {
        return hasModifiers;
    }
}