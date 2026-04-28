package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;

public class PullHopData {

    public static final Codec<PullHopData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("availableHops").forGetter(c -> c.availableHops),
            Codec.FLOAT.fieldOf("hopVelocity").forGetter(c -> c.hopVelocity),
            Codec.LONG.fieldOf("gracePeriodSnapshot").forGetter(c -> c.gracePeriodSnapshot)
    ).apply(obj, PullHopData::new));

    public static final StreamCodec<ByteBuf, PullHopData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int availableHops;
    private float hopVelocity;
    private long gracePeriodSnapshot;

    public PullHopData() {
    }

    public PullHopData(int availableHops, float hopVelocity, long gracePeriodSnapshot) {
        this.availableHops = availableHops;
        this.hopVelocity = hopVelocity;
        this.gracePeriodSnapshot = gracePeriodSnapshot;
    }

    //TODO: the way we handle the grace period doesn't work, we need it to be set on the client and server both, rather than setting it on the server and then informing the client;
    public boolean tryHop(LivingEntity entity) {
        var level = entity.level();
        if (level.getGameTime() < gracePeriodSnapshot || entity.isUsingItem()) {
            if (availableHops > 0) {
                availableHops--;
                return true;
            }
        }
        return false;
    }

    public void recharge(Level level, int availableHops, float hopVelocity) {
        this.availableHops = availableHops;
        this.hopVelocity = hopVelocity;
        this.gracePeriodSnapshot = level.getGameTime() + 4;
    }

    public int getAvailableHops() {
        return availableHops;
    }

    public float getHopVelocity() {
        return hopVelocity;
    }
}