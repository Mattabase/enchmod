package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public class NotchInfo implements TooltipComponent {

    private int capacity;
    private int used;

    public static final Codec<NotchInfo> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.INT.fieldOf("capacity").forGetter(NotchInfo::getCapacity),
            Codec.INT.fieldOf("used").forGetter(NotchInfo::getUsed)
        ).apply(instance, NotchInfo::new)
    );

    public NotchInfo(int capacity, int used) {
        this.capacity = capacity;
        this.used = used;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getUsed() {
        return used;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setUsed(int used) {
        this.used = used;
    }
}
