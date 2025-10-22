package team.lodestar.enchmod.common.enchanting.modifier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;

import java.util.Optional;

public class DisplayTypes {

    public record DisplayedAttribute(Holder<Attribute> attribute, Optional<Holder<Attribute>> baseAttribute) {

        public static DisplayedAttribute create(RegistryOps<JsonElement> context, JsonObject json) {
            var attribute = Attribute.CODEC.parse(context, json.get("attribute")).result().orElseThrow();
            var baseAttribute = Attribute.CODEC.parse(context, json.get("base_attribute")).result();
            return new DisplayTypes.DisplayedAttribute(attribute, baseAttribute);
        }
    }

    public record DisplayedValueComponent(DataComponentType<?> valueComponent, String name, float baseValue,
                                          Optional<Holder<Attribute>> baseAttribute, boolean effectivelyAnAttribute,
                                          Optional<DataComponentType<?>> baseComponent) {

        public static DisplayedValueComponent create(RegistryOps<JsonElement> context, JsonObject json) {
            var component = json.get("component");
            var value = EnchantmentEffectComponents.COMPONENT_CODEC.parse(context, component).result().orElseThrow();
            var name = component.getAsString();
            var baseAttribute = Attribute.CODEC.parse(context, json.get("base_attribute")).result();
            var effectivelyAnAttribute = baseAttribute.isPresent() && json.has("effectively_an_attribute") && json.get("effectively_an_attribute").getAsBoolean();
            var baseComponent = EnchantmentEffectComponents.COMPONENT_CODEC.parse(context, json.get("base_component")).result();
            var baseValue = json.has("base_value") ? json.get("base_value").getAsFloat() : 0;
            return new DisplayTypes.DisplayedValueComponent(value, name, baseValue, baseAttribute, effectivelyAnAttribute, baseComponent);
        }

    }

    public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect,
                                        EnchantmentEffectComponentValueProcessor interpreter) {

        public static DisplayedEntityEffect create(RegistryOps<JsonElement> context, JsonObject json) {
            var interpreter = EnchantmentEffectComponentValueProcessor.CODEC.parse(context, json).result().orElseThrow();
            var effectType = interpreter.effectType();
            return new DisplayTypes.DisplayedEntityEffect(effectType, interpreter);
        }
    }
}
