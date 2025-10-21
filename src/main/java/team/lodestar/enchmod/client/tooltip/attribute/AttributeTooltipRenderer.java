package team.lodestar.enchmod.client.tooltip.attribute;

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
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentAttributeHelper;
import team.lodestar.enchmod.core.handlers.DrawSpeedHandler;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModTags;

import static net.neoforged.neoforge.common.util.AttributeUtil.sortedMap;

public class AttributeTooltipRenderer {

    public static final ResourceLocation BASE_MINING_EFFICIENCY = ResourceLocation.withDefaultNamespace("base_mining_efficiency");

    public static Multimap<Holder<Attribute>, AttributeModifier> addBaseModifiers(ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = sortedMap();
        Tool tool = stack.get(DataComponents.TOOL);
        if (tool != null) {
            if (stack.is(ItemTags.MINING_ENCHANTABLE)) {
                double speed = tool.rules().stream().mapToDouble(r -> r.speed().orElse(0f).doubleValue()).max().orElse(0);
                modifiers.put(Attributes.MINING_EFFICIENCY, new AttributeModifier(BASE_MINING_EFFICIENCY, speed, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return modifiers;
    }

    public static Multimap<Holder<Attribute>, AttributeModifier> addAttributesForTooltip(Multimap<Holder<Attribute>, AttributeModifier> modifiers, ItemStack stack, EquipmentSlotGroup slot) {
        if (slot.equals(EquipmentSlotGroup.MAINHAND)) {
            modifiers.putAll(addBaseModifiers(stack));
        }
        return modifiers;
    }

    public static ResourceLocation getBaseId(IAttributeExtension attribute) {
        if (attribute.equals(Attributes.MINING_EFFICIENCY.value())) {
            return BASE_MINING_EFFICIENCY;
        }
        if (attribute.equals(ModAttributeTypes.DRAW_SPEED.value())) {
            return DrawSpeedHandler.BASE_DRAW_SPEED;
        }
        return null;
    }
}
