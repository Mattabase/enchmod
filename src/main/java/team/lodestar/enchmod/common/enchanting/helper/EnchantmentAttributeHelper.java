package team.lodestar.enchmod.common.enchanting.helper;

import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Predicate;

import static net.neoforged.neoforge.common.util.AttributeUtil.sortedMap;
import static team.lodestar.enchmod.common.enchanting.helper.EnchantmentDataHelper.runIterationOnItem;


public class EnchantmentAttributeHelper {

    public static float getAttributeValue(ItemStack stack, @Nullable Holder<Enchantment> filter, Holder<Attribute> attribute, float baseValue) {
        var value = new MutableFloat(baseValue);
        boolean isHolder = stack.is(ModTags.ItemTags.ENCHANTMENT_HOLDER);

        runIterationOnItem(stack, filter, (enchantment, level) -> enchantment.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES).forEach(effect -> {
            if (effect.attribute().equals(attribute)) {
                var modifier = effect.getModifier(level, EquipmentSlotGroup.ANY);
                value.setValue(compute(modifier, value.getValue()));
            }
        }));
        if (isHolder) {
            runIterationOnItem(stack, filter, (enchantment, level) -> enchantment.value().getEffects(ModEnchantmentComponents.SLOT_BOUND_ATTRIBUTES.get()).forEach(effect -> {
                if (effect.attribute().equals(attribute)) {
                    var modifier = effect.getModifier(level, EquipmentSlotGroup.ANY);
                    value.setValue(compute(modifier, value.getValue()));
                }
            }));
        }
        return value.getValue();
    }

    /**
     * Returns the raw value of an attribute on an item as it is by vanilla rules.
     * Any influence from enchantments is ignored.
     * @param modifiers The item's modifiers to check
     * @param baseValue The base value for the attribute
     * @param attribute The attribute to check for
     * @return The value representing the attribute without any enchantment influence.
     */
    public static float getBaseItemValue(ItemAttributeModifiers modifiers, float baseValue, Holder<Attribute> attribute) {
        return compute(modifiers, e -> e.attribute().equals(attribute) && isBaseAttribute(e), baseValue);
    }
    /**
     * Returns the final value of an attribute on an item as it is by vanilla rules.
     * Any influence from enchantments is ignored.
     * @param modifiers The item's modifiers to check
     * @param baseValue The base value for the attribute
     * @param attribute The attribute to check for
     * @return The value representing the attribute without any enchantment influence.
     */
    public static float getItemValue(ItemAttributeModifiers modifiers, float baseValue, Holder<Attribute> attribute) {
        return compute(modifiers, e -> e.attribute().equals(attribute), baseValue);
    }

    public static boolean isBaseAttribute(ItemAttributeModifiers.Entry entry) {
        return !entry.modifier().id().getPath().contains("enchantment");
    }

    public static ItemAttributeModifiers asAttributeModifiers(Multimap<Holder<Attribute>, AttributeModifier> map) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : map.entries()) {
            builder.add(entry.getKey(), entry.getValue(), EquipmentSlotGroup.ANY);
        }
        return builder.build();
    }

    public static Multimap<Holder<Attribute>, AttributeModifier> asAttributeMap(ItemAttributeModifiers modifiers) {
        Multimap<Holder<Attribute>, AttributeModifier> map = sortedMap();
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            map.put(entry.attribute(), entry.modifier());
        }
        return map;
    }

    public static float compute(ItemAttributeModifiers modifiers, Predicate<ItemAttributeModifiers.Entry> filter, double baseValue) {
        double value = baseValue;
        var matching = findMatching(modifiers, filter);
        for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : matching.entries()) {
            AttributeModifier modifier = entry.getValue();
            value = compute(modifier, value);
        }
        return (float) value;
    }

    public static Multimap<Holder<Attribute>, AttributeModifier> findMatching(ItemAttributeModifiers modifiers, Predicate<ItemAttributeModifiers.Entry> filter) {
        Multimap<Holder<Attribute>, AttributeModifier> map = sortedMap();
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (filter.test(entry)) {
                map.put(entry.attribute(), entry.modifier());
            }
        }
        return map;
    }

    public static float compute(AttributeModifier modifier, double baseValue) {
        double value = baseValue;

        double d1 = modifier.amount();

        value += switch (modifier.operation()) {
            case ADD_VALUE -> d1;
            case ADD_MULTIPLIED_BASE -> d1 * baseValue;
            case ADD_MULTIPLIED_TOTAL -> d1 * value;
        };

        return (float) value;
    }
}
