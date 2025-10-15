package team.lodestar.enchmod.client.tooltip.enchantment.config;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public enum EnchantmentTooltipType {
    ENCHANTED_ITEM(EnchantmentTooltipConfig::createEnchantedItem),
    ENCHANTMENT_HOLDER(EnchantmentTooltipConfig::createEnchantmentHolder),
    BELT_RUNE(EnchantmentTooltipConfig::createBeltRune),
    BOOK_RUNE(EnchantmentTooltipConfig::createBookRune);

    final Supplier<EnchantmentTooltipConfig> factory;

    EnchantmentTooltipType(Supplier<EnchantmentTooltipConfig> factory) {
        this.factory = factory;
    }

    public EnchantmentTooltipConfig createConfig() {
        return createConfig(null);
    }
    public EnchantmentTooltipConfig createConfig(@Nullable Consumer<EnchantmentTooltipConfig> modifier) {
        var config = factory.get();
        if (modifier != null) {
            modifier.accept(config);
        }
        return config;
    }
}
