package team.lodestar.enchmod.common.enchanting.modifier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.enchanting.modifier.reader.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DisplayTypes {

    public record DisplayedAttribute(Holder<Attribute> attribute, Optional<Holder<Attribute>> baseAttribute) {

        public static DisplayedAttribute create(RegistryOps<JsonElement> context, JsonObject json) {
            var attribute = Attribute.CODEC.parse(context, json.get("attribute")).result().orElseThrow();
            var baseAttribute = Attribute.CODEC.parse(context, json.get("base_attribute")).result();
            return new DisplayTypes.DisplayedAttribute(attribute, baseAttribute);
        }
    }

    public record DisplayedValueComponent(DataComponentType<?> valueComponent, String componentName, List<EnchantmentValueEffectReader> interpreters) {

        public EnchantmentValueEffectReader findMatching(ItemStack stack) {
            if (interpreters.size() == 1) {
                return interpreters.getFirst();
            }
            for (EnchantmentValueEffectReader interpreter : interpreters) {
                if (interpreter.filter().isPresent()) {
                    if (stack.is(interpreter.filter().get())) {
                        return interpreter;
                    }
                }
                else {
                    return interpreter;
                }
            }
            throw new UnsupportedOperationException("Value display does not have any fitting value interpreters");
        }

        public static DisplayedValueComponent create(RegistryOps<JsonElement> context, JsonObject json) {
            var component = json.get("component");
            var value = EnchantmentEffectComponents.COMPONENT_CODEC.parse(context, component).result().orElseThrow();
            var name = component.getAsString();
            List<EnchantmentValueEffectReader> interpreters = new ArrayList<>();
            if (json.has("display")) {
                var array = json.get("display").getAsJsonArray();
                for (JsonElement jsonElement : array) {
                    var object = jsonElement.getAsJsonObject();
                    interpreters.add(EnchantmentValueEffectReader.create(context, object));
                }
            }
            else {
                interpreters.add(EnchantmentValueEffectReader.create(context, json));
            }
            return new DisplayTypes.DisplayedValueComponent(value, name, interpreters);
        }

    }

    public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect, EnchantmentEntityEffectReader reader) {

        public static DisplayedEntityEffect create(RegistryOps<JsonElement> context, JsonObject json) {
            var interpreter = EnchantmentEntityEffectReader.CODEC.parse(context, json).result().orElseThrow();
            var effectType = interpreter.effectType();
            return new DisplayTypes.DisplayedEntityEffect(effectType, interpreter);
        }
    }
}
