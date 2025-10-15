package team.lodestar.enchmod.client.tooltip;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.AllOf;
import net.minecraft.world.item.enchantment.effects.DamageEntity;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.tooltip.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayedEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentInternalsHelper;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueHelper;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.text.DecimalFormat;
import java.util.*;

import static team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueHelper.getBaseValue;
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
        for (EnchantmentTooltipEntry entry : entries) {
            if (config.getDisplayLimit() != null) {
                if (!entry.getEnchantment().equals(config.getDisplayLimit())) {
                    continue;
                }
            }
            if (entry.getLevel() > 0) {
                entry.addToTooltip(tooltip, stack);
            }
        }
        return tooltip;
    }

    public static List<Component> getEnchantmentEffectTooltip(EnchantmentTooltipConfig config, ItemStack stack, Holder<Enchantment> enchantment, int level) {
        ItemStack reduced = stack.copy();
        int reducedLevel = config.getLevelForComparison(level);
        var type = ModDataComponents.ENCHANTMENT_BRICKS;
        var component = stack.getOrDefault(type, EnchantmentBrickDataComponent.EMPTY);
        reduced.set(type, component.limitEnchantment(enchantment, reducedLevel));
        return getEnchantmentComparisonTooltip(config.getReferencedStack(), reduced, stack, -1);
    }

    public static List<Component> getEnchantmentComparisonTooltip(ItemStack oldStack, ItemStack newStack, int capacity) {
        return getEnchantmentComparisonTooltip(oldStack, oldStack, newStack, capacity);
    }
    public static List<Component> getEnchantmentComparisonTooltip(ItemStack reference, ItemStack oldStack, ItemStack newStack, int capacity) {
        List<Component> tooltip = new ArrayList<>();
        if (capacity != -1) {
            addModifierComponent(tooltip, MAGIC_CAPACITY, capacity, capacity + 1, true);
        }
        if (reference.isEmpty()) {
            reference = oldStack;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        for (Holder<Attribute> attribute : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ATTRIBUTES) {
            float baseValue = getBaseValue(player, reference, attribute);
            addAttributeModifierComponent(tooltip, oldStack, newStack, attribute, baseValue);
        }
        for (DataComponentType<?> component : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_VALUE_COMPONENTS) {
            float baseValue = getBaseValue(oldStack, component);
            addValueModifierComponent(tooltip, oldStack, newStack, component, baseValue);
        }
        for (MapCodec<? extends EnchantmentEntityEffect> effectType : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ENTITY_EFFECTS) {
            var interpreter = EnchantmentModifierDisplayDataReloadListener.ENTITY_EFFECT_INTERPRETERS.get(effectType);
            if (interpreter != null) {
                addEntityModifierComponent(tooltip, reference, oldStack, newStack, effectType);
            }
        }
        return tooltip;
    }

    public static void addAttributeModifierComponent(Collection<Component> tooltip, ItemStack oldStack, ItemStack newStack, Holder<Attribute> attributeType, float baseValue) {
        float oldValue = EnchantmentValueHelper.getAttributeValue(oldStack, attributeType, baseValue);
        float newValue = EnchantmentValueHelper.getAttributeValue(newStack, attributeType, baseValue);
        if (oldValue != newValue) {
            String key = createModifierLangKey(attributeType);
            boolean isComparison = oldValue != 0;
            addModifierComponent(tooltip, key, oldValue, newValue, isComparison);
        }
    }

    public static void addValueModifierComponent(Collection<Component> tooltip, ItemStack oldStack, ItemStack newStack, DataComponentType<?> componentType, float baseValue) {
        HolderGetter.Provider lookup = Minecraft.getInstance().level.registryAccess().asGetterLookup();
        float oldValue = EnchantmentInternalsHelper.findComponentValue(lookup, oldStack, new MutableFloat(baseValue), componentType);
        float newValue = EnchantmentInternalsHelper.findComponentValue(lookup, newStack, new MutableFloat(baseValue), componentType);
        if (oldValue != newValue) {
            String key = createModifierLangKey(componentType);
            boolean isComparison = oldValue != 0;
            addModifierComponent(tooltip, key, oldValue, newValue, isComparison);
        }
    }

    public static void addEntityModifierComponent(Collection<Component> tooltip, ItemStack reference, ItemStack oldStack, ItemStack newStack, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        Player player = Minecraft.getInstance().player;
        DisplayedEnchantmentValues oldValues = EnchantmentInternalsHelper.findEntityComponentInterpretation(player, reference, oldStack, effectType);
        DisplayedEnchantmentValues newValues = EnchantmentInternalsHelper.findEntityComponentInterpretation(player, reference, newStack, effectType);

        for (int i = 0; i < newValues.size(); i++) {
            var enchantmentValue = newValues.get(i);
            float oldValue = oldValues.size() > i ? oldValues.get(i).value() : enchantmentValue.baseValue();
            float newValue = enchantmentValue.value();
            if (oldValue != newValue) {
                String key = createModifierLangKey(enchantmentValue.id());
                boolean isComparison = oldValue != 0;
                addModifierComponent(tooltip, key, oldValue, newValue, isComparison);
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
                component.append(Component.literal(">>").withStyle(ChatFormatting.DARK_GRAY))
                        .append(right);
            }
        }
        tooltip.add(component);
    }
}