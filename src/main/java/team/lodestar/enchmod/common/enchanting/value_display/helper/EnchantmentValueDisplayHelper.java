package team.lodestar.enchmod.common.enchanting.value_display.helper;

import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import team.lodestar.enchmod.common.enchanting.value_display.*;
import team.lodestar.enchmod.common.enchanting.value_display.data.*;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.systems.enchanting.*;

import javax.annotation.*;
import java.util.*;

public class EnchantmentValueDisplayHelper {

    public static float getValueComponentValue(EnchantmentModifierDataStack.Args dataStack, ItemStack item, DataComponentType<?> componentType) {
        Holder<Enchantment> filter = dataStack.getFilter();
        float baseValue = dataStack.getBaseValueOrDefault(componentType);
        return LodestoneEnchantmentValueEffectHelper.getComponentValue(item, dataStack.getEnchantedStack(), filter, componentType, baseValue);
    }

    @Nonnull
    public static ArrayList<DisplayedEnchantmentValue> getValueComponentInterpretation(EnchantmentModifierDataStack.Args dataStack, ItemStack item, DisplayedValueComponent display) {
        var effect = LodestoneEnchantmentDataHelper.findSpecialComponent(item, display.valueComponent());
        return display.complexDisplay().orElseThrow().getModifiers(dataStack, effect);
    }

    @Nonnull
    public static ArrayList<DisplayedEnchantmentValue> getEntityEffectInterpretation(EnchantmentModifierDataStack.Args dataStack, ItemStack item, DisplayedEntityEffect display) {
        var filter = LodestoneEntityEnchantmentEffectFilter.byRegistry(display.entityEffect())
                .withEnchantmentFilter(dataStack.getFilter())
                .withComparisonBroker(dataStack.getEnchantedStack());
        var effect = LodestoneEnchantmentEntityEffectHelper.findEnchantmentEffect(item, filter);
        return display.display().getModifiers(dataStack, effect);
    }

    public static float getItemBaseValue(EnchantmentModifierDataStack.Args dataStack, ItemStack stack, DataComponentType<?> component) {
        var displayed = ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.get(component);
        var display = displayed.getDisplay(stack, dataStack, component);

        return display.left().map(v -> {
            float baseValue = v.baseValue();

            var baseAttribute = v.baseAttribute();
            if (baseAttribute.isPresent()) {
                return dataStack.getBaseValueOrDefault(baseAttribute.get());
            }
            var baseComponent = v.baseComponent();
            if (baseComponent.isPresent()) {
                return dataStack.getBaseValueOrDefault(baseComponent.get());
            }
            if (component.equals(EnchantmentEffectComponents.ITEM_DAMAGE)) {
                baseValue = stack.getMaxDamage();
            }
            return baseValue;
        }).orElse(0f);
    }
}