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
    public static DisplayedEnchantmentValues getEntityComponentInterpretation(EnchantmentModifierDataStack.Args dataStack, ItemStack item, DisplayTypes.DisplayedEntityEffect display) {
        DisplayedEnchantmentValues interpretation = new DisplayedEnchantmentValues(new ArrayList<>());
        var filter = LodestoneEntityEnchantmentEffectFilter.byRegistry(display.entityEffect())
                .withEnchantmentFilter(dataStack.getFilter())
                .withComparisonBroker(dataStack.getEnchantedStack());
        var effect = LodestoneEnchantmentEntityEffectHelper.findEnchantmentEffect(item, filter);
        display.reader().getModifiers(dataStack, effect).ifPresent(interpretation::fuse);
        return interpretation;
    }

    public static float getItemBaseValue(EnchantmentModifierDataStack.Args dataStack, ItemStack stack, DataComponentType<?> component) {
        var displayed = ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.get(component);
        var display = displayed.findMatching(stack);
        float baseValue = display.baseValue();

        var baseAttribute = display.baseAttribute();
        if (baseAttribute.isPresent()) {
            return dataStack.getBaseValueOrDefault(baseAttribute.get());
        }
        var baseComponent = display.baseComponent();
        if (baseComponent.isPresent()) {
            return dataStack.getBaseValueOrDefault(baseComponent.get());
        }
        if (component.equals(EnchantmentEffectComponents.ITEM_DAMAGE)) {
            baseValue = stack.getMaxDamage();
        }
        return baseValue;
    }
}