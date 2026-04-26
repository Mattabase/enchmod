package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;

public class PullHopData {

    public static final Codec<PullHopData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("availableHops").forGetter(c -> c.availableHops),
            Codec.LONG.fieldOf("gracePeriodSnapshot").forGetter(c -> c.gracePeriodSnapshot)
    ).apply(obj, PullHopData::new));

    public static final StreamCodec<ByteBuf, PullHopData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int availableHops;
    private long gracePeriodSnapshot;

    public PullHopData() {
    }

    public PullHopData(int availableHops, long gracePeriodSnapshot) {
        this.availableHops = availableHops;
        this.gracePeriodSnapshot = gracePeriodSnapshot;
    }

    public boolean canHopViaGracePeriod(Level level) {
        var timePassed = (level.getGameTime() - gracePeriodSnapshot);
        return timePassed < 4;
    }

    public boolean tryHop(Level level) {
        if (availableHops > 0) {
            availableHops--;
            gracePeriodSnapshot = level.getGameTime();
            return true;
        }
        return false;
    }

    public int getAvailableHops() {
        return availableHops;
    }

    public void reset(Level level, int availableHops) {
        this.availableHops = availableHops;
        this.gracePeriodSnapshot = level.getGameTime();
    }
}