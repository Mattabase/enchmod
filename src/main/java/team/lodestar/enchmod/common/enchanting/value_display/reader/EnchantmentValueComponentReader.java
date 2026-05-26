package team.lodestar.enchmod.common.enchanting.value_display.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.data.*;
import team.lodestar.lodestone.modules.toolkit.codec.LodestoneStreamCodecs;

import java.util.List;
import java.util.Optional;

public record EnchantmentValueComponentReader(Optional<ResourceLocation> id, Optional<TagKey<Item>> filter,
                                              Optional<Holder<Attribute>> baseAttribute,
                                              Optional<DataComponentType<?>> baseComponent,
                                              Optional<ValuePostProcessor> postProcessor,
                                              boolean effectivelyAnAttribute, float baseValue) {

    public static final EnchantmentValueComponentReader DEFAULT = new EnchantmentValueComponentReader(
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), false, 0
    );

    public static final Codec<EnchantmentValueComponentReader> CODEC =
            RecordCodecBuilder.create(inst -> inst.group(
                    ResourceLocation.CODEC.optionalFieldOf("id").forGetter(EnchantmentValueComponentReader::id),
                    TagKey.codec(Registries.ITEM).optionalFieldOf("filter").forGetter(EnchantmentValueComponentReader::filter),
                    Attribute.CODEC.optionalFieldOf("base_attribute").forGetter(EnchantmentValueComponentReader::baseAttribute),
                    EnchantmentEffectComponents.COMPONENT_CODEC.optionalFieldOf("base_component").forGetter(EnchantmentValueComponentReader::baseComponent),
                    ValuePostProcessor.CODEC.optionalFieldOf("post_processor").forGetter(EnchantmentValueComponentReader::postProcessor),
                    Codec.BOOL.optionalFieldOf("effectively_an_attribute", false).forGetter(EnchantmentValueComponentReader::effectivelyAnAttribute),
                    Codec.FLOAT.optionalFieldOf("base_value", 0.0F).forGetter(EnchantmentValueComponentReader::baseValue)
            ).apply(inst, EnchantmentValueComponentReader::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentValueComponentReader> STREAM_CODEC =
            NeoForgeStreamCodecs.composite(
                    ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs::optional), EnchantmentValueComponentReader::id,
                    LodestoneStreamCodecs.tagStreamCodec(Registries.ITEM).apply(ByteBufCodecs::optional), EnchantmentValueComponentReader::filter,
                    Attribute.STREAM_CODEC.apply(ByteBufCodecs::optional), EnchantmentValueComponentReader::baseAttribute,
                    ByteBufCodecs.registry(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE).apply(ByteBufCodecs::optional), EnchantmentValueComponentReader::baseComponent,
                    ValuePostProcessor.STREAM_CODEC.apply(ByteBufCodecs::optional), EnchantmentValueComponentReader::postProcessor,
                    ByteBufCodecs.BOOL, EnchantmentValueComponentReader::effectivelyAnAttribute,
                    ByteBufCodecs.FLOAT, EnchantmentValueComponentReader::baseValue,
                    EnchantmentValueComponentReader::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<EnchantmentValueComponentReader>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());

    public float applyPostProcessor(EnchantmentModifierDataStack.Args dataStack, float value) {
        if (postProcessor().isPresent()) {
            var postProcessor = postProcessor().get();
            return postProcessor.apply(dataStack, value);
        }
        return value;
    }

    public String getLangKey(DataComponentType<?> component) {
        return id.map(EnchantmentTooltipHelper::createValueDisplayLangKey).orElseGet(() -> EnchantmentTooltipHelper.createValueDisplayLangKey(component));
    }

}
