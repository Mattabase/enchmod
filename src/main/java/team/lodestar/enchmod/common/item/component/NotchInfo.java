package team.lodestar.enchmod.common.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record NotchInfo(int capacity, int used) implements TooltipComponent {

    public static final Codec<NotchInfo> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.INT.fieldOf("capacity").forGetter(NotchInfo::capacity),
            Codec.INT.fieldOf("used").forGetter(NotchInfo::used)
        ).apply(instance, NotchInfo::new)
    );
}
