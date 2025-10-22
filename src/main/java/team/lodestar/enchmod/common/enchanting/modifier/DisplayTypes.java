package team.lodestar.enchmod.common.enchanting.modifier;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import oshi.util.tuples.Pair;

import java.util.Optional;

public class DisplayTypes {

    public record DisplayedAttribute(Holder<Attribute> attribute, Optional<Holder<Attribute>> referencedAttribute) {

    }

    public record DisplayedValueComponent(DataComponentType<?> valueComponent, String name) {

    }

    public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect, EnchantmentEffectComponentValueProcessor interpreter) {

    }
}
