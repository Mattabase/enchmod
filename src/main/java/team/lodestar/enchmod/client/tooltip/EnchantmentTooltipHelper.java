package team.lodestar.enchmod.client.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.core.listeners.EnchantmentComponentDisplayDataReloadListener;

import javax.annotation.Nullable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;
import static team.lodestar.enchmod.client.tooltip.EnchantmentTooltipConfig.EnchantmentTooltipType.BOOK;
import static team.lodestar.enchmod.core.listeners.EnchantmentComponentDisplayDataReloadListener.createModifierLangKey;

public class EnchantmentTooltipHelper {

    public static final String MAGIC_CAPACITY = createModifierLangKey("magic_capacity");
    public static final String ATTACK_SPEED = createModifierLangKey("attack_speed");
    public static final String EFFICIENCY = createModifierLangKey("efficiency");

    private static final DecimalFormat FORMAT = new DecimalFormat("0.#");


    @SuppressWarnings("DataFlowIssue")
    public static Component getEnchantmentHeaderTooltip(Holder<Enchantment> enchantment, int enchantmentLevel) {
        var id = enchantment.getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();
        var header = Component.translatable(key).withStyle(ChatFormatting.YELLOW);
        if (enchantmentLevel < 0) {
            return header;
        }
        var leftNumeral = CommonComponents.space().append(Component.translatable("enchantment.level." + enchantmentLevel));
        if (EnchantmentTooltipDataCache.isRendering(EnchantmentTooltipConfig.EnchantmentTooltipType.ITEM)) {
            return header.append(leftNumeral).withStyle(ChatFormatting.GRAY);
        }
        int maxEnchantmentLevel = enchantment.value().getMaxLevel();
        if (enchantmentLevel == maxEnchantmentLevel) {
            if (enchantmentLevel > maxEnchantmentLevel) {

            }
        }
        var separator = Component.literal("/").withStyle(ChatFormatting.DARK_GRAY);
        var rightColor = enchantmentLevel == maxEnchantmentLevel ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY;
        var rightNumeral = Component.translatable("enchantment.level." + maxEnchantmentLevel).withStyle(rightColor);
        return header.append(leftNumeral).append(separator).append(rightNumeral);
    }

    @SuppressWarnings("DataFlowIssue")
    public static Component getEnchantmentDescriptionTooltip(Holder<Enchantment> enchantment) {
        var id = enchantment.getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();
        return Component.translatable(key + ".desc").withStyle(ChatFormatting.DARK_GRAY);
    }

    @SuppressWarnings("DataFlowIssue")
    public static Component getEnchantmentSubtextTooltip(Holder<Enchantment> enchantment) {
        var id = enchantment.getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();
        return Component.translatable(key + ".subtext").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
    }


    public static List<Component> createTooltip(EnchantmentTooltipConfig config) {
        return createTooltip(config, EnchantmentTooltipDataCache.getRenderedStack());
    }
    public static List<Component> createTooltip(EnchantmentTooltipConfig config, @Nullable Component fallback) {
        return createTooltip(config, EnchantmentTooltipDataCache.getRenderedStack(), fallback);
    }
    public static List<Component> createTooltip(EnchantmentTooltipConfig config, ItemStack stack) {
        return createTooltip(config, stack, null);
    }

    public static List<Component> createTooltip(EnchantmentTooltipConfig config, ItemStack stack, @Nullable Component fallback) {
        ArrayList<Component> tooltip = new ArrayList<>();
        var renderedComponent = EnchantmentTooltipDataCache.getRenderedComponent();
        if (renderedComponent == null) {
            return tooltip;
        }
        var tooltipEntries = renderedComponent.getTooltipEntries();
        var entries = tooltipEntries.getTooltipEntries();
        boolean isBook = EnchantmentTooltipDataCache.isRendering(BOOK);
        if (isBook && entries.isEmpty()) {
            if (fallback != null) {
                tooltip.add(fallback);
            }
            return tooltip;
        }
        for (EnchantmentTooltipEntry entry : entries) {
            if (entry.getLevel() > 0) {
                entry.addToTooltip(tooltip, config, stack);
            }
        }
        return tooltip;
    }

    public static List<Component> getEnchantmentEffectTooltip(ItemStack stack, Holder<Enchantment> enchantment, int level) {
        ItemStack empty = stack.getItem().getDefaultInstance();
        ItemStack enchanted = empty.copy();
        enchanted.enchant(enchantment, level);
        return getEnchantmentComparisonTooltip(empty, enchanted, -1);
    }

    public static List<Component> getEnchantmentComparisonTooltip(ItemStack oldStack, ItemStack newStack, int capacity) {
        List<Component> tooltip = new ArrayList<>();
        if (capacity != -1) {
            addModifierComponent(tooltip, MAGIC_CAPACITY, capacity, capacity + 1);
        }
        addModifierComponent(tooltip, ATTACK_SPEED, oldStack, newStack, Attributes.ATTACK_SPEED);
        addModifierComponent(tooltip, EFFICIENCY, oldStack, newStack, Attributes.MINING_EFFICIENCY);
        for (DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component : EnchantmentComponentDisplayDataReloadListener.DISPLAYED_COMPONENTS) {
            float baseValue = getBaseValue(oldStack, component);
            addModifierComponent(tooltip, oldStack, newStack, baseValue, component);
        }
        return tooltip;
    }

    private static float getBaseValue(ItemStack oldStack, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component) {
        float baseValue = 0;
        if (component.equals(EnchantmentEffectComponents.DAMAGE)) {
            List<ItemAttributeModifiers.Entry> modifiers = oldStack.getAttributeModifiers().modifiers();
            for (ItemAttributeModifiers.Entry modifier : modifiers) {
                if (modifier.attribute().equals(Attributes.ATTACK_DAMAGE)) {
                    baseValue = (float) modifier.modifier().amount()+1;
                }
            }
        }
        else if (component.equals(EnchantmentEffectComponents.ITEM_DAMAGE)) {
            baseValue = oldStack.getMaxDamage();
        }
        return baseValue;
    }

    public static void addModifierComponent(Collection<Component> tooltip, ItemStack oldStack, ItemStack newStack, float startingValue, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> targetComponent) {
        float oldValue = FakeLootContext.getFakeAsFuckComponentValue(oldStack, new MutableFloat(startingValue), targetComponent);
        float newValue = FakeLootContext.getFakeAsFuckComponentValue(newStack, new MutableFloat(startingValue), targetComponent);
        if (oldValue != newValue) {
            String type = createModifierLangKey(targetComponent);
            addModifierComponent(tooltip, type, oldValue, newValue);
        }
    }

    public static void addModifierComponent(Collection<Component> tooltip, String type, ItemStack oldStack, ItemStack newStack, Holder<Attribute> targetAttribute) {
        float oldValue = getAttributeValue(oldStack, targetAttribute);
        float newValue = getAttributeValue(newStack, targetAttribute);
        if (oldValue != newValue) {
            addModifierComponent(tooltip, type, oldValue, newValue);
        }
    }

    public static void addModifierComponent(Collection<Component> tooltip, String type, float oldValue, float newValue) {
        var left = Component.literal(FORMAT.format(oldValue)).withStyle(ChatFormatting.GRAY);
        var right = Component.literal(FORMAT.format(newValue)).withStyle(ChatFormatting.GRAY);
        var component = Component.translatable(type, left, right).withStyle(ChatFormatting.DARK_GRAY);
        tooltip.add(component);
    }

    public static float getAttributeValue(ItemStack stack, Holder<Attribute> targetAttribute) {
        MutableFloat mutable = new MutableFloat();
        forEachModifier(stack, (attribute, value) -> {
            if (targetAttribute.equals(attribute)) {
                mutable.add(value);
            }
        });
        return mutable.getValue();
    }

    public static void forEachModifier(ItemStack stack, BiConsumer<Holder<Attribute>, Float> action) {
        runIterationOnItem(stack, (enchantment, level) -> enchantment.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES).forEach(effect -> {
            action.accept(effect.attribute(), effect.amount().calculate(level));
        }));
    }
}
