package team.lodestar.enchmod.common.enchanting.value_display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.List;
import java.util.Optional;

public record DisplayedAttribute(Holder<Attribute> attribute, Optional<Holder<Attribute>> baseAttribute) {

    public static final Codec<DisplayedAttribute> DIRECT_CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Attribute.CODEC.fieldOf("attribute").forGetter(DisplayedAttribute::attribute),
            Attribute.CODEC.optionalFieldOf("base_attribute").forGetter(DisplayedAttribute::baseAttribute)
    ).apply(inst, DisplayedAttribute::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedAttribute> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.holderRegistry(Registries.ATTRIBUTE),
                    DisplayedAttribute::attribute,
                    ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(Registries.ATTRIBUTE)),
                    DisplayedAttribute::baseAttribute,
                    DisplayedAttribute::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedAttribute>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());
}
