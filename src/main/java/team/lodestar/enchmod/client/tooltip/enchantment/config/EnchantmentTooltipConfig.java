package team.lodestar.enchmod.client.tooltip.enchantment.config;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.client.tooltip.ItemEnchantmentBricksTooltipComponent;

import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class EnchantmentTooltipConfig {

    private static EnchantmentTooltipConfig cachedTooltipConfig = createEnchantedItem();

    public static void cacheTooltipConfig(EnchantmentTooltipConfig config) {
        cachedTooltipConfig = config;
    }

    public static EnchantmentTooltipConfig getCachedTooltipConfig() {
        return cachedTooltipConfig;
    }

    private enum Value {
        NEVER(() -> false),
        SHIFT(Screen::hasShiftDown),
        ALWAYS(() -> true);
        final Supplier<Boolean> shouldShow;

        Value(Supplier<Boolean> shouldShow) {
            this.shouldShow = shouldShow;
        }
    }
    public enum Notches {
        NEVER(c -> false),
        NOT_FULL(c -> !c.isFull()),
        ALWAYS(c -> true);

        final Predicate<ItemEnchantmentBricksTooltipComponent> shouldShow;
        Notches(Predicate<ItemEnchantmentBricksTooltipComponent> shouldShow) {
            this.shouldShow = shouldShow;
        }
    }
    public enum ModifierComparison {
        RELATIVE(l -> l-1),
        STANDARD(l -> 0);

        final IntFunction<Integer> levelOperator;
        ModifierComparison(IntFunction<Integer> levelOperator) {
            this.levelOperator = levelOperator;
        }
    }

    private final Value hasFancyName, hasDescription, hasModifiers, hasSubtext, hasCategories, replacesTooltip;
    private final Notches notches;
    private final ModifierComparison comparison;

    private Holder<Enchantment> displayLimit = null;
    private Component fallback = null;
    private ItemStack referencedStack = ItemStack.EMPTY;


    public static EnchantmentTooltipConfig createSearchAliases() {
        return new EnchantmentTooltipConfig(Value.NEVER, Value.ALWAYS, Value.NEVER, Value.ALWAYS, Value.ALWAYS, Value.NEVER, Notches.ALWAYS, ModifierComparison.STANDARD);
    }

    public static EnchantmentTooltipConfig createEnchantedItem() {
        return new EnchantmentTooltipConfig(Value.NEVER, Value.NEVER, Value.NEVER, Value.SHIFT, Value.NEVER, Value.NEVER, Notches.ALWAYS, ModifierComparison.STANDARD);
    }

    public static EnchantmentTooltipConfig createBeltRune() {
        return new EnchantmentTooltipConfig(Value.ALWAYS, Value.SHIFT, Value.ALWAYS, Value.ALWAYS, Value.NEVER, Value.ALWAYS, Notches.NEVER, ModifierComparison.RELATIVE);
    }

    public static EnchantmentTooltipConfig createBookRune() {
        return new EnchantmentTooltipConfig(Value.ALWAYS, Value.SHIFT, Value.ALWAYS, Value.ALWAYS, Value.NEVER, Value.ALWAYS, Notches.NEVER, ModifierComparison.RELATIVE);
    }

    public static EnchantmentTooltipConfig createEnchantmentHolder() {
        return new EnchantmentTooltipConfig(Value.NEVER, Value.SHIFT, Value.ALWAYS, Value.ALWAYS, Value.ALWAYS, Value.NEVER, Notches.NOT_FULL, ModifierComparison.STANDARD);
    }

    private EnchantmentTooltipConfig(Value hasFancyName, Value hasDescription, Value hasSubtext, Value hasModifiers, Value hasCategories, Value replacesTooltip, Notches notches, ModifierComparison comparison) {
        this.hasFancyName = hasFancyName;
        this.hasDescription = hasDescription;
        this.hasSubtext = hasSubtext;
        this.hasModifiers = hasModifiers;
        this.hasCategories = hasCategories;
        this.replacesTooltip = replacesTooltip;
        this.notches = notches;
        this.comparison = comparison;
    }

    public EnchantmentTooltipConfig withDisplayLimit(Holder<Enchantment> displayLimit) {
        this.displayLimit = displayLimit;
        return this;
    }

    public Holder<Enchantment> getDisplayLimit() {
        return displayLimit;
    }

    public EnchantmentTooltipConfig withFallback(Component fallback) {
        this.fallback = fallback;
        return this;
    }

    public Component getFallback() {
        return fallback;
    }

    public EnchantmentTooltipConfig withReferencedStack(ItemStack referencedStack) {
        this.referencedStack = referencedStack;
        return this;
    }

    public ItemStack getReferencedStack() {
        return referencedStack;
    }

    public boolean hasFancyName() {
        return hasFancyName.shouldShow.get();
    }

    public boolean hasDescription() {
        return hasDescription.shouldShow.get();
    }

    public boolean hasSubtext() {
        return hasSubtext.shouldShow.get();
    }

    public boolean hasModifiers() {
        return hasModifiers.shouldShow.get();
    }

    public boolean hasCategories() {
        return hasCategories.shouldShow.get();
    }

    public boolean hasNotches(ItemEnchantmentBricksTooltipComponent component) {
        return notches.shouldShow.test(component);
    }

    public int getLevelForComparison(int level) {
        return comparison.levelOperator.apply(level);
    }

    public boolean shouldReplaceTooltip() {
        return replacesTooltip.shouldShow.get();
    }
}