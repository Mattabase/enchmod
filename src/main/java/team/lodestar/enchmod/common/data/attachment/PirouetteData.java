package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.network.codec.*;
import net.minecraft.world.level.*;

public class PirouetteData {

    public static final Codec<PirouetteData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("availableSidesteps").forGetter(c -> c.availableSidesteps),
            Codec.FLOAT.fieldOf("sidestepVelocity").forGetter(c -> c.sidestepVelocity),
            Codec.LONG.fieldOf("attackSnapshot").forGetter(c -> c.attackSnapshot)
    ).apply(obj, PirouetteData::new));

    public static final StreamCodec<ByteBuf, PirouetteData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int availableSidesteps;
    private float sidestepVelocity;
    private long attackSnapshot;

    public PirouetteData() {
    }

    public PirouetteData(int availableSidesteps, float sidestepVelocity, long attackSnapshot) {
        this.availableSidesteps = availableSidesteps;
        this.sidestepVelocity = sidestepVelocity;
        this.attackSnapshot = attackSnapshot;
    }

    public boolean trySidestep(Level level) {
        if (level.getGameTime() <= attackSnapshot && availableSidesteps > 0) {
            availableSidesteps--;
            return true;
        }
        return false;
    }

    public void recharge(Level level, int availableSidesteps, float sidestepVelocity, int timeframe) {
        this.availableSidesteps = availableSidesteps;
        this.sidestepVelocity = sidestepVelocity;
        this.attackSnapshot = level.getGameTime() + timeframe;
    }

    public int getAvailableSidesteps() {
        return availableSidesteps;
    }

    public float getSidestepVelocity() {
        return sidestepVelocity;
    }
}