package team.lodestar.enchmod.client.tooltip.enchantment;

import com.mojang.datafixers.util.Either;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.client.tooltip.ItemEnchantmentBricksTooltipComponent;
import team.lodestar.enchmod.client.tooltip.enchantment.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedAttribute;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedEntityEffect;
import team.lodestar.enchmod.common.enchanting.value_display.EnchantmentDefinitionReader;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;
import team.lodestar.enchmod.common.enchanting.value_display.data.EnchantmentModifierDataStack;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.helpers.DataHelper;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentAttributeHelper;

import java.text.DecimalFormat;
import java.util.*;

import static team.lodestar.enchmod.common.enchanting.value_display.helper.EnchantmentValueDisplayHelper.*;

public class EnchantmentTooltipHelper {

    public enum DisplayType {
        INFO("info"),
        ATTRIBUTE("attribute"),
        VALUE_COMPONENT("value"),
        ENTITY_COMPONENT("entity");

        final String name;

        DisplayType(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public static final String MAGIC_CAPACITY = createDisplayLangKey(DisplayType.INFO, "magic_capacity");

    private static final DecimalFormat FORMAT = new DecimalFormat("0.##");


    @SuppressWarnings("DataFlowIssue")
    public static Component getEnchantmentHeaderTooltip(EnchantmentTooltipConfig config, Holder<Enchantment> enchantment, int enchantmentLevel) {
        var id = enchantment.getKey().location();
        var key = "enchantment." + id.getNamespace() + "." + id.getPath();
        var header = Component.translatable(key);
        if (enchantmentLevel < 0) {
            return header;
        }
        int maxLevel = enchantment.value().getMaxLevel();
        var leftNumeral = CommonComponents.space().append(Component.translatable("enchantment.level." + enchantmentLevel));
        if (!config.hasFancyName()) {
            return header.append(leftNumeral).withStyle(ChatFormatting.GRAY);
        }
        header.withStyle(ChatFormatting.YELLOW);
        int maxEnchantmentLevel = enchantment.value().getMaxLevel();
        if (enchantmentLevel > maxEnchantmentLevel) {
            leftNumeral.withStyle(ChatFormatting.GOLD);
        }
        if (maxLevel == 1) {
            return header.append(leftNumeral);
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

    @SuppressWarnings("DataFlowIssue")
    public static List<Component> getEnchantmentTechnicalDetailsTooltip(ItemStack stack, EnchantmentTooltipConfig config, Holder<Enchantment> enchantment) {
        var details = new ArrayList<Component>();
        var equivalent = EnchantmentConversion.findEquivalentEnchantments(enchantment);
        if (equivalent.isEmpty()) {
            var id = enchantment.getKey().location();
            details.add(Component.literal(id.toString()).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            MutableComponent component = Component.literal("[").withStyle(ChatFormatting.DARK_GRAY);
            for (int i = 0; i < equivalent.size(); i++) {
                Holder<Enchantment> otherEnchantment = equivalent.get(i);
                var id = otherEnchantment.getKey().location();
                var checkedStack = !config.getReferencedStack().isEmpty() ? config.getReferencedStack() : stack;
                boolean isEncompassed = checkedStack.supportsEnchantment(otherEnchantment);
                var style = isEncompassed ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY;
                component.append(Component.literal(id.toString()).withStyle(style));
                if (i != equivalent.size() - 1) {
                    component.append(Component.literal(" / ").withStyle(ChatFormatting.DARK_GRAY));
                }
            }
            component.append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY));
            details.add(component);
        }
        return details;
    }

    public static List<Component> createTooltip(List<Component> original, ItemStack stack) {
        var mutable = new ArrayList<>(original);
        if (stack.has(ModDataComponents.ENCHANTMENT_BRICKS)) {
            var component = stack.get(ModDataComponents.ENCHANTMENT_BRICKS);
            ItemEnchantmentBricksTooltipComponent tooltip = new ItemEnchantmentBricksTooltipComponent(component, EnchantmentTooltipConfig.createSearchAliases());
            var tooltipEntries = tooltip.getTooltipEntries();
            var entries = tooltipEntries.getTooltipEntries();
            for (EnchantmentTooltipEntry entry : entries) {
                if (entry.getLevel() > 0) {
                    entry.addToSearchTree(mutable);
                }
            }
        }
        return mutable;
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
            if (entry.getLevel() > 0) {
                if (!entry.isVisible()) {
                    //A bit ugly, we don't want to add the tooltip if it's not visible, but we still need it to update the data stack as if it was shown
                    entry.addToTooltip(dataStack, e -> {
                    }, stack);
                    continue;
                }
                entry.addToTooltip(dataStack, tooltip::add, stack);
            }
        }
        return tooltip;
    }

    public static List<Component> getEnchantmentEffectTooltip(EnchantmentModifierDataStack dataStack, EnchantmentTooltipConfig config, ItemStack stack, Holder<Enchantment> enchantment, int level) {
        var referencedStack = config.getReferencedStack();
        var reduced = stack.copy();
        int reducedLevel = config.getLevelForComparison(level);
        var type = ModDataComponents.ENCHANTMENT_BRICKS;
        var component = stack.getOrDefault(type, WaywardItemEnchantmentsDataComponent.EMPTY);
        reduced.set(type, component.limitEnchantment(enchantment, reducedLevel));
        var args = dataStack.createMethodArgs(referencedStack, reduced, stack, enchantment);
        return getEnchantmentComparisonTooltip(args, -1);
    }

    public static List<Component> getEnchantmentComparisonTooltip(EnchantmentModifierDataStack dataStack, ItemStack oldStack, ItemStack newStack, int capacity) {
        var args = dataStack.createMethodArgs(oldStack, oldStack, newStack);
        return getEnchantmentComparisonTooltip(args, capacity);
    }

    public static List<Component> getEnchantmentComparisonTooltip(EnchantmentModifierDataStack.Args dataStack, int capacity) {
        List<Component> tooltip = new ArrayList<>();
        if (capacity != -1) {
            addModifierComponent(tooltip, dataStack, MAGIC_CAPACITY, capacity, capacity + 1, true);
        }
        for (DisplayedAttribute display : ModEnchantmentData.DISPLAYED_ATTRIBUTES.values()) {
            addAttributeModifierComponent(tooltip, dataStack, display);
        }
        for (DisplayedValueComponent display : ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.values()) {
            addValueModifierComponent(tooltip, dataStack, display);
        }
        for (DisplayedEntityEffect display : ModEnchantmentData.DISPLAYED_ENTITY_EFFECTS.values()) {
            addEntityModifierComponent(tooltip, dataStack, display);
        }
        return tooltip;
    }

    public static void addAttributeModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, DisplayedAttribute data) {
        var filter = dataStack.getFilter();
        var oldStack = dataStack.getOldStack();
        var newStack = dataStack.getNewStack();
        var attribute = data.attribute();
        float baseValue = dataStack.getBaseValueOrDefault(attribute);
        float oldValue = LodestoneEnchantmentAttributeHelper.getAttributeValue(oldStack, filter, attribute, baseValue);
        float newValue = LodestoneEnchantmentAttributeHelper.getAttributeValue(newStack, filter, attribute, baseValue);
        float actualOldValue = oldValue;
        float actualNewValue = newValue;
        var optional = data.baseAttribute();
        if (optional.isPresent()) {
            var reference = optional.get();
            float baseReferenceValue = dataStack.getBaseValueOrDefault(reference);
            actualOldValue *= LodestoneEnchantmentAttributeHelper.getAttributeValue(oldStack, filter, reference, baseReferenceValue);
            actualNewValue *= LodestoneEnchantmentAttributeHelper.getAttributeValue(newStack, filter, reference, baseReferenceValue);
        }
        if (actualOldValue != actualNewValue) {
            dataStack.setNewBaseValue(attribute, newValue);
            String key = createAttributeDisplayLangKey(data.attribute());
            boolean isComparison = oldValue != 0;
            addModifierComponent(tooltip, dataStack, key, actualOldValue, actualNewValue, isComparison);
        }
    }

    public static void addValueModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, DisplayedValueComponent data) {
        var oldStack = dataStack.getOldStack();
        var newStack = dataStack.getNewStack();
        var enchantedStack = dataStack.getEnchantedStack();
        var component = data.valueComponent();
        var display = data.getDisplay(enchantedStack);
        display.ifLeft(simple -> {
            float oldValue = getValueComponentValue(dataStack, oldStack, component);
            float newValue = getValueComponentValue(dataStack, newStack, component);
            var actualOldValue = simple.applyPostProcessor(dataStack, oldValue);
            var actualNewValue = simple.applyPostProcessor(dataStack, newValue);
            if (actualOldValue != actualNewValue) {
                var key = simple.getLangKey(component);
                boolean isComparison = oldValue != 0;
                addModifierComponent(tooltip, dataStack, key, actualOldValue, actualNewValue, isComparison);
                dataStack.setNewBaseValue(component, newValue);
                if (simple.effectivelyAnAttribute()) {
                    var optional = simple.baseAttribute();
                    if (optional.isPresent()) {
                        Holder<Attribute> baseAttribute = optional.get();
                        dataStack.setNewBaseValue(baseAttribute, newValue);
                    }
                }
            }
        });
        display.ifRight(complex -> {
            var oldValues = complex.getValueComponentInterpretation(dataStack, dataStack.getOldStack(), data);
            var newValues = complex.getValueComponentInterpretation(dataStack, dataStack.getNewStack(), data);
            addComplexModifierComponent(tooltip, dataStack, DisplayType.VALUE_COMPONENT, oldValues, newValues);
        });
    }

    public static void addEntityModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, DisplayedEntityEffect data) {
        EnchantmentDefinitionReader display = data.display();
        var oldValues = display.getEntityEffectInterpretation(dataStack, dataStack.getOldStack(), data);
        var newValues = display.getEntityEffectInterpretation(dataStack, dataStack.getNewStack(), data);
        addComplexModifierComponent(tooltip, dataStack, DisplayType.ENTITY_COMPONENT, oldValues, newValues);
    }

    public static void addComplexModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, DisplayType displayType, ArrayList<EnchantmentDefinitionReader.Data> oldValues, ArrayList<EnchantmentDefinitionReader.Data> newValues) {
        for (int i = 0; i < newValues.size(); i++) {
            var enchantmentValue = newValues.get(i);
            float oldValue = oldValues.size() > i ? oldValues.get(i).value() : enchantmentValue.baseValue();
            float newValue = enchantmentValue.value();
            if (oldValue != newValue) {
                String id = enchantmentValue.id();
                String key = createDisplayLangKey(displayType, id);
                boolean isComparison = oldValue != 0;
                addModifierComponent(tooltip, dataStack, key, oldValue, newValue, isComparison);
                dataStack.setNewBaseValue(id, newValue);
            }
        }
    }

    public static void addModifierComponent(Collection<Component> tooltip, EnchantmentModifierDataStack.Args dataStack, String key, float oldValue, float newValue, boolean isComparison) {
        var language = Language.getInstance();
        var filter = dataStack.getFilter();
        if (filter != null) {
            var enchantmentSpecific = createValueDisplayLangKey(key, filter.getKey());
            if (language.has(enchantmentSpecific)) {
                key = enchantmentSpecific;
            }
        }
        if (isComparison) {
            key = comparison(key);
        }
        var left = Component.literal(FORMAT.format(oldValue)).withStyle(ChatFormatting.GRAY);
        var right = Component.literal(FORMAT.format(newValue)).withStyle(ChatFormatting.GRAY);
        MutableComponent component = Component.literal("┇ ").withStyle(ChatFormatting.DARK_GRAY);
        if (language.has(key)) {
            component.append(Component.translatable(key, left, right).withStyle(ChatFormatting.DARK_GRAY));
        } else {

            if (key.contains(":")) {
                key = key.substring(key.indexOf(":") + 1);
            }
            if (key.contains(".")) {
                key = key.substring(key.lastIndexOf(".modifier") + 10);
            }
            var name = key.substring(key.indexOf(":") + 1);
            name = DataHelper.toTitleCase(name, "_");
            component.append(Component.literal(name + ": ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(isComparison ? left : right));
            if (isComparison) {
                component.append(Component.literal(" >> ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(right);
            }
        }
        tooltip.add(component);
    }

    @SuppressWarnings("DataFlowIssue")
    public static String createAttributeDisplayLangKey(Holder<Attribute> attribute) {
        return createDisplayLangKey(DisplayType.ATTRIBUTE, attribute.getKey().location().toString());
    }

    public static String createValueDisplayLangKey(DataComponentType<?> component) {
        return createValueDisplayLangKey(DisplayedValueComponent.getComponentId(component));
    }

    public static String createValueDisplayLangKey(ResourceLocation id) {
        return createDisplayLangKey(DisplayType.VALUE_COMPONENT, id.toString());
    }

    public static String createValueDisplayLangKey(String id, ResourceKey<Enchantment> enchantment) {
        var key = id;
        if (!key.startsWith("enchmod.value_display.")) {
            key = createDisplayLangKey(DisplayType.VALUE_COMPONENT, id);
        }
        return variant(key, enchantment.location().toString());
    }

    public static String createDisplayLangKey(DisplayType type, String key) {
        return "enchmod.value_display." + type.getName() + "." + key;
    }

    public static String variant(String key, String variant) {
        if (variant.isEmpty()) {
            return key;
        }
        return key + "." + variant;
    }

    public static String comparison(String key) {
        return key + ".comparison";
    }
}