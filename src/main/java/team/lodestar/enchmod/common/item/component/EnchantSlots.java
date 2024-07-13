package team.lodestar.enchmod.common.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record EnchantSlots(int count) implements TooltipComponent {

    public static final int MAX_SLOTS = 9;
    public static final Codec<EnchantSlots> CODEC = Codec.INT.xmap(EnchantSlots::new, EnchantSlots::count);
}
