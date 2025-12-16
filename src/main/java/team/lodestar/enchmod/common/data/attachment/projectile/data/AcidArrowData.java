package team.lodestar.enchmod.common.data.attachment.projectile.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.Vec2;

import java.util.HashSet;
import java.util.Set;

public class AcidArrowData {

    public static final Codec<AcidArrowData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("limit").forGetter(c -> c.limit),
            Codec.INT.fieldOf("duration").forGetter(c -> c.duration),
            Codec.DOUBLE.fieldOf("coveredDistance").forGetter(c -> c.coveredDistance),
            Codec.INT.fieldOf("spawnedDroplets").forGetter(c -> c.spawnedDroplets)
    ).apply(obj, AcidArrowData::new));

    public final int limit;
    public final int duration;
    public double coveredDistance;
    public Set<Vec2> coveredArea;
    public int spawnedDroplets;

    public AcidArrowData(int limit, int duration, double coveredDistance, int spawnedDroplets) {
        this.limit = limit;
        this.duration = duration;
        this.coveredDistance = coveredDistance;
        this.spawnedDroplets = spawnedDroplets;
    }

    public AcidArrowData(int limit, int duration) {
        this(limit, duration, 0, 0);
    }

    public boolean checkAcid(int x, int z) {
        if (coveredArea == null) {
            coveredArea = new HashSet<>();
        }
        Vec2 pos = new Vec2(x, z);
        if (!coveredArea.contains(pos)) {
            coveredArea.add(pos);
            return true;
        }
        return false;
    }
}
