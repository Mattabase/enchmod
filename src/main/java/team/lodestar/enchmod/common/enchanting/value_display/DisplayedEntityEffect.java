package team.lodestar.enchmod.common.enchanting.value_display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentEntityEffectReader;

import java.util.List;
import java.util.Map;

import static net.minecraft.core.registries.Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE;

public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect,
                                    EnchantmentEntityEffectReader reader) {

    public static ResourceLocation getComponentId(MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
        for (Map.Entry<ResourceKey<MapCodec<? extends EnchantmentEntityEffect>>, MapCodec<? extends EnchantmentEntityEffect>> entry : BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.entrySet()) {
            if (entry.getValue().equals(entityEffect)) {
                return entry.getKey().location();
            }
        }
        throw new UnsupportedOperationException();
    }

    public static final Codec<MapCodec<? extends EnchantmentEntityEffect>> EFFECT_CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.byNameCodec();

    public static final Codec<DisplayedEntityEffect> DIRECT_CODEC = RecordCodecBuilder.create(inst -> inst.group(
            EFFECT_CODEC.fieldOf("effect_type").forGetter(DisplayedEntityEffect::entityEffect),
            EnchantmentEntityEffectReader.CODEC.fieldOf("reader").forGetter(DisplayedEntityEffect::reader)
    ).apply(inst, DisplayedEntityEffect::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedEntityEffect> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.registry(ENCHANTMENT_ENTITY_EFFECT_TYPE), DisplayedEntityEffect::entityEffect,
                    EnchantmentEntityEffectReader.STREAM_CODEC, DisplayedEntityEffect::reader,
                    DisplayedEntityEffect::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedEntityEffect>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());
}
