package team.lodestar.enchmod.client.tooltip.enchantment;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.tooltip.ItemEnchantmentBricksTooltipComponent;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueEffectHelper;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayedEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEntityEffectHelper;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentAttributeHelper;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentModifierDataStack;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.text.DecimalFormat;
import java.util.*;

import static team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener.createModifierLangKey;

public class EnchantmentTooltipHelper {

    public static final String MAGIC_CAPACITY = EnchantmentModifierDisplayDataReloadListener.createModifierLangKey("magic_capacity");

    private static final DecimalFormat FORMAT = new DecimalFormat("0.##");


    @SuppressWarnings("DataFlowIssue")
    public static Component getEnchantmentHeaderTooltip(EnchantmentTooltipConfig config, Holder<Enchantment> enchantment, int enchantmentLevel) {
        var id = enchantment.getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();
        var header = Component.translatable(key);
        if (enchantmentLevel < 0) {
            return header;
        }
        var leftNumeral = CommonComponents.space().append(Component.translatable("enchantment.level." + enchantmentLevel));
        if (!config.hasFancyName()) {
            return header.append(leftNumeral).withStyle(ChatFormatting.GRAY);
        }
        header.withStyle(ChatFormatting.YELLOW);
        int maxEnchantmentLevel = enchantment.value().getMaxLevel();
        if (enchantmentLevel > maxEnchantmentLevel) {
            leftNumeral.withStyle(ChatFormatting.GOLD);
        }
        var separator = Component.literal("/").withStyle(ChatFormatting.DARK_GRAY);
        var rightColor = enchantmentLevel >= maxEnchantmentLevel ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY;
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

    public static List<Either<Component, ClientTooltipComponent>> createTooltip(ItemEnchantmentBricksTooltipComponent component, EnchantmentTooltipConfig config, ItemStack stack) {
        List<Either<Component, ClientTooltipComponent>> tooltip = new ArrayList<>();
        var tooltipEntries = component.getTooltipEntries();
        var entries = tooltipEntries.getTooltipEntries();
        if (entries.isEmpty()) {
            if (config.getFallback() != null) {
                tooltip.add(Either.left(config.getFallback()));
                return tooltip;
            }
        }
        EnchantmentModifierDataStack dataStack = new EnchantmentModifierDataStack();
        for (EnchantmentTooltipEntry entry : entries) {
            if (config.getDisplayLimit() != null) {
                if (!entry.getEnchantment().equals(config.getDisplayLimit())) {
                    continue;
                }
            }
            if (entry.getLevel() > 0) {
                entry.addToTooltip(dataStack, tooltip, stack);
            }
        }
        return tooltip;
    }

    public static List<Component> getEnchantmentEffectTooltip(EnchantmentModifierDataStack dataStack, EnchantmentTooltipConfig config, ItemStack stack, Holder<Enchantment> enchantment, int level) {
        var reduced = stack.copy();
        int reducedLevel = config.getLevelForComparison(level);
        var type = ModDataComponents.ENCHANTMENT_BRICKS;
        var component = stack.getOrDefault(type, EnchantmentBrickDataComponent.EMPTY);
        reduced.set(type, component.limitEnchantment(enchantment, reducedLevel));
        var args = dataStack.createMethodArgs(config.getReferencedStack(), reduced, stack, enchantment);
        return getEnchantmentComparisonTooltip(args, -1);
    }

    public static List<Component> getEnchantmentComparisonTooltip(EnchantmentModifierDataStack dataStack, ItemStack oldStack, ItemStack newStack, int capacity) {
        var args = dataStack.createMethodArgs(oldStack, oldStack, newStack);
        return getEnchantmentComparisonTooltip(args, capacity);
    }

    public static List<Component> getEnchantmentComparisonTooltip(EnchantmentModifierDataStack.Args dataStack, int capacity) {
        List<Component> tooltip = new ArrayList<>();
        if (capacity != -1) {
            addModifierComponent(tooltip, MAGIC_CAPACITY, capacity, capacity + 1, true);
        }
        for (Holder<Attribute> attribute : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ATTRIBUTES) {
            addAttributeModifierComponent(tooltip, dataStack, attribute);
        }
        for (DataComponentType<?> component : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_VALUE_COMPONENTS) {
            addValueModifierComponent(tooltip, dataStack, component);
        }
        for (MapCodec<? extends EnchantmentEntityEffect> effectType : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ENTITY_EFFECTS) {
            var interpreter = EnchantmentModifierDisplayDataReloadListener.ENTITY_EFFECT_INTERPRETERS.get(effectType);
            if (interpreter != null) {
                addEntityModifierComponent(tooltip, dataStack, effectType);
            }
        }
        return tooltip;
    }

    public static void addAttributeModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, Holder<Attribute> attribute) {
        var filter = dataStack.getFilter();
        var oldStack = dataStack.getOldStack();
        var newStack = dataStack.getNewStack();
        float baseValue = dataStack.getBaseValueOrDefault(attribute);
        float oldValue = EnchantmentAttributeHelper.getAttributeValue(oldStack, filter, attribute, baseValue);
        float newValue = EnchantmentAttributeHelper.getAttributeValue(newStack, filter, attribute, baseValue);
        if (oldValue != newValue) {
            String key = createModifierLangKey(attribute);
            boolean isComparison = oldValue != 0;
            addModifierComponent(tooltip, key, oldValue, newValue, isComparison);
            dataStack.setNewBaseValue(attribute, newValue);
        }
    }

    public static void addValueModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, DataComponentType<?> componentType) {
        var lookup = Minecraft.getInstance().level.registryAccess().asGetterLookup();
        var oldStack = dataStack.getOldStack();
        var filter = dataStack.getFilter();
        var newStack = dataStack.getNewStack();
        float baseValue = dataStack.getBaseValueOrDefault(componentType);
        float oldValue = EnchantmentValueEffectHelper.findComponentValue(lookup, oldStack, filter, componentType, new MutableFloat(baseValue));
        float newValue = EnchantmentValueEffectHelper.findComponentValue(lookup, newStack, filter, componentType, new MutableFloat(baseValue));
        if (oldValue != newValue) {
            String key = createModifierLangKey(componentType);
            boolean isComparison = oldValue != 0;
            addModifierComponent(tooltip, key, oldValue, newValue, isComparison);
            dataStack.setNewBaseValue(componentType, newValue);
        }
    }

    public static void addEntityModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        Holder<Enchantment> filter = dataStack.getFilter();
        DisplayedEnchantmentValues oldValues = EnchantmentEntityEffectHelper.findEntityComponentInterpretation(dataStack, dataStack.getOldStack(), filter, effectType);
        DisplayedEnchantmentValues newValues = EnchantmentEntityEffectHelper.findEntityComponentInterpretation(dataStack, dataStack.getNewStack(), filter, effectType);

        for (int i = 0; i < newValues.size(); i++) {
            var enchantmentValue = newValues.get(i);
            float oldValue = oldValues.size() > i ? oldValues.get(i).value() : enchantmentValue.baseValue();
            float newValue = enchantmentValue.value();
            if (oldValue != newValue) {
                String id = enchantmentValue.id();
                String key = createModifierLangKey(id);
                boolean isComparison = oldValue != 0;
                addModifierComponent(tooltip, key, oldValue, newValue, isComparison);
                dataStack.setNewBaseValue(id, newValue);
            }
        }
    }

    public static void addModifierComponent(Collection<Component> tooltip, String key, float oldValue, float newValue, boolean isComparison) {
        var componentKey = key;
        if (isComparison) {
            componentKey = EnchantmentModifierDisplayDataReloadListener.comparison(key);
        }
        var left = Component.literal(FORMAT.format(oldValue)).withStyle(ChatFormatting.GRAY);
        var right = Component.literal(FORMAT.format(newValue)).withStyle(ChatFormatting.GRAY);
        Language language = Language.getInstance();
        MutableComponent component;
        if (language.has(key)) {
            component = Component.translatable(componentKey, left, right).withStyle(ChatFormatting.DARK_GRAY);
        }
        else {
            if (key.contains(":")) {
                key = key.substring(key.indexOf(":") + 1);
            }
            if (key.contains(".")) {
                key = key.substring(key.lastIndexOf(".modifier")+10);
            }
            var name = key.substring(key.indexOf(":") + 1).replace("_", " ");
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            component = Component.literal(name + ": ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(isComparison ? left : right);
            if (isComparison) {
                component.append(Component.literal(" >> ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(right);
            }
        }
        tooltip.add(component);
    }
}