package team.lodestar.enchmod.common.enchanting.helper;

import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.tooltip.attribute.AttributeTooltipRenderer;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Predicate;

import static team.lodestar.enchmod.common.enchanting.helper.EnchantmentDataHelper.runIterationOnItem;


public class EnchantmentAttributeHelper {

    public static float getAttributeValue(ItemStack stack, @Nullable Holder<Enchantment> filter, Holder<Attribute> targetAttribute, float baseValue) {
        var value = new MutableFloat(baseValue);

        runIterationOnItem(stack, filter, (enchantment, level) -> enchantment.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES).forEach(effect -> {
            var modifier = effect.getModifier(level, EquipmentSlotGroup.ANY);
            if (effect.attribute().equals(targetAttribute)) {
                value.setValue(compute(modifier, value.getValue()));
            }
        }));
        if (stack.is(ModTags.ItemTags.ENCHANTMENT_HOLDER)) {
            runIterationOnItem(stack, filter, (enchantment, level) -> enchantment.value().getEffects(ModEnchantmentComponents.SLOT_BOUND_ATTRIBUTES.get()).forEach(effect -> {
                var modifier = effect.getModifier(level, EquipmentSlotGroup.ANY);
                if (effect.attribute().equals(targetAttribute)) {
                    value.setValue(compute(modifier, value.getValue()));
                }
            }));
        }
        return value.getValue();
    }


    public static float getItemBaseValue(float baseValue, ItemStack stack, Holder<Attribute> attribute) {
        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();

        Multimap<Holder<Attribute>, AttributeModifier> added = AttributeTooltipRenderer.addBaseModifiers(stack);
        for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : added.entries()) {
            modifiers = modifiers.withModifierAdded(entry.getKey(), entry.getValue(), EquipmentSlotGroup.ANY);
        }
        return compute(modifiers, e -> e.attribute().equals(attribute) && !isEnchantmentAttribute(e), baseValue);
    }

    public static boolean isEnchantmentAttribute(ItemAttributeModifiers.Entry entry) {
        return entry.modifier().id().getPath().contains("enchantment");
    }

    public static float compute(ItemAttributeModifiers modifiers, Predicate<ItemAttributeModifiers.Entry> filter, double baseValue) {
        double value = baseValue;

        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (filter.test(entry)) {
                AttributeModifier modifier = entry.modifier();
                value = compute(modifier, value);
            }
        }
        return (float) value;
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
