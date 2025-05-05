package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class ProjectileRicochetData {
    public static final Codec<ProjectileRicochetData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("max_ricochets").forGetter(c -> c.maxRicochets),
            Codec.INT.fieldOf("ricochets").forGetter(c -> c.ricochets)
    ).apply(obj, ProjectileRicochetData::new));

    public static final StreamCodec<ByteBuf, ProjectileRicochetData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int maxRicochets;
    private int ricochets;
    private boolean isDirty;

    public ProjectileRicochetData() {

    }

    public ProjectileRicochetData(int maxRicochets, int ricochets) {
        this.maxRicochets = maxRicochets;
        this.ricochets = ricochets;
    }

    public void addMaxRicochets(int maxRicochets) {
        this.maxRicochets += maxRicochets;
        this.isDirty = true;
    }

    public int getRicochets() {
        return ricochets;
    }

    public void addRicochet() {
        ricochets++;
    }

    public boolean canRicochet() {
        return ricochets < maxRicochets;
    }

    public float getRicochetPercent() {
        return (float) ricochets / maxRicochets;
    }

    public boolean isDirty() {
        return isDirty;
    }

    public void setDirty(boolean dirty) {
        isDirty = dirty;
    }
}
