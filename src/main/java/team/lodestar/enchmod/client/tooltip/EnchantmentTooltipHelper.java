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
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.tooltip.config.EnchantmentTooltipConfig;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.modifier.ArbitraryEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentInternalsHelper;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueHelper;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;

import java.text.DecimalFormat;
import java.util.*;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;
import static team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueHelper.getBaseValue;
import static team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener.createModifierLangKey;

public class EnchantmentTooltipHelper {

    public static final String MAGIC_CAPACITY = createModifierLangKey("magic_capacity");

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
            addModifierComponent(tooltip, MAGIC_CAPACITY, capacity, capacity + 1);
        }
        if (reference.isEmpty()) {
            reference = oldStack;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        for (Holder<Attribute> attribute : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ATTRIBUTES) {
            float baseValue = getBaseValue(player, reference, attribute);
            addAttributeModifierComponent(tooltip, oldStack, newStack, attribute, baseValue);
        }
        for (DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component : EnchantmentModifierDisplayDataReloadListener.DISPLAYED_VALUE_COMPONENTS) {
            float baseValue = getBaseValue(oldStack, component);
            addValueModifierComponent(tooltip, oldStack, newStack, baseValue, component);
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
            String type = createModifierLangKey(attributeType);
            addModifierComponent(tooltip, type, oldValue, newValue);
        }
    }

    public static void addValueModifierComponent(Collection<Component> tooltip, ItemStack oldStack, ItemStack newStack, float startingValue, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> effectType) {
        HolderGetter.Provider lookup = Minecraft.getInstance().level.registryAccess().asGetterLookup();
        float oldValue = EnchantmentInternalsHelper.findComponentValue(lookup, oldStack, new MutableFloat(startingValue), effectType);
        float newValue = EnchantmentInternalsHelper.findComponentValue(lookup, newStack, new MutableFloat(startingValue), effectType);
        if (oldValue != newValue) {
            String type = createModifierLangKey(effectType);
            addModifierComponent(tooltip, type, oldValue, newValue);
        }
    }

    public static void addEntityModifierComponent(Collection<Component> tooltip, ItemStack reference, ItemStack oldStack, ItemStack newStack, MapCodec<? extends EnchantmentEntityEffect> effectType) {
        Player player = Minecraft.getInstance().player;
        ArbitraryEnchantmentValues oldValues = EnchantmentInternalsHelper.findEntityComponentInterpretation(player, reference, oldStack, effectType);
        ArbitraryEnchantmentValues newValues = EnchantmentInternalsHelper.findEntityComponentInterpretation(player, reference, newStack, effectType);

        for (int i = 0; i < newValues.size(); i++) {
            var enchantmentValue = newValues.get(i);
            float oldValue = oldValues.size() > i ? oldValues.get(i).value() : enchantmentValue.baseValue();
            String type = createModifierLangKey(enchantmentValue.id());
            float newValue = enchantmentValue.value();
            if (oldValue != newValue) {
                addModifierComponent(tooltip, type, oldValue, newValue);
            }
        }
    }

    public static void addModifierComponent(Collection<Component> tooltip, String type, float oldValue, float newValue) {
        var left = Component.literal(FORMAT.format(oldValue)).withStyle(ChatFormatting.GRAY);
        var right = Component.literal(FORMAT.format(newValue)).withStyle(ChatFormatting.GRAY);
        var component = Component.translatable(type, left, right).withStyle(ChatFormatting.DARK_GRAY);
        tooltip.add(component);
    }
}