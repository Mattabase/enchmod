package team.lodestar.enchmod.common.enchanting.value_display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;

import java.util.*;

import static net.minecraft.core.registries.Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE;

public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect, EnchantmentDefinitionReader display) {

    public static ResourceLocation getComponentId(MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
        var registry = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE;
        for (ResourceLocation key : registry.keySet()) {
            var effect = Objects.requireNonNull(registry.get(key));
            if (effect.equals(entityEffect)) {
                return key;
            }
        }
        throw new UnsupportedOperationException();
    }
    public static MapCodec<? extends EnchantmentEntityEffect> getComponent(ResourceLocation id) {
        var registry = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE;
        return registry.get(id);
    }

    public static final Codec<MapCodec<? extends EnchantmentEntityEffect>> EFFECT_CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.byNameCodec();

    public static final Codec<DisplayedEntityEffect> DIRECT_CODEC = RecordCodecBuilder.create(inst -> inst.group(
            EFFECT_CODEC.fieldOf("effect_type").forGetter(DisplayedEntityEffect::entityEffect),
            EnchantmentDefinitionReader.CODEC.fieldOf("definition_reader").forGetter(DisplayedEntityEffect::display)
    ).apply(inst, DisplayedEntityEffect::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedEntityEffect> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.registry(ENCHANTMENT_ENTITY_EFFECT_TYPE), DisplayedEntityEffect::entityEffect,
                    EnchantmentDefinitionReader.STREAM_CODEC, DisplayedEntityEffect::display,
                    DisplayedEntityEffect::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedEntityEffect>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());
}
