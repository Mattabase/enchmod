package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.lodestone.systems.item.LodestoneItemProperties;

public class DrawSpeedHandler {

    public static final ResourceLocation BASE_DRAW_SPEED = ResourceLocation.withDefaultNamespace("base_draw_speed");

    public static boolean modifyDrawSpeed(LivingEntity target, ItemStack stack) {
        if (stack.is(ModTags.ItemTags.AFFECTED_BY_DRAW_SPEED)) {
            float drawSpeed = (float) target.getAttributeValue(ModAttributeTypes.DRAW_SPEED);
            var data = target.getData(ModAttachmentTypes.DRAW_SPEED_DATA);
            int raise = data.increment(drawSpeed);
            target.useItemRemaining -= raise;
            if (target.useItemRemaining <= 0 && !target.level().isClientSide && !stack.useOnRelease()) {
                target.completeUsingItem();
            }
            return true;
        }
        return false;
    }

    public static Item.Properties addCrossbowDrawSpeed(Item.Properties properties) {
        return addDrawSpeed(properties, 0.75f);
    }

    public static Item.Properties addBowDrawSpeed(Item.Properties properties) {
        return addDrawSpeed(properties, 1.0f);
    }

    public static Item.Properties addDrawSpeed(Item.Properties properties, float amount) {
        return mergeAttributes(properties,
                ItemAttributeModifiers.builder()
                        .add(ModAttributeTypes.DRAW_SPEED, new AttributeModifier(BASE_DRAW_SPEED, amount, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HAND)
                        .build());
    }

    protected static Item.Properties mergeAttributes(Item.Properties properties, ItemAttributeModifiers attributes) {
        DataComponentMap.Builder components = properties.components;
        if (components != null && components.build().has(DataComponents.ATTRIBUTE_MODIFIERS)) {
            ItemAttributeModifiers existing = components.build().get(DataComponents.ATTRIBUTE_MODIFIERS);
            var builder = ItemAttributeModifiers.builder();
            if (existing != null) {
                for (ItemAttributeModifiers.Entry entry : existing.modifiers()) {
                    builder.add(entry.attribute(), entry.modifier(), entry.slot());
                }
            }
            for (ItemAttributeModifiers.Entry entry : attributes.modifiers()) {
                builder.add(entry.attribute(), entry.modifier(), entry.slot());
            }
            return properties.attributes(builder.build());
        }
        return properties.attributes(attributes);
    }
}
