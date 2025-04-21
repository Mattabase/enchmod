package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;

public record ItemExperienceDataComponent(int xp) {

    public static final Codec<ItemExperienceDataComponent> CODEC = Codec.INT.xmap(ItemExperienceDataComponent::new, ItemExperienceDataComponent::xp);
}
