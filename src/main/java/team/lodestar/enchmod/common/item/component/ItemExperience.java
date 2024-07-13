package team.lodestar.enchmod.common.item.component;

import com.mojang.serialization.Codec;

public record ItemExperience(int xp) {

    public static final Codec<ItemExperience> CODEC = Codec.INT.xmap(ItemExperience::new, ItemExperience::xp);
}
