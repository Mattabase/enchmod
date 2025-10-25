package team.lodestar.enchmod.common.enchanting.helper;

import com.google.common.collect.Multimap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import team.lodestar.enchmod.core.handlers.attribute.SweepAttackHandler;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModTags;

import java.util.ArrayList;
import java.util.Collection;

public class EnchantmentAttributeTweaks {

    public static final ResourceLocation BASE_MINING_EFFICIENCY = ResourceLocation.withDefaultNamespace("base_mining_efficiency");

    public static Multimap<Holder<Attribute>, AttributeModifier> getModifiersForTooltip(Multimap<Holder<Attribute>, AttributeModifier> original, ItemStack stack, EquipmentSlotGroup slot) {
        var group = EquipmentSlotGroup.MAINHAND;
        if (stack.is(ModTags.ItemTags.RANGED_ENCHANTABLE)) {
            group = EquipmentSlotGroup.HAND;
        }

        if (slot.equals(group)) {
            return getAccurateItemModifiers(original, stack);
        }
        return original;
    }

    public static Multimap<Holder<Attribute>, AttributeModifier> getAccurateItemModifiers(ItemStack stack) {
        var map = EnchantmentAttributeHelper.asAttributeMap(stack.getAttributeModifiers());
        return getAccurateItemModifiers(map, stack);
    }

    public static Multimap<Holder<Attribute>, AttributeModifier> getAccurateItemModifiers(Multimap<Holder<Attribute>, AttributeModifier> map, ItemStack stack) {
        if (stack.is(ItemTags.MINING_ENCHANTABLE)) {
            Tool tool = stack.get(DataComponents.TOOL);
            if (tool != null) {
                double speed = tool.rules().stream().mapToDouble(r -> r.speed().orElse(0f).doubleValue()).max().orElse(0);
                map.put(Attributes.MINING_EFFICIENCY, new AttributeModifier(BASE_MINING_EFFICIENCY, speed, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        if (map.containsKey(Attributes.SWEEPING_DAMAGE_RATIO)) {
            var modifiers = EnchantmentAttributeHelper.asAttributeModifiers(map);
            Collection<AttributeModifier> needsRecalculation = new ArrayList<>(map.get(Attributes.SWEEPING_DAMAGE_RATIO));
            map.removeAll(Attributes.SWEEPING_DAMAGE_RATIO);
            for (AttributeModifier attributeModifier : needsRecalculation) {
                map.put(Attributes.SWEEPING_DAMAGE_RATIO, modifyAttribute(modifiers, attributeModifier, Attributes.ATTACK_DAMAGE));
            }
        }

        if (map.containsKey(ModAttributeTypes.ARROW_DAMAGE)) {
            var modifiers = EnchantmentAttributeHelper.asAttributeModifiers(map);
            Collection<AttributeModifier> needsRecalculation = new ArrayList<>(map.get(ModAttributeTypes.ARROW_DAMAGE));
            map.removeAll(ModAttributeTypes.ARROW_DAMAGE);
            for (AttributeModifier attributeModifier : needsRecalculation) {
                map.put(ModAttributeTypes.ARROW_DAMAGE, modifyAttribute(modifiers, attributeModifier, ModAttributeTypes.ARROW_VELOCITY));
            }
        }
        return map;
    }

    public static AttributeModifier modifyAttribute(ItemAttributeModifiers modifiers, AttributeModifier modifier, Holder<Attribute> baseValue) {
        LocalPlayer player = Minecraft.getInstance().player;
        float playerBase = (float) player.getAttributeBaseValue(baseValue);
        float itemBase = EnchantmentAttributeHelper.getBaseValue(modifiers, playerBase, baseValue);
        return new AttributeModifier(modifier.id(), modifier.amount() * itemBase, AttributeModifier.Operation.ADD_VALUE);
    }

    public static ResourceLocation getBaseId(IAttributeExtension attribute) {
        if (attribute.equals(Attributes.MINING_EFFICIENCY.value())) {
            return BASE_MINING_EFFICIENCY;
        }
        if (attribute.equals(Attributes.SWEEPING_DAMAGE_RATIO.value())) {
            return SweepAttackHandler.BASE_SWEEP_DAMAGE;
        }
        return null;
    }
}
