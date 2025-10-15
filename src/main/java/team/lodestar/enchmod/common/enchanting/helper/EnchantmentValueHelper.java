package team.lodestar.enchmod.common.enchanting.helper;

import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.client.tooltip.attribute.AttributeTooltipRenderer;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import java.util.*;
import java.util.function.Predicate;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

public class EnchantmentValueHelper {

    public static float getAttributeValue(ItemStack stack, Holder<Attribute> targetAttribute, float baseValue) {
        var value = new MutableFloat(baseValue);

        runIterationOnItem(stack, (enchantment, level) -> enchantment.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES).forEach(effect -> {
            var modifier = effect.getModifier(level, EquipmentSlotGroup.ANY);
            if (effect.attribute().equals(targetAttribute)) {
                value.setValue(compute(modifier, value.getValue()));
            }
        }));
        if (stack.is(ModTags.ItemTags.ENCHANTMENT_HOLDER)) {
            runIterationOnItem(stack, (enchantment, level) -> enchantment.value().getEffects(ModEnchantmentComponents.SLOT_BOUND_ATTRIBUTES.get()).forEach(effect -> {
                var modifier = effect.getModifier(level, EquipmentSlotGroup.ANY);
                if (effect.attribute().equals(targetAttribute)) {
                    value.setValue(compute(modifier, value.getValue()));
                }
            }));
        }
        return value.getValue();
    }

    public static float getBaseValue(Player player, ItemStack stack, Holder<Attribute> attribute) {
        double value = player.getAttributeBaseValue(attribute);
        //TODO: This could be faulty...
        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();

        Multimap<Holder<Attribute>, AttributeModifier> added = AttributeTooltipRenderer.addBaseModifiers(stack);
        for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : added.entries()) {
            modifiers = modifiers.withModifierAdded(entry.getKey(), entry.getValue(), EquipmentSlotGroup.ANY);
        }
        return compute(modifiers, e -> e.attribute().equals(attribute) && !isEnchantmentAttribute(e), value);
    }

    public static float getBaseValue(ItemStack stack, DataComponentType<?> component) {
        float baseValue = 0;
        Set<DataComponentType<?>> baseOne = new HashSet<>(List.of( //TODO: unhardcode this
                EnchantmentEffectComponents.DAMAGE, EnchantmentEffectComponents.KNOCKBACK, EnchantmentEffectComponents.PROJECTILE_COUNT, EnchantmentEffectComponents.PROJECTILE_PIERCING
        ));
        if (baseOne.contains(component)) {
            baseValue = 1;
            if (component.equals(EnchantmentEffectComponents.DAMAGE)) {
                //TODO: Unhardcode this
                return compute(stack.getAttributeModifiers(), e -> e.attribute().equals(Attributes.ATTACK_DAMAGE), baseValue);
            }
        } else if (component.equals(EnchantmentEffectComponents.ITEM_DAMAGE)) {
            baseValue = stack.getMaxDamage();
        }
        return baseValue;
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
